<template>
  <div class="app">
    <router-view />
    <!-- 全局移动端底部导航栏 -->
    <MobileBottomNav />
  </div>
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue';
import MobileBottomNav from './components/MobileBottomNav.vue';

// 监听窗口大小变化，确保设备检测能响应变化
const handleResize = () => {
  // 空函数，仅用于监听resize事件
};

onMounted(() => {
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  background-color: #f5f5f5;
}

.app {
  min-height: 100vh;
}

/* 移动端页面底部边距，避免被导航栏遮挡 */
@media (max-width: 768px) {
  .is-mobile-page {
    padding-bottom: 50px;
  }
}
</style>