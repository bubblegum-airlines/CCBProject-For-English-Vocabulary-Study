<template>
  <div class="register-container">
    <div class="register-card">
      <h2>用户注册</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label for="username">用户名</label>
          <input 
            type="text" 
            id="username" 
            v-model="form.username" 
            required 
            placeholder="请输入用户名"
            autocomplete="username"
          >
        </div>
        <div class="form-group">
          <label for="email">邮箱</label>
          <input 
            type="email" 
            id="email" 
            v-model="form.email" 
            required 
            placeholder="请输入邮箱"
            autocomplete="email"
          >
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input 
            type="password" 
            id="password" 
            v-model="form.password" 
            required 
            placeholder="请输入密码"
            autocomplete="new-password"
          >
        </div>
        <div class="form-group">
          <label for="confirmPassword">确认密码</label>
          <input 
            type="password" 
            id="confirmPassword" 
            v-model="confirmPassword" 
            required 
            placeholder="请再次输入密码"
            autocomplete="new-password"
          >
        </div>
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>
        <button type="submit" class="register-button">注册</button>
        <div class="login-link">
          已有账号？<router-link to="/login">立即登录</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RegisterView',
  data() {
    return {
      form: {
        username: '',
        email: '',
        password: ''
      },
      confirmPassword: '',
      errorMessage: '',
      successMessage: ''
    }
  },
  methods: {
    // 生成唯一的用户ID
    generateUserId() {
      const timestamp = Date.now();
      const random = Math.random().toString(36).substring(2, 8);
      return `user_${timestamp}_${random}`;
    },
    async handleRegister() {
      // 表单验证
      if (!this.form.username || !this.form.email || !this.form.password) {
        this.errorMessage = '请填写所有必填字段';
        this.successMessage = '';
        return;
      }
      
      if (this.form.password !== this.confirmPassword) {
        this.errorMessage = '两次输入的密码不一致';
        this.successMessage = '';
        return;
      }
      
      if (this.form.password.length < 6) {
        this.errorMessage = '密码长度不能少于6位';
        this.successMessage = '';
        return;
      }
      
      try {
        this.errorMessage = '';
        // 生成userid
        const userId = this.generateUserId();
        
        const response = await this.$axios.post('/user/register', {
          userId: userId,
          username: this.form.username,
          email: this.form.email,
          password: this.form.password
        });
        
        // 优化响应处理逻辑，考虑不同的成功返回格式
        // 如果有code字段且为200，或者响应不为空且没有明确的错误消息，都视为成功
        const isSuccess = response.data && 
                         (response.data.code === 200 || 
                          (!response.data.code && !response.data.error && !response.data.message));
        
        if (isSuccess) {
          this.successMessage = '注册成功';
          this.errorMessage = '';
          // 使用绿色成功提示
          this.$message({
            message: '注册成功',
            type: 'success',
            showClose: true
          });
          
          // 延迟跳转，让用户看到成功提示
          setTimeout(() => {
            this.$router.push('/login');
          }, 1500);
        } else {
          this.errorMessage = response.data.message || response.data.error || '注册失败';
          this.successMessage = '';
        }
      } catch (error) {
        console.error('注册请求失败:', error);
        this.errorMessage = '注册失败: ' + (error.response?.data?.message || error.response?.data?.error || error.message);
        this.successMessage = '';
      }
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f5f5;
}

.register-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 30px;
  width: 100%;
  max-width: 400px;
}

.register-card h2 {
  margin-top: 0;
  margin-bottom: 20px;
  text-align: center;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #555;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #1890ff;
}

.error-message {
  color: #ff4d4f;
  margin-bottom: 16px;
  padding: 8px;
  background-color: #fff2f0;
  border: 1px solid #ffccc7;
  border-radius: 4px;
}

.success-message {
  color: #52c41a;
  margin-bottom: 16px;
  padding: 8px;
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 4px;
}

.register-button {
  width: 100%;
  padding: 12px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.register-button:hover {
  background-color: #40a9ff;
}

.login-link {
  text-align: center;
  margin-top: 16px;
  color: #666;
}

.login-link a {
  color: #1890ff;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>