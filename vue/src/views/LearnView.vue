<template>
  <div class="learn-container">
    <header class="header">
      <div class="header-left">
        <button class="back-btn" @click="goBack">&larr;</button>
        <h2>学习新词</h2>
      </div>
      <div class="header-right">
        <span class="progress">{{ currentIndex + 1 }} / {{ words.length }}</span>
      </div>
    </header>
    
    <main class="learn-content" v-if="currentWord">
      <div class="word-card">
        <div class="word-header">
          <h1 class="word">{{ currentWord.word }}</h1>
          <span class="phonetic">{{ currentWord.phonetic }}</span>
          <button class="favorite-btn" @click="toggleFavorite">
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
      
      <div class="navigation">
        <!-- 第一行：状态按钮 -->
        <div class="learn-options">
          <button 
            class="option-btn easy-btn"
            @click="markEasy"
          >
            认识
          </button>
          <button 
            class="option-btn normal-btn"
            @click="markNormal"
          >
            一般
          </button>
          <button 
            class="option-btn hard-btn"
            @click="markHard"
          >
            不认识
          </button>
        </div>
        
        <!-- 第二行：导航按钮 -->
        <div class="nav-buttons">
          <button 
            class="nav-btn prev-btn" 
            @click="prevWord"
            :disabled="currentIndex === 0"
          >
            上一个
          </button>
          
          <button 
            class="nav-btn next-btn" 
            @click="nextWord"
            :disabled="currentIndex === words.length - 1"
          >
            下一个
          </button>
        </div>
      </div>
    </main>
    
    <!-- 加载状态显示 -->
    <div v-if="isLoading" class="loading-state">
      <div class="loading-spinner"></div>
      <p class="loading-text">正在加载单词...</p>
    </div>
    
    <!-- 加载错误显示 -->
    <div v-else-if="loadingError" class="error-state">
      <div class="error-icon">⚠️</div>
      <p class="error-text">{{ loadingError }}</p>
      <button class="retry-btn" @click="loadWords">重新加载</button>
    </div>
    
    <!-- 空数据状态显示 -->
    <div v-else-if="!currentWord && words.length === 0" class="empty-state">
      <div class="empty-icon">📚</div>
      <p class="empty-text">暂无单词可学习</p>
      <button class="change-library-btn" @click="goBack">更换词库</button>
    </div>
  </div>
</template>

<script>

