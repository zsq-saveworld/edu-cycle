<template>
    <div class="announcement-container">
      <HeaderComponent :activeIndex="'3'" />
      
      <div class="announcement-content">
        <!-- 返回按钮 -->
        <div class="back-button" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回首页</span>
        </div>
        
        <!-- 公告标题区 -->
        <div class="announcement-header">
          <h1 class="title">校园快讯</h1>
          <div class="subtitle">Campus News & Announcements</div>
        </div>
        
        <!-- 公告内容区 -->
        <div class="announcement-body">
          <!-- 左侧导航 -->
          <div class="announcement-nav">
            <div 
              v-for="item in announcements" 
              :key="item.id"
              :class="['nav-item', { 'active': activeId === item.id }]"
              @click="switchAnnouncement(item.id)"
            >
              <div class="nav-title">{{ item.title }}</div>
              <div class="nav-date">{{ item.date }}</div>
            </div>
          </div>
          
          <!-- 右侧内容 -->
          <div class="announcement-details">
            <template v-if="activeAnnouncement">
              <!-- 当前公告内容 -->
              <div class="current-announcement">
                <h2 class="current-title">{{ activeAnnouncement.title }}</h2>
                <div class="current-meta">
                  <span class="publish-time">{{ activeAnnouncement.date }}</span>
                  <el-tag v-if="activeAnnouncement.hot" type="danger" size="small">热门</el-tag>
                </div>
                
                <div class="current-content" v-html="activeAnnouncement.content"></div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useRouter, useRoute } from 'vue-router'
  import { ArrowLeft } from '@element-plus/icons-vue'
  import HeaderComponent from '@/components/HeaderComponent.vue'
  
  const router = useRouter()
  const route = useRoute()
  
  // 公告数据
  const announcements = ref([
    {
      id: 'radio',
      title: '四六级专区｜二手收音机、单词书置换专场',
      date: '2025-04-15',
      hot: true,
      content: `
        <p>随着2025年6月四六级考试的临近，许多同学需要准备收音机和英语学习资料。为了帮助大家节约成本，我们特别开设了四六级专区！</p>
        <p><strong>活动内容：</strong></p>
        <ul>
          <li>二手收音机交易：学长学姐用过的收音机，价格实惠</li>
          <li>英语学习资料交换：单词书、真题集、模拟题等</li>
          <li>听力技巧分享会：每周五晚7点，图书馆三楼</li>
        </ul>
        <p><strong>参与方式：</strong></p>
        <p>在"四六级专区"发布您的需求或闲置物品，或者直接前往跳蚤市场四六级专区摊位。</p>
        <p><strong>活动时间：</strong>2025年4月15日至5月30日</p>
      `
    },
    {
      id: 'kaoyan',
      title: '考研季｜学长学姐二手教材/笔记大放送',
      date: '2025-04-10',
      hot: true,
      content: `
        <p>2026年考研备战已经开始！为了帮助考研学子减轻负担，我们收集了多位高分学长学姐的考研资料：</p>
        <p><strong>资料包括：</strong></p>
        <ul>
          <li>考研政治/英语/数学教材</li>
          <li>专业课笔记和真题</li>
          <li>考研复习规划表</li>
          <li>复试经验分享手册</li>
        </ul>
        <p><strong>特别活动：</strong></p>
        <p>4月20日将在学生活动中心举办"考研经验交流会"，欢迎参加！</p>
      `
    },
    {
      id: 'graduation',
      title: '毕业季｜带不走的青春，留给学弟学妹',
      date: '2025-04-05',
      content: `
        <p>2025届毕业生离校在即，学长学姐们有许多带不走的物品，与其丢弃，不如留给需要的学弟学妹！</p>
        <p><strong>物品类型：</strong></p>
        <ul>
          <li>宿舍用品：台灯、风扇、收纳盒等</li>
          <li>学习用品：教材、参考书、文具等</li>
          <li>生活用品：自行车、健身器材等</li>
        </ul>
        <p><strong>捐赠方式：</strong></p>
        <p>1. 在平台发布您的物品信息<br>
        2. 参加4月25日的"毕业物品捐赠日"活动<br>
        3. 联系学生会志愿者上门收取</p>
      `
    },
    {
      id: 'market',
      title: '校园跳蚤市场本周六在操场举行',
      date: '2025-04-03',
      content: `
        <p>本学期首次校园跳蚤市场将于本周六(4月5日)上午9点至下午4点在东区操场举行！</p>
        <p><strong>活动亮点：</strong></p>
        <ul>
          <li>200+摊位，品类丰富</li>
          <li>特设"教材专区"和"数码专区"</li>
          <li>前50名入场者可获5元优惠券</li>
          <li>现场抽奖活动</li>
        </ul>
        <p><strong>摊位申请：</strong></p>
        <p>有意摆摊的同学请于4月4日前在学生事务中心报名。</p>
      `
    },
    {
      id: 'dorm',
      title: '【限时特惠】宿舍神器清仓',
      date: '2025-04-01',
      content: `
        <p>新学期宿舍用品特惠！多位学长学姐低价出售各种宿舍神器，机会难得！</p>
        <p><strong>热门商品：</strong></p>
        <ul>
          <li>床上桌、收纳架</li>
          <li>小功率电煮锅</li>
          <li>USB小风扇</li>
          <li>宿舍楼梯防滑垫</li>
          <li>多功能插线板</li>
        </ul>
        <p><strong>优惠活动：</strong></p>
        <p>即日起至4月15日，购买满50元减5元！</p>
      `
    },
    {
      id: 'culture',
      title: '校园文创作品征集活动',
      date: '2025-03-28',
      content: `
        <p>为庆祝建校75周年，现面向全校师生征集校园文创作品！</p>
        <p><strong>征集内容：</strong></p>
        <ul>
          <li>校园主题手工艺品</li>
          <li>校徽、校训创意设计</li>
          <li>校园风景绘画/摄影作品</li>
          <li>其他有创意的校园文化产品</li>
        </ul>
        <p><strong>参与方式：</strong></p>
        <p>将作品照片和说明发送至culture@school.edu，或直接提交至学生活动中心。</p>
        <p><strong>截止日期：</strong>2025年4月30日</p>
      `
    }
  ])
  
  // 当前激活的公告ID
  const activeId = ref(route.query.id || 'radio')
  
  // 计算属性
  const activeAnnouncement = computed(() => {
    return announcements.value.find(item => item.id === activeId.value)
  })
  
  // 方法
  const goBack = () => {
    if (route.query.from === 'home') {
      router.push('/shopping')
    } else {
      router.push('/market')
    }
  }
  
  const switchAnnouncement = (id) => {
    activeId.value = id
  }
  
  // 生命周期
  onMounted(() => {
    if (route.query.id) {
      activeId.value = route.query.id
    }
  })
  </script>
  
  <style scoped>
  .announcement-container {
    background-color: #f8f9fa;
    min-height: 100vh;
  }
  
  .announcement-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }
  
  .back-button {
    display: flex;
    align-items: center;
    color: #409eff;
    cursor: pointer;
    margin-bottom: 20px;
    font-size: 16px;
  }
  
  .back-button:hover {
    color: #79bbff;
  }
  
  .back-button .el-icon {
    margin-right: 5px;
  }
  
  .announcement-header {
    text-align: center;
    margin-bottom: 30px;
  }
  
  .announcement-header .title {
    font-size: 32px;
    color: #333;
    margin-bottom: 10px;
  }
  
  .announcement-header .subtitle {
    font-size: 16px;
    color: #999;
  }
  
  .announcement-body {
    display: flex;
    background-color: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    overflow: hidden;
  }
  
  .announcement-nav {
    width: 280px;
    border-right: 1px solid #eee;
    padding: 20px 0;
    background-color: #f5f7fa;
  }
  
  .nav-item {
    padding: 15px 20px;
    cursor: pointer;
    transition: all 0.3s;
    border-left: 3px solid transparent;
  }
  
  .nav-item:hover {
    background-color: #ecf5ff;
  }
  
  .nav-item.active {
    background-color: #ecf5ff;
    border-left: 3px solid #409eff;
  }
  
  .nav-title {
    font-size: 16px;
    color: #333;
    margin-bottom: 5px;
    font-weight: 500;
  }
  
  .nav-date {
    font-size: 12px;
    color: #999;
  }
  
  .announcement-details {
    flex: 1;
    padding: 30px;
    max-height: 80vh;
    overflow-y: auto;
  }
  
  .current-announcement {
    margin-bottom: 40px;
  }
  
  .current-title {
    font-size: 24px;
    color: #333;
    margin-bottom: 15px;
  }
  
  .current-meta {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    color: #999;
    font-size: 14px;
  }
  
  .current-meta .el-tag {
    margin-left: 10px;
  }
  
  .current-content {
    line-height: 1.8;
    color: #555;
  }
  
  .current-content p {
    margin-bottom: 15px;
  }
  
  .current-content ul {
    margin-bottom: 15px;
    padding-left: 20px;
  }
  
  .current-content li {
    margin-bottom: 8px;
  }
  </style>