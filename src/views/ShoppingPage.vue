<template>
  <div class="main-container">
    <!-- 头部导航区域 -->
    <header class="app-header">
      <div class="header-container">
        <!-- 左侧logo和导航 -->
        <div class="header-left">
          <div class="logo">
            <img src="@/assets/logo.png" alt="校易淘" />
            <span class="logo-text">校易淘</span>
          </div>
          
          <el-menu
            mode="horizontal"
            :default-active="activeIndex"
            class="nav-menu"
            @select="handleSelect"
          >
            <el-menu-item index="1">首页</el-menu-item>
            <el-menu-item index="2">二手市场</el-menu-item>
            <el-menu-item index="3">校园服务</el-menu-item>
            <el-menu-item index="4">加入我们</el-menu-item>
          </el-menu>
        </div>
        
        <!-- 中间搜索框 -->
        <div class="header-center">
          <el-input
            placeholder="搜索宝贝/用户"
            v-model="searchQuery"
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
        
        <!-- 右侧用户区 -->
        <div class="header-right">
          <!-- 发布按钮 -->
          <el-button 
            type="text" 
            class="publish-btn"
            @click="handlePublish"
          >
            <el-icon><Plus /></el-icon>
            <span>发布</span>
          </el-button>
          
          <!-- 登录状态显示 -->
          <template v-if="isLoggedIn">
            <el-dropdown>
              <span class="user-name">
                <el-avatar 
                  :size="32" 
                  :src="userInfo.avatar ? `http://localhost:8081${userInfo.avatar}` : 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                />
                <span class="name">
                  <el-icon v-if="isLoading" class="loading-icon"><Loading /></el-icon>
                  {{ displayName }}
                </span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goToProfile">个人中心</el-dropdown-item>
                  <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          
          <!-- 未登录状态显示 -->
          <div v-else class="login-area">
            <el-button 
              type="text" 
              class="login-btn"
              @click="handleLogin"
            >
              登录
            </el-button>
            <span class="divider">|</span>
            <el-button 
              type="text" 
              class="register-btn"
              @click="handleRegister"
            >
              注册
            </el-button>
          </div>
        </div>
      </div>
    </header>
    
    <!-- 主体内容区域 -->
    <div class="content-container">
      <!-- 左侧分类导航 -->
      <div class="left-category">
        <!-- 分类标题 -->
        <div class="category-title">商品分类</div>
        <!-- 分类列表 -->
        <ul class="category-list">
          <!-- 循环渲染分类项 -->
          <li 
            v-for="(category, index) in categories" 
            :key="index" 
            class="category-item"
            @click="handleCategoryClick(category)"
          >
            <!-- 分类图标 -->
            <img :src="category.icon" class="category-icon" />
            <!-- 分类名称 -->
            <span>{{ category.name }}</span>
          </li>
        </ul>
      </div>
      
      <!-- 中间轮播图 -->
      <div class="middle-carousel">
        <el-carousel :interval="4000" height="300px">
          <el-carousel-item v-for="(item, index) in carouselItems" :key="index">
            <img :src="item.image" class="carousel-image" />
          </el-carousel-item>
        </el-carousel>
      </div>
      
      <!-- 右侧新闻公告 -->
      <div class="right-news">
        <!-- 新闻标题 -->
        <div class="news-title">校园快讯</div>
        <!-- 新闻列表 -->
        <ul class="news-list">
          <!-- 循环渲染新闻项 -->
          <li 
            v-for="(news, index) in newsList" 
            :key="index" 
            class="news-item"
          >
            <!-- 新闻标题（热销标红） -->
            <span :class="{ 'hot': news.hot }">{{ news.title }}</span>
            <!-- 发布时间 -->
            <span class="news-time">{{ news.time }}</span>
          </li>
        </ul>
      </div>
    </div>

    <!-- 猜你喜欢推荐区域 -->
    <div class="bottom-recommend">
      <div class="recommend-header">
        <img src="@/assets/Love.png" class="love-icon" />
        <div class="recommend-text">
          <div class="recommend-title">猜你喜欢</div>
          <div class="recommend-subtitle">精选商品推荐</div>
        </div>
      </div>
      
       <!-- 商品推荐容器 -->
  <div class="recommend-container">
    <!-- 调试信息（开发时可见） -->
    

    <!-- 商品列表 -->
    <div v-loading="loadingRecommendations" class="goods-grid">
      <div 
        v-for="item in recommendedGoods" 
        :key="item.goodsId" 
        class="goods-item"
      >
        <div class="image-container">
          <!-- 修正图片路径处理方式 -->
          <img 
            :src="getImageUrl(item.mainImage)" 
            class="goods-image"
            @error="handleImageError"
          />
          <div class="status-tag">
            <el-tag type="success" size="small">出售中</el-tag>
          </div>
        </div>
        
        <div class="goods-info">
          <div class="price-section">
            <!-- 确保使用API返回的字段名 -->
            <span class="current-price">¥{{ item.discountPrice || item.price }}</span>
            <del v-if="item.discountPrice" class="original-price">¥{{ item.price }}</del>
          </div>
          <div class="description">{{ item.description }}</div>
          <div class="meta-info">
            <span>浏览 {{ item.viewCount || 0 }}</span>
            <span>发布于 {{ formatTime(item.createdAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态提示 -->
    <el-empty 
      v-if="!loadingRecommendations && recommendedGoods.length === 0" 
      description="暂无推荐商品"
    />
  </div>
    </div>
  </div>
</template>

<script setup>
// 导入Vue相关功能
import { ref, computed, onMounted } from 'vue'
// 导入路由
import { useRouter } from 'vue-router'
// 导入Element Plus图标
import { Search, Plus, Loading } from '@element-plus/icons-vue'
// 导入axios实例
import axios from '@/utils/axios'
// 导入Element Plus消息组件
import { ElMessage } from 'element-plus'
// 导入dayjs用于时间格式化
import dayjs from 'dayjs'

// 商品分类图标导入
import user from '@/assets/user.png'
import bag from '@/assets/Shopping Bag.png'
import book from '@/assets/book.png'
import menu from '@/assets/Menu Square.png'
import photo from '@/assets/photo.png'
import cloth from '@/assets/cloth.png'
import('@/css/shopping.css')
const debug = ref(true); // 调试模式开关
// 后端API基础URL
const BASE_URL = 'http://localhost:8081';
// 获取路由实例
const router = useRouter()

// 当前激活的菜单项
const activeIndex = ref('1')
// 搜索框输入内容
const searchQuery = ref('')

/* 用户状态管理 */
const isLoggedIn = ref(false) // 登录状态标志
const isLoading = ref(true)   // 数据加载状态
const userInfo = ref({        // 用户信息对象
  username: '',
  nickname: '',
  avatar: ''
})

/**
 * 计算显示名称（优先显示昵称，其次用户名，最后显示默认文本）
 */
const displayName = computed(() => {
  if (isLoading.value) return '加载中...'
  return userInfo.value.nickname || userInfo.value.username || '未知用户'
})

/* 首页数据 */
// 左侧分类数据
const categories = ref([
  { 
    name: '数码产品', 
    icon: photo,
    id: 1 
  },
  { 
    name: '个护美妆', 
    icon: bag,
    id: 2 
  },
  { 
    name: '书籍潮玩', 
    icon: book,
    id: 3 
  },
  { 
    name: '服饰潮鞋', 
    icon: cloth,
    id: 4 
  },
  { 
    name: '其他产品', 
    icon: menu,
    id: 5 
  }
])

// 轮播图数据
const carouselItems = ref([
  { 
    image: 'https://img.zcool.cn/community/01e6b75d8a5a4ca801209e1f8b3b8b.jpg@1280w_1l_2o_100sh.jpg',
    title: '新学期二手交易节',
    link: '/activity/new-term'
  },
  { 
    image: 'https://img.zcool.cn/community/01a5e75d8a5a4ca8012187f4b2f5f7.jpg@1280w_1l_2o_100sh.jpg',
    title: '毕业季闲置物品大甩卖',
    link: '/activity/graduation'
  },
  { 
    image: 'https://img.zcool.cn/community/01a5e75d8a5a4ca8012187f4b2f5f7.jpg@1280w_1l_2o_100sh.jpg',
    title: '校园二手交易平台',
    link: '/about'
  }
])

// 右侧新闻数据
const newsList = ref([
  { 
    title: '【热销】服饰产品全场限时9折', 
    time: '03-15', 
    hot: true,
    id: 1 
  },
  { 
    title: '毕业季闲置交易活动开启', 
    time: '03-10',
    id: 2 
  },
  { 
    title: '【公告】平台交易规则更新', 
    time: '03-05',
    id: 3 
  },
  { 
    title: '【推荐】高性价比二手笔记本', 
    time: '03-01', 
    hot: true,
    id: 4 
  },
  { 
    title: '校园二手交易安全指南', 
    time: '02-28',
    id: 5 
  },
  { 
    title: '新学期二手教材回收活动', 
    time: '02-25',
    id: 6 
  }
])

/**
 * 获取用户信息
 */
const fetchUserInfo = async () => {
  try {
    // 先检查本地是否有token
    const token = localStorage.getItem('token')
    if (!token) {
      isLoggedIn.value = false
      isLoading.value = false
      return
    }
    
    // 请求用户信息接口
    const response = await axios.get('/api/user/info')
    // 兼容不同格式的响应数据
    const userData = response
    
    // 更新用户信息（设置默认值）
    userInfo.value = {
      username: userData?.username || '未知用户',
      nickname: userData?.nickname || userData?.username || '新用户',
      avatar: userData?.avatar || '' // 空字符串会使用默认头像
    }
    
    isLoggedIn.value = true
    isLoading.value = false
  } catch (error) {
    console.error('获取用户信息失败:', error)
    isLoggedIn.value = false
    isLoading.value = false
  }
}

/**
 * 菜单选择处理
 * @param {string} index 选中的菜单索引
 */
const handleSelect = (index) => {
  console.log('选中菜单:', index)
  // 根据索引跳转到不同路由
  switch(index) {
    case '1':
      router.push('/')
      break
    case '2':
      router.push('/market')
      break
    case '3':
    case '4':
      ElMessage.info('功能开发中，敬请期待！')
      break
  }
}

/**
 * 搜索处理
 */
 const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  
  // 跳转到市场页面并传递搜索参数
  router.push({ 
    path: '/market', 
    query: { 
      keyword: searchQuery.value 
    }
  })
}
/**
 * 发布按钮处理
 */
const handlePublish = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  console.log('点击发布')
  router.push('/home/goods/publish')
}

/**
 * 分类点击处理
 * @param {Object} category 分类对象
 */
/**
 * 分类点击处理
 * @param {Object} category 分类对象
 */
 const handleCategoryClick = (category) => {
  console.log('点击分类:', category.name)
  // 跳转到市场页面并传递分类参数
  const categoryMap = {
    '数码产品': 'digital',
    '个护美妆': 'beauty',
    '书籍潮玩': 'book_toy',
    '服饰潮鞋': 'clothing',
    '其他产品': 'others'
  }
  
  router.push({ 
    path: '/market', 
    query: { 
      category: categoryMap[category.name] || 'all'
    }
  })
}



/**
 * 登录跳转
 */
const handleLogin = () => {
  router.push('/login')
}

/**
 * 注册跳转
 */
const handleRegister = () => {
  router.push('/register')
}

/**
 * 跳转到个人中心
 */
const goToProfile = () => {
  router.push({ name: 'Profile' }) // 命名路由
}

/**
 * 退出登录
 */
const logout = () => {
  localStorage.removeItem('token')  // 清除token
  isLoggedIn.value = false         // 更新登录状态
  userInfo.value = {               // 清空用户信息
    username: '',
    nickname: '',
    avatar: ''
  }
  ElMessage.success('已退出登录')  // 提示信息
  router.push('/login')            // 跳转到登录页
}

/**
 * 图片加载失败处理
 * @param {Event} e 错误事件对象
 */
const handleImageError = (e) => {
  e.target.src = '/default-goods.png'
}

/**
 * 格式化时间显示
 * @param {string} timeStr 时间字符串
 * @returns {string} 格式化后的时间
 */
const formatTime = (timeStr) => {
  try {
    return dayjs(timeStr).isValid() 
      ? dayjs(timeStr).format('YYYY-MM-DD')
      : '未知时间'
  } catch {
    return '未知时间'
  }
}

// 商品数据
const recommendedGoods = ref([])
const loadingRecommendations = ref(false)

/**
 * 获取完整的图片URL
 * @param {string} imgPath 图片路径
 */
const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-goods.png';
  
  // 情况1：已经是完整URL
  if (imgPath.startsWith('http')) return imgPath;
  
  return `${BASE_URL}/goods/${imgPath.replace(/^\//, '')}`;
}

