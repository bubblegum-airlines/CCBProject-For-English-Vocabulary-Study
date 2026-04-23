import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/RegisterView.vue')
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/HomeView.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/learn',
    name: 'Learn',
    component: () => import('../views/LearnView.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/review',
    name: 'Review',
    component: () => import('../views/ReviewView.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/libraries',
    name: 'libraries',
    component: () => import('../views/LibrarySelectView.vue')
  },
  {
    path: '/libraries/:id',
    name: 'libraryDetail',
    component: () => import('../views/LibraryDetailView.vue')
  },
  {
    path: '/api-test',
    name: 'ApiTest',
    component: () => import('../views/ApiTestView.vue')
  },
  {
    path: '/wordlist',
    name: 'wordlist',
    component: () => import('../views/WordListView.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('../views/ProfileView.vue'),
    meta: {
      requiresAuth: true
    }
  },
  // 管理员相关路由
  {
    path: '/admin/login',
    name: 'adminLogin',
    component: () => import('../views/admin/AdminLoginView.vue')
  },
  {
    path: '/admin/dashboard',
    name: 'adminDashboard',
    component: () => import('../views/admin/AdminDashboard.vue'),
    meta: {
      requiresAuth: true,
      requiresAdmin: true
    }
  },
  {
    path: '/admin/users',
    name: 'adminUsers',
    component: () => import('../views/admin/AdminUsersView.vue'),
    meta: {
      requiresAuth: true,
      requiresAdmin: true
    }
  },
  {
    path: '/admin/libraries',
    name: 'adminLibraries',
    component: () => import('../views/admin/AdminLibrariesView.vue'),
    meta: {
      requiresAuth: true,
      requiresAdmin: true
    }
  },
  {
    path: '/admin/system',
    name: 'adminSystem',
    component: () => import('../views/admin/AdminSystemView.vue'),
    meta: {
      requiresAuth: true,
      requiresAdmin: true
    }
  },
  {
    path: '/admin/test',
    name: 'adminTest',
    component: () => import('../views/admin/TestAdminView.vue'),
    meta: {
      requiresAuth: true,
      requiresAdmin: true
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 导航守卫
router.beforeEach((to, from, next) => {
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    // 对于管理员页面，检查管理员权限
    if (to.meta.requiresAdmin) {
      // 检查是否是管理员登录状态
      const adminInfo = localStorage.getItem('adminInfo')
      if (!adminInfo) {
        // 未登录管理员则跳转回管理员登录页
        next({ name: 'adminLogin' })
        return
      }
    } else {
      // 普通用户页面检查普通登录状态
      const token = localStorage.getItem('token')
      if (!token) {
        // 未登录则跳转回登录页
        next('/login')
        return
      }
    }
  }
  next()
})

export default router