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
            </div>
          </div>
          <div class="card-footer" @click="navigateTo('/home/orders?tab=sell')">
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
              <p class="amount">{{ formatNumber(completedOrderCount) }}</p>
            </div>
          </div>
          <div class="card-footer" @click="navigateTo('/home/orders?tab=sell')">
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
  
      <!-- 最近订单 -->
      <el-card class="order-table">
        <template #header>
          <div class="card-header">
            <h3>最近订单</h3>
            <el-button type="text" @click="navigateTo('/home/orders')">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </template>
        <el-table 
          :data="recentOrders" 
          style="width: 100%"
          stripe
          border
          class="order-table-container"
        >
          <el-table-column prop="orderId" label="订单号" width="180" />
          <el-table-column prop="goodsName" label="商品名称" min-width="150" />
          <el-table-column label="买家" width="120">
            <template #default="{ row }">
              {{ row.buyer?.nickname || row.buyer?.username || '未知买家' }}
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="120" align="right">
            <template #default="{ row }">
              ¥ {{ formatNumber(row.amount) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="getOrderStatusTag(row.status)">
                {{ formatOrderStatus(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="日期" width="180" align="center">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted, computed } from 'vue'
  import { useRouter } from 'vue-router'
  import { 
    Money, View, Document, Goods, ArrowRight,
    Box, Lollipop, Reading, Iphone, Notebook, Brush
  } from '@element-plus/icons-vue'
  import axios from '@/utils/axios'
  
  const router = useRouter()
  
  // 用户信息
  const username = ref('用户')
  const currentUserId = ref(null)
  
  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const response = await axios.get('/api/user/info')
      const userData = response.data?.data || response.data || response
      username.value = userData.nickname || userData.username || localStorage.getItem('nickname') || '用户'
      currentUserId.value = userData.userId
      
      if (userData.nickname) {
        localStorage.setItem('nickname', userData.nickname)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      username.value = localStorage.getItem('nickname') || localStorage.getItem('username') || '用户'
    }
  }
  
  // 订单数据
  const orders = ref([])
  const goodsData = ref([])
  
  // 获取订单数据
  const fetchOrders = async () => {
    try {
      const response = await axios.get('/api/orders/my')
      const data = response.data?.data || response.data || response
      orders.value = Array.isArray(data) ? data.map(order => ({
        ...order,
        goodsName: order.goods?.description || '未知商品',
        buyer: order.buyer || {},
        seller: order.seller || {}
      })) : []
    } catch (error) {
      console.error('获取订单失败:', error)
      orders.value = []
    }
  }
  
  // 获取商品数据
  const fetchGoodsData = async () => {
    try {
      const response = await axios.get('/api/goods/my')
      goodsData.value = response.data?.data || response.data || response
    } catch (error) {
      console.error('获取商品数据失败:', error)
      goodsData.value = []
    }
  }
  
  // 当前日期
  const currentDate = ref('')
  const updateCurrentDate = () => {
    const now = new Date()
    const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
    currentDate.value = now.toLocaleDateString('zh-CN', options)
  }
  
  // 计算总收益（已完成订单的金额总和）
  const totalIncome = computed(() => {
    if (!orders.value.length || !currentUserId.value) return 0
    
    return orders.value.reduce((sum, order) => {
      // 判断是否是卖出的订单且状态为已完成
      const isSeller = (order.seller && order.seller.userId === currentUserId.value) || 
                      (order.goods && order.goods.userId === currentUserId.value)
      const isCompleted = order.status === 'COMPLETED'
      
      return isSeller && isCompleted ? sum + (order.amount || 0) : sum
    }, 0)
  })
  
  // 计算商品总浏览量
  const totalViews = computed(() => {
    if (!goodsData.value.length) return 0
    return goodsData.value.reduce((sum, goods) => sum + (goods.viewCount || 0), 0)
  })
  
  // 计算在售商品数量
  const activeGoods = computed(() => {
    if (!goodsData.value.length) return 0
    return goodsData.value.filter(goods => goods.status === 'ON_SALE').length
  })
  
  // 计算已完成订单数量
  const completedOrderCount = computed(() => {
    if (!orders.value.length || !currentUserId.value) return 0
    
    return orders.value.filter(order => {
      const isSeller = (order.seller && order.seller.userId === currentUserId.value) || 
                      (order.goods && order.goods.userId === currentUserId.value)
      return isSeller && order.status === 'COMPLETED'
    }).length
  })
  
  // 最近5条订单
  const recentOrders = computed(() => {
    if (!orders.value.length || !currentUserId.value) return []
    
    // 筛选卖出的订单并按时间降序排序
    const sellerOrders = orders.value.filter(order => 
      (order.seller && order.seller.userId === currentUserId.value) || 
      (order.goods && order.goods.userId === currentUserId.value)
    ).sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    
    return sellerOrders.slice(0, 5)
  })
  
  // 分类销售数据
  const categorySales = computed(() => {
    if (!orders.value.length || !currentUserId.value) return []
    
    const categories = {}
    
    // 统计各分类的销售数据
    orders.value.forEach(order => {
      const isSeller = (order.seller && order.seller.userId === currentUserId.value) || 
                      (order.goods && order.goods.userId === currentUserId.value)
      const isCompleted = order.status === 'COMPLETED'
      
      if (isSeller && isCompleted) {
        const categoryName = getCategoryName(order.goods?.category)
        const category = categories[categoryName] || {
          name: categoryName,
          sales: 0,
          amount: 0
        }
        
        category.sales += 1
        category.amount += order.amount || 0
        categories[categoryName] = category
      }
    })
    
    // 转换为数组并计算百分比
    const result = Object.values(categories)
    const totalSales = result.reduce((sum, cat) => sum + cat.sales, 0)
    
    return result.map(cat => ({
      ...cat,
      percentage: totalSales > 0 ? Math.round((cat.sales / totalSales) * 100) : 0
    }))
  })
  
  // 分类名称映射
  const getCategoryName = (category) => {
    const categoryMap = {
      'digital': '数码产品',
      'beauty': '美妆个护',
      'clothing': '服装鞋帽',
      'book_toy': '书籍玩具',
      'others': '其他'
    }
    return categoryMap[category] || '其他'
  }
  
  // 方法
  const formatNumber = (num) => {
    return new Intl.NumberFormat('zh-CN').format(num)
  }
  
  const formatDate = (dateString) => {
    if (!dateString) return '未知日期'
    const date = new Date(dateString)
    return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
  }
  
  const navigateTo = (path) => {
    router.push(path)
  }
  
  const getCategoryIcon = (category) => {
    const icons = {
      '数码产品': Iphone,
      '美妆个护': Lollipop,
      '服装鞋帽': Box,
      '书籍玩具': Reading,
      '其他': Brush
    }
    return icons[category] || Goods
  }
  
  const getCategoryColor = (category) => {
    const colors = {
      '数码产品': '#409EFF',
      '美妆个护': '#F56C6C',
      '服装鞋帽': '#E6A23C',
      '书籍玩具': '#67C23A'
    }
    return colors[category] || '#909399'
  }
  
  const getOrderStatusTag = (status) => {
    const tags = {
      'UNPAID': 'warning',
      'PAID': 'primary',
      'SHIPPED': '',
      'COMPLETED': 'success',
      'CANCELLED': 'danger'
    }
    return tags[status] || 'info'
  }
  
  const formatOrderStatus = (status) => {
    const statusMap = {
      'UNPAID': '交易中',
      'PAID': '已支付',
      'SHIPPED': '已发货',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消'
    }
    return statusMap[status] || status
  }
  
  // 生命周期钩子
  onMounted(async () => {
    updateCurrentDate()
    await fetchUserInfo()
    await fetchOrders()
    await fetchGoodsData()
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
  
  /* 订单表 */
  .order-table {
    margin-bottom: 20px;
  }
  
  .order-table-container {
    max-height: 600px;
    overflow-y: auto;
  }
  
  /* 调整表格行高 */
  :deep(.el-table__row) {
    height: 50px;
  }
  
  /* 调整表格单元格内边距 */
  :deep(.el-table td),
  :deep(.el-table th) {
    padding: 8px 0;
  }
  
  /* 响应式设计 */
  @media (max-width: 1200px) {
    .overview-cards,
    .category-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
  
  @media (max-width: 768px) {
    .overview-cards,
    .category-grid {
      grid-template-columns: 1fr;
    }
    
    .order-table-container {
      max-height: 400px;
    }
  }
  </style>