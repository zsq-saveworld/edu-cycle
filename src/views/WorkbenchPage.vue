<template>
    <div class="workbench-container">
      <!-- 顶部欢迎和概览 -->
      <div class="welcome-section">
        <h2>欢迎回来，{{ username }}！</h2>
        <p class="subtitle">今日是{{ currentDate }}，以下是您的店铺概览</p>
      </div>
  
      <!-- 数据概览卡片 -->
      <div class="overview-cards">
        <!-- 总收益卡片 -->
        <el-card class="overview-card income-card">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><Money /></el-icon>
            </div>
            <div class="card-info">
              <h3>总收益</h3>
              <p class="amount">¥ {{ formatNumber(totalIncome) }}</p>
              <p class="trend">
                <span :class="incomeTrend >= 0 ? 'up' : 'down'">
                  {{ incomeTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(incomeTrend) }}%
                </span>
                较上月
              </p>
            </div>
          </div>
          <div class="card-footer" @click="navigateTo('/home/orders')">
            查看详情 <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
  
        <!-- 商品浏览量卡片 -->
        <el-card class="overview-card views-card">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><View /></el-icon>
            </div>
            <div class="card-info">
              <h3>商品浏览量</h3>
              <p class="amount">{{ formatNumber(totalViews) }}</p>
              <p class="trend">
                <span :class="viewsTrend >= 0 ? 'up' : 'down'">
                  {{ viewsTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(viewsTrend) }}%
                </span>
                较上月
              </p>
            </div>
          </div>
          <div class="card-footer" @click="navigateTo('/home/goods/list')">
            查看详情 <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
  
        <!-- 订单数量卡片 -->
        <el-card class="overview-card orders-card">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="card-info">
              <h3>订单数量</h3>
              <p class="amount">{{ formatNumber(totalOrders) }}</p>
              <p class="trend">
                <span :class="ordersTrend >= 0 ? 'up' : 'down'">
                  {{ ordersTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(ordersTrend) }}%
                </span>
                较上月
              </p>
            </div>
          </div>
          <div class="card-footer" @click="navigateTo('/home/orders')">
            查看详情 <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
  
        <!-- 商品数量卡片 -->
        <el-card class="overview-card goods-card">
          <div class="card-content">
            <div class="card-icon">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="card-info">
              <h3>在售商品</h3>
              <p class="amount">{{ formatNumber(activeGoods) }}</p>
              <p class="trend">
                <span :class="goodsTrend >= 0 ? 'up' : 'down'">
                  {{ goodsTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(goodsTrend) }}%
                </span>
                较上月
              </p>
            </div>
          </div>
          <div class="card-footer" @click="navigateTo('/home/goods/list')">
            查看详情 <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
      </div>
  
      <!-- 分类销售统计 -->
      <el-card class="category-sales">
        <template #header>
          <div class="card-header">
            <h3>分类销售统计</h3>
            <el-button type="text" @click="navigateTo('/home/goods/list')">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </template>
        <div class="category-grid">
          <div v-for="category in categorySales" :key="category.name" class="category-item">
            <div class="category-icon">
              <el-icon :size="30">
                <component :is="getCategoryIcon(category.name)" />
              </el-icon>
            </div>
            <div class="category-info">
              <h4>{{ category.name }}</h4>
              <p class="sales-count">售出 {{ category.sales }} 件</p>
              <p class="sales-amount">¥ {{ formatNumber(category.amount) }}</p>
            </div>
            <div class="progress-container">
              <el-progress 
                :percentage="category.percentage" 
                :color="getCategoryColor(category.name)"
                :show-text="false"
                :stroke-width="8"
              />
            </div>
          </div>
        </div>
      </el-card>
  
      <!-- 近期订单和商品 -->
      <div class="bottom-section">
        <!-- 近期订单 -->
        <el-card class="recent-orders">
          <template #header>
            <div class="card-header">
              <h3>近期订单</h3>
              <el-button type="text" @click="navigateTo('/home/orders')">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%" height="300">
            <el-table-column prop="orderId" label="订单号" width="180" />
            <el-table-column prop="goodsName" label="商品名称" />
            <el-table-column prop="amount" label="金额" width="120">
              <template #default="{ row }">
                ¥ {{ formatNumber(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getOrderStatusTag(row.status)">
                  {{ formatOrderStatus(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="日期" width="180" />
          </el-table>
        </el-card>
  
        <!-- 热门商品 -->
        <el-card class="popular-goods">
          <template #header>
            <div class="card-header">
              <h3>热门商品</h3>
              <el-button type="text" @click="navigateTo('/home/goods/list')">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="goods-list">
            <div v-for="goods in popularGoods" :key="goods.id" class="goods-item" @click="navigateTo(`/detail/${goods.id}`)">
              <el-image :src="goods.image" fit="cover" class="goods-image" />
              <div class="goods-info">
                <h4>{{ goods.name }}</h4>
                <p class="goods-price">¥ {{ formatNumber(goods.price) }}</p>
                <div class="goods-stats">
                  <span><el-icon><View /></el-icon> {{ goods.views }}</span>
                  <span><el-icon><Star /></el-icon> {{ goods.likes }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { 
    Money, View, Document, Goods, ArrowRight, Star,
    Box, Lollipop, Reading, Iphone, Notebook, Brush
  } from '@element-plus/icons-vue'
  
  const router = useRouter()
  
  // 用户信息
  const username = ref('用户')
  
  // 当前日期
  const currentDate = ref('')
  const updateCurrentDate = () => {
    const now = new Date()
    const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
    currentDate.value = now.toLocaleDateString('zh-CN', options)
  }
  
  // 概览数据
  const totalIncome = ref(12850.75)
  const totalViews = ref(3248)
  const totalOrders = ref(56)
  const activeGoods = ref(23)
  const incomeTrend = ref(12.5)
  const viewsTrend = ref(8.3)
  const ordersTrend = ref(5.2)
  const goodsTrend = ref(-2.1)
  
  // 分类销售数据
  const categorySales = ref([
    { name: '电子产品', sales: 18, amount: 8560, percentage: 42 },
    { name: '书籍', sales: 12, amount: 1560, percentage: 28 },
    { name: '服饰', sales: 8, amount: 2450, percentage: 20 },
    { name: '日用品', sales: 5, amount: 680, percentage: 10 }
  ])
  
  // 近期订单
  const recentOrders = ref([
    { orderId: 'ORD20230501001', goodsName: '二手iPhone 12', amount: 3200, status: 'COMPLETED', createdAt: '2023-05-01 14:30' },
    { orderId: 'ORD20230428002', goodsName: 'Java编程思想', amount: 45, status: 'SHIPPED', createdAt: '2023-04-28 09:15' },
    { orderId: 'ORD20230425003', goodsName: '冬季羽绒服', amount: 280, status: 'PAID', createdAt: '2023-04-25 16:45' },
    { orderId: 'ORD20230420004', goodsName: '蓝牙耳机', amount: 120, status: 'COMPLETED', createdAt: '2023-04-20 11:20' },
    { orderId: 'ORD20230415005', goodsName: '高等数学教材', amount: 30, status: 'COMPLETED', createdAt: '2023-04-15 19:05' }
  ])
  
  // 热门商品
  const popularGoods = ref([
    { id: 101, name: '二手iPhone 12', price: 3200, views: 256, likes: 32, image: 'https://via.placeholder.com/80' },
    { id: 102, name: 'Java编程思想', price: 45, views: 189, likes: 28, image: 'https://via.placeholder.com/80' },
    { id: 103, name: '冬季羽绒服', price: 280, views: 145, likes: 18, image: 'https://via.placeholder.com/80' },
    { id: 104, name: '蓝牙耳机', price: 120, views: 132, likes: 15, image: 'https://via.placeholder.com/80' },
    { id: 105, name: '高等数学教材', price: 30, views: 98, likes: 12, image: 'https://via.placeholder.com/80' }
  ])
  
  // 方法
  const formatNumber = (num) => {
    return new Intl.NumberFormat('zh-CN').format(num)
  }
  
  const navigateTo = (path) => {
    router.push(path)
  }
  
  const getCategoryIcon = (category) => {
    const icons = {
      '电子产品': Iphone,
      '书籍': Reading,
      '服饰': Box,
      '日用品': Lollipop,
      '文具': Notebook,
      '其他': Brush
    }
    return icons[category] || Goods
  }
  
  const getCategoryColor = (category) => {
    const colors = {
      '电子产品': '#409EFF',
      '书籍': '#67C23A',
      '服饰': '#E6A23C',
      '日用品': '#F56C6C'
    }
    return colors[category] || '#909399'
  }
  
  const getOrderStatusTag = (status) => {
    const tags = {
      'PAID': 'warning',
      'SHIPPED': '',
      'COMPLETED': 'success',
      'CANCELLED': 'danger'
    }
    return tags[status] || 'info'
  }
  
  const formatOrderStatus = (status) => {
    const statusMap = {
      'PAID': '已支付',
      'SHIPPED': '已发货',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消'
    }
    return statusMap[status] || status
  }
  
  // 生命周期钩子
  onMounted(() => {
    updateCurrentDate()
    // 这里可以添加API调用获取真实数据
  })
  </script>
  
  <style scoped>
  .workbench-container {
    padding: 20px;
    background-color: #f5f7fa;
    min-height: calc(100vh - 60px);
  }
  
  .welcome-section {
    margin-bottom: 24px;
  }
  
  .welcome-section h2 {
    font-size: 24px;
    color: #303133;
    margin-bottom: 8px;
  }
  
  .welcome-section .subtitle {
    font-size: 14px;
    color: #909399;
  }
  
  /* 概览卡片样式 */
  .overview-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    margin-bottom: 20px;
  }
  
  .overview-card {
    border-radius: 8px;
    transition: all 0.3s ease;
  }
  
  .overview-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.1);
  }
  
  .card-content {
    display: flex;
    align-items: center;
    padding: 16px;
  }
  
  .card-icon {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;
    font-size: 20px;
    color: white;
  }
  
  .income-card .card-icon {
    background-color: #67C23A;
    background: linear-gradient(135deg, #67C23A, #85CE61);
  }
  
  .views-card .card-icon {
    background-color: #409EFF;
    background: linear-gradient(135deg, #409EFF, #66B1FF);
  }
  
  .orders-card .card-icon {
    background-color: #E6A23C;
    background: linear-gradient(135deg, #E6A23C, #EBB563);
  }
  
  .goods-card .card-icon {
    background-color: #F56C6C;
    background: linear-gradient(135deg, #F56C6C, #F78989);
  }
  
  .card-info h3 {
    font-size: 16px;
    color: #606266;
    margin-bottom: 8px;
  }
  
  .card-info .amount {
    font-size: 24px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 4px;
  }
  
  .card-info .trend {
    font-size: 12px;
    color: #909399;
  }
  
  .card-info .trend span {
    font-weight: bold;
  }
  
  .card-info .trend .up {
    color: #67C23A;
  }
  
  .card-info .trend .down {
    color: #F56C6C;
  }
  
  .card-footer {
    border-top: 1px solid #ebeef5;
    padding: 12px 16px;
    font-size: 13px;
    color: #409EFF;
    display: flex;
    align-items: center;
    justify-content: space-between;
    cursor: pointer;
    transition: all 0.2s;
  }
  
  .card-footer:hover {
    background-color: #f5f7fa;
  }
  
  /* 分类销售统计 */
  .category-sales {
    margin-bottom: 20px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .category-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }
  
  .category-item {
    padding: 16px;
    border-radius: 8px;
    background-color: #f9f9f9;
    transition: all 0.3s ease;
  }
  
  .category-item:hover {
    transform: translateY(-3px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  }
  
  .category-icon {
    margin-bottom: 12px;
    color: #409EFF;
  }
  
  .category-info h4 {
    font-size: 16px;
    color: #303133;
    margin-bottom: 8px;
  }
  
  .sales-count {
    font-size: 14px;
    color: #606266;
    margin-bottom: 4px;
  }
  
  .sales-amount {
    font-size: 18px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 12px;
  }
  
  .progress-container {
    margin-top: 8px;
  }
  
  /* 底部区域 */
  .bottom-section {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: 16px;
  }
  
  .recent-orders, .popular-goods {
    height: 100%;
  }
  
  /* 热门商品列表 */
  .goods-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .goods-item {
    display: flex;
    align-items: center;
    padding: 12px;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
  }
  
  .goods-item:hover {
    background-color: #f5f7fa;
  }
  
  .goods-image {
    width: 60px;
    height: 60px;
    border-radius: 4px;
    margin-right: 12px;
  }
  
  .goods-info {
    flex: 1;
  }
  
  .goods-info h4 {
    font-size: 14px;
    color: #303133;
    margin-bottom: 4px;
  }
  
  .goods-price {
    font-size: 16px;
    font-weight: bold;
    color: #F56C6C;
    margin-bottom: 4px;
  }
  
  .goods-stats {
    display: flex;
    gap: 12px;
    font-size: 12px;
    color: #909399;
  }
  
  .goods-stats span {
    display: flex;
    align-items: center;
  }
  
  .goods-stats .el-icon {
    margin-right: 4px;
  }
  
  /* 响应式设计 */
  @media (max-width: 1200px) {
    .overview-cards, .category-grid {
      grid-template-columns: repeat(2, 1fr);
    }
    
    .bottom-section {
      grid-template-columns: 1fr;
    }
  }
  
  @media (max-width: 768px) {
    .overview-cards, .category-grid {
      grid-template-columns: 1fr;
    }
  }
  </style>