<template>
  <div class="exchange-container">
    <!-- 顶部标语区 - 修改为图片背景 -->
    <div class="exchange-banner" :style="bannerStyle">
      <div class="banner-content">
        <el-button 
          type="primary" 
          plain 
          circle 
          class="back-btn"
          @click="goToShopping"
        >
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        
        <div class="slogan-container">
          <h1 class="main-slogan">校易淘 · 置换狂欢节</h1>
          <p class="sub-slogan">🎊 闲置交换派对 · 校园环保行动 🎊</p>
          <div class="activity-tags">
            <el-tag type="danger" effect="dark" size="small">火热进行中</el-tag>
            <el-tag type="warning" effect="dark" size="small">限时活动</el-tag>
          </div>
        </div>
      </div>
      
      <div class="banner-decoration">
        <div class="decoration-ball" v-for="i in 6" :key="i"></div>
      </div>
    </div>

    <!-- 活动公告 -->
    <div class="activity-notice">
      <el-alert 
        title="参与置换活动即有机会赢取校园环保达人称号和精美礼品！" 
        type="success"
        :closable="false"
        show-icon
      />
    </div>

    <!-- 商品展示区 -->
    <div class="exchange-content">
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner">
          <el-icon class="loading-icon"><Loading /></el-icon>
          <p>正在加载精彩置换商品...</p>
        </div>
      </div>

      <template v-else>
        <div v-if="exchangeList.length > 0" class="goods-grid">
          <div 
            v-for="(item, index) in exchangeList" 
            :key="item.goodsId || index" 
            class="exchange-item"
            @click="goToDetail(item.goodsId)"
          >
            <div class="image-container">
              <img 
                :src="getGoodsImageUrl(item)" 
                class="goods-image"
                @error="handleImageError($event, index)"
                loading="lazy"
              />
              <div class="status-tag">
                <el-tag type="danger" size="small" effect="dark">
                  <el-icon><Star /></el-icon>
                  热门置换
                </el-tag>
              </div>
              <div class="popular-tag" v-if="index < 3">
                <el-tag type="warning" effect="dark" size="small">TOP {{ index + 1 }}</el-tag>
              </div>
            </div>
            
            <div class="goods-info">
              <h3 class="item-title">{{ item.description || '未命名商品' }}</h3>
              <div class="exchange-section">
                <el-icon class="exchange-icon"><Refresh /></el-icon>
                <span class="exchange-text">{{ item.exchangeFor || "任何物品" }}</span>
              </div>
              <div class="description">{{ item.description || '暂无描述' }}</div>
              
              <div class="activity-progress">
                <div class="progress-text">
                  <el-icon><View /></el-icon>
                  <span>{{ item.viewCount || 0 }}人感兴趣</span>
                </div>
                <el-progress 
                  :percentage="Math.min((item.viewCount || 0) / 10, 100)" 
                  :stroke-width="6"
                  color="#ff7d7d"
                  :show-text="false"
                />
              </div>
              
              <div class="meta-info">
                <div class="item-time">
                  <el-icon><Clock /></el-icon>
                  <span>{{ formatTime(item.createdAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <el-empty 
          v-else
          description="暂无置换商品，快来发布第一个吧！"
          class="empty-tip"
        >
          <el-button type="primary" @click="goToShopping">返回二手市场</el-button>
        </el-empty>
      </template>
    </div>
    
    <!-- 活动规则 -->
    <div class="activity-rules">
      <h3><el-icon><Trophy /></el-icon> 活动规则</h3>
      <div class="rules-grid">
        <div class="rule-item">
          <div class="rule-icon">
            <el-icon><Medal /></el-icon>
          </div>
          <h4>环保达人</h4>
          <p>每月置换次数最多的用户将获得"校园环保达人"称号</p>
        </div>
        <div class="rule-item">
          <div class="rule-icon">
            <el-icon><Present /></el-icon>
          </div>
          <h4>惊喜礼品</h4>
          <p>每周人气最高的置换商品将获得校易淘提供的精美礼品</p>
        </div>
        <div class="rule-item">
          <div class="rule-icon">
            <el-icon><Star /></el-icon>
          </div>
          <h4>积分奖励</h4>
          <p>每次成功置换可获得积分，兑换校园周边礼品</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ArrowLeft, Refresh, Star, View, Clock, Loading, 
  Trophy, Medal, Present 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import axios from '@/utils/axios'
import config from '@/config'
import lun5 from '@/assets/lun5.png' // 导入背景图片

const router = useRouter()

// 响应式数据
const goodsList = ref([])
const loading = ref(false)

// 计算属性 - 筛选activity分类的商品
const exchangeList = computed(() => {
  return goodsList.value
    .filter(item => item.category === 'activity')
    .sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0))
})

// 添加背景图片样式
const bannerStyle = computed(() => ({
  background: `url(${lun5}) no-repeat center center`,
  backgroundSize: 'cover',
  position: 'relative'
}))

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

const handleImageError = (e) => {
  e.target.src = require('@/assets/default.jpg')
}

const formatTime = (timeStr) => {
  try {
    return dayjs(timeStr).isValid() 
      ? dayjs(timeStr).format('MM-DD HH:mm')
      : '未知时间'
  } catch {
    return '未知时间'
  }
}

const fetchExchangeGoods = async () => {
  try {
    loading.value = true
    
    // 请求所有商品数据
    const response = await axios.get(`${config.API_PREFIX}/goods/all`)
    
    // 数据处理 - 更健壮的处理方式
    let rawData = []
    if (Array.isArray(response)) {
      rawData = response
    } else if (response && Array.isArray(response.data)) {
      rawData = response.data
    } else if (response && response.data && response.data.list) {
      rawData = response.data.list
    }

    goodsList.value = rawData.map((item, index) => ({
      goodsId: item.goodsId || index,
      description: item.description || '未命名商品',
      category: item.category || 'activity',
      exchangeFor: item.exchangeFor || '任何物品',
      condition: item.condition || '未知',
      viewCount: item.viewCount || 0,
      createdAt: item.createdAt || new Date().toISOString(),
      mainImage: item.mainImage || (item.images && item.images[0]) || '',
      images: item.images || []
    }))
    
  } catch (error) {
    console.error('获取置换商品失败:', error)
    ElMessage.error('加载失败: ' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

const goToDetail = (goodsId) => {
  router.push(`/detail/${goodsId}`)
}

const goToShopping = () => {
  router.push('/shopping')
}

// 生命周期钩子
onMounted(() => {
  fetchExchangeGoods()
})
</script>

<style scoped>
.exchange-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.exchange-banner {
  background-position: center 20% !important;
  position: relative;
  padding: 40px 0;
  margin-bottom: 20px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
}

/* 添加半透明遮罩增强文字可读性 */
.exchange-banner::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.1);
  z-index: 1;
}

.banner-content {
  position: relative;
  display: flex;
  align-items: center;
  padding: 0 30px;
  z-index: 2;
}

.back-btn {
  margin-right: 20px;
  background: rgba(255,255,255,0.9);
  transition: all 0.3s;
}

.back-btn:hover {
  transform: scale(1.1);
  background: #fff;
}

.slogan-container {
  flex: 1;
  color: #fff;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.main-slogan {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
}

.sub-slogan {
  font-size: 18px;
  margin-bottom: 15px;
  font-weight: 500;
}

.activity-tags {
  display: flex;
  gap: 10px;
}

.banner-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 1;
}

.decoration-ball {
  position: absolute;
  background: rgba(255,255,255,0.15);
  border-radius: 50%;
  animation: float 15s infinite linear;
}

.decoration-ball:nth-child(1) {
  width: 80px;
  height: 80px;
  top: 20%;
  left: 10%;
  animation-delay: 0s;
}

.decoration-ball:nth-child(2) {
  width: 120px;
  height: 120px;
  top: 30%;
  right: 10%;
  animation-delay: 3s;
}

.decoration-ball:nth-child(3) {
  width: 60px;
  height: 60px;
  bottom: 20%;
  left: 15%;
  animation-delay: 6s;
}

.decoration-ball:nth-child(4) {
  width: 100px;
  height: 100px;
  bottom: 30%;
  right: 15%;
  animation-delay: 2s;
}

.decoration-ball:nth-child(5) {
  width: 50px;
  height: 50px;
  top: 50%;
  left: 20%;
  animation-delay: 4s;
}

.decoration-ball:nth-child(6) {
  width: 90px;
  height: 90px;
  top: 60%;
  right: 20%;
  animation-delay: 1s;
}

@keyframes float {
  0% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
  }
  100% {
    transform: translateY(0) rotate(360deg);
  }
}

