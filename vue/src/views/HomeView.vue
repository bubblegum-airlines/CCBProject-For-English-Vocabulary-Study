<template>
  <div class="home-container is-mobile-page">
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
                <el-avatar 
                  size="small" 
                  :src="userInfo?.avatarUrl || ''" 
                  class="user-avatar"
                >
                  {{ (userInfo?.username || '用户').charAt(0).toUpperCase() }}
                </el-avatar>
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
        <!-- 左侧菜单 - PC端显示 -->
        <SideMenu :active-menu="activeMenu" @menu-select="handleMenuSelect" />

        <!-- 主要内容 -->
        <el-main>
          <div class="content-wrapper">
            <el-card shadow="hover" class="welcome-card">
              <template #header>
                <div class="card-header">
                  <span>欢迎回来，{{ userInfo?.username || '同学' }}！</span>
                </div>
              </template>
              <div class="stats-grid">
                <el-statistic 
                  title="今日学习" 
                  :value="todayStats.learnCount || 0" 
                  suffix="个单词"
                />
                <el-statistic 
                  title="本周学习" 
                  :value="weekStats.learnCount || 0" 
                  suffix="个单词"
                />
                <el-statistic 
                  title="已掌握" 
                  :value="userInfo?.totalMaster || 0" 
                  suffix="个单词"
                />
                <el-statistic 
                  title="总计学习" 
                  :value="userInfo?.totalLearn || 0" 
                  suffix="个单词"
                />
              </div>
            </el-card>

            <!-- 快速开始 -->
            <div class="quick-start">
              <h3>快速开始</h3>
              <div class="action-buttons">
                <el-button type="primary" size="large" @click="startLearning">
                  <el-icon><VideoPlay /></el-icon>
                  开始学习新单词
                </el-button>
                <el-button type="success" size="large" @click="startReview">
                  <el-icon><Refresh /></el-icon>
                  复习需要巩固的单词
                </el-button>
                <el-button type="info" size="large" @click="selectLibrary">
                  <el-icon><Collection /></el-icon>
                  选择学习词库
                </el-button>
              </div>
            </div>

            <!-- 学习统计组件 -->
            <StatisticsComponent 
              :today-stats="todayStats" 
              :total-stats="totalStats" 
              :weekly-data="weeklyData" 
            />
            
            <!-- 学习进度 -->
            <el-card shadow="hover" class="progress-card">
              <template #header>
                <div class="card-header">
                  <span>学习进度</span>
                </div>
              </template>
              <div class="progress-container" @click="openTargetDialog">
                <el-progress 
                  :percentage="progressPercentage" 
                  :color="customColorMethod"
                  status=""
                />
                <p class="progress-text">
                  已学习 {{ userInfo?.totalLearn || 0 }} 个单词，目标：{{ userInfo?.learningTarget || 1000 }} 个单词
                </p>
              </div>
            </el-card>
            
            <!-- 学习目标设置对话框 -->
            <el-dialog
              v-model="targetDialogVisible"
              title="设置学习目标"
              width="400px"
              center
            >
              <div class="target-options">
                <button
                  v-for="option in targetOptions"
                  :key="option"
                  :class="['target-btn', { active: selectedTarget === option }]"
                  @click="selectedTarget = option"
                >
                  {{ option }} 个单词
                </button>
              </div>
              <template #footer>
                <span class="dialog-footer">
                  <el-button @click="targetDialogVisible = false">取消</el-button>
                  <el-button type="primary" @click="saveLearningTarget">保存</el-button>
                </span>
              </template>
            </el-dialog>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { Document, ArrowDown, DataAnalysis, VideoPlay } from '@element-plus/icons-vue'
import { ElAvatar } from 'element-plus'
import service from '../axios.config.js'
import StatisticsComponent from '../components/StatisticsComponent.vue'
import SideMenu from '../components/SideMenu.vue'


