<template>
  <div class="review-container">
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">&larr;</button>
        <h2>复习单词</h2>
      </div>
      <div class="header-right">
        <span class="progress">{{ currentIndex + 1 }} / {{ currentGroup.length }}</span>
        <span class="group-info" v-if="totalGroups > 0">(组 {{ currentGroupIndex + 1 }} / {{ totalGroups }})</span>
      </div>
    </header>
    
    <main class="review-content" v-if="currentWord">
      <div class="word-card">
        <div class="review-mode" :class="{ showAnswer: showAnswer || userChoice !== null }">
          <div v-if="userChoice === null" class="question-side">
            <div style="position: relative;">
              <h1 class="word">{{ currentWord.word }}</h1>
              <button class="favorite-btn" @click="toggleFavorite" title="收藏单词">
                {{ currentWord.favorites === 1 ? '⭐' : '☆' }}
              </button>
            </div>
            <p class="hint">选择下方按钮标记记忆状态</p>
          </div>
          
          <div v-else class="answer-side">
            <div class="word-header">
      <h1 class="word">{{ currentWord.word }}</h1>
      <span class="phonetic">{{ currentWord.phonetic }}</span>
      <button class="favorite-btn" @click="toggleFavorite" title="收藏单词">
        {{ currentWord.favorites === 1 ? '⭐' : '☆' }}
      </button>
    </div>
            
            <div class="word-actions">
              <button class="audio-btn" @click="playAudio">
                🔊 播放发音
              </button>
            </div>
            
            <div class="word-meaning scrollable-box">
              <h3>释义</h3>
              <p v-html="formatText(getMeaning())"></p>
            </div>
            
            <div class="word-example scrollable-box">
              <h3>例句</h3>
              <p v-html="formatText(getExample())"></p>
            </div>
          </div>
        </div>
      </div>
      
      <div class="navigation">
        <!-- 初始状态：显示三个记忆状态按钮 -->
        <div v-if="userChoice === null" class="review-options">
          <button 
            class="option-btn remembered-btn"
            @click="handleRememberedClick"
          >
            认识
          </button>
          <button 
            class="option-btn difficult-btn"
            @click="handleDifficultClick"
          >
            一般
          </button>
          <button 
            class="option-btn forgot-btn"
            @click="handleForgotClick"
          >
            不认识
          </button>
        </div>
        
        <!-- 点击记住了或有点难后的状态：显示忘记了和下一个按钮 -->
        <div v-else-if="userChoice === 'remembered' || userChoice === 'difficult'" class="secondary-options">
          <button 
            class="option-btn forgot-btn"
            @click="confirmForgot"
          >
            忘记了
          </button>
          <button 
            class="next-btn" 
            @click="nextWord"
          >
            下一个
          </button>
        </div>
        
        <!-- 点击忘记了后的状态：只显示下一个按钮 -->
        <div v-else-if="userChoice === 'forgot'" class="single-option">
          <button 
            class="next-btn"
            @click="nextWord"
          >
            下一个
          </button>
        </div>
      </div>
    </main>
    
    <div v-else-if="reviewWords.length === 0 &&巩固Group.length === 0" class="empty-state">
      <p>暂无需要复习的单词</p>
      <router-link to="/learn" class="learn-link">去学习新词</router-link>
    </div>
    
    <div v-else-if="currentGroup.length === 0 &&巩固Group.length > 0" class="review-summary">
      <h3>正在巩固您忘记的单词...</h3>
      <p>还有 {{ 巩固Group.length }} 个单词需要巩固</p>
      <button class="start-review-btn" @click="start巩固Group">开始巩固</button>
    </div>
    
    <div v-else-if="allGroupsCompleted" class="review-summary">
      <h3>🎉 复习完成！</h3>
      <p>您今天已完成所有复习任务</p>
      <p>记住了: {{ rememberedCount }} | 有点难: {{ difficultCount }} | 忘记了: {{ forgotCount }}</p>
      <button class="finish-btn" @click="goBack">返回首页</button>
    </div>
    
    <div v-else class="loading">
      <p>加载中...</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ReviewView',
  data() {
    return {
      reviewWords: [], // 所有待复习单词
      wordGroups: [], // 分组后的单词列表
      currentGroup: [], // 当前正在复习的组
      巩固Group: [], // 需要巩固的单词列表
      currentIndex: 0, // 当前组内索引
      currentGroupIndex: 0, // 当前组索引
      showAnswer: false,
      userChoice: null, // 用户的选择状态: null(未选择), 'remembered'(记住了), 'difficult'(有点难), 'forgot'(忘记了)
      audio: null,
      userChoices: {}, // 记录每个单词的用户选择
      rememberedCount: 0, // 记住的单词数量
      difficultCount: 0, // 有点难的单词数量
      forgotCount: 0, // 忘记的单词数量
      allGroupsCompleted: false, // 是否所有组都已完成
      // 学习时长相关
      learningStartTime: null,
      learningDuration: 0,
      timer: null,
      // 添加页面激活状态标志
      isPageActive: false,
      examples: [], // 存储当前单词的例句列表
      startTime: 0 // 记录单词显示的时间
    }
  },
  computed: {
    currentWord() {
      return this.currentGroup[this.currentIndex] || null
    },
    totalGroups() {
      return this.wordGroups.length
    }
  },
  watch: {
    currentWord: {
      handler(newWord) {
        if (newWord && newWord.wordId) {
          // 记录单词显示的开始时间
          this.startTime = new Date().getTime();
          this.fetchWordExamples(newWord.wordId);
        }
      },
      immediate: true
    }
  },
  mounted() {
    // 设置页面为激活状态
    this.isPageActive = true;
    // 加载待复习单词
    this.loadReviewWords();
    // 开始计时
    this.startLearningTimer();
  },
  beforeUnmount() {
    // 设置页面为非激活状态
    this.isPageActive = false;
    // 停止计时并记录最终时长
    this.stopLearningTimer();
    if (this.learningDuration > 0) {
      this.recordLearningTime();
    }
    // 清除音频
    if (this.audio) {
      this.audio.pause()
      this.audio = null
    }
  },
  methods: {
    // 开始学习计时器
    startLearningTimer() {
      // 确保先清除任何现有的计时器
      if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
      
      this.learningStartTime = new Date().getTime();
      
      // 只有页面激活时才启动计时器
      if (!this.isPageActive) return;
      
      // 每分钟记录一次学习时长
      this.timer = setInterval(() => {
        // 确保页面仍然激活
        if (!this.isPageActive) {
          this.stopLearningTimer();
          return;
        }
        
        this.learningDuration = Math.floor((new Date().getTime() - this.learningStartTime) / 60000);
        if (this.learningDuration > 0) {
          this.recordLearningTime();
        }
      }, 60000); // 每分钟更新一次
    },
    
    // 停止学习计时器
    stopLearningTimer() {
      if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
      // 计算最终学习时长（分钟）
      if (this.learningStartTime) {
        const totalMilliseconds = new Date().getTime() - this.learningStartTime;
        // 即使不足1分钟也记录，向上取整
        this.learningDuration = Math.ceil(totalMilliseconds / 60000);
      }
      console.log('学习计时器已停止，总时长:', this.learningDuration, '分钟');
    },
    
    // 记录学习时长
    recordLearningTime() {
      // 修改：即使时长为0也尝试记录（可能向上取整后为1）
      if (this.learningDuration <= 0) return;
      
      // 构造请求数据
      const requestData = {
        learnCount: 0,
        reviewCount: 0, // 修改：reviewCount未定义，先设为0
        learningTime: this.learningDuration
      };
      
      // 调用后端API记录学习时长
      this.$axios.post('/memory/recordLearningTime', requestData)
        .then(response => {
          if (response.data.code === 0 || response.data.success) {
            console.log('学习时长记录成功', this.learningDuration, '分钟');
          }
        })
        .catch(error => {
          console.error('记录学习时长失败:', error);
        });
    },
    

    async loadReviewWords() {
      this.isLoading = true;
      this.loadingError = null;
      
      try {
        // 从localStorage获取用户信息，正确获取userId
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        const userId = userInfo.userId || '1';
        
        // 1. 获取memory_record数据
        const memoryResponse = await this.$axios.post('/memory/reviewWords'); // 不再需要传递userId，后端从token中获取
        
        // 修复：检查后端返回的数据结构，根据实际返回格式调整
        let memoryRecords = [];
        if (memoryResponse.data && Array.isArray(memoryResponse.data)) {
          // 如果直接返回数组
          memoryRecords = memoryResponse.data;
        } else if (memoryResponse.data && memoryResponse.data.data) {
          // 如果在data字段中
          memoryRecords = memoryResponse.data.data;
        } else if (memoryResponse.data && memoryResponse.data.code === 0) {
          // 如果code为0的情况下的数据
          memoryRecords = memoryResponse.data.data || [];
        }
        
        console.log('获取到的复习单词数量:', memoryRecords.length);
        
        if (memoryRecords.length === 0) {
          this.loadingError = '今日无复习单词';
          return;
        }
        
        // 修复：直接使用后端返回的数据，不再单独请求单词详情
        // 这样可以确保即使没有单独的详情API，也能显示单词
        this.reviewWords = memoryRecords.map(record => ({
          ...record,
          wordId: record.wordId || record.id, // 兼容不同的字段名
          word: record.word || '单词',
          phonetic: record.phonetic || '',
          meaning: record.meaning || '暂无释义',
          example: record.example || '暂无例句',
          favorites: record.favorites || 0,
          originalPhase: record.phase || 1
        }));
        
        console.log('处理后的复习单词数量:', this.reviewWords.length);
        
        // 过滤掉无效的记录
        this.reviewWords = this.reviewWords.filter(word => word.wordId && word.word);
        
        if (this.reviewWords.length === 0) {
          this.loadingError = '没有有效的单词可供复习';
          return;
        }
        
        // 将单词分成10个一组
        this.createWordGroups();
        
        // 初始化第一组单词
        if (this.wordGroups.length > 0) {
          this.currentGroup = [...this.wordGroups[0]];
          this.currentGroupIndex = 0;
          this.currentIndex = 0;
        }
      } catch (error) {
        console.error('加载复习单词失败:', error);
        this.loadingError = '加载复习单词失败，请重试';
      } finally {
        this.isLoading = false;
      }
    },
    
    // 创建10个单词一组的分组
    createWordGroups() {
      this.wordGroups = [];
      const groupSize = 10;
      
      for (let i = 0; i < this.reviewWords.length; i += groupSize) {
        this.wordGroups.push(this.reviewWords.slice(i, i + groupSize));
      }
      
      this.rememberedCount = 0;
      this.difficultCount = 0;
      this.forgotCount = 0;
      this.userChoices = {};
    },
    
    // 开始巩固组
    start巩固Group() {
      if (this.巩固Group.length > 0) {
        this.currentGroup = [...this.巩固Group];
        this.巩固Group = [];
        this.currentIndex = 0;
        this.userChoice = null;
        this.showAnswer = false;
      } else if (this.currentGroupIndex < this.wordGroups.length - 1) {
        // 如果没有需要巩固的单词，进入下一组
        this.currentGroupIndex++;
        this.currentGroup = [...this.wordGroups[this.currentGroupIndex]];
        this.currentIndex = 0;
        this.userChoice = null;
        this.showAnswer = false;
      } else {
        // 所有组都已完成
        this.allGroupsCompleted = true;
      }
    },
    
    goBack() {
      // 停止学习计时器并记录学习时长
      this.stopLearningTimer()
      this.$router.push('/home')
    },
    
    
    
    // 停止学习计时器
    stopLearningTimer() {
      if (this.learningTimer) {
        clearInterval(this.learningTimer)
        this.learningTimer = null
        
        // 计算剩余不足一分钟的秒数，如果超过30秒则记录为1分钟
        if (this.learningTimeSeconds % 60 >= 30) {
          this.recordLearningTime(1)
        }
        
        this.isLearningActive = false
        console.log('学习计时器已停止')
      }
    },
    
    // 记录学习时长
    recordLearningTime(minutes) {
      // 从localStorage获取用户信息，正确获取userId
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
      const userId = userInfo.userId || '1';
      if (!userId) return
      
      const requestData = {
        learnCount: 0, // 复习页面不计入新学习单词
        reviewCount: 0, // 暂时不统计复习次数，只记录时长
        learningTime: minutes
      }
      
      this.$axios.post('/memory/recordLearningTime', requestData)
        .then(response => {
          console.log('学习时长记录成功', response.data)
        })
        .catch(error => {
          console.error('学习时长记录失败', error)
        })
    },
    
    nextWord() {
      this.showAnswer = false;
      this.userChoice = null;
      
      // 移动到下一个单词
      if (this.currentIndex < this.currentGroup.length - 1) {
        this.currentIndex++;
      } else {
        // 当前组完成，如果有巩固组则进入巩固
        if (this.巩固Group.length > 0) {
          // 清空当前组，让currentWord变为null，触发巩固提示
          this.currentGroup = [];
          this.currentIndex = 0;
          this.$message.info(`组 ${this.currentGroupIndex + 1} 已完成，现在巩固您忘记的 ${this.巩固Group.length} 个单词`);
        } else if (this.currentGroupIndex < this.wordGroups.length - 1) {
          // 进入下一组
          this.currentGroupIndex++;
          this.currentGroup = [...this.wordGroups[this.currentGroupIndex]];
          this.currentIndex = 0;
          this.$message.info(`进入第 ${this.currentGroupIndex + 1} 组，共 ${this.currentGroup.length} 个单词`);
        } else {
          // 所有组都已完成
          this.allGroupsCompleted = true;
        }
      }
    },
    
    playAudio() {

      console.log('播放音频:', this.currentWord.audioUrl)
    },
    
    getMeaning() {
      // 添加调试信息，查看当前单词对象结构
      console.log('ReviewView当前单词对象:', this.currentWord);
      
      // 更健壮地获取释义，确保优先使用translation字段
      if (!this.currentWord) return '暂无释义';
      
      // 明确检查translation字段是否存在且有效
      if (this.currentWord.translation) {
        console.log('使用translation字段:', this.currentWord.translation);
        return this.currentWord.translation;
      }
      
      // 尝试其他可能的字段
      const meaning = this.currentWord.meaning || 
                      this.currentWord.definition ||
                      this.currentWord.explanation ||
                      this.currentWord.content ||
                      this.currentWord.解释 ||
                      '暂无释义';
      
      console.log('获取到的释义:', meaning);
      return meaning;
    },
    
    getExample() {
      // 如果有从API获取的例句列表，优先使用
      if (this.examples && this.examples.length > 0) {
        // 将多个例句合并显示，每个例句包含英文和中文
        return this.examples.map(ex => {
          const en = ex.en || '';
          const cn = ex.cn || '';
          if (en && cn) {
            return `${en}\n${cn}`;
          } else if (en) {
            return en;
          } else if (cn) {
            return cn;
          }
          return '';
        }).filter(text => text.trim()).join('\n\n') || '暂无例句';
      }
      
      // 使用单词对象中的example字段
      return this.currentWord.example || '暂无例句'
    },
    
    // 获取单词例句
    async fetchWordExamples(wordId) {
      try {
        const response = await this.$axios.get('/word/examples', {
          params: { wordId: wordId }
        });
        this.examples = response.data.data || [];
        console.log('获取到的例句:', this.examples);
      } catch (error) {
        console.error('获取例句失败:', error);
        this.examples = [];
      }
    },
    
    // 格式化文本，将\n转换为<br>标签以正确显示换行
    formatText(text) {
      if (!text) return '';
      
      console.log('ReviewView - 格式化前的文本:', text);
      
      // 检查是否包含文字形式的"\n"（转义后的字符）
      console.log('ReviewView - 文本包含\\n字符串?', text.includes('\\n'));
      
      // 重要：处理被转义的换行符 "\n"
      let formattedText = text;
      
      // 方法1: 替换文字形式的"\n"（两个字符：反斜杠和n）
      formattedText = formattedText.replace(/\\n/g, '<br>');
      
      // 方法2: 同时处理实际的换行符
      formattedText = formattedText.replace(/\n/g, '<br>');
      
      // 方法3: 处理Windows风格的换行符
      formattedText = formattedText.replace(/\r\n/g, '<br>');
      
      // 方法4: 处理单独的回车符
      formattedText = formattedText.replace(/\r/g, '<br>');
      
      console.log('ReviewView - 替换后文本是否不同:', formattedText !== text);
      console.log('ReviewView - 格式化后的文本:', formattedText);
      
      return formattedText;
    },
    
    // 播放单词发音
    playAudio() {
      if (!this.currentWord || !this.currentWord.word) {
        console.warn('无法播放发音：当前单词不存在或不完整');
        return;
      }
      
      // 构建有道词典发音API URL
      const wordText = encodeURIComponent(this.currentWord.word);
      const audioUrl = `http://dict.youdao.com/dictvoice?type=0&audio=${wordText}`;
      
      console.log('播放发音URL:', audioUrl);
      
      // 创建音频实例并播放
      if (this.audio) {
        this.audio.pause();
        this.audio = null;
      }
      
      this.audio = new Audio(audioUrl);
      
      // 播放音频
      this.audio.play()
        .then(() => {
          console.log('发音播放成功');
        })
        .catch(error => {
          console.error('发音播放失败:', error);
        });
    },
    
    // 处理忘记了点击
    async handleForgotClick() {
      this.userChoice = 'forgot';
      this.showAnswer = true;
      // 标记为忘记，直接调用确认忘记的方法
      this.confirmForgot();
    },
    
    // 确认忘记了
    async confirmForgot() {
      try {
        this.userChoice = 'forgot';
        this.showAnswer = true;
        
        // 计算犹豫时间（毫秒）
        const currentTime = new Date().getTime();
        const hesitationTime = currentTime - this.startTime;
        
        // 忘记了的质量评分
        const quality = 1; // 质量评分1
        
        // 标记为忘记，增加忘记计数
        this.forgotCount++;
        this.userChoices[this.currentWord.wordId] = 'forgot';
        
        // 将忘记的单词添加到巩固组，只添加一次
        if (!this.巩固Group.some(w => w.wordId === this.currentWord.wordId)) {
          this.巩固Group.push({...this.currentWord, isReviewing: true});
        }
        
        // 更新记忆状态：使用SM-2算法
        await this.updateMemoryStatus(this.currentWord.wordId, 0, null, 0, quality);
      } catch (error) {
        console.error('更新记忆状态失败:', error);
      }
    },
    
    // 处理有点难点击
    async handleDifficultClick() {
      try {
        this.userChoice = 'difficult';
        this.showAnswer = true;
        
        // 计算犹豫时间（毫秒）
        const currentTime = new Date().getTime();
        const hesitationTime = currentTime - this.startTime;
        
        // 有点难的质量评分
        const quality = 2; // 质量评分2
        
        // 标记为有点难，增加难度计数
        this.difficultCount++;
        this.userChoices[this.currentWord.wordId] = 'difficult';
        
        // 更新记忆状态：使用SM-2算法
        await this.updateMemoryStatus(this.currentWord.wordId, 0, null, 0, quality);
      } catch (error) {
        console.error('更新记忆状态失败:', error);
      }
    },
    
    // 处理记住了点击
    async handleRememberedClick() {
      try {
        this.userChoice = 'remembered';
        this.showAnswer = true;
        
        // 计算犹豫时间（毫秒）
        const currentTime = new Date().getTime();
        const hesitationTime = currentTime - this.startTime;
        
        // 根据犹豫时间计算质量评分（0-5）
        let quality;
        if (hesitationTime < 2000) { // < 2秒
          quality = 5; // 完全记住
        } else if (hesitationTime < 4000) { // 2-4秒
          quality = 4; // 能回忆起来，略有迟疑
        } else if (hesitationTime < 8000) { // 4-8秒
          quality = 3; // 能回忆起来，明显迟疑
        } else { // > 8秒
          quality = 2; // 犹豫很久才想起来
        }
        
        // 标记为记住了，增加记住计数
        this.rememberedCount++;
        this.userChoices[this.currentWord.wordId] = 'remembered';
        
        // 更新记忆状态：使用SM-2算法
        await this.updateMemoryStatus(this.currentWord.wordId, 0, null, 0, quality);
        
        // 检查是否已掌握（由后端决定）
        if (this.currentWord.isMastered === 1) {
          this.$message.success('恭喜！这个单词已掌握');
        }
      } catch (error) {
        console.error('更新记忆状态失败:', error);
      }
    },
    
    // 更新单词记忆状态
    async updateMemoryStatus(wordId, phase, nextReviewTime, isMastered, quality) {
      try {
        // 从localStorage获取用户信息，正确获取userId
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        const userId = userInfo.userId || '1';
        
        // 向后端发送记忆状态更新
        await this.$axios.post('/memory/updateReviewStatus', {
          wordId: wordId,
          quality: quality
        });
        
        // 更新本地单词对象的状态
        if (this.currentWord && this.currentWord.wordId === wordId) {
          this.currentWord.phase = phase;
          this.currentWord.nextReviewTime = nextReviewTime;
          this.currentWord.isMastered = isMastered;
        }
      } catch (error) {
        console.error('更新记忆状态失败:', error);
        throw error;
      }
    },
    
    // 切换单词收藏状态
    async toggleFavorite() {
      try {
        // 从localStorage获取用户信息，正确获取userId
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        const userId = userInfo.userId || '1';
        
        if (!userId) {
          this.$message.error('请先登录');
          return;
        }
        
        // 切换当前单词的收藏状态
        const newFavoriteStatus = this.currentWord.favorites === 1 ? 0 : 1;
        
        // 立即更新UI
        this.currentWord.favorites = newFavoriteStatus;
        
        // 向后端发送收藏状态更新
        await this.$axios.post('/memory/updateFavoriteStatus', {
          wordId: this.currentWord.wordId,
          favorites: newFavoriteStatus
        });
        
        this.$message.success(newFavoriteStatus === 1 ? '收藏成功' : '取消收藏成功');
      } catch (error) {
        console.error('更新收藏状态失败:', error);
        // 恢复原来的状态
        this.currentWord.favorites = this.currentWord.favorites === 1 ? 0 : 1;
        this.$message.error('操作失败，请重试');
      }
    }
  }
}
</script>

