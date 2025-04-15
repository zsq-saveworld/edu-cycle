<template>
    <div class="order-container">
      <el-card class="order-card">
        <template #header>
          <div class="card-header">
            <span>{{ isSeller ? '我的销售订单' : '我的购买订单' }}</span>
          </div>
        </template>
  
        <el-table :data="orderList" v-loading="loading">
          <el-table-column label="商品信息" width="300">
            <template #default="{row}">
              <div class="goods-info">
                <img :src="getGoodsImage(row.goods.mainImage)" class="goods-thumb"/>
                <span class="description">{{ row.goods.description }}</span>
              </div>
            </template>
          </el-table-column>
          
          <el-table-column label="交易对象">
            <template #default="{row}">
              {{ isSeller ? row.buyer.nickname : row.seller.nickname }}
            </template>
          </el-table-column>
  
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="{row}">¥{{ formatPrice(row.amount) }}</template>
          </el-table-column>
  
          <el-table-column label="联系信息">
            <template #default="{row}">
              <div class="contact-info">
                <p>寝室：{{ row.dorm }}</p>
                <p>电话：{{ row.phone }}</p>
                <p>备注：{{ row.remark || '无' }}</p>
              </div>
            </template>
          </el-table-column>
  
          <el-table-column label="操作" width="160">
            <template #default="{row}">
              <el-button 
                v-if="canComplete(row)"
                type="success" 
                size="small"
                @click="handleComplete(row.orderId)"
              >{{ completeButtonText }}</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import axios from '@/utils/axios'
  import dayjs from 'dayjs'
  
  const BASE_URL = 'http://localhost:8081'
  
  // 响应式数据
  const orderList = ref([])
  const loading = ref(true)
  const isSeller = ref(false)
  
  // 方法定义
  const getGoodsImage = (path) => {
    if (!path) return `${BASE_URL}/default-goods.png`
    return `${BASE_URL}/goods${path}`
  }
  
  const formatPrice = (price) => {
    return Number(price).toFixed(2)
  }
  
  const fetchOrders = async () => {
    try {
      loading.value = true
      const response = await axios.get('/api/orders/my')
      orderList.value = response.data || []
      isSeller.value = response.data.some(o => o.seller.userId === user.userId)
    } catch (error) {
      console.error('获取订单失败:', error)
    } finally {
      loading.value = false
    }
  }
  
  const canComplete = (row) => {
    if (isSeller.value) {
      return row.status === 'PAID'
    }
    return row.status === 'PAID' && row.completeStatus === 0
  }
  
  const handleComplete = async (orderId) => {
    try {
      await axios.put(`/api/orders/complete/${orderId}`)
      ElMessage.success('操作成功')
      fetchOrders()
    } catch (error) {
      ElMessage.error('操作失败')
    }
  }
  
  const completeButtonText = computed(() => {
    return isSeller.value ? '确认发货' : '确认收货'
  })
  
  onMounted(() => {
    fetchOrders()
  })
  </script>
  
  <style scoped>
  .order-container {
    padding: 20px;
  }
  
  .order-card {
    max-width: 1200px;
    margin: 0 auto;
  }
  
  .goods-info {
    display: flex;
    align-items: center;
  }
  
  .goods-thumb {
    width: 60px;
    height: 60px;
    margin-right: 10px;
    border-radius: 4px;
  }
  
  .description {
    flex: 1;
    font-size: 14px;
    line-height: 1.4;
  }
  
  .contact-info p {
    margin: 4px 0;
  }
  </style>