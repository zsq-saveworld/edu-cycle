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
          >
            <span :class="{ 'hot': news.hot }">{{ news.title }}</span>
            <span class="news-time">{{ news.time }}</span>
          </li>
        </ul>
      </div>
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
                <span class="current-price">¥{{ item.discountPrice || item.price }}</span>
                <del v-if="item.discountPrice" class="original-price">¥{{ item.price }}</del>
              </div>
              <div class="description">{{ item.description }}</div>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import HeaderComponent from '@/components/HeaderComponent.vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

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
import config from '@/config'
const router = useRouter()
const BASE_URL = config.BASE_URL

// 当前激活的菜单项
const activeIndex = ref('1')

/* 首页数据 */
const categories = ref([
  { 
    name: '数码产品', 
    icon: photo,
    id: 1 
  },
  { 
    name: '个护美妆', 
    icon: bag,
    id: 2 
  },
  { 
    name: '书籍潮玩', 
    icon: book,
    id: 3 
  },
  { 
    name: '服饰潮鞋', 
    icon: cloth,
    id: 4 
  },
  { 
    name: '其他产品', 
    icon: menu,
    id: 5 
  }
])

const carouselItems = ref([
  { 
    image: lun
  },
  { 
    image: lun2
  },
  { 
    image: lun3
  }
])

const newsList = ref([
  { 
    title: '【热销】服饰产品全场限时9折', 
    time: '03-15', 
    hot: true,
    id: 1 
  },
  { 
    title: '毕业季闲置交易活动开启', 
    time: '03-10',
    id: 2 
  },
  { 
    title: '【公告】平台交易规则更新', 
    time: '03-05',
    id: 3 
  },
  { 
    title: '【推荐】高性价比二手笔记本', 
    time: '03-01', 
    hot: true,
    id: 4 
  },
  { 
    title: '校园二手交易安全指南', 
    time: '02-28',
    id: 5 
  },
  { 
    title: '新学期二手教材回收活动', 
    time: '02-25',
    id: 6 
  }
])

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

const recommendedGoods = ref([])
const loadingRecommendations = ref(false)

const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-goods.png';
  if (imgPath.startsWith('http')) return imgPath;
  return `${BASE_URL}/goods/${imgPath.replace(/^\//, '')}`;
}

const fetchRandomGoods = async () => {
  try {
    loadingRecommendations.value = true;
    
    const { data } = await axios.get('${config.API_PREFIX}/goods/random', {
      params: { count: 5 },
      transformResponse: [function (data) {
        return JSON.parse(data) 
      }]
    });

    const goodsData = data.data || data;
    
    if (!Array.isArray(goodsData)) {
      throw new Error(`数据格式错误，获取到: ${typeof goodsData}`);
    }

    recommendedGoods.value = goodsData.map(item => ({
      ...item,
      mainImage: getImageUrl(item.mainImage),
      discountPrice: item.discountPrice ?? item.price,
      price: item.price,
      description: item.description || '无描述'
    }));

  } catch (error) {
    console.error('完整错误:', error);
    
    try {
      const fallbackResponse = await fetch(`${BASE_URL}${config.API_PREFIX}/goods/random?count=5`);
      const fallbackData = await fallbackResponse.json();
      recommendedGoods.value = Array.isArray(fallbackData) ? fallbackData : [];
    } catch (fallbackError) {
      recommendedGoods.value = [];
      ElMessage.error('商品加载失败，请刷新重试');
    }
    
  } finally {
    loadingRecommendations.value = false;
  }
}

onMounted(() => {
  fetchRandomGoods()
})

const goToDetail = (goodsId) => {
  router.push(`/detail/${goodsId}`)
}
</script>

<style scoped src="@/css/shopping.css"></style>