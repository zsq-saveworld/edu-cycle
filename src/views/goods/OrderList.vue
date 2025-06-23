<template>
  <div class="order-container">
    <el-tabs v-model="activeTab" class="order-tabs">
      <el-tab-pane label="全部订单" name="all"></el-tab-pane>
      <el-tab-pane label="我买到的" name="buy"></el-tab-pane>
      <el-tab-pane label="我卖出的" name="sell"></el-tab-pane>
    </el-tabs>

    <el-card class="order-card">
      <template v-if="loading">
        <div v-for="i in 3" :key="i" class="skeleton-item">
          <el-skeleton :rows="0" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 120px; height: 120px" />
              <div style="padding: 14px">
                <el-skeleton-item variant="h3" style="width: 50%" />
                <div style="display: flex; gap: 16px; margin-top: 16px">
                  <el-skeleton-item variant="text" style="width: 30%" />
                  <el-skeleton-item variant="text" style="width: 30%" />
                </div>
              </div>
            </template>
          </el-skeleton>
        </div>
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
                <div class="image-container">
                  <el-image 
                    :src="getGoodsImage(order.goods)" 
                    fit="cover" 
                    class="goods-image"
                    :preview-src-list="[getGoodsImage(order.goods)]"
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                    <template #placeholder>
                      <div class="image-loading">
                        <el-icon><Loading /></el-icon>
                      </div>
                    </template>
                  </el-image>
                </div>
                <div class="goods-detail">
                  <h4 class="goods-title">{{ order.goods?.description || '商品信息缺失' }}</h4>
                  <div class="goods-meta">
                    <span>分类: {{ getCategoryText(order.goods?.category) }}</span>
                    <span>成色: {{ conditionMap[order.goods?.condition] || '未知' }}</span>
                    <span v-if="!isSeller(order)">买家: {{ order.buyer?.nickname || '未知买家' }}</span>
                    <span v-if="isSeller(order)">卖家: {{ order.seller?.nickname || '未知卖家' }}</span>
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
                @click="confirmComplete(order)"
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
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  User,
  Location,
  Iphone,
  Comment,
  Picture,
  Loading
} from '@element-plus/icons-vue'
import config from '@/config'

// 响应式数据
const orderList = ref([])
const loading = ref(true)
const activeTab = ref('all')
const currentUserId = ref(null)
const conditionMap = {
  new: '全新',
  like_new: '几乎全新',
  lightly_used: '轻微使用痕迹',
  used: '明显使用痕迹'
}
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
  if (!orderList.value.length || !currentUserId.value) return []
  
  return orderList.value.filter(order => {
    const isBuyer = order.buyerId === currentUserId.value || 
                   (order.buyer && order.buyer.userId === currentUserId.value)
    const isSeller = (order.seller && order.seller.userId === currentUserId.value) || 
                    (order.goods && order.goods.userId === currentUserId.value)
    
    if (activeTab.value === 'all') return true
    if (activeTab.value === 'buy') return isBuyer
    return isSeller
  })
})

// 方法定义
const getGoodsImage = (goods) => {
  if (!goods?.mainImage) {
    return `${config.OSS_BASE_URL}/goods/default-goods.png`
  }
  
  // 规范化路径：移除开头的斜杠
  const normalizedPath = goods.mainImage.replace(/^\//, '')
  return `${config.OSS_BASE_URL}/goods/${normalizedPath}`
}

const formatPrice = (price) => {
  return Number(price || 0).toFixed(2)
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '未知时间'
}

const getStatusText = (status) => {
  const statusMap = {
    UNPAID: '交易中',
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
  return (order.seller && order.seller.userId === currentUserId.value) || 
         (order.goods && order.goods.userId === currentUserId.value)
}

const getContactName = (order) => {
  if (isSeller(order)) {
    return order.buyer?.nickname || order.buyer?.username || '未知买家'
  }
  return order.seller?.nickname || order.seller?.username || '未知卖家'
}

const canComplete = (order) => {
  return order.buyerId === currentUserId.value && order.status === 'UNPAID'
}

const confirmComplete = (order) => {
  ElMessageBox.confirm(
    `确定要完成订单 ${order.orderId} 吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    handleComplete(order.orderId)
  }).catch(() => {
    ElMessage.info('已取消操作')
  })
}

const fetchUserInfo = async () => {
  try {
    const res = await axios.get(`${config.API_PREFIX}/user/info`)
    const userData = res.data?.data || res.data || res
    currentUserId.value = userData.userId
    
    if (!currentUserId.value) {
      throw new Error('未能获取有效用户ID')
    }
    
    return currentUserId.value
  } catch (error) {
    ElMessage.error('获取用户信息失败')
    throw error
  }
}

const fetchOrders = async () => {
  try {
    loading.value = true
    if (!currentUserId.value) await fetchUserInfo()
    
    const response = await axios.get(`${config.API_PREFIX}/orders/my`)
    const responseData = response.data?.data || response.data || response
    
    orderList.value = Array.isArray(responseData) 
      ? responseData.map(order => ({
          ...order,
          goods: order.goods || {},
          seller: order.seller || {},
          buyer: order.buyer || {},
          status: order.status || 'UNPAID'
        }))
      : []
    
  } catch (error) {
    ElMessage.error('获取订单失败: ' + (error.response?.data?.message || error.message))
    orderList.value = []
  } finally {
    loading.value = false
  }
}

const handleComplete = async (orderId) => {
  try {
    await axios.put(`${config.API_PREFIX}/orders/complete/${orderId}`)
    ElMessage.success('订单已完成')
    await fetchOrders()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

onMounted(async () => {
  try {
    await fetchUserInfo()
    await fetchOrders()
  } catch {
    loading.value = false
  }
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

.skeleton-item {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  gap: 20px;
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
  min-height: 120px; /* 固定最小高度防止跳动 */
}

.image-container {
  width: 120px;
  height: 120px;
  flex-shrink: 0; /* 防止图片容器被压缩 */
}

.goods-image {
  width: 100%;
  height: 100%;
  border-radius: 4px;
  background-color: #f5f7fa;
  display: block;
}

.image-error,
.image-loading {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  background-color: #f5f7fa;
}

.goods-detail {
  flex: 1;
  min-width: 0; /* 防止文本溢出 */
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
  flex-shrink: 0; /* 防止右侧信息被压缩 */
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
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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
  
  .image-container {
    width: 100%;
    height: auto;
    aspect-ratio: 1/1;
  }
  
  .contact-info p {
    white-space: normal;
  }
}
</style>