/**
 * 获取随机推荐商品（关键修正）
 */
 const fetchRandomGoods = async () => {
  try {
    loadingRecommendations.value = true;
    
    // 方案1：先尝试直接获取数据
    const { data } = await axios.get('/api/goods/random', {
      params: { count: 5 },
      transformResponse: [function (data) {
        console.log('原始响应数据:', data) // 打印最原始响应
        return JSON.parse(data) // 确保不丢失原始结构
      }]
    });

    // 处理多层嵌套情况（根据实际API结构调整）
    const goodsData = data.data || data;
    
    if (!Array.isArray(goodsData)) {
      throw new Error(`数据格式错误，获取到: ${typeof goodsData}`);
    }

    // 转换数据格式
    recommendedGoods.value = goodsData.map(item => ({
      ...item,
      mainImage: getImageUrl(item.mainImage),
      // 确保所有模板使用的字段都存在
      discountPrice: item.discountPrice ?? item.price,
      price: item.price,
      description: item.description || '无描述'
    }));

  } catch (error) {
    console.error('完整错误:', {
      config: error.config,
      response: error.response?.data
    });
    
    // 方案2：降级使用fetch API
    try {
      const fallbackResponse = await fetch(`${BASE_URL}/api/goods/random?count=5`);
      const fallbackData = await fallbackResponse.json();
      recommendedGoods.value = Array.isArray(fallbackData) ? fallbackData : [];
    } catch (fallbackError) {
      recommendedGoods.value = [];
      ElMessage.error('商品加载失败，请刷新重试');
    }
    
  } finally {
    loadingRecommendations.value = false;
  }
}

// 组件挂载时获取数据
onMounted(() => {
  fetchUserInfo()
  fetchRandomGoods()
})
</script>

<style scoped src="@/css/shopping.css"></style>