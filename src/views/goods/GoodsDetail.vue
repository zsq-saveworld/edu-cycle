<template>
    <div class="goods-detail-container">
      <!-- 返回按钮 -->
      <el-button 
        type="text" 
        class="back-btn" 
        @click="$router.go(-1)"
      >
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
  
      <!-- 商品主体内容 -->
      <el-card class="goods-card">
        <div class="goods-content">
          <!-- 图片展示区 -->
          <div class="image-section">
            <el-carousel 
              v-if="goods.images && goods.images.length > 0"
              indicator-position="outside"
              height="500px"
            >
              <el-carousel-item 
                v-for="(img, index) in goods.images" 
                :key="index"
              >
                <img 
                  :src="getImageUrl(img)" 
                  class="carousel-image"
                  alt="商品图片"
                />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="no-image">
              <el-image :src="defaultGoodsImage" class="default-image" />
            </div>
          </div>
  
          <!-- 商品信息区 -->
          <div class="info-section">
            <!-- 商品标题 -->
            <h1 class="goods-title">{{ goods.description }}</h1>
            
            <!-- 价格区域 -->
            <div class="price-section">
              <div class="current-price">
                <span class="price-label">当前价格</span>
                <span class="price-amount">¥{{ formatPrice(goods.discountPrice || goods.price) }}</span>
                <el-tag 
                  v-if="goods.discountPrice"
                  type="danger" 
                  effect="dark" 
                  class="discount-tag"
                >
                  {{ calculateDiscount(goods.price, goods.discountPrice) }}折
                </el-tag>
              </div>
              <del v-if="goods.discountPrice" class="original-price">
                ¥{{ formatPrice(goods.price) }}
              </del>
            </div>
  
            <!-- 商品元信息 -->
            <div class="meta-info">
              <div class="meta-item">
                <el-icon><Collection /></el-icon>
                <span>分类：{{ categoryMap[goods.category] || '其他' }}</span>
              </div>
              <div class="meta-item">
                <el-icon><Odometer /></el-icon>
                <span>成色：{{ conditionMap[goods.condition] || '未知' }}</span>
              </div>
              <div class="meta-item">
                <el-icon><View /></el-icon>
                <span>浏览：{{ goods.viewCount || 0 }} 次</span>
              </div>
              <div class="meta-item">
                <el-icon><Clock /></el-icon>
                <span>发布于：{{ formatTime(goods.createdAt) }}</span>
              </div>
            </div>
  
            <!-- 操作按钮 -->
            <div class="action-btns">
              <el-button 
                type="primary" 
                size="large" 
                class="contact-btn"
                @click="handleContact"
              >
                <el-icon><ChatDotRound /></el-icon>
                联系卖家
              </el-button>
              <el-button 
                v-if="isOwner"
                type="warning" 
                size="large"
                @click="handleEdit"
              >
                <el-icon><Edit /></el-icon>
                编辑商品
              </el-button>
              <el-button 
                v-if="isOwner && goods.status === 'ON_SALE'"
                type="danger" 
                size="large"
                @click="handleSold"
              >
                <el-icon><Remove /></el-icon>
                下架商品
              </el-button>
            </div>
  
            <!-- 卖家信息 -->
            <div class="seller-info">
              <div class="seller-header">
                <el-avatar 
                  :size="60" 
                  :src="sellerInfo.avatar || defaultAvatar"
                  class="seller-avatar"
                />
                <div class="seller-meta">
                  <h3 class="seller-name">{{ sellerInfo.nickname || sellerInfo.username }}</h3>
                  <el-rate
                    v-model="sellerRating"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value} 分"
                  />
                </div>
              </div>
              <div class="seller-stats">
                <div class="stat-item">
                  <span class="stat-value">98%</span>
                  <span class="stat-label">好评率</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">30天</span>
                  <span class="stat-label">平均发货</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">128</span>
                  <span class="stat-label">成交数</span>
                </div>
              </div>
            </div>
          </div>
        </div>
  
        <!-- 商品描述 -->
        <div class="description-section">
          <h2 class="section-title">商品详情描述</h2>
          <div class="description-content">
            <pre>{{ goods.description }}</pre>
          </div>
        </div>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import axios from '@/utils/axios'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import dayjs from 'dayjs'
  import {
    ArrowLeft,
    Collection,
    Odometer,
    View,
    Clock,
    ChatDotRound,
    Edit,
    Remove
  } from '@element-plus/icons-vue'
  
  const route = useRoute()
  const router = useRouter()
  
  // 常量定义
  const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  const defaultGoodsImage = '/default-goods.png'
  
  // 响应式数据
  const goods = ref({
    goodsId: null,
    description: '',
    price: 0,
    discountPrice: null,
    category: '',
    condition: '',
    viewCount: 0,
    createdAt: '',
    images: [],
    userId: null
  })
  const sellerInfo = ref({})
  const sellerRating = ref(4.8)
  const loading = ref(true)
  
  // 分类映射
  const categoryMap = {
    digital: '数码产品',
    book_toy: '书籍潮玩',
    beauty: '个护美妆',
    clothing: '服饰潮鞋',
    others: '其他'
  }
  
  // 成色映射
  const conditionMap = {
    new: '全新',
    like_new: '几乎全新',
    lightly_used: '轻微使用痕迹',
    used: '明显使用痕迹'
  }
  
  // 计算属性
  const isOwner = computed(() => {
    return sellerInfo.value.userId === goods.value.userId
  })
  
  // 方法定义
  const getImageUrl = (path) => {
    if (path.startsWith('http')) return path
    return `http://localhost:8081${path}`
  }
  
  const formatPrice = (price) => {
    return Number(price || 0).toFixed(2)
  }
  
  const calculateDiscount = (original, discount) => {
    return Math.round((discount / original) * 100) / 10
  }
  
  const formatTime = (time) => {
    return dayjs(time).format('YYYY-MM-DD HH:mm')
  }
  
  const fetchGoodsDetail = async () => {
    try {
      loading.value = true
      const response = await axios.get(`/api/goods/${route.params.id}`)
      goods.value = response.data || response
      await fetchSellerInfo()
    } catch (error) {
      ElMessage.error('获取商品详情失败')
      console.error(error)
    } finally {
      loading.value = false
    }
  }
  
  const fetchSellerInfo = async () => {
    try {
      const response = await axios.get(`/api/user/${goods.value.userId}`)
      sellerInfo.value = response.data || response
    } catch (error) {
      console.error('获取卖家信息失败:', error)
    }
  }
  
  const handleContact = () => {
    // 联系卖家逻辑
  }
  
  const handleEdit = () => {
    router.push(`/home/goods/edit/${goods.value.goodsId}`)
  }
  
  const handleSold = async () => {
    try {
      await ElMessageBox.confirm('确定要下架该商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await axios.put(`/api/goods/status/${goods.value.goodsId}`, { status: 'SOLD' })
      ElMessage.success('商品已下架')
      router.go(-1)
    } catch (error) {
      if (error !== 'cancel') {
        ElMessage.error('操作失败')
      }
    }
  }
  
  onMounted(() => {
    fetchGoodsDetail()
  })
  </script>
  
  <style scoped>
  .goods-detail-container {
    max-width: 1200px;
    margin: 20px auto;
    padding: 20px;
  }
  
  .back-btn {
    margin-bottom: 20px;
    font-size: 16px;
  }
  
  .goods-card {
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
  
  .goods-content {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 40px;
    padding: 20px;
  }
  
  .image-section {
    border-right: 1px solid #eee;
    padding-right: 40px;
  }
  
  .carousel-image {
    width: 100%;
    height: 500px;
    object-fit: contain;
  }
  
  .no-image {
    height: 500px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 8px;
  }
  
  .default-image {
    width: 60%;
    opacity: 0.6;
  }
  
  .info-section {
    padding-left: 20px;
  }
  
  .goods-title {
    font-size: 24px;
    margin: 0 0 20px;
    color: #303133;
  }
  
  .price-section {
    margin-bottom: 30px;
  }
  
  .current-price {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 10px;
  }
  
  .price-label {
    font-size: 14px;
    color: #909399;
  }
  
  .price-amount {
    font-size: 32px;
    color: #f56c6c;
    font-weight: 600;
  }
  
  .discount-tag {
    font-size: 16px;
    height: 32px;
    line-height: 30px;
  }
  
  .original-price {
    font-size: 16px;
    color: #909399;
  }
  
  .meta-info {
    margin: 25px 0;
    padding: 20px;
    background: #f8f9fa;
    border-radius: 8px;
  }
  
  .meta-item {
    display: flex;
    align-items: center;
    gap: 10px;
    margin: 12px 0;
    color: #606266;
  }
  
  .meta-item i {
    font-size: 18px;
    color: #409eff;
  }
  
  .action-btns {
    margin: 30px 0;
    display: flex;
    gap: 15px;
  }
  
  .contact-btn {
    flex: 1;
    padding: 20px;
    font-size: 16px;
  }
  
  .seller-info {
    border-top: 1px solid #eee;
    padding-top: 25px;
  }
  
  .seller-header {
    display: flex;
    align-items: center;
    gap: 15px;
  }
  
  .seller-avatar {
    border: 2px solid #409eff;
  }
  
  .seller-meta {
    flex: 1;
  }
  
  .seller-name {
    margin: 0 0 8px;
  }
  
  .seller-stats {
    display: flex;
    justify-content: space-around;
    margin-top: 20px;
  }
  
  .stat-item {
    text-align: center;
  }
  
  .stat-value {
    display: block;
    font-size: 18px;
    font-weight: 600;
    color: #409eff;
  }
  
  .stat-label {
    font-size: 12px;
    color: #909399;
  }
  
  .description-section {
    margin-top: 40px;
    padding: 20px;
  }
  
  .section-title {
    font-size: 20px;
    color: #303133;
    border-bottom: 2px solid #409eff;
    padding-bottom: 10px;
  }
  
  .description-content {
    margin-top: 20px;
    line-height: 1.8;
    color: #606266;
    white-space: pre-wrap;
  }
  
  @media (max-width: 768px) {
    .goods-content {
      grid-template-columns: 1fr;
    }
    
    .image-section {
      border-right: none;
      padding-right: 0;
    }
  }
  </style>