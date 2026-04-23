<template>
  <div class="profile-container">
    <button @click="goToHome" class="back-button">返回主页</button>
    <h1>个人资料</h1>
    
    <!-- 头像上传区域 -->
    <div class="avatar-section">
      <div 
        class="avatar-preview"
        :style="{
          backgroundImage: `url(${previewUrl || defaultAvatar})`,
          backgroundPosition: `${imagePosition.x}px ${imagePosition.y}px`
        }"
        @mousedown="startDrag"
        @touchstart="startDragTouch"
        @mousemove="onDrag"
        @touchmove="onDragTouch"
        @mouseup="stopDrag"
        @touchend="stopDrag"
        @mouseleave="stopDrag"
      >
        <div class="avatar-overlay">
          <span>点击上传或拖动调整</span>
        </div>
      </div>
      <input 
        type="file" 
        ref="fileInput"
        @change="handleAvatarChange"
        accept="image/*"
        style="display: none;"
      >
      <button @click="triggerAvatarUpload" class="upload-button">选择头像</button>
      <button v-if="previewUrl && !isUploading" @click="uploadAvatar" class="save-avatar-button">保存头像</button>
      <span v-if="isUploading" class="loading-text">上传中...</span>
    </div>
    
    <!-- 用户信息修改表单 -->
    <div class="info-form">
      <h2>基本信息</h2>
      <form @submit.prevent="updateUserInfo">
        <div class="form-item">
          <label for="username">用户名</label>
          <input 
            type="text" 
            id="username" 
            v-model="userInfo.username" 
            placeholder="请输入用户名"
          >
        </div>
        
        <div class="form-item">
          <label for="email">邮箱</label>
          <input 
            type="email" 
            id="email" 
            v-model="userInfo.email" 
            placeholder="请输入邮箱"
          >
        </div>
        
        <button type="submit" class="submit-button" @click.stop="updateUserInfo" :disabled="isSubmitting">保存用户名</button>
        <button type="button" class="submit-button" @click.stop="updateEmail" :disabled="isSubmitting" style="margin-left: 10px;">更新邮箱</button>
      </form>
    </div>
    
    <!-- 密码修改表单 -->
    <div class="password-form">
      <h2>修改密码</h2>
      <form @submit.prevent="changePassword">
        <div class="form-item">
          <label for="oldPassword">当前密码</label>
          <input 
            type="password" 
            id="oldPassword" 
            v-model="passwordInfo.oldPassword" 
            placeholder="请输入当前密码"
          >
        </div>
        
        <div class="form-item">
          <label for="newPassword">新密码</label>
          <input 
            type="password" 
            id="newPassword" 
            v-model="passwordInfo.newPassword" 
            placeholder="请输入新密码"
          >
        </div>
        
        <div class="form-item">
          <label for="confirmPassword">确认新密码</label>
          <input 
            type="password" 
            id="confirmPassword" 
            v-model="passwordInfo.confirmPassword" 
            placeholder="请确认新密码"
          >
        </div>
        
        <button type="submit" class="submit-button" :disabled="isPasswordSubmitting">修改密码</button>
      </form>
    </div>
  </div>
</template>

<script>
// 导入配置的axios实例
import service from '../axios.config';

