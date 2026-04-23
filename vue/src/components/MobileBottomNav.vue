<template>
  <div v-if="showNav" class="mobile-bottom-nav">
    <div 
      v-for="item in menuItems" 
      :key="item.index"
      class="nav-item"
      :class="{ active: isActive(item.path) }"
      @click="navigateTo(item.path)"
    >
      <el-icon :size="24"><component :is="item.icon" /></el-icon>
      <span class="nav-text">{{ item.text }}</span>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DataLine, Menu, Edit, Collection, Refresh } from '@element-plus/icons-vue'
import { currentDevice } from '../utils/deviceDetect'

export default {
  name: 'MobileBottomNav',
  components: {
    DataLine,
    Menu,
    Edit,
    Collection,
    Refresh
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    // 菜单配置
    const menuItems = [
      { index: 'dashboard', icon: DataLine, text: '学习概览', path: '/home' },
      { index: 'wordlist', icon: Menu, text: '生词本', path: '/wordlist' },
      { index: 'learning', icon: Edit, text: '开始学习', path: '/learn' },
      { index: 'library', icon: Collection, text: '选择词库', path: '/libraries' },
      { index: 'review', icon: Refresh, text: '单词复习', path: '/review' }
    ]
    
    // 根据路由判断是否显示底部导航
    const showNav = computed(() => {
      // 移动端设备
      const isMobile = currentDevice.isMobile
      // 学习和复习页面不显示底部导航
      const hideOnPages = ['/learn', '/review', '/login', '/register']
      // 检查是否是管理员页面（以/admin/开头）
      const isAdminPage = route.path.startsWith('/admin/')
      return isMobile && !hideOnPages.includes(route.path) && !isAdminPage
    })
    
    // 判断当前路由是否激活
    const isActive = (path) => {
      return route.path === path
    }
    
    // 跳转到对应路由
    const navigateTo = (path) => {
      router.push(path)
    }
    
    return {
      menuItems,
      showNav,
      isActive,
      navigateTo
    }
  }
}
</script>

<style scoped>
/* 移动端底部导航栏样式 */
.mobile-bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 50px;
  background-color: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-around;
  align-items: center;
  z-index: 1000;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 5px 0;
  cursor: pointer;
  color: #666;
  transition: all 0.3s ease;
  flex: 1;
}

.nav-item.active {
  color: #1890ff;
  background-color: #f0f9ff;
}

.nav-item .el-icon {
  font-size: 20px;
  margin-bottom: 2px;
}

/* 移动端只显示图标，不显示文字 */
@media (max-width: 768px) {
  .nav-text {
    display: none;
  }
}
</style>