<style scoped>
.review-container {
  min-height: 100vh;
  background-color: #f0f2f5;
}

.header {
  background-color: white;
  padding: 16px 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}



.back-btn:hover {
  background-color: #f0f0f0;
}

.header-left h2 {
  color: #333;
  margin: 0;
}

.header-right .progress {
  color: #666;
  font-size: 16px;
  margin-right: 10px;
}

.header-right .group-info {
  color: #999;
  font-size: 14px;
}

.review-content {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 100px);
}

.word-card {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.review-mode {
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.answer-side {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.word-header {
  text-align: center;
  margin-bottom: 20px;
  position: relative;
  flex-shrink: 0;
}

.word-actions {
  margin-bottom: 20px;
  flex-shrink: 0;
}

.scrollable-box {
  flex: 1;
  overflow-y: auto;
  margin: 15px 0;
}

.question-side {
  text-align: center;
  padding: 40px 0;
}

.question-side .word {
  font-size: 64px;
  color: #1890ff;
  margin-bottom: 40px;
}

.hint {
  color: #999;
  font-size: 18px;
}

.answer-side {
  opacity: 0;
  max-height: 0;
  overflow: hidden;
  transition: all 0.3s ease;
}

.review-mode.showAnswer .answer-side {
  opacity: 1;
  max-height: 1000px;
}

.review-mode.showAnswer .question-side {
  display: none;
}

.word-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
}

.favorite-btn {
  position: absolute;
  top: 0;
  right: 0;
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #ffc107;
  padding: 5px;
  transition: transform 0.2s;
}

.favorite-btn:hover {
  transform: scale(1.2);
}

.word {
  font-size: 48px;
  color: #1890ff;
  margin-bottom: 10px;
}

.phonetic {
  font-size: 20px;
  color: #666;
}

.word-actions {
  text-align: center;
  margin-bottom: 30px;
}

.audio-btn {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
  color: #1890ff;
  padding: 12px 24px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.audio-btn:hover {
  background-color: #bae7ff;
  border-color: #40a9ff;
}

.word-meaning,
.word-example {
  margin-bottom: 20px;
}

/* 可滚动框样式 */
.scrollable-box {
  max-height: 150px;
  overflow-y: auto;
  padding: 15px;
  background-color: #f9f9f9;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 15px;
}

/* 滚动条样式优化 */
.scrollable-box::-webkit-scrollbar {
  width: 6px;
}

.scrollable-box::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.scrollable-box::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.scrollable-box::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.word-meaning h3,
.word-example h3 {
  color: #333;
  margin-bottom: 10px;
  font-size: 16px;
  font-weight: bold;
}

.word-meaning p,
.word-example p {
  color: #666;
  line-height: 1.6;
  font-size: 15px;
  margin: 0;
}

.navigation {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }

  .review-options,
  .secondary-options,
  .single-option {
    display: flex;
    gap: 12px;
    justify-content: center;
  }
  
  .single-option {
    justify-content: center;
  }

.option-btn {
  padding: 12px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 15px;
  transition: all 0.3s;
  min-width: 80px;
  flex: 1;
  max-width: 120px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.forgot-btn {
  background-color: #fff1f0;
  border: 1px solid #ffccc7;
  color: #ff4d4f;
}

.forgot-btn:hover {
  background-color: #ffe7e6;
  border-color: #ff7875;
}

.difficult-btn {
  background-color: #fff7e6;
  border: 1px solid #ffd591;
  color: #fa8c16;
}

.difficult-btn:hover {
  background-color: #fffbe6;
  border-color: #ffc53d;
}

.remembered-btn {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  color: #52c41a;
}

.remembered-btn:hover {
  background-color: #d9f7be;
  border-color: #73d13d;
}

.next-section {
  text-align: center;
}

.next-btn {
  padding: 12px 40px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.next-btn:hover {
  background-color: #40a9ff;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #666;
}

.empty-state p {
  font-size: 20px;
  margin-bottom: 20px;
}

.learn-link {
  display: inline-block;
  padding: 12px 24px;
  background-color: #1890ff;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.learn-link:hover {
  background-color: #40a9ff;
}

.loading {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 50vh;
  color: #666;
}

.review-summary {
  text-align: center;
  padding: 60px 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.review-summary h3 {
  color: #1890ff;
  font-size: 24px;
  margin-bottom: 20px;
}

.review-summary p {
  color: #666;
  margin-bottom: 10px;
}

.start-review-btn,
.finish-btn {
  margin-top: 20px;
  padding: 12px 36px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 18px;
  transition: background-color 0.3s;
}

.start-review-btn:hover,
.finish-btn:hover {
  background-color: #40a9ff;
}

@media (max-width: 768px) {
    .header {
      padding: 16px;
    }
    
    .review-content {
      padding: 20px;
    }
    
    .word-card {
      padding: 20px;
    }
    
    .question-side .word {
      font-size: 48px;
    }
    
    .word {
      font-size: 36px;
    }
    
    .review-options,
    .secondary-options {
      flex-direction: row;
      gap: 10px;
      justify-content: center;
    }
    
    .option-btn,
    .next-btn {
      width: auto;
      flex: 1;
      max-width: 120px;
      padding: 10px 15px;
    }
    
    .single-option {
      display: flex;
      justify-content: center;
    }
  }
</style>