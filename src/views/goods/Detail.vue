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
        <PurchaseDialog ref="purchaseDialogRef" @success="onPurchaseSuccess" />
        
        <!-- 商品信息区 -->
        <div class="info-section">
          <!-- 商品标题 -->
          <h1 class="goods-title">{{ goods.description }}</h1>
          
          <!-- 价格区域 -->
          <div class="price-section">
            <div class="current-price">
              <span class="price-label">当前价格</span>
              <span 
                class="price-amount"
                :class="{ 'free-price': isFree }"
              >
                {{ isFree ? '免费置换' : `¥${formatPrice(displayPrice)}` }}
              </span>
              <el-tag 
                v-if="showDiscountTag"
                type="danger" 
                effect="dark" 
                class="discount-tag"
              >
                {{ discountRate }}折
              </el-tag>
              <el-tag 
                v-else-if="isFree"
                type="success" 
                effect="dark" 
                class="exchange-tag"
              >
                置换
              </el-tag>
            </div>
            <del v-if="showOriginalPrice" class="original-price">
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
            <div class="meta-item">
              <el-icon><User /></el-icon>
              <span>状态：{{ statusMap[goods.status] || '未知' }}</span>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="action-btns">
            <el-button 
              type="primary" 
              size="large" 
              class="purchase-btn"
              @click="handlePurchase"
              :disabled="!canPurchase"
            >
              <el-icon><ShoppingCart /></el-icon>
              {{ purchaseBtnText }}
            </el-button>
          </div>

          <!-- 卖家信息 -->
          <div class="seller-info">
            <div class="seller-header">
              <el-avatar 
                :size="60" 
                :src="sellerInfo.avatar"
                class="seller-avatar"
              />
              <div class="seller-meta">
                <h3 class="seller-name">{{ sellerInfo.nickname || sellerInfo.username }}</h3>
                <el-rate
                  v-model="sellerInfo.rating"
                  disabled
                  show-score
                  text-color="#ff9900"
                  score-template="{value} 分"
                />
              </div>
            </div>
            <div class="seller-stats">
              <div class="stat-item">
                <span class="stat-value">{{ sellerInfo.positiveFeedbackRate || 100 }}%</span>
                <span class="stat-label">好评率</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ sellerInfo.avgShippingDays || 3 }}天</span>
                <span class="stat-label">平均发货</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ sellerInfo.completedOrders || 0 }}</span>
                <span class="stat-label">成交数</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  ArrowLeft,
  Collection,
  Odometer,
  View,
  Clock,
  ShoppingCart,
  User
} from '@element-plus/icons-vue'
import PurchaseDialog from '@/components/PurchaseDialog.vue'
import config from '@/config'

const purchaseDialogRef = ref()
const route = useRoute()
const router = useRouter()

// 常量定义
const defaultAvatar = '@/assets/user.png'

// 响应式数据
const currentUserId = ref(null)
const goods = ref({
  goodsId: null,
  description: '',
  price: 0,
  discountPrice: null,
  category: '',
  condition: '',
  status: '',
  viewCount: 0,
  createdAt: '',
  images: [],
  userId: null
})
const sellerInfo = ref({
  avatar: defaultAvatar,
  nickname: '',
  username: '',
  userId: null,
  // 新增字段
  avgShippingDays: 3,
  rating: 5.0,
  completedOrders: 0,
  positiveFeedbackRate: 100.00
})
const loading = ref(true)

// 映射表
const categoryMap = {
  digital: '数码产品',
  book_toy: '书籍潮玩',
  beauty: '个护美妆',
  clothing: '服饰潮鞋',
  others: '其他'
}

const conditionMap = {
  new: '全新',
  like_new: '几乎全新',
  lightly_used: '轻微使用痕迹',
  used: '明显使用痕迹'
}

const statusMap = {
  ON_SALE: '出售中',
  TRADING: '交易中',
  SOLD: '已售出',
  OFF_SHELF: '已下架'
}

// 计算属性
const displayPrice = computed(() => {
  return goods.value.hasOwnProperty('discountPrice') 
    ? (goods.value.discountPrice ?? goods.value.price)
    : goods.value.price
})

const isFree = computed(() => {
  return displayPrice.value === 0
})

const hasDiscount = computed(() => {
  return goods.value.hasOwnProperty('discountPrice') && 
         goods.value.discountPrice !== null &&
         goods.value.discountPrice < goods.value.price
})

const showDiscountTag = computed(() => {
  return hasDiscount.value && !isFree.value
})

const showOriginalPrice = computed(() => {
  return hasDiscount.value && !isFree.value
})

const discountRate = computed(() => {
  return calculateDiscount(goods.value.price, goods.value.discountPrice)
})

