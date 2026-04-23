<template>
  <admin-layout :current-page-title="currentPageTitle">
    <div class="dashboard-container">
      <div class="dashboard-header">
        <h2 class="dashboard-title">系统概览</h2>
        <p class="dashboard-subtitle">欢迎回来，{{ adminInfo?.adminName || '管理员' }}！</p>
      </div>

        <!-- 数据卡片 -->
        <div class="stats-cards">
          <el-card class="stats-card">
            <div class="stats-icon primary">
              <el-icon size="24"><User /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-value">{{ totalUsers }}</div>
              <div class="stats-label">总用户数</div>
            </div>
          </el-card>

          <el-card class="stats-card">
            <div class="stats-icon success">
              <el-icon size="24"><Collection /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-value">{{ totalLibraries }}</div>
              <div class="stats-label">总词库数</div>
            </div>
          </el-card>

          <el-card class="stats-card">
            <div class="stats-icon success">
              <el-icon size="24"><Document /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-value">{{ totalLearnedWords }}</div>
              <div class="stats-label">全部已学</div>
            </div>
          </el-card>

          <el-card class="stats-card">
            <div class="stats-icon danger">
              <el-icon size="24"><Comment /></el-icon>
            </div>
            <div class="stats-content">
              <div class="stats-value">{{ totalComments }}</div>
              <div class="stats-label">总评论数</div>
            </div>
          </el-card>
        </div>

        <!-- 最近活动! -->
        <div class="recent-activities">
          <el-card class="activity-card">
            <template #header>
              <div class="card-header">
                <span>最近活动日志</span>
              </div>
            </template>
            <el-table :data="activities" stripe style="width: 100%">
              <el-table-column prop="time" label="时间" width="180"></el-table-column>
              <el-table-column prop="user" label="用户" width="120"></el-table-column>
              <el-table-column prop="action" label="操作" min-width="280"></el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === '成功' ? 'success' : 'danger'" size="small">{{ scope.row.status }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </div>
  </admin-layout>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  Collection,
  Setting,
  Message as MessageIcon,
  Comment,
  User,
  Document
} from '@element-plus/icons-vue'
import AdminLayout from '@/components/AdminLayout.vue'

// 路由和状态
const router = useRouter()
const route = useRoute()
const adminInfo = ref(null)

// 数据统计
const totalUsers = ref(0)
const totalLibraries = ref(0)
const totalComments = ref(0)
const totalLearnedWords = ref(0)

// 最近活动数据
const activities = ref([])

// 获取活动日志
const fetchActivityLogs = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      router.push('/admin/login')
      return
    }

    const response = await fetch('/api/admin/dashboard/logs', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    const data = await response.json()
    if (data.code === 200) {
      activities.value = data.data
    } else {
      ElMessage.error('获取活动日志失败：' + data.message)
    }
  } catch (error) {
    console.error('获取活动日志错误：', error)
    ElMessage.error('获取活动日志失败')
  }
}

// 计算当前页面标题
const currentPath = computed(() => route.path)
const currentPageTitle = computed(() => {
  const pathMap = {
    '/admin/dashboard': '系统概览',
    '/admin/users': '用户管理',
    '/admin/libraries': '词库管理',
    '/admin/system': '系统配置'
  }
  return pathMap[currentPath.value] || ''
})

// 从后端获取仪表盘统计数据
const fetchDashboardStats = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      router.push('/admin/login')
      return
    }

    const response = await fetch('/api/admin/dashboard/stats', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    const data = await response.json()
    if (data.code === 200) {
      totalUsers.value = data.data.totalUsers
      totalLibraries.value = data.data.totalLibraries
      totalComments.value = data.data.totalComments
      totalLearnedWords.value = data.data.totalLearnedWords
    } else {
      ElMessage.error('获取统计数据失败：' + data.message)
    }
  } catch (error) {
    console.error('获取统计数据错误：', error)
    ElMessage.error('获取统计数据失败')
  }
}

// 初始化管理员信息和获取统计数据
onMounted(() => {
  const storedAdminInfo = localStorage.getItem('adminInfo')
  if (storedAdminInfo) {
    adminInfo.value = JSON.parse(storedAdminInfo)
    // 获取仪表盘统计数据
    fetchDashboardStats()
    // 获取活动日志
    fetchActivityLogs()
  } else {
    // 如果没有管理员信息，跳转到登录页
    router.push('/admin/login')
  }
})

// 注：菜单选择和侧边栏切换功能已由AdminLayout组件处理

// 处理下拉菜单命令
const handleDropdownCommand = (command) => {
  if (command === 'logout') {
    // 清除管理员登录信息
    localStorage.removeItem('adminInfo')
    localStorage.removeItem('token')
    localStorage.removeItem('adminLoggedIn')
    ElMessage.success('退出登录成功')
    router.push('/admin/login')
  }
}

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    // 路由变化时可以做一些处理
  }
)
</script>

<style>
/* 内容包装器 - 集成到AdminLayout中后仍然保留适当的样式 */
.content-wrapper {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

/* 仪表盘样式 */
.dashboard-container {
  max-width: 1400px;
  margin: 0 auto;
}

.dashboard-header {
  margin-bottom: 30px;
}

.dashboard-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 10px 0;
}

.dashboard-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

/* 数据卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stats-card {
  position: relative;
  overflow: hidden;
  transition: transform 0.3s;
}

.stats-card:hover {
  transform: translateY(-5px);
}

.stats-icon {
  position: absolute;
  right: 20px;
  top: 20px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.1;
}

.stats-icon.primary {
  background-color: #409eff;
  color: #409eff;
}

.stats-icon.success {
  background-color: #67c23a;
  color: #67c23a;
}

.stats-icon.warning {
  background-color: #e6a23c;
  color: #e6a23c;
}

.stats-icon.danger {
  background-color: #f56c6c;
  color: #f56c6c;
}

.stats-content {
  padding: 20px;
}

.stats-value {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
}

.stats-label {
  font-size: 14px;
  color: #909399;
}

/* 最近活动 */
.recent-activities {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.activity-card {
  transition: box-shadow 0.3s;
}

.activity-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-wrapper {
    padding: 15px;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>