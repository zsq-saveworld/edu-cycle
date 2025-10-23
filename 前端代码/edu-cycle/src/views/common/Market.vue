<template>
  <div class="market-container">
    <HeaderComponent :activeIndex="'2'" />
    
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
        <transition name="fade" mode="out-in">
          <div v-if="!loading" key="content">
            <div v-if="normalizedGoodsList.length > 0" class="goods-grid">
              <div 
                v-for="(item, index) in normalizedGoodsList" 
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
                    :style="{ opacity: imageLoaded[index] ? 1 : 0 }"
                    @load="handleImageLoad(index)"
                  />
                  <div class="status-tag">
                    <el-tag type="success" size="small">出售中</el-tag>
                  </div>
                </div>
                
                <div class="goods-info">
                  <div class="price-section">
                    <span class="current-price">¥{{ formatPrice(item.displayPrice) }}</span>
                    <del v-if="item.showOriginalPrice" class="original-price">¥{{ formatPrice(item.price) }}</del>
                  </div>
                  <div class="description">{{ item.description || '暂无描述' }}</div>
                  <div class="meta-info">
                    <span>浏览 {{ item.viewCount || 0 }}</span>
                    <span>成色 {{ conditionMap[item.condition] || '未知' }}</span>
                    <span>发布于 {{ formatTime(item.createdAt) }}</span>
                  </div>
                </div>
              </div>
            </div>
            
            <el-empty 
              v-else
              description="暂无商品"
              class="empty-tip"
            />
          </div>
          <div v-else key="loading" class="skeleton-grid">
            <div v-for="i in 8" :key="i" class="skeleton-item">
              <div class="skeleton-image"></div>
              <div class="skeleton-info">
                <div class="skeleton-line"></div>
                <div class="skeleton-line short"></div>
                <div class="skeleton-line shorter"></div>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import axios from '@/utils/axios'
import config from '@/config'

const router = useRouter()
const route = useRoute()

// 响应式数据
const goodsList = ref([])
const loading = ref(false)
const activeCategory = ref('all')
const searchQuery = ref(route.query.keyword || '')
const imageLoadErrors = ref({})
const imageLoaded = ref({})
const conditionMap = {
  new: '全新',
  like_new: '几乎全新',
  lightly_used: '轻微使用痕迹',
  used: '明显使用痕迹'
}

// 计算属性 - 规范化商品数据
const normalizedGoodsList = computed(() => {
  return goodsList.value.map(item => ({
    ...item,
    // 显示价格逻辑：如果存在discountPrice（包括0），则显示discountPrice，否则显示原价
    displayPrice: item.hasOwnProperty('discountPrice') ? item.discountPrice : item.price,
    // 是否显示原价：只有当discountPrice存在时才显示原价（包括discountPrice为0的情况）
    showOriginalPrice: item.hasOwnProperty('discountPrice')
  }))
})

// 方法定义
const getGoodsImageUrl = (item) => {
  if (!item) return require('@/assets/default.jpg')
  
  const imagePath = item.mainImage || (item.images && item.images[0])
  if (!imagePath) return require('@/assets/default.jpg')
  if (imagePath.startsWith('http')) return imagePath
  
  // 规范化路径：移除开头的斜杠
  const normalizedPath = imagePath.replace(/^\//, '')
  return `${config.OSS_BASE_URL}/goods/${normalizedPath}`
}

const handleImageError = (e, index) => {
  console.error(`图片加载失败: ${e.target.src}`)
  imageLoadErrors.value[index] = true
  e.target.src = require('@/assets/default.jpg')
  e.target.onerror = null;
}

const handleImageLoad = (index) => {
  imageLoaded.value[index] = true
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

const fetchGoods = async () => {
  try {
    loading.value = true
    imageLoaded.value = {}
    
    const params = {
      category: activeCategory.value !== 'all' ? activeCategory.value : undefined,
      keyword: searchQuery.value || undefined
    }

    const response = await axios.get(`${config.API_PREFIX}/goods/all`, { params })
    
    // 更健壮的数据处理
    let rawData = []
    if (Array.isArray(response)) {
      rawData = response
    } else if (response && Array.isArray(response.data)) {
      rawData = response.data
    } else if (response && response.data && response.data.list) {
      rawData = response.data.list
    }

    // 规范化数据，明确处理discountPrice字段
    goodsList.value = rawData.map((item, index) => ({
      goodsId: item.goodsId || index,
      userId: item.userId || 0,
      category: item.category || 'others',
      description: item.description || '商品描述',
      price: Number(item.price) || 0,
      // 明确处理discountPrice字段，null/undefined表示没有折扣价
      discountPrice: item.hasOwnProperty('discountPrice') ? Number(item.discountPrice) : null,
      condition: item.condition || '未知',
      status: item.status || 'ON_SALE',
      viewCount: item.viewCount || 0,
      createdAt: item.createdAt || new Date().toISOString(),
      mainImage: item.mainImage || (item.images && item.images[0]) || '',
      images: item.images || []
    }))
    
  } catch (error) {
    console.error('获取商品列表失败:', error)
    ElMessage.error('商品加载失败: ' + (error.response?.data?.message || error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const goToDetail = (goodsId) => {
  router.push(`/detail/${goodsId}`)
}

// 监听路由变化
watch(() => route.query, (newQuery) => {
  if (newQuery.category && newQuery.category !== activeCategory.value) {
    activeCategory.value = newQuery.category
  }
  if (newQuery.keyword !== searchQuery.value) {
    searchQuery.value = newQuery.keyword || ''
  }
  fetchGoods()
}, { immediate: true })

// 生命周期钩子
onMounted(() => {
  if (route.query.category) {
    activeCategory.value = route.query.category
  }
  fetchGoods()
})
</script>

<style scoped src="@/styles/market.css"></style>