const isOwner = computed(() => {
  return currentUserId.value && goods.value.userId && currentUserId.value === goods.value.userId
})

const isOnSale = computed(() => {
  return goods.value.status === 'ON_SALE'
})

const canPurchase = computed(() => {
  return !isOwner.value && isOnSale.value
})

const purchaseBtnText = computed(() => {
  if (isOwner.value) return '不能购买自己的商品'
  if (!isOnSale.value) return '商品已下架'
  return isFree.value ? '免费置换' : '立即购买'
})

// 方法定义
const fetchCurrentUser = async () => {
  try {
    const res = await axios.get(`${config.API_PREFIX}/user/info`)
    currentUserId.value = res.data?.userId || res.data?.data?.userId || res?.userId
  } catch (error) {
    console.error('获取当前用户信息失败:', error)
  }
}

const getImageUrl = (path) => {
  if (!path) return defaultGoodsImage
  if (path.startsWith('http')) return path
  
  // 规范化路径：移除开头的斜杠
  const normalizedPath = path.replace(/^\//, '')
  return `${config.OSS_BASE_URL}/goods/${normalizedPath}`
}

const formatPrice = (price) => {
  return Number(price || 0).toFixed(2)
}

const calculateDiscount = (original, discount) => {
  if (!original || !discount || discount >= original) return 0
  return Math.round((discount / original) * 100) / 10
}

const formatTime = (time) => {
  return time && time !== 'N/A' ? dayjs(time).format('YYYY-MM-DD HH:mm') : '未知时间'
}

const fetchGoodsDetail = async () => {
  try {
    loading.value = true
    const response = await axios.get(`${config.API_PREFIX}/goods/${route.params.id}`)
    const goodsData = response.data || response
    
    goods.value = {
      goodsId: goodsData.goodsId || route.params.id,
      description: goodsData.description || '无描述',
      price: Number(goodsData.price) || 0,
      discountPrice: goodsData.hasOwnProperty('discountPrice') 
        ? Number(goodsData.discountPrice) 
        : null,
      category: goodsData.category || 'others',
      condition: goodsData.condition || 'unknown',
      status: goodsData.status || 'ON_SALE',
      viewCount: goodsData.viewCount || 0,
      createdAt: goodsData.createdAt || new Date().toISOString(),
      images: goodsData.images || [],
      userId: goodsData.userId || null
    }
    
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
    const response = await axios.get(`${config.API_PREFIX}/user/${goods.value.userId}`)
    const sellerData = response.data || response
    
    sellerInfo.value = {
      userId: sellerData.userId || goods.value.userId,
      username: sellerData.username || '未知用户',
      nickname: sellerData.nickname || sellerData.username || '新用户',
      avatar: sellerData.avatar 
        ? `${config.BASE_URL}${sellerData.avatar}`
        : defaultAvatar,
      // 新增字段
      avgShippingDays: sellerData.avgShippingDays || 3,
      rating: sellerData.rating || 5.0,
      completedOrders: sellerData.completedOrders || 0,
      positiveFeedbackRate: sellerData.positiveFeedbackRate || 100.00
    }
  } catch (error) {
    console.error('获取卖家信息失败:', error)
    sellerInfo.value = {
      userId: goods.value.userId,
      username: '未知卖家',
      nickname: '未知卖家',
      avatar: defaultAvatar,
      // 新增字段默认值
      avgShippingDays: 3,
      rating: 5.0,
      completedOrders: 0,
      positiveFeedbackRate: 100.00
    }
  }
}

const handlePurchase = () => {
  if (isOwner.value) {
    ElMessage.warning('不能购买自己发布的商品')
    return
  }
  
  if (!isOnSale.value) {
    ElMessage.warning('该商品已下架或已售出')
    return
  }
  
  purchaseDialogRef.value.open(
    goods.value.goodsId, 
    displayPrice.value,
    isFree.value ? '置换' : '购买'
  )
}

const onPurchaseSuccess = async () => {
  await fetchGoodsDetail()
}

onMounted(async () => {
  await fetchCurrentUser()
  await fetchGoodsDetail()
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
  font-weight: 6px;
}

.free-price {
  color: #67C23A;
  font-size: 32px;
  font-weight: bold;
}

.discount-tag {
  font-size: 16px;
  height: 32px;
  line-height: 30px;
}

.exchange-tag {
  font-size: 16px;
  height: 32px;
  line-height: 30px;
  background-color: #67C23A;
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

.purchase-btn {
  flex: 1;
  padding: 20px;
  font-size: 16px;
}

.purchase-btn.is-disabled {
  opacity: 0.7;
  cursor: not-allowed;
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