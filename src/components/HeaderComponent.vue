<template>
  <header class="app-header">
    <div class="header-container">
      <div class="header-left">
        <div class="logo">
          <img src="@/assets/logo.png"/>
        </div>
        
        <el-menu
          mode="horizontal"
          :default-active="activeIndex"
          class="nav-menu"
          @select="handleSelect"
        >
          <el-menu-item index="1">首页</el-menu-item>
          <el-menu-item index="2">二手市场</el-menu-item>
          <el-menu-item index="3" class="campus-service-item">
            <img 
              src="@/assets/activity.png" 
              alt="活动"
              class="campus-service-icon"
            />
          </el-menu-item>
          <el-menu-item index="4">常见问题</el-menu-item>
        </el-menu>
      </div>
      
      <div class="header-center">
        <el-input
          placeholder="搜索宝贝"
          v-model="searchQuery"
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" class="search-btn" />
          </template>
        </el-input>
      </div>
      
      <div class="header-right">
        <el-button 
          type="text" 
          class="publish-btn"
          @click="handlePublish"
        >
          <el-icon><Plus /></el-icon>
          <span>发布</span>
        </el-button>
        
        <template v-if="isLoggedIn">
          <el-dropdown>
            <span class="user-name">
              <el-avatar 
                :size="32" 
                :src="userInfo.avatar ? getFullImageUrl(userInfo.avatar) : '@/assets/default.jpg'"
              />
              <span class="name">
                <el-icon v-if="isLoading" class="loading-icon"><Loading /></el-icon>
                {{ displayName }}
              </span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToProfile">个人中心</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        
        <div v-else class="login-area">
          <el-button type="text" class="login-btn" @click="handleLogin">登录</el-button>
          <span class="divider">|</span>
          <el-button type="text" class="register-btn" @click="handleRegister">注册</el-button>
        </div>
        
        <!-- AI助手按钮 -->
        <div class="ai-assistant-button" @click="goToChat">
          <div class="ai-button-content">
            <span class="ai-text">AI CC</span>
            <img src="@/assets/AILOGO.jpg" alt="AI助手" />
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Plus, Loading } from '@element-plus/icons-vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import config from '@/config'

const router = useRouter()
const route = useRoute() 

// 常量定义
const defaultAvatar = '@/assets/default.jpg'

// 响应式数据
const isLoggedIn = ref(false)
const isLoading = ref(true)
const userInfo = ref({
  username: '',
  nickname: '',
  avatar: ''
})
const searchQuery = ref(route.query.keyword || '')  
const props = defineProps({
  activeIndex: {
    type: String,
    default: '1'
  }
})

// 计算属性
const displayName = computed(() => {
  if (isLoading.value) return '加载中...'
  return userInfo.value.nickname || userInfo.value.username || '未知用户'
})

// 修改头像URL处理方法
const getFullImageUrl = (path) => {
  if (!path) return defaultAvatar
  if (path.startsWith('http')) return path
  // 规范化路径：移除开头的斜杠
  const normalizedPath = path.replace(/^\//, '')
  return `${config.OSS_BASE_URL}/${normalizedPath}`
}

const fetchUserInfo = async () => {
  try {
    isLoading.value = true
    const token = localStorage.getItem('token')
    if (!token) {
      isLoggedIn.value = false
      isLoading.value = false
      return
    }
    
    const response = await axios.get('/api/user/info')
    const userData = response.data || response
    
    userInfo.value = {
      username: userData?.username || '未知用户',
      nickname: userData?.nickname || userData?.username || '新用户',
      avatar: userData?.avatar || ''
    }
    
    isLoggedIn.value = true
  } catch (error) {
    console.error('获取用户信息失败:', error)
    isLoggedIn.value = false
    localStorage.removeItem('token')
  } finally {
    isLoading.value = false
  }
}

const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  router.push({ 
    path: '/market', 
    query: { 
      ...route.query,  // 保留现有查询参数
      keyword: searchQuery.value 
    }
  })
}

const handleSelect = (index) => {
  switch(index) {
    case '1': router.push('/shopping'); break
    case '2': router.push('/market'); break
    case '3': router.push('/exchange'); break
    case '4': router.push('/faq'); break
    
    default: ElMessage.info('功能开发中，敬请期待！')
  }
}

const handlePublish = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/home/goods/publish')
}

const handleLogin = () => router.push('/login')
const handleRegister = () => router.push('/register')
const goToProfile = () => router.push({ name: 'Profile' })

const logout = () => {
  localStorage.removeItem('token')
  isLoggedIn.value = false
  userInfo.value = { username: '', nickname: '', avatar: '' }
  ElMessage.success('已退出登录')
  router.push('/login')
}

// AI助手跳转
const goToChat = () => {
  router.push('/chat')
}

// 初始化用户信息
onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped src="@/styles/header.css"></style>

<style scoped>
.ai-assistant-button {
  cursor: pointer;
  margin-left: 15px;
  transition: transform 0.2s ease;
}

.ai-assistant-button:hover {
  transform: scale(1.05);
}

.ai-button-content {
  background: linear-gradient(45deg, #ff6b00, #ff8c00);
  border-radius: 20px;
  display: flex;
  align-items: center;
  padding: 5px 10px;
  box-shadow: 0 2px 8px rgba(255, 107, 0, 0.3);
}

.ai-text {
  color: white;
  font-weight: bold;
  font-size: 12px;
  margin-right: 5px;
  white-space: nowrap;
}

.ai-button-content img {
  width: 30px;
  height: 30px;
  object-fit: cover;
  border-radius: 50%;
}
</style>