export default {
  name: 'LearnView',
  data() {
      return {
        words: [],
        hardWords: [], // 存储标记为难的单词，用于本轮重复学习
        hardWordsIndex: 0, // 难词学习的当前索引
        currentIndex: 0,
        audio: null,
        currentLibrary: {
        libraryId: 0,
        libraryName: ''
      },
        isReviewingHardWords: false, // 标记是否正在复习难词
        isLoading: false, // 标记单词加载状态
        loadingError: null, // 存储加载错误信息
        learningStartTime: null,
        learningDuration: 0,
        timer: null,
        learningTimeSeconds: 0,
        // 添加页面激活状态标志
        isPageActive: false,
        examples: [], // 存储当前单词的例句列表
        startTime: 0 // 记录单词显示的时间
      }
    },
  computed: {
    currentWord() {
      let word = null
      
      // 如果正在复习难词，从hardWords数组返回当前单词
      if (this.isReviewingHardWords && this.hardWords.length > 0 && this.hardWordsIndex >= 0 && this.hardWordsIndex < this.hardWords.length) {
        word = this.hardWords[this.hardWordsIndex]
        console.log(`获取复习单词[${this.hardWordsIndex}]:`, word)
      } else if (this.words.length > 0 && this.currentIndex >= 0 && this.currentIndex < this.words.length) {
        // 否则返回正常学习的单词
        word = this.words[this.currentIndex]
        console.log(`获取正常单词[${this.currentIndex}]:`, word)
      } else {
        // 静默处理初始加载状态，避免不必要的警告
        // 只在调试模式下记录信息
        if (process.env.NODE_ENV === 'development') {
          console.log(`单词数据正在加载中: words.length=${this.words.length}, currentIndex=${this.currentIndex}`)
        }
        // 返回默认空对象，避免模板渲染错误
        word = {}
      }
      
      return word
    }
  },
  watch: {
    currentWord: {
      handler(newWord) {
        if (newWord && newWord.id) {
          // 记录单词显示的开始时间
          this.startTime = new Date().getTime();
          this.fetchWordExamples(newWord.id);
        }
      },
      immediate: true
    }
  },
  mounted() {
      // 设置页面为激活状态
      this.isPageActive = true;
      
      // 加载用户特定的词库信息
      this.loadUserLibrary()
      // 首先验证localStorage中的词库数据是否存在
      this.validateLibraryData();
      
      // 加载学习单词
      this.loadWords();
      
      // 开始学习计时
      this.startLearningTimer();
    },
  beforeUnmount() {
    // 设置页面为非激活状态
    this.isPageActive = false;
    // 停止计时
    this.stopLearningTimer();
    // 清除计时器并保存最终学习时长
    if (this.learningDuration > 0) {
      this.recordLearningTime();
    }
    if (this.audio) {
      this.audio.pause()
      this.audio = null
    }
  },
  methods: {
    // 验证词库数据是否有效
    loadUserLibrary() {
      try {
        // 获取当前用户ID
        const userId = JSON.parse(localStorage.getItem('userInfo') || '{}').userId || '1';
        // 从localStorage获取用户特定的词库ID和名称
        const libraryId = localStorage.getItem(`currentLibraryId_${userId}`);
        const libraryName = localStorage.getItem(`currentLibraryName_${userId}`);
        
        if (libraryId) {
          // 如果找到了用户特定的词库信息，更新currentLibrary对象
          this.currentLibrary.libraryId = parseInt(libraryId);
          this.currentLibrary.libraryName = libraryName || 'CET4';
        } else {
          // 如果没有找到，设置默认值并保存到localStorage
          console.warn('localStorage中未找到用户特定的词库ID，使用默认值');
          this.currentLibrary.libraryId = 1;
          this.currentLibrary.libraryName = 'CET4';
          localStorage.setItem(`currentLibraryId_${userId}`, '1');
          localStorage.setItem(`currentLibraryName_${userId}`, 'CET4');
        }
      } catch (error) {
        console.error('加载用户词库信息失败:', error);
        // 发生错误时使用默认值
        this.currentLibrary.libraryId = 1;
        this.currentLibrary.libraryName = 'CET4';
      }
    },
    validateLibraryData() {
      try {
        // 调用loadUserLibrary方法来验证和加载用户特定的词库数据
        this.loadUserLibrary();
      } catch (error) {
        console.error('验证词库数据失败:', error);
        // 发生错误时使用默认值
        this.currentLibrary.libraryId = 1;
        this.currentLibrary.libraryName = 'CET4';
      }
    },
    
    // 开始学习计时器
    startLearningTimer() {
      // 确保先清除任何现有的计时器
      if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
      
      this.learningStartTime = new Date().getTime();
      // 重置计时
      this.learningTimeSeconds = 0;
      
      // 只有页面激活时才启动计时器
      if (!this.isPageActive) return;
      
      // 每秒更新一次
      this.timer = setInterval(() => {
        // 确保页面仍然激活
        if (!this.isPageActive) {
          this.stopLearningTimer();
          return;
        }
        this.learningTimeSeconds += 1;
        console.log('学习时间更新:', this.learningTimeSeconds, '秒');
      }, 1000);
      
      console.log('学习计时器已启动');
    },
    
    // 停止学习计时器
    stopLearningTimer() {
      if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
      // 计算最终学习时长（秒）
      if (this.learningStartTime) {
        const additionalSeconds = Math.floor((new Date().getTime() - this.learningStartTime) / 1000);
        this.learningTimeSeconds += additionalSeconds;
        console.log('停止时累计学习时间:', this.learningTimeSeconds, '秒');
      }
      
      // 停止时立即记录学习时间
      this.recordLearningTime();
      console.log('学习计时器已停止，已尝试记录学习时间');
    },
    
    // 记录学习时长
    recordLearningTime() {
      // 修改：不再要求至少1分钟，向上取整到最近的分钟
      
      // 计算学习分钟数（向上取整）
      const minutes = Math.ceil(this.learningTimeSeconds / 60) || 1; // 至少算1分钟
      
      console.log('准备记录学习时间:', minutes, '分钟');
      
      // 构造请求数据 - 不再包含userId，后端从token获取
      const requestData = {
        learnCount: 0, // 这里只记录时长，单词数量由其他接口处理
        reviewCount: 0,
        learningTime: minutes
      };
      
      // 调用后端API记录学习时长
      this.$axios.post('/memory/recordLearningTime', requestData)
        .then(response => {
          if (response.data.code === 0 || response.data.success) {
            console.log('学习时长记录成功', minutes, '分钟');
          } else {
            console.error('学习时间记录失败，响应错误:', response.data);
          }
        })
        .catch(error => {
          console.error('记录学习时长失败，API错误:', error);
        });
    },
    
    async toggleFavorite() {
      try {
        // 获取wordId，不再需要userId
        const wordId = this.currentWord.id || this.currentWord.wordId;
        
        // 检查必要参数
        if (!wordId) {
          console.error('缺少必要参数：wordId');
          return;
        }
        
        // 计算新的收藏状态
        const newFavoriteStatus = this.currentWord.favorites === 1 ? 0 : 1;
        const action = newFavoriteStatus === 1 ? '收藏' : '取消收藏';
        
        // 更新UI状态（乐观更新）
        this.currentWord.favorites = newFavoriteStatus;
        
        // 发送请求到后端 - 不再包含userId，后端从token获取
        const response = await this.$axios.post('/memory/updateFavoriteStatus', {
          wordId: wordId.toString(),
          favorites: newFavoriteStatus
        });
        
        console.log(`单词${action}成功: ${this.currentWord.word}`);
        
        // 添加提示（仅开发环境）
        if (process.env.NODE_ENV !== 'production') {
          this.$message.success(`成功${action}单词`);
        }
      } catch (error) {
        console.error('更新收藏状态失败:', error);
        
        // 恢复UI状态（回滚乐观更新）
        this.currentWord.favorites = this.currentWord.favorites === 1 ? 0 : 1;
        
        // 显示错误信息（仅开发环境）
        if (process.env.NODE_ENV !== 'production') {
          this.$message.error('更新收藏状态失败，请重试');
        }
      }
    },
    
    async loadWords() {
      // 设置加载状态
      this.isLoading = true
      this.loadingError = null
      
      try {
        // 从localStorage获取当前词库ID和用户ID，添加详细日志
        const userId = JSON.parse(localStorage.getItem('userInfo') || '{}').userId || '1';
        const userLibraryKey = `currentLibraryId_${userId}`;
        const libraryId = localStorage.getItem(userLibraryKey);
        
        console.log('尝试加载单词，当前localStorage状态:', {
          userId: userId,
          userLibraryKey: userLibraryKey,
          currentLibraryId: libraryId
        });
        
        if (!libraryId) {
          console.warn('未找到词库ID，跳转到词库选择页面');
          this.loadingError = '请先选择词库';
          if (process.env.NODE_ENV !== 'production') {
            this.$message.error(this.loadingError);
          }
          this.$router.push('/libraries');
          return;
        }
        
        // 确保libraryId是数字类型
        const libraryIdNum = parseInt(libraryId);
        if (isNaN(libraryIdNum)) {
          console.error('词库ID不是有效数字:', libraryId);
          this.loadingError = '词库ID无效，请重新选择词库';
          if (process.env.NODE_ENV !== 'production') {
            this.$message.error(this.loadingError);
          }
          this.$router.push('/libraries');
          return;
        }
        
        // 更新当前词库
        this.currentLibrary.libraryId = libraryIdNum;
        
        // 从后端API获取当前词库中未学习的单词
        console.log('调用API获取未学习单词:', `/word/library/${libraryIdNum}/unlearned`);
        console.log('当前localStorage中的token:', localStorage.getItem('token'));
        
        // 添加请求拦截器的调试日志
        const originalRequest = this.$axios.interceptors.request.use(
          config => {
            console.log('请求配置:', config);
            console.log('Authorization头:', config.headers.Authorization);
            return config;
          },
          error => {
            console.error('请求错误:', error);
            return Promise.reject(error);
          }
        );
        
        try {
          const response = await this.$axios.get(`/word/library/${libraryIdNum}/unlearned`, {
            params: {
              limit: 10
            }
          });
          console.log('API响应:', response);
          
          console.log('API返回数据:', response.data);
          // 使用后端返回的数据
          this.words = response.data.data || []
          
          // 重置索引和状态
          this.currentIndex = 0 // 重置当前索引
          this.hardWords = [] // 清空难词列表
          this.hardWordsIndex = 0 // 重置难词索引
          this.isReviewingHardWords = false // 重置复习状态
          
          if (this.words.length === 0) {
            console.log('当前词库中没有未学习的单词');
            if (process.env.NODE_ENV !== 'production') {
              this.$message.info('当前词库中没有未学习的单词了！');
            }
            this.loadingError = '当前词库中没有未学习的单词了！';
          } else {
            console.log(`成功加载 ${this.words.length} 个单词`);
            // 添加加载成功的消息反馈（仅开发环境）
            if (process.env.NODE_ENV !== 'production') {
              this.$message.success(`成功加载 ${this.words.length} 个单词`)
            }
          }
        } catch (error) {
          console.error('API请求失败:', error);
          console.error('错误状态:', error.response?.status);
          console.error('错误数据:', error.response?.data);
          throw error;
        } finally {
          // 移除临时添加的请求拦截器
          this.$axios.interceptors.request.eject(originalRequest);
        }
      } catch (error) {
        console.error('加载单词失败详情:', {
          message: error.message,
          response: error.response ? error.response.data : '无响应数据',
          config: error.config ? { url: error.config.url } : '无请求配置'
        });
        this.loadingError = error.response?.status === 404 
          ? '当前词库暂无未学习单词'
          : '网络错误，请稍后重试'
          
        if (process.env.NODE_ENV !== 'production') {
          this.$message.error(this.loadingError)
        }
      } finally {
        // 无论成功失败，都结束加载状态
        this.isLoading = false
      }
    },
    goBack() {
      this.$router.push('/home')
    },
    prevWord() {
      if (this.currentIndex > 0) {
        this.currentIndex--
      }
    },
    nextWord() {
      // 如果还在正常学习阶段
      if (!this.isReviewingHardWords) {
        if (this.currentIndex < this.words.length - 1) {
          // 还有正常单词要学习
          this.currentIndex++
        } else if (this.hardWords.length > 0) {
          // 正常单词学习完成，开始复习难词
          this.isReviewingHardWords = true
          this.hardWordsIndex = 0
          this.$message.info(`开始复习难词，共 ${this.hardWords.length} 个`)
        } else {
          // 没有单词了，学习完成
          this.$message.success('恭喜完成本轮学习！')
          // 延迟跳转到主页，让用户有时间看到提示
          setTimeout(() => {
            this.$router.push('/home')
          }, 2000)
        }
      } else {
        // 正在复习难词阶段
        if (this.hardWordsIndex < this.hardWords.length - 1) {
          // 还有难词要复习
          this.hardWordsIndex++
        } else {
          // 难词复习完成
          this.$message.success('恭喜完成所有学习和复习！')
          // 延迟跳转到主页
          setTimeout(() => {
            this.$router.push('/home')
          }, 2000)
        }
      }
    },
    playAudio() {
      console.log('播放音频:', this.currentWord.audioUrl)
    },
    getMeaning() {
      // 添加调试信息，查看当前单词对象结构
      console.log('LearnView当前单词对象:', this.currentWord);
      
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
      
      console.log('格式化前的文本:', text);
      
      // 检查是否包含文字形式的"\n"（转义后的字符）
      console.log('文本包含\\n字符串?', text.includes('\\n'));
      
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
      
      console.log('替换后文本是否不同:', formattedText !== text);
      console.log('格式化后的文本:', formattedText);
      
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
    async markEasy() {
      try {
        // 标记单词为容易，记忆阶段设为3（根据需求：容易记住直接设为3）
        await this.saveLearningRecord(3)
        this.nextWord()
      } catch (error) {
        console.error('保存学习记录失败:', error)
      }
    },
    async markNormal() {
      try {
        // 标记单词为一般，记忆阶段设为2（根据需求：一般设为2）
        await this.saveLearningRecord(2)
        this.nextWord()
      } catch (error) {
        console.error('保存学习记录失败:', error)
      }
    },
    async markHard() {
      try {
        // 标记单词为难，记忆阶段设为1（根据需求：较难设为1）
        await this.saveLearningRecord(1)
        
        // 将难词添加到hardWords数组中，以便后续重复学习
        const currentWordCopy = JSON.parse(JSON.stringify(this.currentWord));
        currentWordCopy.isHardWord = true; // 标记为从难词队列中来的单词
        this.hardWords.push(currentWordCopy);
        console.log('添加难词到复习队列:', currentWordCopy.word);
        
        this.nextWord()
      } catch (error) {
        console.error('保存学习记录失败:', error)
      }
    },
    async saveLearningRecord(phase) {

      // 添加调试日志，打印当前单词对象的完整结构
      console.log('当前单词对象结构:', this.currentWord)
      
      // 数据验证 - 使用更灵活的方式，避免因属性名称不匹配导致失败
      if (!this.currentWord) {
        const errorMsg = '单词对象为空，无法保存学习记录'
        console.error(errorMsg)
        this.$message.error(errorMsg)
        throw new Error(errorMsg)
      }
      
      // 计算犹豫时间（毫秒）
      const currentTime = new Date().getTime();
      const hesitationTime = currentTime - this.startTime;
      
      // 根据phase和犹豫时间计算质量评分（0-5）
      let quality;
      if (phase === 3) { // 容易
        if (hesitationTime < 2000) quality = 5; // < 2秒
        else if (hesitationTime < 4000) quality = 4; // 2-4秒
        else if (hesitationTime < 8000) quality = 3; // 4-8秒
        else quality = 2; // > 8秒
      } else if (phase === 2) { // 一般
        quality = 3; // 质量评分3
      } else { // 难
        quality = 2; // 质量评分2
      }
      
      // 尝试获取单词ID，支持不同的属性名
      let wordId = this.currentWord.wordId || this.currentWord.id || this.currentWord._id
      
      try {
        const userId = JSON.parse(localStorage.getItem('userInfo') || '{}').userId || '1'
        
        // 确保wordId存在，否则使用默认值
        if (!wordId) {
          wordId = 'unknown'
          console.warn('无法获取有效的单词ID，使用默认值')
        }
        
        // 构建SM-2算法的请求数据
        const recordData = {
          wordId: parseInt(wordId, 10), // 转换为整数类型
          quality: quality
        }
        
        console.log('准备保存学习记录 (SM-2算法):', recordData)
        
        const apiPath = '/memory/updateReviewStatus'
        console.log('准备发送请求到:', apiPath)
        const response = await this.$axios.post(apiPath, recordData)
        console.log('请求发送成功，等待响应...')
        
        // 记录成功日志
        console.log(`学习记录保存成功: 单词=${this.currentWord.word}, 质量评分=${quality}`)
        
        // 可选：如果后端返回了有用信息，可以在这里处理
        if (response.data && response.data.success) {
          console.log('后端确认保存成功:', response.data)
        }
        
        // 保存到本地存储作为备份
        this.saveToLocalStorage({
          ...recordData,
          syncStatus: 'synced',
          savedAt: new Date().toISOString()
        })
        
        // 添加成功反馈（仅开发环境）
        if (process.env.NODE_ENV !== 'production') {
          this.$message.success('学习记录保存成功')
        }
        
        return response // 返回响应，方便上层调用者使用
      } catch (error) {
        // 详细的错误日志记录
        console.error('学习记录保存失败:', error)
        console.error('错误详情:', {
          message: error.message,
          response: error.response ? {
            status: error.response.status,
            statusText: error.response.statusText,
            headers: error.response.headers,
            data: error.response.data
          } : '无响应对象',
          config: error.config ? {
            url: error.config.url,
            method: error.config.method,
            data: error.config.data,
            headers: error.config.headers
          } : '无配置对象'
        })
        
        // 构建备份数据，适用于所有错误情况
        const backupData = {
          userId: localStorage.getItem('userId') || '1',
          wordId: parseInt(wordId, 10) || 0, // 转换为整数类型
          phase: phase,
          isMastered: phase === 3 ? 1 : 0,
          savedAt: new Date().toISOString(),
          syncStatus: 'pending', // 标记为待同步
          errorInfo: error.message,
          // 保留本地使用的额外字段
          word: wordText || 'unknown word',
          libraryId: this.currentLibrary?.libraryId || 'unknown'
        }
        
        // 保存到本地存储作为备份
        this.saveToLocalStorage(backupData)
        console.log('已将学习记录备份到本地存储，将在网络恢复后同步')
        
        // 增强错误日志记录
        let errorMessage = '保存学习记录失败'
        let showUserMessage = true
        
        if (error.response) {
          // 服务器返回错误响应
          console.error('服务器错误详情:', {
            status: error.response.status,
            data: error.response.data,
            headers: error.response.headers
          })
          
          // 根据不同状态码提供更具体的提示
          switch (error.response.status) {
            case 404:
              errorMessage = '学习记录服务暂不可用'
              break
            case 500:
              errorMessage = '服务器内部错误'
              break
            default:
              errorMessage = `保存失败: ${error.response.data?.message || error.response.statusText}`
          }
        } else if (error.request) {
          // 请求发送失败
          errorMessage = '网络连接失败，已保存到本地'
          console.error('网络错误详情:', error.request)
        } else {
          // 其他错误
          errorMessage = `保存失败: ${error.message}`
          console.error('未知错误详情:', error)
        }
        
        // 只在开发环境显示详细错误，生产环境简化提示
        if (process.env.NODE_ENV === 'production') {
          errorMessage = '学习记录已暂存'
          showUserMessage = false // 生产环境静默处理非关键错误
        }
        
        // 显示错误信息（如果需要）
        if (showUserMessage) {
          this.$message.warning(errorMessage)
        }
        
        // 不再抛出错误，允许用户继续学习流程
        console.warn('继续学习流程，学习记录已备份到本地')
        
        // 返回一个模拟的成功响应，让上层调用者可以继续执行
        return { data: { success: false, message: '记录已备份到本地', synced: false } }
      }
    },
    
    // 离线保存策略：将学习记录保存到localStorage
    saveToLocalStorage(phase) {
      try {
        const offlineRecords = JSON.parse(localStorage.getItem('offlineLearningRecords') || '[]')
        const userId = localStorage.getItem('userId') || '1'
        
        const offlineRecord = {
          timestamp: new Date().toISOString(),
          userId: userId,
          wordId: parseInt(this.currentWord.wordId, 10) || 0, // 转换为整数类型
          phase: phase,
          isMastered: 0,
          // 保留本地使用的额外字段
          word: this.currentWord.word,
          libraryId: this.currentLibrary?.libraryId || 'unknown'
        }
        
        offlineRecords.push(offlineRecord)
        localStorage.setItem('offlineLearningRecords', JSON.stringify(offlineRecords))
        console.log('学习记录已保存到本地，等待网络恢复后同步')
      } catch (error) {
        console.error('本地保存失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.learn-container {
  min-height: 100vh;
  background-color: #f0f2f5;
}

/* 加载状态样式 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  text-align: center;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(0, 120, 255, 0.2);
  border-top: 4px solid #0078ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 16px;
  color: #666;
}

/* 错误状态样式 */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  text-align: center;
  padding: 20px;
  background-color: rgba(255, 0, 0, 0.05);
  border-radius: 8px;
}

.error-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.error-text {
  font-size: 16px;
  color: #e74c3c;
  margin-bottom: 20px;
}

.retry-btn {
  background-color: #e74c3c;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.retry-btn:hover {
  background-color: #c0392b;
}

/* 空数据状态样式 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  text-align: center;
  padding: 20px;
  background-color: rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #666;
  margin-bottom: 20px;
}

.change-library-btn {
  background-color: #0078ff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.change-library-btn:hover {
  background-color: #0056b3;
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
}

.learn-content {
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

.favorite-btn {
  position: absolute;
  top: 0;
  right: 0;
  background: transparent;
  border: none;
  font-size: 24px;
  cursor: pointer;
  padding: 4px;
  color: #ffd700;
  transition: transform 0.2s ease;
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
  gap: 15px;
  width: 100%;
}

.nav-buttons {
  display: flex;
  justify-content: space-between;
  gap: 15px;
  width: 100%;
}

.nav-btn {
  padding: 10px 20px;
  background-color: #f0f0f0;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 15px;
  transition: all 0.3s;
  flex: 1;
  max-width: 150px;
}

.learn-options {
    display: flex;
    gap: 10px;
    justify-content: center;
    width: 100%;
    flex-wrap: nowrap;
}

.nav-btn:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.nav-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.learn-options {
  display: flex;
  gap: 12px;
  flex: 1;
  justify-content: center;
}

.option-btn {
  flex: 1;
  padding: 14px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
  max-width: 120px;
}

.easy-btn {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  color: #52c41a;
}

.easy-btn:hover {
  background-color: #d9f7be;
  border-color: #52c41a;
}

.normal-btn {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
  color: #1890ff;
}

.normal-btn:hover {
  background-color: #bae7ff;
  border-color: #40a9ff;
}

.hard-btn {
  background-color: #fff2e8;
  border: 1px solid #ffbb96;
  color: #fa8c16;
}

.hard-btn:hover {
  background-color: #ffd591;
  border-color: #fa8c16;
}

.loading {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 50vh;
  color: #666;
}

@media (max-width: 768px) {
  .header {
    padding: 16px;
  }
  
  .learn-content {
    padding: 20px;
  }
  
  .word-card {
    padding: 20px;
  }
  
  .word {
    font-size: 36px;
  }
  
  .navigation {
    flex-direction: column;
  }
  
  .learn-options {
    flex-direction: row;
    width: 100%;
  }
  
  .option-btn {
    max-width: 120px;
    padding: 10px 12px;
    font-size: 14px;
  }
  
  .nav-btn {
    padding: 10px 18px;
    font-size: 14px;
  }
}
</style>