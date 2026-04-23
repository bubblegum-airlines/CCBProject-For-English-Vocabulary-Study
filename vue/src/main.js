import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import axios from './axios.config'
// 导入Element Plus及其样式
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 导入Element Plus图标系统
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)

// 注册所有Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 使用Element Plus
app.use(ElementPlus)

// 全局挂载axios
app.config.globalProperties.$axios = axios

app.use(router)

app.mount('#app')