export default {
  name: 'ProfileView',
  data() {
    return {
      // 头像相关数据
      previewUrl: '',
      defaultAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      isDragging: false,
      dragStartX: 0,
      dragStartY: 0,
      imagePosition: { x: 0, y: 0 },
      originalImagePosition: { x: 0, y: 0 },
      imageSize: { width: 0, height: 0 },
      avatarFile: null,
      isUploading: false,
      
      // 用户信息数据
      userInfo: {
        username: '',
        email: ''
      },
      isSubmitting: false,
      
      // 密码修改数据
      passwordInfo: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      isPasswordSubmitting: false
    }
  },
  mounted() {
    this.initDragParams();
    this.loadUserInfo(); // 加载用户信息
  },
  computed: {
    getDragStyle() {
      return {
        transform: `translate(${this.imagePosition.x}px, ${this.imagePosition.y}px)`
      }
    }
  },
  methods: {
    // 返回主页
    goToHome() {
      this.$router.push('/home')
    },
    
    // 加载用户信息
    loadUserInfo() {
      // 模拟从本地存储获取用户信息
      const userData = localStorage.getItem('userInfo');
      if (userData) {
        try {
          const user = JSON.parse(userData);
          this.userInfo.username = user.username || '';
          this.userInfo.email = user.email || '';
          if (user.avatarUrl) {
            this.previewUrl = user.avatarUrl;
          }
        } catch (e) {
          console.error('解析用户信息失败', e);
        }
      }
    },
    
    // 头像上传相关方法
    triggerAvatarUpload() {
      this.$refs.fileInput.click()
    },
    
    handleAvatarChange(e) {
      const file = e.target.files[0]
      if (!file) return
      
      if (!file.type.match('image.*')) {
        this.showMessage('请选择图片文件', 'error')
        return
      }
      
      this.avatarFile = file;
      const reader = new FileReader()
      reader.onload = (event) => {
        this.previewUrl = event.target.result
        this.initDragParams()
      }
      reader.readAsDataURL(file)
    },
    
    // 上传头像到服务器
    async uploadAvatar() {
      if (!this.avatarFile) {
        this.showMessage('请先选择头像图片', 'warning');
        return;
      }
      
      try {
        this.isUploading = true;
        
        // 创建FormData对象
        const formData = new FormData();
        formData.append('avatar', this.avatarFile);
        formData.append('x', this.imagePosition.x);
        formData.append('y', this.imagePosition.y);
        
        // 模拟上传头像到服务器
        // 在实际应用中，应该发送请求到后端API
        // const response = await axios.post('/api/user/avatar', formData, {
        //   headers: {
        //     'Content-Type': 'multipart/form-data'
        //   }
        // });
        
        // 模拟延迟
        await new Promise(resolve => setTimeout(resolve, 1500));
        
        // 假设上传成功，更新本地存储
        let userData = localStorage.getItem('userInfo');
        if (userData) {
          userData = JSON.parse(userData);
        } else {
          userData = {};
        }
        
        // 使用当前预览URL作为头像URL（实际应该用服务器返回的URL）
        userData.avatarUrl = this.previewUrl;
        localStorage.setItem('userInfo', JSON.stringify(userData));
        
        this.showMessage('头像上传成功', 'success');
        this.avatarFile = null;
      } catch (error) {
        console.error('头像上传失败', error);
        this.showMessage('头像上传失败，请重试', 'error');
      } finally {
        this.isUploading = false;
      }
    },
    
    // 头像拖拽相关方法
    initDragParams() {
      this.imagePosition = { x: 0, y: 0 }
    },
    
    startDrag(e) {
      if (!this.previewUrl) return
      this.isDragging = true
      this.dragStartX = e.clientX - this.imagePosition.x
      this.dragStartY = e.clientY - this.imagePosition.y
      this.originalImagePosition = { ...this.imagePosition }
    },
    
    startDragTouch(e) {
      if (!this.previewUrl) return
      this.isDragging = true
      const touch = e.touches[0]
      this.dragStartX = touch.clientX - this.imagePosition.x
      this.dragStartY = touch.clientY - this.imagePosition.y
      this.originalImagePosition = { ...this.imagePosition }
    },
    
    onDrag(e) {
      if (!this.isDragging) return
      this.imagePosition.x = e.clientX - this.dragStartX
      this.imagePosition.y = e.clientY - this.dragStartY
      this.updateImagePosition()
    },
    
    onDragTouch(e) {
      if (!this.isDragging) return
      const touch = e.touches[0]
      this.imagePosition.x = touch.clientX - this.dragStartX
      this.imagePosition.y = touch.clientY - this.dragStartY
      this.updateImagePosition()
    },
    
    stopDrag() {
      this.isDragging = false
    },
    
    updateImagePosition() {
      // 可以在这里添加边界限制逻辑
    },
    
    // 更新用户信息
    async updateUserInfo() {
      // 表单验证
      if (!this.userInfo.username.trim()) {
        this.showMessage('用户名不能为空', 'warning');
        return;
      }
      
      try {
        this.isSubmitting = true;
        
        // 调用后端API更新用户名
        // 成功时会进入then块，失败时会被拦截器捕获并抛出错误
        await service.post('/user/update-username', { username: this.userInfo.username });
        
        // 如果执行到这里，说明请求成功
        // 更新本地存储
        let userData = localStorage.getItem('userInfo');
        if (userData) {
          userData = JSON.parse(userData);
        } else {
          userData = {};
        }
        
        userData.username = this.userInfo.username;
        localStorage.setItem('userInfo', JSON.stringify(userData));
        
        this.showMessage('用户名更新成功', 'success');
      } catch (error) {
        console.error('更新用户信息失败', error);
        // 错误信息优先使用后端返回的msg，否则使用默认消息
        this.showMessage(error.response?.data?.msg || '用户名更新失败', 'error');
      } finally {
        this.isSubmitting = false;
      }
    },
    
    // 更新邮箱
    async updateEmail() {
      // 表单验证
      if (!this.userInfo.email.trim()) {
        this.showMessage('邮箱不能为空', 'warning');
        return;
      }
      
      // 简单的邮箱格式验证
      if (!this.userInfo.email.match(/^[^\s@]+@[^\s@]+\.[^\s@]+$/)) {
        this.showMessage('请输入有效的邮箱地址', 'warning');
        return;
      }
      
      try {
        this.isSubmitting = true;
        
        // 调用后端API更新邮箱
        await service.post('/user/update-email', { email: this.userInfo.email });
        
        // 如果执行到这里，说明请求成功
        // 更新本地存储
        let userData = localStorage.getItem('userInfo');
        if (userData) {
          userData = JSON.parse(userData);
        } else {
          userData = {};
        }
        
        userData.email = this.userInfo.email;
        localStorage.setItem('userInfo', JSON.stringify(userData));
        
        this.showMessage('邮箱更新成功', 'success');
      } catch (error) {
        console.error('更新邮箱失败', error);
        // 错误信息优先使用后端返回的msg，否则使用默认消息
        this.showMessage(error.response?.data?.msg || '邮箱更新失败', 'error');
      } finally {
        this.isSubmitting = false;
      }
    },
    
    // 修改密码
    async changePassword() {
      // 表单验证
      if (!this.passwordInfo.oldPassword || !this.passwordInfo.newPassword) {
        this.showMessage('请输入密码', 'warning');
        return;
      }
      
      if (this.passwordInfo.newPassword !== this.passwordInfo.confirmPassword) {
        this.showMessage('两次输入的新密码不一致', 'warning');
        return;
      }
      
      try {
        this.isPasswordSubmitting = true;
        
        // 调用后端API修改密码
        // 成功时会进入then块，失败时会被拦截器捕获并抛出错误
        await service.post('/user/update-password', {
          oldPassword: this.passwordInfo.oldPassword,
          newPassword: this.passwordInfo.newPassword
        });
        
        // 如果执行到这里，说明请求成功
        this.showMessage('密码修改成功', 'success');
        
        // 清空密码表单
        this.passwordInfo = {
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        };
      } catch (error) {
        console.error('修改密码失败', error);
        // 错误信息优先使用后端返回的msg，否则使用默认消息
        this.showMessage(error.response?.data?.msg || '修改密码失败，请检查原密码是否正确', 'error');
      } finally {
        this.isPasswordSubmitting = false;
      }
    },
    
    // 消息提示
    showMessage(message, type = 'info') {
      // 简单的消息提示
      console.log(`${type}: ${message}`);
      
      // 模拟UI库的消息提示
      alert(message);
      
      // 如果集成了UI库，可以使用其消息组件
      if (this.$message) {
        this.$message[type](message);
      }
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.back-button {
  background-color: #1890ff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-bottom: 20px;
}

.back-button:hover {
  background-color: #40a9ff;
}

h1 {
  margin-bottom: 30px;
  color: #333;
}

h2 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #333;
  font-size: 18px;
}

/* 头像区域样式 */
.avatar-section {
  text-align: center;
  margin-bottom: 40px;
}

.avatar-preview {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  background-size: cover;
  background-position: center;
  cursor: move;
  margin: 0 auto 20px;
  position: relative;
  border: 3px solid #d9d9d9;
  transition: border-color 0.3s;
}

.avatar-preview:hover {
  border-color: #1890ff;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 50%;
  font-size: 12px;
  padding: 10px;
  box-sizing: border-box;
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.upload-button {
  background-color: #52c41a;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-right: 10px;
}

.upload-button:hover {
  background-color: #73d13d;
}

.save-avatar-button {
  background-color: #1890ff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.save-avatar-button:hover {
  background-color: #40a9ff;
}

.loading-text {
  margin-left: 10px;
  color: #1890ff;
  font-size: 14px;
}

/* 表单区域样式 */
.info-form, .password-form {
  background-color: #f5f5f5;
  padding: 20px;
  border-radius: 6px;
  margin-bottom: 30px;
}

.form-item {
  margin-bottom: 16px;
}

label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

input[type="text"], input[type="email"], input[type="password"] {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

input[type="text"]:focus, input[type="email"]:focus, input[type="password"]:focus {
  border-color: #40a9ff;
  outline: none;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.submit-button {
  background-color: #1890ff;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.submit-button:hover {
  background-color: #40a9ff;
}

.submit-button:disabled {
  background-color: #d9d9d9;
  cursor: not-allowed;
}
</style>