import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/announcement',
    name: 'Announcement',
    component: () => import('@/views/common/Announcement.vue'),
    meta: { title: '校园快讯' }
  },
  {
    path: '/exchange',
    name: 'Exchange',
    component: () => import('@/views/exchange/Exchange.vue'),
  },
  {
    path: '/faq',
    name: 'FAQ',
    component: () => import('@/views/common/FAQ.vue'),
    meta: { title: '常见问题' }
  },
  {
    path: '/shopping',
    name: 'shopping',
    component: () => import('@/views/common/Home.vue'),
    meta: { title: '购物首页' }
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/common/HomeBACK.vue'),
    meta: { requiresAuth: true },
    children: [
      // 添加默认子路由指向首页
      {
        path: '',
        name: 'HomeDefault',
        component: () => import('@/views/profile/workbench.vue'),
        meta: { title: '首页' }
      },
      // 工作台路由
      {
        path: 'workbench',
        name: 'Workbench',
        component: () => import('@/views/profile/Workbench.vue'),
        meta: { 
          title: '工作台',
          requiresAuth: true
        }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Index.vue'),
        meta: { 
          title: '个人中心',
          requiresAuth: true
        }
      },
      // 商品管理相关路由
      {
        path: 'goods/list',
        name: 'GoodsList',
        component: () => import('@/views/goods/List.vue'),
        meta: {
          title: '我的发布',
          requiresAuth: true
        }
      },
      {
        path: 'goods/publish',
        name: 'GoodsPublish',
        component: () => import('@/views/goods/Publish.vue'),
        meta: {
          title: '发布商品',
          requiresAuth: true
        }
      },
      {
        path: 'goods/edit/:id',
        name: 'GoodsEdit',
        component: () => import('@/views/goods/Edit.vue'),
        meta: {
          title: '编辑商品',
          requiresAuth: true
        }
      },
      // 订单路由
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('@/views/goods/OrderList.vue'),
        meta: { 
          title: '订单管理',
          requiresAuth: true 
        }
      }
    ]
  },
  // 商品详情页
  {
    path: '/detail/:id',
    name: 'GoodsDetail',
    component: () => import('@/views/goods/Detail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/views/common/Market.vue'),
    meta: { title: '二手市场' }
  }
  // 添加AI聊天窗口路由
  ,
  {
    path: '/chat',
    name: 'ChatWindow',
    component: () => import('@/components/ChatWindow.vue'),
    meta: { title: 'AI助手' }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const isAuthenticated = localStorage.getItem('token')
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const guestOnly = to.matched.some(record => record.meta.guestOnly)

  if (requiresAuth && !isAuthenticated) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
  } else if (guestOnly && isAuthenticated) {
    next('/home')
  } else {
    next()
  }
})

export default router