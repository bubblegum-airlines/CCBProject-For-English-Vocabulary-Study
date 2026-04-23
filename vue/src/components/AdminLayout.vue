<template>
  <div class="admin-layout">
    <AdminSidebar
      :sidebar-collapse="sidebarCollapse"
      :admin-info="adminInfo"
    />
    <div class="main-container"
      :class="{ 'main-container-collapse': sidebarCollapse }"
    >
      <AdminHeader
        :current-page-title="currentPageTitle"
        @toggle-sidebar="toggleSidebar"
      />
      <div class="content-wrapper">
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AdminSidebar from './AdminSidebar.vue'
import AdminHeader from './AdminHeader.vue'

// 定义组件属性
const props = defineProps({
  currentPageTitle: {
    type: String,
    default: ''
  },
  adminInfo: {
    type: Object,
    default: () => null
  }
})

// 侧边栏折叠状态
const sidebarCollapse = ref(false)

// 切换侧边栏显示/隐藏
const toggleSidebar = () => {
  sidebarCollapse.value = !sidebarCollapse.value
}

// 提供给父组件的状态和方法
defineExpose({
  sidebarCollapse,
  toggleSidebar
})
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background-color: #f0f2f5;
}

.main-container {
  margin-left: 240px;
  min-width: 0;
  transition: margin-left 0.3s ease;
}

.main-container-collapse {
  margin-left: 56px;
}

.content-wrapper {
  padding: 20px;
  min-height: calc(100vh - 60px);
}

@media (max-width: 768px) {
  .main-container {
    margin-left: 0;
  }
  
  .main-container-collapse {
    margin-left: 0;
  }
}
</style>