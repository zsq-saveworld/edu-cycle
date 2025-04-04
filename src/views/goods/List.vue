<template>
    <div class="goods-list-container">
      <el-card shadow="never" class="main-card">
        <!-- 标题和筛选 -->
        <div class="filter-header">
          <h2 class="title">我的发布</h2>
          <div class="filter-options">
            <el-select 
            v-model="filterStatus" 
            placeholder="全部状态"
            @change="handleFilterChange" 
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
        :src="item.mainImage ? `http://localhost:8081/goods${item.mainImage}` : '默认图片'"
        class="goods-image" 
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
                <span>浏览 {{ item.viewCount }}</span>
                <span>发布于 {{ formatTime(item.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>
  
        <!-- 空状态 -->
        <el-empty v-if="!loading && goodsList.length === 0" description="暂无发布商品"/>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted,watch } from 'vue'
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
  watch(filterStatus, (newVal) => {
  fetchGoodsList()
})
  // 获取商品数据
  const fetchGoodsList = async () => {
    try {
      const params = { status: filterStatus.value !== 'all' ? filterStatus.value : undefined }
      const response = await axios.get('/api/goods/my', { params })
      goodsList.value = response.map(item => ({
        ...item,
        main_image: item.images?.[0]?.image_url // 取第一张图片
      }))
    } catch (error) {
      ElMessage.error('获取商品列表失败')
    } finally {
      loading.value = false
    }
  }
  
  // 时间格式化
  const formatTime = (timeStr) => {
    return dayjs(timeStr).format('YYYY-MM-DD HH:mm')
  }
  
  onMounted(() => {
    fetchGoodsList()
  })
  </script>
  
  <style scoped>
  .goods-list-container {
    padding: 20px;
  }
  
  .main-card {
    min-height: 600px;
  }
  
  .filter-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }
  
  .title {
    margin: 0;
    color: #303133;
  }
  
  .goods-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 20px;
  }
  
  .goods-item {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    overflow: hidden;
    transition: box-shadow 0.3s;
  }
  
  .goods-item:hover {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }
  
  .image-container {
    position: relative;
  /* 移除固定height */
  aspect-ratio: 3/4; /* 关键属性：定义3:4比例 */
  width: 100%; /* 让容器宽度跟随父元素 */
  background: #f5f7fa;
  overflow: hidden; /* 隐藏溢出内容 */
  display: flex;   /* 使用flex布局居中 */
  align-items: center;
  justify-content: center;
  }
  
  .goods-image {
    width: auto;
    height: 100%;
    object-fit: cover;
    aspect-ratio: 3/4;
  }
  
  .status-tag {
    position: absolute;
    top: 10px;
    right: 10px;
  }
  
  .goods-info {
    flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 15px;
  }
  
  .price-section {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
  }
  
  .current-price {
    font-size: 18px;
    color: #ff5000;
    font-weight: bold;
    margin-right: 10px;
  }
  
  .original-price {
    color: #909399;
    font-size: 14px;
  }
  
  .description {
    color: #606266;
    font-size: 14px;
    line-height: 1.5;
    margin-bottom: 10px;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
  }
  
  .meta-info {
    display: flex;
    justify-content: space-between;
    color: #909399;
    font-size: 12px;
  }
  </style>