<template>
  <admin-layout>
    <div class="users-container">
      <!-- 页面标题 -->
      <div class="users-header">
        <h2 class="users-title">用户管理</h2>
      </div>

      <!-- 搜索和筛选区域 -->
      <el-card class="search-filter-card">
        <div class="search-filter-content">
          <div class="search-row">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索用户ID或用户名"
              clearable
              style="width: 300px; margin-right: 15px;"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon> 搜索
            </el-button>
            <el-button @click="resetSearch">重置</el-button>
          </div>
        </div>
      </el-card>

      <!-- 用户列表表格 -->
      <el-card class="users-table-card">
        <el-table
          :data="usersList"
          stripe
          border
          style="width: 100%"
          v-loading="loading"
        >
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="userId" label="用户ID" min-width="120" />
          <el-table-column prop="username" label="用户名" min-width="150" />
          <el-table-column prop="email" label="邮箱" min-width="200" />
          <el-table-column prop="registerTime" label="注册时间" width="180" />
          <el-table-column prop="totalLearningTime" label="总学习时长(分钟)" width="150" />
          <el-table-column prop="currentLearnedCount" label="已学单词数" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.deleted === 0 ? 'success' : 'danger'" size="small">
                {{ scope.row.deleted === 0 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="handleToggleStatus(scope.row)"
                :disabled="scope.row.deleted === 2"
              >
                {{ scope.row.deleted === 0 ? '禁用' : '启用' }}
              </el-button>
              <el-dropdown @command="(command) => handleDropdownCommand(command, scope.row)">
                <el-button type="warning" size="small">
                  更多操作 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="resetPassword">重置密码</el-dropdown-item>
                    <el-dropdown-item command="resetAvatar">重置头像</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="totalUsers"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>
  </admin-layout>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, ArrowDown, User } from '@element-plus/icons-vue'
import AdminLayout from '@/components/AdminLayout.vue'

// 路由和状态
const router = useRouter()
const route = useRoute()
const adminInfo = ref(null)

// 数据加载状态
const loading = ref(false)

// 搜索参数
const searchKeyword = ref('')
const searchMode = ref(false)

// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const totalUsers = ref(0)

// 用户列表数据
const usersList = ref([])

// 初始化管理员信息
onMounted(() => {
  const storedAdminInfo = localStorage.getItem('adminInfo')
  if (storedAdminInfo) {
    adminInfo.value = JSON.parse(storedAdminInfo)
    fetchUsersList()
  } else {
    // 如果没有管理员信息，跳转到登录页
    router.push('/admin/login')
  }
})

// 获取用户列表
const fetchUsersList = async () => {
  loading.value = true
  try {
    const response = await fetch(
      `/api/admin/user/list?page=${currentPage.value}&size=${pageSize.value}${searchKeyword.value ? `&keyword=${encodeURIComponent(searchKeyword.value)}` : ''}`,
      {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      }
    )
    
    if (!response.ok) {
      throw new Error('获取用户列表失败')
    }
    
    const result = await response.json()
    if (result.code === 0) {
      usersList.value = result.data.users || []
      totalUsers.value = result.data.total || 0
    } else {
      ElMessage.error(result.message || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

// 搜索用户
const handleSearch = () => {
  currentPage.value = 1
  fetchUsersList()
}

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  fetchUsersList()
}

// 分页大小变化
const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1
  fetchUsersList()
}

// 当前页码变化
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
  fetchUsersList()
}

// 禁用/启用用户
const handleToggleStatus = async (user) => {
  try {
    const action = user.deleted === 0 ? '禁用' : '启用'
    await ElMessageBox.confirm(
      `确定要${action}用户 ${user.username} 吗？`,
      `确认${action}`,
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: user.deleted === 0 ? 'warning' : 'info'
      }
    )

    const response = await fetch('/api/admin/user/toggle-status', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({
        userId: user.userId,
        disabled: user.deleted === 0
      })
    })

    if (!response.ok) {
      throw new Error(`${action}用户失败`)
    }

    const result = await response.json()
    if (result.code === 0) {
      ElMessage.success(result.message || `${action}用户成功`)
      fetchUsersList()
    } else {
      ElMessage.error(result.message || `${action}用户失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新用户状态失败:', error)
      ElMessage.error('更新用户状态失败: ' + error.message)
    }
  }
}

// 处理下拉菜单命令
const handleDropdownCommand = async (command, user) => {
  switch (command) {
    case 'resetPassword':
      await handleResetPassword(user)
      break
    case 'resetAvatar':
      await handleResetAvatar(user)
      break
  }
}

// 重置密码
const handleResetPassword = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要重置用户 ${user.username} 的密码吗？`,
      '确认重置密码',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const { value: newPassword } = await ElMessageBox.prompt(
      `请输入新密码 (6-20个字符)`,
      '重置密码',
      {
        inputPlaceholder: '请输入新密码',
        inputType: 'password',
        inputValidator: (value) => {
          if (value.length < 6 || value.length > 20) {
            return '密码长度必须在6-20个字符之间'
          }
          return true
        }
      }
    )

    const response = await fetch('/api/admin/user/reset-password', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({
        userId: user.userId,
        newPassword: newPassword
      })
    })

    if (!response.ok) {
      throw new Error('重置密码失败')
    }

    const result = await response.json()
    if (result.code === 0) {
      ElMessage.success(result.message || '重置密码成功')
    } else {
      ElMessage.error(result.message || '重置密码失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置密码失败:', error)
      ElMessage.error('重置密码失败: ' + error.message)
    }
  }
}

// 重置头像
const handleResetAvatar = async (user) => {
  try {
    await ElMessageBox.confirm(
      `确定要将用户 ${user.username} 的头像重置为默认头像吗？`,
      '确认重置头像',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    const response = await fetch('/api/admin/user/reset-avatar', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({
        userId: user.userId
      })
    })

    if (!response.ok) {
      throw new Error('重置头像失败')
    }

    const result = await response.json()
    if (result.code === 0) {
      ElMessage.success(result.message || '重置头像成功')
      fetchUsersList()
    } else {
      ElMessage.error(result.message || '重置头像失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置头像失败:', error)
      ElMessage.error('重置头像失败: ' + error.message)
    }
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

<style scoped>
/* 用户管理页面样式 */
.users-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.users-header {
  margin-bottom: 30px;
}

.users-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 10px 0;
}

.users-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

/* 搜索筛选栏样式 */
.search-filter-card {
  margin-bottom: 20px;
}

.search-filter-content {
  padding: 15px;
}

.search-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

/* 表格卡片样式 */
.users-table-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-radius: 4px;
}

/* 分页样式 */
.pagination-container {
  margin-top: 20px;
  text-align: right;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .users-container {
    padding: 15px;
  }
  
  .search-filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .el-input {
    width: 100% !important;
    margin-right: 0 !important;
    margin-bottom: 10px;
  }
}
</style>