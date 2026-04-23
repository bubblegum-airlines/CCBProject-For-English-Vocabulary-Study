import axios from 'axios'

// 创建axios实例
const service = axios.create({
  baseURL: '/api', // 添加/api前缀，用于代理到后端服务
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      // 设置请求头
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    console.error('request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    // 统一处理响应
    if (response.status === 200) {
      // 处理后端返回的格式，支持code为0或200的成功情况
      if (res.code === 0 || res.code === 200) {
        // 成功响应，返回完整的响应对象
        return response
      } else {
        // 处理错误情况
        if (res.code === 401) {
          // 未授权，跳转到登录页
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          localStorage.removeItem('adminInfo')
          localStorage.removeItem('adminLoggedIn')
          // 根据需要跳转到普通登录或管理员登录
          window.location.href = '/login'
        }
        const error = new Error(res.message || '操作失败')
        error.response = response
        return Promise.reject(error)
      }
    }
    return response
  },
  error => {
    // 处理错误
    console.error('Response error:', error)
    if (error.response && error.response.status === 401) {
      // 未授权，跳转到登录页
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('adminInfo')
      localStorage.removeItem('adminLoggedIn')
      window.location.href = '/login'
    }
    // 保留原始错误信息，便于组件中处理
    return Promise.reject(error)
  }
)

export default service