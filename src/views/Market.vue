<template>
  <div class="market-container">
    <!-- 头部导航区域 -->
    <header class="app-header">
      <div class="header-container">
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
        
        <div class="header-right">
          <el-button 
            type="text" 
            class="publish-btn"
            @click="handlePublish"
          >
            <el-icon><Plus /></el-icon>
            <span>发布</span>
          </el-button>
          
          <template v-if="isLoggedIn">
            <el-dropdown>
              <span class="user-name">
                <el-avatar 
                  :size="32" 
                  :src="userInfo.avatar ? getFullImageUrl(userInfo.avatar) : defaultAvatar"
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
          
          <div v-else class="login-area">
            <el-button type="text" class="login-btn" @click="handleLogin">登录</el-button>
            <span class="divider">|</span>
            <el-button type="text" class="register-btn" @click="handleRegister">注册</el-button>
          </div>
        </div>
      </div>
    </header>

    <!-- 市场内容区域 -->
    <div class="market-content">
      <div class="filter-section">
        <el-tabs v-model="activeCategory" @tab-change="fetchGoods">
          <el-tab-pane label="全部" name="all"></el-tab-pane>
          <el-tab-pane label="数码产品" name="digital"></el-tab-pane>
          <el-tab-pane label="个护美妆" name="beauty"></el-tab-pane>
          <el-tab-pane label="书籍潮玩" name="book_toy"></el-tab-pane>
          <el-tab-pane label="服饰潮鞋" name="clothing"></el-tab-pane>
          <el-tab-pane label="其他" name="others"></el-tab-pane>
        </el-tabs>
      </div>
      
      <div class="goods-list">
        <div v-loading="loading" class="goods-grid">
          <div 
            v-for="(item, index) in goodsList" 
            :key="item.goodsId || index" 
            class="goods-item"
            @click="goToDetail(item.goodsId)"
          >
            <div class="image-container">
              <img 
                :src="getGoodsImageUrl(item)" 
                class="goods-image"
                @error="handleImageError($event, index)"
                loading="lazy"
              />
              <div class="status-tag">
                <el-tag type="success" size="small">出售中</el-tag>
              </div>
            </div>
            
            <div class="goods-info">
              <div class="price-section">
                <span class="current-price">¥{{ formatPrice(item.discountPrice || item.price) }}</span>
                <del v-if="item.discountPrice" class="original-price">¥{{ formatPrice(item.price) }}</del>
              </div>
              <div class="description">{{ item.description || '暂无描述' }}</div>
              <div class="meta-info">
                <span>浏览 {{ item.viewCount || 0 }}</span>
                <span>成色 {{ item.condition || '未知' }}</span>
                <span>发布于 {{ formatTime(item.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <el-empty 
          v-if="!loading && goodsList.length === 0" 
          description="暂无商品"
          class="empty-tip"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus, Loading } from '@element-plus/icons-vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

// 常量定义
const BASE_URL = 'http://localhost:8081'
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const defaultGoodsImage = '/default-goods.png'

// 响应式数据
const isLoggedIn = ref(false)
const isLoading = ref(true) // 用户信息加载状态
const userInfo = ref({
  username: '',
  nickname: '',
  avatar: ''
})
const goodsList = ref([])
const loading = ref(false)
const activeCategory = ref('all')
const searchQuery = ref('')
const activeIndex = ref('2')
const imageLoadErrors = ref({})

// 计算属性
const displayName = computed(() => {
  if (isLoading.value) return '加载中...'
  return userInfo.value.nickname || userInfo.value.username || '未知用户'
})

// 方法定义
const getFullImageUrl = (path) => {
  if (!path) return defaultAvatar
  if (path.startsWith('http')) return path
  return `${BASE_URL}${path.startsWith('/') ? path : '/' + path}`
}

const getGoodsImageUrl = (item) => {
  if (!item) return defaultGoodsImage
  
  // 优先使用mainImage，其次使用images数组中的第一张
  const imagePath = item.mainImage || (item.images && item.images[0])
  
  if (!imagePath) return defaultGoodsImage
  if (imagePath.startsWith('http')) return imagePath
  return `${BASE_URL}/goods/${imagePath.replace(/^\//, '')}`
}

const handleImageError = (e, index) => {
  console.error(`图片加载失败: ${e.target.src}`)
  imageLoadErrors.value[index] = true
  e.target.src = defaultGoodsImage
}

const formatPrice = (price) => {
  return Number(price || 0).toFixed(2)
}

const formatTime = (timeStr) => {
  try {
    return dayjs(timeStr).isValid() 
      ? dayjs(timeStr).format('YYYY-MM-DD')
      : '未知时间'
  } catch {
    return '未知时间'
  }
}

const fetchUserInfo = async () => {
  try {
    isLoading.value = true
    const token = localStorage.getItem('token')
    if (!token) {
      isLoggedIn.value = false
      isLoading.value = false
      return
    }
    
    const response = await axios.get('/api/user/info')
    // 兼容不同格式的响应数据
    const userData = response.data || response
    
    userInfo.value = {
      username: userData?.username || '未知用户',
      nickname: userData?.nickname || userData?.username || '新用户',
      avatar: userData?.avatar || ''
    }
    
    isLoggedIn.value = true
  } catch (error) {
    console.error('获取用户信息失败:', error)
    isLoggedIn.value = false
    // 清除无效token
    localStorage.removeItem('token')
  } finally {
    isLoading.value = false
  }
}

const fetchGoods = async () => {
  try {
    loading.value = true
    goodsList.value = []
    imageLoadErrors.value = {}

    const params = {
      category: activeCategory.value !== 'all' ? activeCategory.value : undefined,
      keyword: searchQuery.value || undefined
    }

    const response = await axios.get('/api/goods/all', { params })
    
    // 处理不同响应结构
    const rawData = Array.isArray(response) ? response : 
                   Array.isArray(response.data) ? response.data : 
                   []

    goodsList.value = rawData.map((item, index) => ({
      goodsId: item.goodsId || index,
      userId: item.userId || 0,
      category: item.category || 'others',
      description: item.description || '商品描述',
      price: Number(item.price) || 0,
      discountPrice: item.discountPrice ? Number(item.discountPrice) : null,
      condition: item.condition || '未知',
      status: item.status || 'ON_SALE',
      viewCount: item.viewCount || 0,
      createdAt: item.createdAt || new Date().toISOString(),
      mainImage: item.mainImage || (item.images && item.images[0]) || '',
      images: item.images || []
    }))
    
  } catch (error) {
    console.error('获取商品列表失败:', {
      error: error.message,
      config: error.config,
      response: error.response?.data
    })
    ElMessage.error('商品加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchGoods()
}

const goToDetail = (goodsId) => {
  if (!goodsId) return
  router.push(`/detail/${goodsId}`)
}

const handleSelect = (index) => {
  switch(index) {
    case '1': router.push('/'); break
    case '2': router.push('/market'); break
    default: ElMessage.info('功能开发中，敬请期待！')
  }
}

const handlePublish = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/publish')
}

const handleLogin = () => router.push('/login')
const handleRegister = () => router.push('/register')
const goToProfile = () => router.push({ name: 'Profile' })

const logout = () => {
  localStorage.removeItem('token')
  isLoggedIn.value = false
  userInfo.value = { username: '', nickname: '', avatar: '' }
  ElMessage.success('已退出登录')
  router.push('/login')
}

// 生命周期钩子
onMounted(() => {
  fetchUserInfo()
  fetchGoods()
})
</script>

<style scoped>
/* 全局样式 */
.market-container {
  background-color: #f5f5f5;
  min-height: 100vh;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 头部导航样式 */
.app-header {
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  height: 100%;
}

.logo {
  display: flex;
  align-items: center;
  margin-right: 30px;
  cursor: pointer;
}

.logo img {
  height: 36px;
  margin-right: 8px;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  color: #ff5000;
}

.nav-menu {
  border-bottom: none;
  height: 100%;
}

.nav-menu .el-menu-item {
  height: 100%;
  font-size: 16px;
  padding: 0 15px;
  transition: color 0.3s;
}

.nav-menu .el-menu-item:hover {
  color: #ff5000 !important;
}

.header-center {
  flex: 1;
  max-width: 500px;
  margin: 0 20px;
}

.search-input {
  width: 100%;
  transition: all 0.3s;
}

.search-input:hover {
  box-shadow: 0 2px 8px rgba(255, 80, 0, 0.1);
}

.search-input :deep(.el-input-group__append) {
  background-color: #ff5000;
  color: white;
  border-color: #ff5000;
  transition: all 0.3s;
}

.search-input :deep(.el-input-group__append):hover {
  background-color: #ff6b3d;
}

.header-right {
  display: flex;
  align-items: center;
}

.publish-btn {
  margin-right: 20px;
  color: #ff5000;
  font-weight: bold;
  transition: all 0.3s;
}

.publish-btn:hover {
  color: #ff6b3d;
}

.publish-btn span {
  margin-left: 5px;
}

.user-name {
  display: flex;
  align-items: center;
  cursor: pointer;
  margin-left: 15px;
  transition: all 0.3s;
}

.user-name:hover {
  opacity: 0.8;
}

.user-name .name {
  margin-left: 8px;
  font-size: 14px;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.loading-icon {
  animation: rotating 1s linear infinite;
  margin-right: 5px;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.login-area {
  display: flex;
  align-items: center;
}

.divider {
  color: #ddd;
  margin: 0 10px;
}

.login-btn, .register-btn {
  padding: 0 5px;
  color: #666;
  transition: all 0.3s;
}

.login-btn:hover, .register-btn:hover {
  color: #ff5000;
}

/* 市场内容区域 */
.market-content {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.filter-section {
  margin-bottom: 20px;
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filter-section :deep(.el-tabs__nav-wrap) {
  padding: 0 10px;
}

.filter-section :deep(.el-tabs__item) {
  font-size: 15px;
  padding: 0 15px;
}

.filter-section :deep(.el-tabs__item:hover) {
  color: #ff5000;
}

/* 商品列表样式 */
.goods-list {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.goods-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  background: white;
  cursor: pointer;
}

.goods-item:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-3px);
}

.image-container {
  position: relative;
  width: 100%;
  height: 0;
  padding-bottom: 100%;
  background: #f8f9fa;
  overflow: hidden;
}

.goods-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.goods-item:hover .goods-image {
  transform: scale(1.05);
}

.status-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 1;
}

.goods-info {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: 600;
}

.original-price {
  color: #909399;
  font-size: 13px;
}

.description {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  min-height: 42px;
}

.meta-info {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  color: #909399;
  font-size: 12px;
}

.empty-tip {
  padding: 60px 0;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .header-container {
    padding: 0 15px;
  }
  
  .logo-text {
    display: none;
  }
  
  .nav-menu .el-menu-item {
    padding: 0 10px;
    font-size: 14px;
  }
  
  .header-center {
    margin: 0 10px;
  }
}

@media (max-width: 768px) {
  .header-container {
    padding: 0 10px;
  }
  
  .logo {
    margin-right: 15px;
  }
  
  .nav-menu .el-menu-item {
    padding: 0 8px;
    font-size: 13px;
  }
  
  .goods-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 15px;
  }
  
  .goods-info {
    padding: 12px;
  }
  
  .current-price {
    font-size: 16px;
  }
  
  .description {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .header-right {
    display: none;
  }
  
  .header-center {
    margin-right: 0;
  }
  
  .goods-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>