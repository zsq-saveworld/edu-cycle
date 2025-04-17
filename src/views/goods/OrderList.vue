<template>
  <div class="order-container">
    <el-tabs v-model="activeTab" class="order-tabs">
      <el-tab-pane label="全部订单" name="all"></el-tab-pane>
      <el-tab-pane label="我买到的" name="buy"></el-tab-pane>
      <el-tab-pane label="我卖出的" name="sell"></el-tab-pane>
    </el-tabs>

    <el-card class="order-card">
      <template v-if="loading">
        <el-skeleton :rows="5" animated />
      </template>
      <template v-else>
        <el-empty v-if="filteredOrders.length === 0" description="暂无订单数据" />
        <div v-else class="order-list">
          <div v-for="order in filteredOrders" :key="order.orderId" class="order-item">
            <div class="order-header">
              <span class="order-id">订单号: {{ order.orderId }}</span>
              <span class="order-time">{{ formatTime(order.createdAt) }}</span>
              <el-tag :type="getStatusTagType(order.status)" size="small">
                {{ getStatusText(order.status) }}
              </el-tag>
            </div>

            <div class="order-content">
              <div class="goods-info">
                <el-image 
                  :src="getGoodsImage(order.goods)" 
                  fit="cover" 
                  class="goods-image"
                >
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div class="goods-detail">
                  <h4 class="goods-title">{{ order.goods?.description || '商品信息缺失' }}</h4>
                  <div class="goods-meta">
                    <span>分类: {{ getCategoryText(order.goods?.category) }}</span>
                    <span>成色: {{ order.goods?.condition || '未知' }}</span>
                  </div>
                </div>
              </div>

              <div class="order-info">
                <div class="price-info">
                  <span class="price">¥{{ formatPrice(order.amount) }}</span>
                </div>

                <div class="contact-info">
                  <p><el-icon><User /></el-icon> {{ isSeller(order) ? '买家' : '卖家' }}: {{ getContactName(order) }}</p>
                  <p><el-icon><Location /></el-icon> 地点: {{ order.dorm || '未指定' }}</p>
                  <p><el-icon><Iphone /></el-icon> 电话: {{ order.phone || '未提供' }}</p>
                  <p><el-icon><Comment /></el-icon> 备注: {{ order.remark || '无' }}</p>
                </div>
              </div>
            </div>

            <div class="order-footer">
              <el-button 
                v-if="canComplete(order)"
                type="success" 
                size="small"
                @click="handleComplete(order.orderId)"
              >
                交易完成
              </el-button>
            </div>
          </div>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  User,
  Location,
  Iphone,
  Comment,
  Picture
} from '@element-plus/icons-vue'

const BASE_URL = 'http://localhost:8081/goods'

// 响应式数据
const orderList = ref([])
const loading = ref(true)
const activeTab = ref('all')

// 分类映射
const categoryMap = {
  digital: '数码产品',
  book_toy: '书籍潮玩',
  beauty: '个护美妆',
  clothing: '服饰潮鞋',
  others: '其他'
}

// 计算属性
const filteredOrders = computed(() => {
  if (!orderList.value || !Array.isArray(orderList.value)) return []
  
  const orders = [...orderList.value]
  
  if (activeTab.value === 'all') return orders
  if (activeTab.value === 'buy') return orders.filter(o => !isSeller(o))
  return orders.filter(o => isSeller(o))
})

// 方法定义
const getGoodsImage = (goods) => {
  if (!goods?.mainImage) return `${BASE_URL}/default-goods.png`
  return `${BASE_URL}${goods.mainImage}`
}

const formatPrice = (price) => {
  return Number(price || 0).toFixed(2)
}

const formatTime = (time) => {
  try {
    return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '未知时间'
  } catch (e) {
    return '未知时间'
  }
}

