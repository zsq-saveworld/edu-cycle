<template>
  <div class="main-container">
    <HeaderComponent :activeIndex="'1'" />
    
    <!-- 主体内容区域 -->
    <div class="content-container">
      <!-- 左侧分类导航 -->
      <div class="left-category">
        <div class="category-title">商品分类</div>
        <ul class="category-list">
          <li 
            v-for="(category, index) in categories" 
            :key="index" 
            class="category-item"
            @click="handleCategoryClick(category)"
          >
            <img :src="category.icon" class="category-icon" />
            <span>{{ category.name }}</span>
          </li>
        </ul>
      </div>
      
      <!-- 中间轮播图 -->
      <div class="middle-carousel">
        <el-carousel :interval="4000" height="300px">
          <el-carousel-item v-for="(item, index) in carouselItems" :key="index">
            <img :src="item.image" class="carousel-image" />
          </el-carousel-item>
        </el-carousel>
      </div>
      
      <!-- 右侧新闻公告 -->
      <div class="right-news">
        <div class="news-title">校园快讯</div>
        <ul class="news-list">
          <li 
            v-for="(news, index) in newsList" 
            :key="index" 
            class="news-item"
            @click="handleNewsClick(news.id)"
          >
            <span :class="{ 'hot': news.hot }">{{ news.title }}</span>
            <span class="news-time">{{ news.time }}</span>
          </li>
        </ul>
      </div>
    </div>

    <!-- 新增的底部轮播图模块 -->
    <div class="bottom-carousel-container">
      <el-carousel :interval="4000" height="400px"> <!-- 这里可以调整高度 -->
        <el-carousel-item v-for="(item, index) in bottomCarouselItems" :key="index">
          <img :src="item.image" class="bottom-carousel-image" />
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 猜你喜欢推荐区域 -->
    <div class="bottom-recommend">
      <div class="recommend-header">
        <img src="@/assets/Love.png" class="love-icon" />
        <div class="recommend-text">
          <div class="recommend-title">猜你喜欢</div>
          <div class="recommend-subtitle">精选商品推荐</div>
        </div>
      </div>
      
      <div class="recommend-container">
        <div v-loading="loadingRecommendations" class="goods-grid">
          <div 
            v-for="item in recommendedGoods" 
            :key="item.goodsId" 
            class="goods-item"
            @click="goToDetail(item.goodsId)"
          >
            <div class="image-container">
              <img 
                :src="getImageUrl(item.mainImage)" 
                class="goods-image"
                @error="handleImageError"
              />
              <div class="status-tag">
                <el-tag type="success" size="small">出售中</el-tag>
              </div>
            </div>
            
            <div class="goods-info">
              <div class="price-section">
                <span class="current-price">¥{{ formatPrice(item.discountPrice ?? item.price) }}</span>
                <del v-if="item.discountPrice !== undefined && item.discountPrice !== null" class="original-price">¥{{ formatPrice(item.price) }}</del>
              </div>
              <div class="description">{{ item.description || '无描述' }}</div>
              <div class="meta-info">
                <span>浏览 {{ item.viewCount || 0 }}</span>
                <span>发布于 {{ formatTime(item.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>

        <el-empty 
          v-if="!loadingRecommendations && recommendedGoods.length === 0" 
          description="暂无推荐商品"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import axios from '@/utils/axios'
import config from '@/config'

// 商品分类图标导入
import user from '@/assets/user.png'
import bag from '@/assets/Shopping Bag.png'
import book from '@/assets/book.png'
import menu from '@/assets/Menu Square.png'
import photo from '@/assets/photo.png'
import cloth from '@/assets/cloth.png'
import lun from '@/assets/lun.png'
import lun2 from '@/assets/lun2.png'
import lun3 from '@/assets/lun3.png'
import lun4 from '@/assets/lun4.png'
import lun5 from '@/assets/lun5.png'
import lun6 from '@/assets/lun6.png'

const router = useRouter()
const BASE_URL = config.BASE_URL

// 当前激活的菜单项
const activeIndex = ref('1')

/* 首页数据 */
const categories = ref([
  { name: '数码产品', icon: photo, id: 1 },
  { name: '个护美妆', icon: bag, id: 2 },
  { name: '书籍潮玩', icon: book, id: 3 },
  { name: '服饰潮鞋', icon: cloth, id: 4 },
  { name: '其他产品', icon: menu, id: 5 }
])

const carouselItems = ref([
  { image: lun },
  { image: lun2 },
  { image: lun3 }
])

// 新增的底部轮播图数据
const bottomCarouselItems = ref([
  { image: lun4 },
  { image: lun5 },
  { image: lun6 }
])

// 校园特色新闻
const newsList = ref([
  { title: '二手收音机、单词书置换专场', time: '04-15', hot: true, id: 'radio' },
  { title: '学长学姐二手教材/笔记大放送', time: '04-10', hot: true, id: 'kaoyan' },
  { title: '带不走的青春，留给学弟学妹', time: '04-05', id: 'graduation' },
  { title: '校园跳蚤市场本周六在操场举行', time: '04-03', id: 'market' },
  { title: '【限时特惠】宿舍神器毕业清仓', time: '04-01', id: 'dorm' },
  { title: '校园文创作品征集活动', time: '03-28', id: 'culture' }
])

const recommendedGoods = ref([])
const loadingRecommendations = ref(false)

const handleCategoryClick = (category) => {
  const categoryMap = {
    '数码产品': 'digital',
    '个护美妆': 'beauty',
    '书籍潮玩': 'book_toy',
    '服饰潮鞋': 'clothing',
    '其他产品': 'others'
  }
  
  router.push({ 
    path: '/market', 
    query: { 
      category: categoryMap[category.name] || 'all'
    }
  })
}

const handleNewsClick = (id) => {
  router.push({ 
    path: '/announcement', 
    query: { 
      id,
      from: 'home'
    } 
  })
}

const handleImageError = (e) => {
  e.target.src = '/default-goods.png'
}

const formatTime = (timeStr) => {
  try {
    return dayjs(timeStr).isValid() 
      ? dayjs(timeStr).format('YYYY-MM-DD')
      : '未知时间'
  } catch {
    return '未知时间'
  }
}

const formatPrice = (price) => {
  return Number(price || 0).toFixed(2)
}

const getImageUrl = (imgPath) => {
  if (!imgPath) return '@/assets/default.jpg';
  if (imgPath.startsWith('http')) return imgPath;
  return `${BASE_URL}/goods/${imgPath.replace(/^\//, '')}`;
}

const fetchRandomGoods = async () => {
  try {
    loadingRecommendations.value = true;
    
    const response = await axios.get(`${config.API_PREFIX}/goods/random`, {
      params: { count: 5 }
    });

    // 兼容多种响应格式
    const goodsData = response.data?.data || response.data || response;
    
    if (!Array.isArray(goodsData)) {
      throw new Error('获取的商品数据不是数组格式');
    }

    recommendedGoods.value = goodsData.map(item => ({
      ...item,
      goodsId: item.goodsId || Math.random().toString(36).substr(2, 9),
      price: Number(item.price) || 0,
      discountPrice: item.discountPrice !== undefined ? Number(item.discountPrice) : undefined,
      mainImage: getImageUrl(item.mainImage || (item.images?.[0])),
      description: item.description || '无描述',
      viewCount: item.viewCount || 0,
      createdAt: item.createdAt || new Date().toISOString()
    }));

  } catch (error) {
    console.error('获取推荐商品失败:', error);
    recommendedGoods.value = [];
    ElMessage.error('推荐商品加载失败，请稍后重试');
  } finally {
    loadingRecommendations.value = false;
  }
}

const goToDetail = (goodsId) => {
  router.push(`/detail/${goodsId}`)
}

onMounted(() => {
  fetchRandomGoods()
})
</script>

<style scoped src="@/css/shopping.css"></style>