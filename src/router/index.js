import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginPage.vue'),
    meta: { guestOnly: true } // 添加此meta用于已登录用户访问控制
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterPage.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/HomePage.vue'),
    meta: { requiresAuth: true } // 需要登录
  },
  // {
  //   path: '/home/workbench',
  //   name: 'Workbench',
  //   component: () => import('@/views/workbench/Index.vue'),
  //   meta: { 
  //     title: '工作台',
  //     icon: 'Monitor'
  //   }
  // }
  
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 增强路由守卫逻辑
router.beforeEach((to, from, next) => {
  const isAuthenticated = localStorage.getItem('token')
  
  // 已登录用户访问guest页面时重定向到主页
  if (to.meta.guestOnly && isAuthenticated) {
    next('/home')
    return
  }
  
  // 需要登录但未认证
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
    return
  }
  
  next()
})

export default router