<template>
  <div class="goods-list-container">
    <el-card shadow="never" class="main-card">
      <!-- 筛选头部 -->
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
        <div 
          v-for="item in goodsList" 
          :key="item.goods_id" 
          class="goods-item"
          @click="handleItemClick(item.goodsId, item.status)"
        >
          <div class="image-container">
            <img 
              :src="item.mainImage ? getGoodsImage(item.mainImage) : require('@/assets/default.jpg')"
              class="goods-image"
              @error="handleImageError"
              @click.stop.prevent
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
  <template v-if="item.discountPrice !== undefined">
    <span class="current-price">¥{{ item.discountPrice }}</span>
    <del v-if="item.discountPrice !== item.price" class="original-price">¥{{ item.price }}</del>
  </template>
  <template v-else>
    <span class="current-price">¥{{ item.price }}</span>
  </template>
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

  <!-- 新增弹窗组件 -->
  <el-dialog
    v-model="dialogVisible"
    title="商品操作"
    width="30%"
  >
    <span>当前商品已下架，是否重新上架或删除？</span>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleDelete">删除</el-button>
        <el-button type="primary" @click="handleRelist">重新上架</el-button>
      </span>
    </template>
  </el-dialog>

</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import config from '@/config'

const dialogVisible = ref(false)
const currentGoodsId = ref(null)
const router = useRouter()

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

// 获取商品数据
const fetchGoodsList = async () => {
  try {
    loading.value = true
    const params = filterStatus.value !== 'all' ? { status: filterStatus.value } : {}
    const response = await axios.get(`${config.API_PREFIX}/goods/my`, { params })
    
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

// 添加路径规范化函数
const getGoodsImage = (path) => {
  if (!path) return require('@/assets/default.jpg')
  if (path.startsWith('http')) return path
  
  // 规范化路径：移除开头的斜杠
  const normalizedPath = path.replace(/^\//, '')
  return `${config.OSS_BASE_URL}/goods/${normalizedPath}`
}

// 图片加载失败处理
const handleImageError = (e) => {
    e.target.src = require('@/assets/default.jpg');
}

// 点击商品项处理
const handleItemClick = (goodsId, status) => {
  if (status === 'SOLD') {
    currentGoodsId.value = goodsId
    dialogVisible.value = true
  } else if (status === 'ON_SALE') {
    console.log('正在跳转到编辑页面，商品ID:', goodsId)
    router.push(`/home/goods/edit/${goodsId}`)
      .then(() => console.log('跳转成功'))
      .catch(err => console.error('路由跳转失败:', err))
  } else {
    ElMessage.warning('当前商品状态不可编辑')
  }
}
const handleRelist = async () => {
  try {
    await axios.put(`${config.API_PREFIX}/goods/status/${currentGoodsId.value}`, {
      status: 'ON_SALE'
    })
    ElMessage.success('商品已重新上架')
    fetchGoodsList()
  } catch (error) {
    ElMessage.error('操作失败')
    console.error(error)
  } finally {
    dialogVisible.value = false
  }
}

const handleDelete = async () => {
  try {
    await axios.delete(`${config.API_PREFIX}/goods/${currentGoodsId.value}`)
    ElMessage.success('商品已删除')
    fetchGoodsList()
  } catch (error) {
    ElMessage.error('删除失败')
    console.error(error)
  } finally {
    dialogVisible.value = false
  }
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

.filter-options {
  display: flex;
  align-items: center;
  gap: 15px;
}

.status-selector {
  width: 120px;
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
  cursor: pointer;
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
  pointer-events: none;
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