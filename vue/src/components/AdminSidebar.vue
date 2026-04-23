<template>
  <div class="sidebar" :class="{ 'sidebar-collapse': sidebarCollapse }">
    <div class="sidebar-header">
      <el-icon class="logo-icon"><Rank /></el-icon>
      <h3 class="system-title">WordCCB 管理后台</h3>
    </div>
    <div class="admin-info">
      <div class="avatar">
        <el-icon size="24"><User /></el-icon>
      </div>
      <div class="admin-details" v-if="!sidebarCollapse">
        <div class="admin-name">{{ adminInfo?.adminName || '管理员' }}</div>
        <div class="admin-role">系统管理员</div>
      </div>
    </div>
    <el-menu
      :default-active="activeMenu"
      class="el-menu-vertical"
      @select="handleMenuSelect"
      router
      :collapse="sidebarCollapse"
    >
      <el-menu-item index="/admin/dashboard">
        <el-icon><DataAnalysis /></el-icon>
        <template #title>
          <span>首页概览</span>
        </template>
      </el-menu-item>
      <el-menu-item index="/admin/users">
        <el-icon><User /></el-icon>
        <template #title>
          <span>用户管理</span>
        </template>
      </el-menu-item>
      <el-menu-item index="/admin/libraries">
        <el-icon><Collection /></el-icon>
        <template #title>
          <span>词库管理</span>
        </template>
      </el-menu-item>
      <!-- <el-menu-item index="/admin/monitoring">
        <el-icon><Histogram /></el-icon>
        <template #title>
          <span>系统监控</span>
        </template>
      </el-menu-item> -->
    </el-menu>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Rank, User, DataAnalysis, Collection, Histogram } from '@element-plus/icons-vue'

// 定义组件属性
const props = defineProps({
  sidebarCollapse: {
    type: Boolean,
    default: false
  },
  adminInfo: {
    type: Object,
    default: () => null
  }
})

// 定义组件事件
const emit = defineEmits(['update:sidebarCollapse'])

// 路由和状态
const router = useRouter()
const route = useRoute()

// 计算当前激活的菜单项
const activeMenu = computed(() => route.path)

// 处理菜单选择
const handleMenuSelect = (index) => {
  router.push(index)
}

// 提供给父组件的方法
defineExpose({
  handleMenuSelect
})
</script>

<style scoped>
.sidebar {
  width: 240px;
  height: 100vh;
  background-color: #001529;
  color: white;
  padding: 0;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
  transition: width 0.3s ease;
  overflow: hidden;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 100;
  display: flex;
  flex-direction: column;
}

.sidebar.sidebar-collapse {
  width: 56px;
}

.sidebar-header {
  height: 60px;
  padding: 16px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  background-color: #001529;
}

.logo-icon {
  color: #1890ff;
  margin-right: 10px;
}

.system-title {
  font-size: 18px;
  margin: 0;
  color: white;
  transition: opacity 0.3s;
}

.sidebar-collapse .system-title {
  display: none;
}

.admin-info {
  padding: 20px 16px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  background-color: #001529;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #1890ff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  color: white;
}

.admin-details {
  flex: 1;
  transition: opacity 0.3s;
}

.admin-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
}

.admin-role {
  font-size: 12px;
  opacity: 0.8;
}

.el-menu-vertical {
  border-right: none;
  background-color: #001529;
  flex: 1;
  overflow-y: auto;
}

.el-menu-item {
  color: rgba(255, 255, 255, 0.65);
  height: 50px;
  line-height: 50px;
  background-color: #001529 !important;
  border-right: 3px solid transparent;
  padding: 0 20px;
}

.el-menu-item:hover {
  background-color: rgba(24, 144, 255, 0.1) !important;
  color: #ffffff;
}

.el-menu-item.is-active {
  background-color: rgba(24, 144, 255, 0.2) !important;
  color: #ffffff;
  border-right-color: #1890ff;
}

.el-menu-item .el-icon {
  margin-right: 10px;
}

/* 确保菜单底部也填充背景色 */
.el-menu {
  background-color: #001529 !important;
}
</style>