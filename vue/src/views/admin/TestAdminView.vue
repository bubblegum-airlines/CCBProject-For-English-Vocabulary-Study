<template>
  <AdminLayout>
    <div class="test-admin-view">
      <h2>测试页面</h2>
      <p>这是一个测试页面，用于验证AdminLayout和路由是否正常工作。</p>
    </div>
  </AdminLayout>
</template>

<script setup>
import AdminLayout from '@/components/AdminLayout.vue'
</script>

<style scoped>
.test-admin-view {
  padding: 20px;
}
</style>