export default {
  name: 'HomeView',
  components: {
    Document,
    ArrowDown,
    DataAnalysis,
    VideoPlay,
    StatisticsComponent,
    ElAvatar,
    SideMenu
  },
  data() {
      return {
        activeMenu: 'dashboard',
        userInfo: {
          userId: '',
          username: '',
          avatarUrl: '',
          learningTarget: 1000,
          totalLearn: 0,
          totalMaster: 0
        },
        targetDialogVisible: false,
        selectedTarget: 1000,
        targetOptions: [500, 1000, 2000, 3000, 5000],
        todayStats: {},
        weekStats: {},
        totalWords: 0,
        totalStats: {
          totalLearned: 0,
          totalLearningTime: 0,
          todayLearningTime: 0,
          totalDays: 0
        },
        weeklyData: [],
        loading: false,
        error: false,
        dataCache: null,
        lastFetchTime: null,
        CACHE_DURATION: 5 * 60 * 1000, // 5分钟缓存
        refreshInterval: null
      }
    },
  computed: {
    progressPercentage() {
      const target = this.userInfo?.learningTarget || 1000;
      const learned = this.userInfo?.totalLearn || 0
      return Math.min(100, Math.round((learned / target) * 100))
    }
  },
  mounted() {
    this.loadUserData()
    // 加载用户统计数据需要等待用户数据加载完成
    if (this.userInfo && (this.userInfo.userId || this.userInfo.user_id)) {
      this.loadUserStats()
    }
  },
  watch: {
    // 监听用户信息变化，当有userId或user_id时加载统计数据
    'userInfo.userId': function(newUserId) {
      if (newUserId) {
        this.loadUserStats()
      }
    },
    'userInfo.user_id': function(newUserId) {
      if (newUserId) {
        this.loadUserStats()
      }
    }
  },
  methods: {
    // 打开目标设置对话框
    openTargetDialog() {
      this.selectedTarget = this.userInfo.learningTarget || 1000;
      this.targetDialogVisible = true;
    },
    // 保存学习目标
    async saveLearningTarget() {
      try {
        // 调用后端API保存学习目标
        const response = await service.put('/user/update-learning-target', {
          learningTarget: this.selectedTarget
        });
        
        if (response && response.data && response.data.code === 0) {
          this.userInfo.learningTarget = this.selectedTarget;
          this.$message.success('学习目标设置成功');
        } else {
          this.$message.error('学习目标设置失败');
        }
      } catch (error) {
        console.error('保存学习目标失败:', error);
        this.$message.error('保存失败，请重试');
      } finally {
        this.targetDialogVisible = false;
      }
    },
    loadUserData() {
      const token = localStorage.getItem('token')
      console.log('当前token:', token)
      let storedUserInfo = localStorage.getItem('userInfo')
      
      // 从token中提取用户信息作为后备
      let tokenUserId = null
      if (token) {
        try {
          const tokenPayload = JSON.parse(atob(token.split('.')[1]))
          tokenUserId = tokenPayload.userId || tokenPayload.user_id
          console.log('从token中提取的用户ID:', tokenUserId)
        } catch (e) {
          console.error('解析token失败', e)
        }
      }
      
      if (storedUserInfo) {
            try {
              let parsedInfo = JSON.parse(storedUserInfo)
              console.log('原始本地存储数据:', parsedInfo)
              
              // 处理嵌套的user字段结构（来自登录响应）
              if (parsedInfo.user) {
                this.userInfo = parsedInfo.user
                console.log('从嵌套user字段中提取的用户信息:', this.userInfo)
              } else {
                this.userInfo = parsedInfo
              }
              
              console.log('用户信息已从本地存储加载', this.userInfo)
                
              // 如果本地存储没有userId但token中有，使用token中的userId
              if (!this.userInfo.userId && !this.userInfo.user_id && tokenUserId) {
                this.userInfo.userId = tokenUserId
              }
              
              // 确保用户信息包含基本字段
              if (!this.userInfo.avatarUrl) {
                this.userInfo.avatarUrl = ''
              }
              if (!this.userInfo.totalLearn) {
                this.userInfo.totalLearn = 0
              }
              if (!this.userInfo.totalMaster) {
                this.userInfo.totalMaster = 0
              }
              
              console.log('用户ID:', this.userInfo.userId)
        } catch (e) {
          console.error('解析用户信息失败', e)
          // 如果解析失败，跳转到登录页面
          this.$router.push('/login')
        }
      } else {
        // 如果没有用户信息，但token中有userId，创建基本用户信息
        if (tokenUserId) {
          this.userInfo = {
            userId: tokenUserId,
            avatarUrl: '',
            totalLearn: 0,
            totalMaster: 0,
            learningTarget: 1000
          }
        } else {
          // 如果token中也没有userId，跳转到登录页面
          this.$router.push('/login')
        }
      }
      
      // 尝试从服务器获取用户信息
      const userId = this.userInfo.userId || this.userInfo.user_id
      if (userId && userId !== 'default_user') {
        this.getUserInfoFromServer()
      }
    },
    
    getUserInfoFromServer() {
      // 同时检查两种格式的用户ID
      if (!this.userInfo.userId && !this.userInfo.user_id) return
      
      service.get('/user/info')
        .then(response => {
          if (response && response.data && response.data.code === 0) {
              const userData = response.data.data
              console.log('从服务器获取的用户数据:', userData)
              // 更新用户信息，确保字段命名一致性
              this.userInfo = {
                ...this.userInfo,
                ...userData,
                // 统一使用驼峰命名
                userId: userData.userId || userData.user_id || '',
                avatarUrl: userData.avatarUrl || userData.avatar_url || '',
                learningTarget: userData.learningTarget || userData.learning_target || 1000,
                totalLearn: this.userInfo.totalLearn || 0,
                totalMaster: this.userInfo.totalMaster || 0
              }
              console.log('更新后的用户信息:', this.userInfo)
            // 保存到本地存储
            localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
            // 加载统计数据
            this.loadUserStats()
          }
        })
        .catch(error => {
          console.log('获取用户信息失败（可选操作），继续使用本地数据', error)
          // 即使获取失败也继续使用本地数据
          this.loadUserStats()
        })
    },
    
    // 从localStorage加载缓存数据
    loadCachedData() {
      try {
        const cached = localStorage.getItem('userStatsCache')
        if (cached) {
          const parsed = JSON.parse(cached)
          if (Date.now() - parsed.timestamp < this.CACHE_DURATION) {
            this.dataCache = parsed.data
            this.lastFetchTime = parsed.timestamp
            return true
          }
        }
      } catch (e) {
        console.error('加载缓存失败:', e)
      }
      return false
    },
    
    // 缓存数据到localStorage
    cacheData(data) {
      try {
        const cacheData = {
          data: data,
          timestamp: Date.now()
        }
        localStorage.setItem('userStatsCache', JSON.stringify(cacheData))
        this.dataCache = data
        this.lastFetchTime = Date.now()
      } catch (e) {
        console.error('缓存数据失败:', e)
      }
    },
    

    
    // 加载用户统计数据
    loadUserStats() {
      // 同时检查两种格式的用户ID
      if (!this.userInfo.userId && !this.userInfo.user_id) {
        console.log('没有用户ID，无法加载统计数据')
        return
      }
      // 确保userId字段存在
      this.userInfo.userId = this.userInfo.userId || this.userInfo.user_id
      
      // 暂时禁用缓存，简化调试
      this.loading = true
      this.error = false
      
      console.log('开始加载用户统计数据，用户ID:', this.userInfo.userId)
      
      // 初始化空数据
      this.todayStats = {
        learnCount: 0,
        reviewCount: 0,
        learningTime: 0
      }
      
      this.weekStats = {
        learnCount: 0,
        reviewCount: 0
      }
      
      this.totalStats = {
        totalLearned: 0,
        totalLearningTime: 0,
        todayLearningTime: 0,
        totalDays: 0
      }
      
      this.weeklyData = []
      
      // 使用简单直接的API请求方式，确保数据实时性
      service.post('/memory/learningStats') // 不再需要传递userId，后端从token中获取
      .then(statsResponse => {
        console.log('统计数据响应:', statsResponse)
        
        // 如果API调用成功且有数据，则更新
        if (statsResponse && statsResponse.data && statsResponse.data.code === 0) {
          const stats = statsResponse.data.data
          console.log('成功获取统计数据:', stats)
          
          // 更新统计数据
          this.todayStats = {
            learnCount: stats.todayLearned || 0,
            reviewCount: stats.todayReviewed || 0,
            learningTime: stats.todayLearningTime || 0
          }
          
          this.weekStats = {
            learnCount: stats.weekLearned || 0,
            reviewCount: stats.weekReviewed || 0
          }
          
          // 更新总统计数据
          this.totalStats = {
            totalLearned: stats.totalLearned || 0,
            totalLearningTime: stats.totalLearningTime || 0,
            todayLearningTime: stats.todayLearningTime || 0,
            totalDays: stats.totalDays || 0
          }
          
          // 直接使用API返回的已掌握单词数，不再使用硬编码值
          this.userInfo = {
            ...this.userInfo,
            totalLearn: this.totalStats.totalLearned,
            totalMaster: stats.mastered || 0
          }
          
          // 保存更新后的用户信息到本地存储
          localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
          
          // 获取周学习数据
          this.fetchWeeklyData()
        } else {
          // 如果API调用成功但没有数据，尝试获取周学习数据
          this.fetchWeeklyData()
        }
      })
      .catch(error => {
          console.error('获取学习统计数据失败:', error)
          this.error = true
          // 发生错误时使用空数据，不使用模拟数据
          this.todayStats = { learnCount: 0, reviewCount: 0, learningTime: 0 }
          this.weekStats = { learnCount: 0, reviewCount: 0 }
          this.totalStats = { totalLearned: 0, totalLearningTime: 0, todayLearningTime: 0, totalDays: 0 }
          this.weeklyData = []
          
          // 保留用户信息，但不修改已有的统计数据
          if (!this.userInfo.totalLearn) {
            this.userInfo.totalLearn = 0
          }
          if (!this.userInfo.totalMaster) {
            this.userInfo.totalMaster = 0
          }
        })
      .finally(() => {
        this.loading = false
      })
    },
    
    setDefaultStats() {
      // 设置默认数据，确保界面正常显示
      this.todayStats = {
        learnCount: 0,
        reviewCount: 0,
        learningTime: 0
      }
      this.weekStats = {
        learnCount: 0,
        reviewCount: 0
      }
      
      // 设置总统计数据
      this.totalStats = {
        totalLearned: this.userInfo.totalLearn || 0,
        totalLearningTime: 0
      }
      
      // 生成周学习数据
      this.weeklyData = this.generateWeeklyData()
      
      if (!this.userInfo.totalLearn) {
        this.userInfo.totalLearn = 0
      }
      if (!this.userInfo.totalMaster) {
        this.userInfo.totalMaster = 0
      }
    },
    
    // 从服务器获取周学习数据
    fetchWeeklyData() {
      console.log('开始获取周学习数据')
      
      service.post('/memory/weekStats')
      .then(weekResponse => {
        console.log('周数据响应:', weekResponse)
        
        if (weekResponse && weekResponse.data && weekResponse.data.code === 0) {
          const weekData = weekResponse.data.data
          this.weeklyData = weekData
          console.log('成功获取周学习数据:', this.weeklyData)
        } else {
          // 如果API调用成功但没有数据，使用空数组
          this.weeklyData = []
        }
      })
      .catch(error => {
        console.error('获取周学习数据失败:', error)
        // 发生错误时使用空数组，不使用模拟数据
        this.weeklyData = []
      })
    },
    
    // 保留这个方法以备不时之需，但不再使用
    generateWeeklyData() {
      return [] // 返回空数组，不再生成随机数据
    },
    handleMenuSelect(index) {
      this.activeMenu = index
      // 根据选择的菜单项进行路由跳转
      console.log('选择菜单:', index)
      if (index === 'learning') {
        this.$router.push('/learn')
      } else if (index === 'review') {
        this.$router.push('/review')
      } else if (index === 'library') {
        this.$router.push('/libraries')
      } else if (index === 'wordlist') {
        this.$router.push('/wordlist')
      } else if (index === 'api-test') {
        this.$router.push('/api-test')
      }
    },
    selectLibrary() {
      this.$message.info('选择学习词库')
      this.$router.push('/libraries')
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
    startLearning() {
      this.$message.success('开始学习新单词！')
      // 跳转到学习页面
      this.$router.push('/learn')
    },
    startReview() {
      this.$message.success('开始复习单词！')
      // 跳转到复习页面
      this.$router.push('/review')
    },
    customColorMethod(percentage) {
      if (percentage < 30) return '#ff4d4f'
      else if (percentage < 70) return '#faad14'
      else return '#52c41a'
    }
  }
}
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

#app {
  height: 100%;
}
</style>

<style scoped>
.home-container {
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

.user-avatar {
  margin-right: 8px;
  transition: transform 0.3s;
}

.user-avatar:hover {
  transform: scale(1.1);
}

.el-main {
  padding: 20px;
  background-color: #f0f2f5;
}

.content-wrapper {
  padding: 0;
}

.welcome-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.quick-start {
  margin: 30px 0;
}

.quick-start h3 {
  margin-bottom: 20px;
  color: #333;
}

.action-buttons {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  justify-content: flex-start;
  align-items: stretch;
  align-content: flex-start;
  padding: 0;
  margin: 0;
}

/* 确保按钮对齐 */
.action-buttons .el-button {
  align-self: stretch;
  box-sizing: border-box;
}

.progress-card {
  margin-top: 20px;
}

.progress-text {
  text-align: center;
  margin-top: 10px;
  color: #666;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    flex-direction: column;
    gap: 15px;
    padding: 0;
  }
  
  .action-buttons .el-button {
    width: 100%;
    max-width: 100%;
    margin: 0;
    padding: 12px 20px !important;
    height: auto !important;
    min-height: 40px;
    box-sizing: border-box;
  }
}


</style>