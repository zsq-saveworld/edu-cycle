import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginPage.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterPage.vue'),
    meta: { guestOnly: true }
  },
  {
    path: '/announcement',
    name: 'Announcement',
    component: () => import('@/views/AnnouncementView.vue'),
    meta: {
      title: '校园快讯'
    }
  },
  {
    path: '/exchange',
    name: 'Exchange',
    component: () => import('@/views/ExchangeMarket.vue'),
  },
  {
    path: '/faq',
    name: 'FAQ',
    component: () => import('@/views/FAQPage.vue'),
    meta: { title: '常见问题' }
  },
  {
    path: '/',
    redirect: '/shopping'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/HomePage.vue'),
    meta: { requiresAuth: true },
    children: [
      // 工作台路由
      {
        path: 'workbench',
        name: 'Workbench',
        component: () => import('@/views/WorkbenchPage.vue'),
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
    component: () => import('@/views/goods/GoodsDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/shopping',
    name: 'shopping',
    component: () => import('@/views/ShoppingPage.vue'),
    meta: { title: '二手市场' }
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/views/Market.vue'),
    meta: { title: '二手市场' }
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