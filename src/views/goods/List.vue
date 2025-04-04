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

<style scoped>
.goods-list-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.main-card {
  min-height: 600px;
  border-radius: 8px;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 0 16px;
}

.title {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

/* 新增筛选区域样式 */
.filter-options {
  display: flex;
  align-items: center;
  gap: 15px;
}

.status-display {
  color: #606266;
  font-size: 14px;
  font-weight: 500;
  margin-right: 8px;
}

:deep(.status-selector) {
  width: 120px;
  
  .el-input__inner {
    border-radius: 18px;
    padding-left: 15px;
  }
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px;
  padding: 0 16px;
}

.goods-item {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.3s ease;
  background: white;
}

.goods-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.image-container {
  position: relative;
  aspect-ratio: 3/4;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.goods-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.goods-image:hover {
  transform: scale(1.03);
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
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  min-height: 40px;
}

.meta-info {
  display: flex;
  justify-content: space-between;
  color: #909399;
  font-size: 12px;
  margin-top: auto;
}

.empty-tip {
  padding: 60px 0;
}
</style>