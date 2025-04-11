<template>
  <div class="goods-list-container">
    <el-card shadow="never" class="main-card">
      <!-- 修改后的筛选头部 -->
      <div class="filter-header">
        <h2 class="title">我的发布</h2>
        <div class="filter-options">
          <el-select 
            v-model="filterStatus" 
            placeholder="全部状态"
            @change="fetchGoodsList"
            class="status-selector"
          >
            <el-option label="全部" value="all"/>
            <el-option label="出售中" value="ON_SALE"/>
            <el-option label="交易中" value="TRADING"/>
            <el-option label="已售出" value="SOLD"/>
          </el-select>
        </div>
      </div>

      <!-- 商品列表 -->
      <div v-loading="loading" class="goods-grid">
        <div v-for="item in goodsList" :key="item.goods_id" class="goods-item">
          <div class="image-container">
            <img 
              :src="item.mainImage ? `http://localhost:8081/goods${item.mainImage}` : '/default-goods.png'"
              class="goods-image"
              @error="handleImageError"
            />
            <div class="status-tag">
              <el-tag 
                :type="statusTypeMap[item.status]"
                size="small"
              >
                {{ statusTextMap[item.status] }}
              </el-tag>
            </div>
          </div>
          
          <div class="goods-info">
            <div class="price-section">
              <span class="current-price">¥{{ item.discount_price || item.price }}</span>
              <del v-if="item.discount_price" class="original-price">¥{{ item.price }}</del>
            </div>
            <div class="description">{{ item.description }}</div>
            <div class="meta-info">
              <span>浏览 {{ item.viewCount || 0 }}</span>
              <span>发布于 {{ formatTime(item.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty 
        v-if="!loading && goodsList.length === 0" 
        description="暂无发布商品"
        class="empty-tip"
      />
    </el-card>
  </div>
</template>

<script setup>
import('@/css/list.css')
import { ref, onMounted, computed } from 'vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

// 商品状态映射
const statusTextMap = {
  ON_SALE: '出售中',
  TRADING: '交易中',
  SOLD: '已售出'
}
const statusTypeMap = {
  ON_SALE: 'success',
  TRADING: 'warning',
  SOLD: 'info'
}

// 数据状态
const goodsList = ref([])
const loading = ref(true)
const filterStatus = ref('all')

// 新增计算属性
const currentStatusLabel = computed(() => {
  const options = [
    { label: '全部', value: 'all' },
    { label: '出售中', value: 'ON_SALE' },
    { label: '交易中', value: 'TRADING' },
    { label: '已售出', value: 'SOLD' }
  ]
  return options.find(opt => opt.value === filterStatus.value)?.label || '全部'
})

// 获取商品数据
const fetchGoodsList = async () => {
  try {
    loading.value = true
    const params = filterStatus.value !== 'all' ? { status: filterStatus.value } : {}
    const response = await axios.get('/api/goods/my', { params })
    
    goodsList.value = response.map(item => ({
      ...item,
      main_image: item.images?.[0]?.image_url || ''
    }))
  } catch (error) {
    ElMessage.error('获取商品列表失败')
    console.error('API Error:', error)
  } finally {
    loading.value = false
  }
}

// 时间格式化
const formatTime = (timeStr) => {
  try {
    return dayjs(timeStr).isValid() 
      ? dayjs(timeStr).format('YYYY-MM-DD HH:mm')
      : '未知时间'
  } catch {
    return '未知时间'
  }
}

// 图片加载失败处理
const handleImageError = (e) => {
  e.target.src = '/default-goods.png'
}

onMounted(() => {
  fetchGoodsList()
})
</script>

<style scoped src="@/css/list.css"></style>