.activity-notice {
  margin-bottom: 30px;
}

.exchange-content {
  padding: 20px 0 40px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.loading-spinner {
  text-align: center;
}

.loading-icon {
  font-size: 40px;
  color: #ff6b6b;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 25px;
}

.exchange-item {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
}

.exchange-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(255, 107, 107, 0.2);
}

.image-container {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.goods-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.exchange-item:hover .goods-image {
  transform: scale(1.1);
}

.status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.popular-tag {
  position: absolute;
  top: 10px;
  left: 10px;
}

.goods-info {
  padding: 18px;
}

.item-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 10px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.exchange-section {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 12px 0;
  padding: 10px 0;
  color: #ff6b6b;
  border-top: 1px dashed #eee;
  border-bottom: 1px dashed #eee;
}

.exchange-icon {
  font-size: 18px;
}

.exchange-text {
  font-size: 15px;
  font-weight: 500;
}

.description {
  font-size: 14px;
  color: #666;
  margin: 0 0 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-progress {
  margin: 15px 0;
}

.progress-text {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: #ff6b6b;
  margin-bottom: 5px;
}

.meta-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  font-size: 12px;
  color: #999;
}

.item-time {
  display: flex;
  align-items: center;
  gap: 5px;
}

.empty-tip {
  padding: 60px 0;
}

.activity-rules {
  background: #f9f9f9;
  border-radius: 12px;
  padding: 25px;
  margin-top: 30px;
}

.activity-rules h3 {
  font-size: 20px;
  color: #ff6b6b;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.rules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.rule-item {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.05);
  transition: all 0.3s;
}

.rule-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(255,107,107,0.1);
}

.rule-icon {
  width: 50px;
  height: 50px;
  margin: 0 auto 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffd6d6 0%, #ff8e8e 100%);
  border-radius: 50%;
  color: #fff;
  font-size: 24px;
}

.rule-item h4 {
  font-size: 16px;
  color: #ff6b6b;
  margin: 0 0 10px;
  text-align: center;
}

.rule-item p {
  font-size: 14px;
  color: #666;
  margin: 0;
  text-align: center;
}

@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    align-items: flex-start;
    padding: 20px;
  }
  
  .back-btn {
    margin-bottom: 15px;
    margin-right: 0;
  }
  
  .main-slogan {
    font-size: 26px;
  }
  
  .goods-grid {
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  }
  
  .rules-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .main-slogan {
    font-size: 24px;
  }
  
  .sub-slogan {
    font-size: 16px;
  }
  
  .goods-grid {
    grid-template-columns: 1fr;
  }
  
  .exchange-banner {
    padding: 30px 0;
  }
}
</style>