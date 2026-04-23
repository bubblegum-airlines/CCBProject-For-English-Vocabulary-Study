<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2>管理员登录</h2>
      </div>
      <el-form
        ref="loginForm"
        :model="loginForm"
        :rules="rules"
        label-position="left"
        label-width="0"
        class="login-form"
      >
        <el-form-item prop="adminName">
          <el-input
            v-model="loginForm.adminName"
            placeholder="请输入管理员账号"
            prefix-icon="el-icon-user"
            clearable
            @keyup.enter.native="handleLogin"
            class="login-input"
          ></el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            show-password
            @keyup.enter.native="handleLogin"
            class="login-input"
          ></el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="default"
            class="login-button"
            @click="handleLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>

        <el-form-item class="back-to-user-login">
          <el-button link @click="backToUserLogin" class="back-link">
            返回用户登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import axios from '@/axios.config';
import { useRouter } from 'vue-router';

export default {
  name: 'AdminLoginView',
  setup() {
    const router = useRouter();
    return {
      router
    };
  },
  data() {
    return {
      loginForm: {
        adminName: '',
        password: ''
      },
      rules: {
        adminName: [
          { required: true, message: '请输入管理员账号', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      loading: false
    };
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          this.loading = true;
          // 使用配置好的axios实例（已包含/api前缀）
          axios.post('/admin/login', {
            username: this.loginForm.adminName,
            password: this.loginForm.password
          })
            .then((response) => {
              console.log('Login response:', response);
              // 获取响应数据
              const res = response.data;
              console.log('Response data:', res);
              if (res?.code === 200) {
                // 保存管理员信息到本地存储
                localStorage.setItem('adminInfo', JSON.stringify(res.admin || {}));
                // 保存登录状态
                localStorage.setItem('adminLoggedIn', 'true');
                // 保存token
                localStorage.setItem('token', res.token || '');
                console.log('LocalStorage set successfully');
                console.log('Router push to /admin/dashboard');
                // 跳转到管理员首页
                this.router.push('/admin/dashboard');
                this.$message.success('登录成功');
                console.log('After router push');
              } else {
                this.$message.error(res?.message || '登录失败，请检查用户名和密码')
              }
            })
            .catch((error) => {
              // 详细记录错误信息，包括请求URL、状态码等
              console.error('Admin login error:', error);
              console.error('Request URL:', error.config?.url);
              console.error('Response status:', error.response?.status);
              console.error('Response data:', error.response?.data);
              
              // 显示更具体的错误信息
              const statusText = error.response?.status ? `状态码: ${error.response.status}` : '';
              const errorMessage = error.response?.data?.message || error.message || '登录失败，请稍后重试';
              this.$message.error(`登录错误 ${statusText}: ${errorMessage}`);
            })
            .finally(() => {
              this.loading = false;
            });
        }
      });
    },
    backToUserLogin() {
      this.$router.push('/login');
    }
  }
};
</script>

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

.back-to-user-login {
  text-align: center;
  margin-top: 20px;
}

.back-link {
  color: #3182ce;
  font-weight: 500;
}

.back-link:hover {
  color: #2c5282;
}
</style>