<template>
  <div class="wordlist-container is-mobile-page">
    <el-container>
      <!-- 头部导航 -->
      <el-header>
        <div class="header-content">
          <div class="logo">
            <el-icon><Document /></el-icon>
            <span>词状元 - 智能背单词</span>
          </div>
          <div class="user-info">
            <el-dropdown>
              <span class="el-dropdown-link">
                {{ userInfo?.username || '用户' }}
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
              <el-dropdown-item @click="goToProfile">个人信息</el-dropdown-item>
              <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-container>
        <!-- 左侧菜单 -->
        <SideMenu active-menu="wordlist" @menu-select="handleMenuSelect" />

        <!-- 主要内容 -->
        <el-main>
          <div class="content-wrapper">
            <el-card shadow="hover" class="wordlist-card">
              <template #header>
                <div class="card-header">
                  <span>生词本</span>
                  <span class="word-count">共 {{ favoriteWords.length }} 个单词</span>
                </div>
              </template>
              
              <div class="wordlist-content">
                <el-input
                  v-model="searchQuery"
                  placeholder="搜索单词"
                  prefix-icon="Search"
                  clearable
                  @input="handleSearch"
                  class="search-input"
                />
                
                <div v-if="loading" class="loading-container">
                  <el-loading :text="'加载中...'" />
                </div>
                
                <div v-else-if="favoriteWords.length === 0" class="empty-container">
                  <el-empty description="暂无收藏的单词" />
                </div>
                
                <div v-else class="word-grid">
                    <div 
                      v-for="word in paginatedWords" 
                      :key="word.id"
                      class="word-item"
                      :class="{ expanded: expandedWordId === word.id }"
                      @click="toggleWordDetail(word)"
                    >
                    <div class="word-header">
                      <h3 class="word-text">{{ word.word }}</h3>
                      <el-button 
                        size="small" 
                        type="danger"
                        icon="Delete"
                        @click.stop="removeFromFavorites(word)"
                        class="remove-btn"
                      >
                        移除
                      </el-button>
                    </div>
                    
                    <div v-if="expandedWordId === word.id" class="word-details">
                      <div class="detail-item">
                        <span class="label">音标：</span>
                        <span class="value">{{ word.phonetic }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="label">释义：</span>
                        <div class="translation">{{ word.translation }}</div>
                      </div>
                      <div class="detail-item">
                        <span class="label">例句：</span>
                        <div class="examples">
                          <div v-if="examples[String(word.id)] && examples[String(word.id)].length > 0">
                            <div v-for="(example, index) in examples[String(word.id)]" :key="index" class="example-item">
                              <div class="example-english">{{ example.en }}</div>
                              <div class="example-chinese">{{ example.cn }}</div>
                            </div>
                          </div>
                          <div v-else-if="word.sample">
                            <div class="sample">{{ word.sample }}</div>
                          </div>
                          <div v-else class="no-example">暂无例句</div>
                        </div>
                      </div>
                      <el-button 
                        type="primary" 
                        icon="Headset"
                        size="small"
                        @click.stop="playAudio(word)"
                        class="audio-btn"
                      >
                        播放读音
                      </el-button>
                    </div>
                  </div>
                </div>
                
                <!-- 分页 -->
                <div v-if="filteredWords.length > 0" class="pagination-container">
                  <el-pagination
                    v-model:current-page="currentPage"
                    v-model:page-size="pageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="filteredWords.length"
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                  />
                </div>
              </div>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { Document, ArrowDown, Search, Delete, Headset } from '@element-plus/icons-vue'
import service from '../axios.config.js'
import SideMenu from '../components/SideMenu.vue'

export default {
  name: 'WordListView',
  components: {
    Document,
    ArrowDown,
    Search,
    Delete,
    Headset,
    SideMenu
  },
  data() {
    return {
      userInfo: {},
      favoriteWords: [],
      filteredWords: [],
      searchQuery: '',
      loading: false,
      error: false,
      expandedWordId: null,
      currentPage: 1,
      pageSize: 20,
      audio: null,
      examples: {} // 存储每个单词的例句，以wordId为键
    }
  },
  computed: {
    // 分页数据
    paginatedWords() {
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.filteredWords.slice(start, end)
    }
  },
  mounted() {
    this.loadUserData()
    if (this.userInfo && this.userInfo.userId) {
      this.loadFavoriteWords()
    }
  },
  watch: {
    userInfo: {
      handler(newUserInfo) {
        if (newUserInfo && newUserInfo.userId) {
          this.loadFavoriteWords()
        }
      },
      deep: true
    },
    filteredWords() {
      // 当筛选结果改变时，重置页码
      this.currentPage = 1
    }
  },
  methods: {
    loadUserData() {
      const storedUserInfo = localStorage.getItem('userInfo')
      if (storedUserInfo) {
        try {
          this.userInfo = JSON.parse(storedUserInfo)
          console.log('用户信息已从本地存储加载', this.userInfo)
        } catch (e) {
          console.error('解析用户信息失败', e)
          this.$message.error('用户信息解析失败')
          this.userInfo = {}
        }
      } else {
        this.userInfo = {}
      }
    },
    
    loadFavoriteWords() {
      this.loading = true
      this.error = false
      
      // 检查用户是否已登录
      if (!this.userInfo || !this.userInfo.userId) {
        this.loading = false
        this.$message.error('请先登录')
        return
      }
      
      // 调用API获取用户收藏的单词
      this.$axios.post('/memory/favoriteWords', {
        userId: this.userInfo.userId
      })
      .then(response => {
        if (response.data && response.data.code === 0) {
          this.favoriteWords = response.data.data
          this.filteredWords = [...this.favoriteWords]
          console.log('收藏单词加载成功', this.favoriteWords)
        } else {
          this.$message.error('获取收藏单词失败')
          console.error('获取收藏单词失败', response.data)
        }
      })
      .catch(error => {
        console.error('获取收藏单词异常', error)
        this.$message.error('网络异常，请稍后重试')
        this.error = true
      })
      .finally(() => {
        this.loading = false
      })
    },
    
    handleSearch() {
      if (!this.searchQuery.trim()) {
        this.filteredWords = [...this.favoriteWords]
      } else {
        const query = this.searchQuery.toLowerCase()
        this.filteredWords = this.favoriteWords.filter(word => 
          word.word.toLowerCase().includes(query) ||
          word.translation.toLowerCase().includes(query)
        )
      }
    },
    
    toggleWordDetail(word) {
      this.expandedWordId = this.expandedWordId === word.id ? null : word.id
      // 如果展开单词详情，获取例句
      if (this.expandedWordId === word.id) {
        this.fetchWordExamples(word.id)
      }
    },
    
    // 获取单词例句
    async fetchWordExamples(wordId) {
      // 使用字符串形式的wordId作为键，避免类型不匹配问题
      const wordIdStr = String(wordId)
      
      try {
        console.log('开始获取单词例句，wordId:', wordId);
        console.log('API请求路径:', '/word/examples');
        
        // 手动构建完整URL进行调试
        const fullUrl = service.defaults.baseURL + '/word/examples';
        console.log('完整请求URL:', fullUrl);
        
        // 使用直接导入的service而不是this.$axios
        const response = await service.get('/word/examples', {
          params: { wordId: wordId }
        });
        
        console.log('API响应:', response);
        
        const examples = response.data.data || []
        
        console.log('处理后的例句数据:', examples);
        
        // 将例句存储在examples对象中，以字符串形式的wordId为键
        this.examples = { ...this.examples, [wordIdStr]: examples }
        
        console.log('examples对象更新后:', this.examples);
        
      } catch (error) {
        console.error('获取例句失败:', error);
        console.error('错误详情:', error.response?.config?.url || 'URL未知');
        console.error('错误状态码:', error.response?.status || '未知');
        console.error('错误响应数据:', error.response?.data || '无数据');
        // 即使出错也存储空数组，避免模板中出现undefined
        this.examples = { ...this.examples, [wordIdStr]: [] }
      }
    },
    
    removeFromFavorites(word) {
      // 检查用户是否已登录
      if (!this.userInfo || !this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }
      
      this.$confirm(`确定要从生词本中移除单词 "${word.word}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post('/memory/removeFavorite', {
          userId: this.userInfo.userId,
          wordId: word.id
        })
        .then(response => {
          if (response.data && response.data.code === 0) {
            this.$message.success('移除成功')
            // 从列表中移除单词
            const index = this.favoriteWords.findIndex(w => w.id === word.id)
            if (index > -1) {
              this.favoriteWords.splice(index, 1)
              this.handleSearch() // 重新筛选
            }
          } else {
            this.$message.error('移除失败')
          }
        })
        .catch(error => {
          console.error('移除单词异常', error)
          this.$message.error('网络异常，请稍后重试')
        })
      }).catch(() => {
        // 取消操作
      })
    },
    
    playAudio(word) {
      // 停止之前的音频播放
      if (this.audio) {
        this.audio.pause()
        this.audio = null
      }
      
      // 如果有音频链接，使用音频链接播放
      if (word.audio) {
        this.audio = new Audio(word.audio)
        this.audio.play().catch(error => {
          console.error('播放音频失败', error)
          this.$message.warning('音频播放失败')
        })
      } else {
        // 否则使用Web Speech API播放
        const utterance = new SpeechSynthesisUtterance(word.word)
        utterance.lang = 'en-US'
        utterance.rate = 0.8
        speechSynthesis.speak(utterance)
      }
    },
    
    handleMenuSelect(index) {
      // 根据选择的菜单项进行路由跳转
      console.log('选择菜单:', index)
      if (index === 'dashboard') {
        this.$router.push('/home')
      } else if (index === 'learning') {
        this.$router.push('/learn')
      } else if (index === 'review') {
        this.$router.push('/review')
      } else if (index === 'library') {
        this.$router.push('/libraries')
      }
    },
    
    goToProfile() {
      this.$router.push('/profile')
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$router.push('/login')
      }).catch(() => {
        // 取消操作
      })
    },
    
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
    },
    
    handleCurrentChange(current) {
      this.currentPage = current
    }
  }
}
</script>

<style scoped>
.wordlist-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.el-container {
  height: 100%;
}

.el-header {
  padding: 0 !important;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
  color: #333;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
  color: #1890ff;
}

.logo .el-icon {
  margin-right: 10px;
  font-size: 24px;
}

.user-info {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.el-main {
  padding: 20px;
  background-color: #f0f2f5;
}

.content-wrapper {
  padding: 0;
}

.wordlist-card {
  min-height: calc(100vh - 140px);
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.word-count {
  font-size: 14px;
  color: #666;
  font-weight: normal;
}

.wordlist-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px 0;
}

.search-input {
  margin-bottom: 20px;
}

.loading-container,
.empty-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
}

.word-grid {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* PC端列表样式 */
@media (min-width: 769px) {
  .word-grid {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
  
  .word-item {
    display: flex;
    flex-direction: column;
  }
}

.word-item {
  background-color: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.word-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-1px);
}

.word-item.expanded {
  background-color: #f8f9fa;
  border-left: 3px solid #1890ff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* PC端优化样式 */
@media (min-width: 769px) {
  .word-item {
    padding: 20px;
    gap: 10px;
  }
  
  .word-header {
    margin-bottom: 15px;
  }
  
  .word-text {
    font-size: 24px;
  }
  
  .word-details {
    margin-top: 20px;
    padding-top: 20px;
  }
}

.word-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.word-text {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.remove-btn {
  opacity: 0.7;
  transition: opacity 0.3s;
}

.remove-btn:hover {
  opacity: 1;
}

.word-details {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
  overflow-x: auto;
  word-break: break-word;
}

.detail-item {
  margin-bottom: 10px;
}

.label {
  font-weight: bold;
  color: #666;
  margin-right: 8px;
}

.translation,
.sample {
  color: #333;
  line-height: 1.6;
  margin-top: 5px;
}

.audio-btn {
  margin-top: 15px;
}

.pagination-container {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .word-grid {
    grid-template-columns: 1fr;
  }
  
  .word-item.expanded {
    grid-column: span 1;
  }
}
</style>