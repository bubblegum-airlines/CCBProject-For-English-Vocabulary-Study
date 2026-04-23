<template>
  <header class="admin-header">
    <div class="header-left">
      <el-button
        icon="el-icon-menu"
        circle
        plain
        @click="toggleSidebar"
        class="sidebar-toggle-btn"
      ></el-button>
      <div class="breadcrumb-container">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页概览</el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentPageTitle">{{ currentPageTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>
    <div class="header-right">
      <el-dropdown trigger="click"
        @command="handleDropdownCommand"
      >
        <span class="el-dropdown-link">
          <el-icon size="20"><Setting /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人设置</el-dropdown-item>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { Setting } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

// 定义组件属性
const props = defineProps({
  currentPageTitle: {
    type: String,
    default: ''
  }
})

// 定义组件事件
const emit = defineEmits(['toggle-sidebar'])

// 路由
const router = useRouter()

// 切换侧边栏显示状态
const toggleSidebar = () => {
  emit('toggle-sidebar')
}

// 处理下拉菜单命令
const handleDropdownCommand = (command) => {
  if (command === 'profile') {
    // 跳转到个人设置页面
    ElMessage.info('跳转到个人设置页面')
  } else if (command === 'logout') {
    // 退出登录逻辑
    ElMessageBox.confirm('确认退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      // 执行退出登录操作
      localStorage.removeItem('adminInfo')
      localStorage.removeItem('token')
      localStorage.removeItem('adminLoggedIn')
      router.push('/admin/login')
    }).catch(() => {
      // 取消退出登录
    })
  }
}
</script>

<style scoped>
.admin-header {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: relative;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.sidebar-toggle-btn {
  margin-right: 20px;
  color: #909399;
}

.breadcrumb-container {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  color: #606266;
  padding: 5px;
}

.el-dropdown-link:hover {
  color: #1890ff;
}

:deep(.el-breadcrumb__inner) {
  color: #606266 !important;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #1890ff !important;
}
</style>