const getStatusText = (status) => {
  const statusMap = {
    UNPAID: '待支付',
    PAID: '已支付',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return statusMap[status] || status
}

const getStatusTagType = (status) => {
  const typeMap = {
    UNPAID: 'warning',
    PAID: 'primary',
    COMPLETED: 'success',
    CANCELLED: 'info'
  }
  return typeMap[status] || 'info'
}

const getCategoryText = (category) => {
  return category ? (categoryMap[category] || category) : '其他'
}

const isSeller = (order) => {
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    return order?.goods?.userId === user?.userId
  } catch (e) {
    return false
  }
}

const getContactName = (order) => {
  try {
    if (isSeller(order)) {
      return order.buyer?.nickname || order.buyer?.username || '未知买家'
    }
    return order.seller?.nickname || order.seller?.username || '未知卖家'
  } catch (e) {
    return '未知用户'
  }
}

const canComplete = (order) => {
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    return order?.buyerId === user?.userId && order?.status === 'UNPAID'
  } catch (e) {
    return false
  }
}

const fetchOrders = async () => {
  try {
    loading.value = true
    const response = await axios.get('/api/orders/my')
    console.log('完整API响应:', response)
    
    // 处理不同API响应结构
    let rawOrders = []
    if (Array.isArray(response.data)) {
      rawOrders = response.data
    } else if (Array.isArray(response)) {
      rawOrders = response
    } else {
      console.warn('API返回了非数组数据:', response)
    }
    
    // 处理订单数据
    orderList.value = rawOrders.map(order => {
      // 确保嵌套对象存在
      const processedOrder = {
        ...order,
        goods: order.goods || {},
        seller: order.seller || {},
        buyer: order.buyer || {},
        status: order.status || 'UNPAID'
      }
      
      // 调试单个订单处理
      console.log('处理订单:', order.orderId, processedOrder)
      return processedOrder
    })
    
    console.log('最终订单数据:', orderList.value)
  } catch (error) {
    console.error('获取订单失败:', error)
    ElMessage.error('获取订单失败: ' + (error.response?.data?.message || error.message))
    orderList.value = []
  } finally {
    loading.value = false
  }
}

const handleComplete = async (orderId) => {
  try {
    await axios.put(`/api/orders/complete/${orderId}`)
    ElMessage.success('订单已完成')
    await fetchOrders()
  } catch (error) {
    console.error('完成订单失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.order-tabs {
  margin-bottom: 20px;
}

.order-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.order-item {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
}

.order-item:hover {
  background-color: #f9f9f9;
}

.order-item:last-child {
  border-bottom: none;
}

.order-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  gap: 15px;
  flex-wrap: wrap;
}

.order-id {
  font-weight: bold;
  color: #333;
}

.order-time {
  color: #999;
  font-size: 14px;
}

.order-content {
  display: flex;
  gap: 20px;
}

.goods-info {
  display: flex;
  gap: 15px;
  flex: 1;
}

.goods-image {
  width: 120px;
  height: 120px;
  border-radius: 4px;
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.goods-detail {
  flex: 1;
}

.goods-title {
  margin: 0 0 10px;
  font-size: 16px;
  color: #303133;
  word-break: break-word;
}

.goods-meta {
  display: flex;
  gap: 15px;
  color: #606266;
  font-size: 14px;
  flex-wrap: wrap;
}

.order-info {
  width: 300px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.price-info {
  text-align: right;
}

.price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.contact-info {
  color: #606266;
  font-size: 14px;
}

.contact-info p {
  margin: 5px 0;
  display: flex;
  align-items: center;
  gap: 5px;
}

.order-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

@media (max-width: 768px) {
  .order-content {
    flex-direction: column;
  }
  
  .order-info {
    width: 100%;
    margin-top: 15px;
  }
  
  .goods-info {
    flex-direction: column;
  }
  
  .goods-image {
    width: 100%;
    height: auto;
    aspect-ratio: 1/1;
  }
}
</style>