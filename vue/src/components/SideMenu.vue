<template>
  <el-aside v-if="!isMobile" width="200px" class="side-menu-aside">
    <el-menu 
      :default-active="activeMenu"
      class="el-menu-vertical-light"
      @select="handleMenuSelect"
    >
      <el-menu-item index="dashboard">
        <el-icon><DataLine /></el-icon>
        <span>学习概览</span>
      </el-menu-item>
      <el-menu-item index="wordlist">
        <el-icon><Menu /></el-icon>
        <span>生词本</span>
      </el-menu-item>
      <el-menu-item index="learning">
        <el-icon><Edit /></el-icon>
        <span>开始学习</span>
      </el-menu-item>
      <el-menu-item index="library">
        <el-icon><Collection /></el-icon>
        <span>选择词库</span>
      </el-menu-item>
      <el-menu-item index="review">
        <el-icon><Refresh /></el-icon>
        <span>单词复习</span>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script>
import { DataLine, Menu, Edit, Collection, Refresh } from '@element-plus/icons-vue'
import { currentDevice } from '../utils/deviceDetect'

export default {
  name: 'SideMenu',
  components: {
    DataLine,
    Menu,
    Edit,
    Collection,
    Refresh
  },
  props: {
    activeMenu: {
      type: String,
      default: 'dashboard'
    }
  },
  computed: {
    isMobile() {
      return currentDevice.isMobile
    }
  },
  methods: {
    handleMenuSelect(index) {
      this.$emit('menu-select', index)
    }
  }
}
</script>

<style scoped>
.side-menu-aside {
  background-color: #ffffff !important;
  height: 100%;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e0e0e0;
}

.el-menu-vertical-light {
  background-color: #ffffff !important;
  border: none !important;
  height: 100%;
  flex: 1;
}

.el-menu-vertical-light .el-menu-item {
  background-color: #ffffff !important;
  color: #333333;
  height: 56px;
  line-height: 56px;
}

.el-menu-vertical-light .el-menu-item:hover {
  background-color: #f5f7fa !important;
}

.el-menu-vertical-light .el-menu-item.is-active {
  background-color: #ecf5ff !important;
  color: #1890ff;
}

.el-menu-vertical-light .el-menu-item .el-icon {
  margin-right: 8px;
  color: #606266;
}

.el-menu-vertical-light .el-menu-item.is-active .el-icon {
  color: #1890ff;
}
</style>
