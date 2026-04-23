<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2>词状元</h2>
        <p>单词学习系统</p>
      </div>
      
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="loginFormRef"
        label-position="left"
        label-width="0"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名" 
            :prefix-icon="'user'"
            :disabled="loading"
            class="login-input"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码" 
            :prefix-icon="'lock'"
            :disabled="loading"
            show-password
            class="login-input"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="default" 
            @click="handleLogin" 
            :loading="loading"
            class="login-button"
            loading-icon="loading"
          >
            登录
          </el-button>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="default" 
            @click="goToAdminLogin" 
            class="login-button admin-button"
          >
            管理员登录
          </el-button>
        </el-form-item>
        
        <div class="register-link">
          还没有账号？
          <el-link type="primary" underline="never" @click="goToRegister">
            立即注册
          </el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { Document } from '@element-plus/icons-vue'

export default {
  name: 'LoginView',
  components: {
    Document
  },
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      loading: false,
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度至少为 6 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    goToRegister() {
      this.$router.push('/register')
    },
    goToAdminLogin() {
      this.$router.push('/admin/login')
    },
    async handleLogin() {
      // 表单验证
      this.$refs.loginFormRef.validate(async (valid) => {
        if (!valid) {
          return false
        }
        
        this.loading = true
        try {
          // 发送JSON格式的登录请求，使用userId字段传递用户名
          // axios.config.js已设置baseURL为'/api'，所以这里直接使用'/user/login'
          const response = await this.$axios.post('/user/login', {
            userId: this.form.username,
            password: this.form.password
          })
          
          // 响应格式：{code: 0, message: 'success', data: {userId, ...}}
          if (response.data?.code === 0) {
            // 后端返回token时使用实际token，否则使用临时token
            localStorage.setItem('token', response.data.data?.token || 'temp_token_' + response.data.data?.user?.userId)
            localStorage.setItem('userInfo', JSON.stringify(response.data.data?.user || {}))
            
            // 获取当前登录用户的ID
            const newUserId = response.data.data?.user?.userId || '1';
            // 检查是否存在该用户特定的词库信息
            if (!localStorage.getItem(`currentLibraryId_${newUserId}`)) {
              // 如果不存在，为新用户设置默认词库
              localStorage.setItem(`currentLibraryId_${newUserId}`, '1');
              localStorage.setItem(`currentLibraryName_${newUserId}`, 'CET4');
            }
            
            this.$message.success('登录成功')
            this.$router.push('/home')
          } else {
            this.$message.error(response.data?.message || '登录失败，请检查用户名和密码')
          }
        } catch (error) {
          // 详细记录错误信息，包括请求URL、状态码等
          console.error('Login error:', error)
          console.error('Request URL:', error.config?.url)
          console.error('Response status:', error.response?.status)
          console.error('Response data:', error.response?.data)
          
          // 显示更具体的错误信息
          const statusText = error.response?.status ? `状态码: ${error.response.status}` : ''
          const errorMessage = error.response?.data?.message || error.message || '登录失败，请稍后重试'
          this.$message.error(`登录错误 ${statusText}: ${errorMessage}`)
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

#app {
  height: 100%;
}
</style>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #d8ddf5;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background-color: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  padding: 40px;
  position: relative;
}

.login-card::before {
  content: '';
  position: absolute;
  top: -20px;
  right: -20px;
  width: 80px;
  height: 80px;
  background-color: #ecf5ff;
  border-radius: 50%;
  z-index: -1;
}

.login-card::after {
  content: '';
  position: absolute;
  bottom: -20px;
  left: -20px;
  width: 120px;
  height: 120px;
  background-color: #f0f9ff;
  border-radius: 50%;
  z-index: -1;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  color: #1a202c;
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: bold;
  line-height: 1.2;
}

.login-header p {
  color: #718096;
  margin: 0;
  font-size: 16px;
  font-weight: 400;
}

.login-form {
  padding: 0;
}

.login-input {
  border-radius: 10px;
  height: 48px;
  border: 1px solid #e2e8f0;
  font-size: 16px;
}

.login-input:focus {
  border-color: #3182ce;
  box-shadow: 0 0 0 3px rgba(49, 130, 206, 0.1);
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  margin-top: 20px;
  border-radius: 10px;
  background-color: #3182ce;
  color: white;
  border: none;
  font-weight: 500;
  transition: all 0.2s ease;
}

.login-button:hover {
  background-color: #2c5282;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(49, 130, 206, 0.3);
}

.login-button:active {
  transform: translateY(0);
}

.admin-button {
  margin-top: 15px;
  background-color: #e2e8f0;
  color: #4a5568;
}

.admin-button:hover {
  background-color: #cbd5e0;
  color: #2d3748;
}

.register-link {
  text-align: center;
  margin-top: 25px;
  color: #718096;
  font-size: 14px;
}

.register-link .el-link {
  color: #3182ce;
  font-weight: 500;
}

.register-link .el-link:hover {
  color: #2c5282;
}
</style>