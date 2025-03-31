<template>
  <header class="app-header">
    <div class="header-container">
      <!-- 左侧logo和导航 -->
      <div class="header-left">
        <div class="logo">
          <img src="@/assets/logo.png" alt="校易淘" />
          <span class="logo-text">校易淘</span>
        </div>
        
        <el-menu
          mode="horizontal"
          :default-active="activeIndex"
          class="nav-menu"
          @select="handleSelect"
        >
          <el-menu-item index="1">首页</el-menu-item>
          <el-menu-item index="2">二手市场</el-menu-item>
          <el-menu-item index="3">校园服务</el-menu-item>
          <el-menu-item index="4">闲置发布</el-menu-item>
        </el-menu>
      </div>
      
      <!-- 中间搜索框 -->
      <div class="header-center">
        <el-input
          placeholder="搜索宝贝/用户"
          v-model="searchQuery"
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
      
      <!-- 右侧用户区 -->
      <div class="header-right">
        <!-- 发布按钮 -->
        <el-button 
          type="text" 
          class="publish-btn"
          @click="handlePublish"
        >
          <el-icon><Plus /></el-icon>
          <span>发布</span>
        </el-button>
        
        <!-- 登录状态显示 -->
        <template v-if="isLoggedIn">
          <el-dropdown>
            <span class="user-name">
              <!-- 用户头像：优先显示服务器返回的头像，否则显示默认头像 -->
              <el-avatar 
                :size="32" 
                :src="userInfo.avatar ? `http://localhost:8081${userInfo.avatar}` : 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
              />
              <span class="name">
                <!-- 数据加载时的旋转图标 -->
                <el-icon v-if="isLoading" class="loading-icon"><Loading /></el-icon>
                <!-- 显示处理后的用户名 -->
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
        
        <!-- 未登录状态显示 -->
        <div v-else class="login-area">
          <el-button 
            type="text" 
            class="login-btn"
            @click="handleLogin"
          >
            登录
          </el-button>
          <span class="divider">|</span>
          <el-button 
            type="text" 
            class="register-btn"
            @click="handleRegister"
          >
            注册
          </el-button>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus, Loading } from '@element-plus/icons-vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 当前激活的菜单项
const activeIndex = ref('1')
// 搜索框输入内容
const searchQuery = ref('')

/* 用户状态管理 */
const isLoggedIn = ref(false) // 登录状态标志
const isLoading = ref(true)   // 数据加载状态
const userInfo = ref({        // 用户信息对象
  username: '',
  nickname: '',
  avatar: ''
})

/**
 * 计算显示名称（优先显示昵称，其次用户名，最后显示默认文本）
 */
const displayName = computed(() => {
  if (isLoading.value) return '加载中...'
  return userInfo.value.nickname || userInfo.value.username || '未知用户'
})

/**
 * 获取用户信息
 */
const fetchUserInfo = async () => {
  try {
    // 先检查本地是否有token
    const token = localStorage.getItem('token')
    if (!token) {
      isLoggedIn.value = false
      isLoading.value = false
      return
    }
    
    // 请求用户信息接口
    const response = await axios.get('/api/user/info')
    // 兼容不同格式的响应数据（有些接口直接返回data，有些是response.data.data）
    const userData = response
    
    // 更新用户信息（设置默认值）
    userInfo.value = {
      username: userData?.username || '未知用户',
      nickname: userData?.nickname || userData?.username || '新用户',
      avatar: userData?.avatar || '' // 空字符串会使用默认头像
    }
    
    isLoggedIn.value = true
    isLoading.value = false
  } catch (error) {
    console.error('获取用户信息失败:', error)
    isLoggedIn.value = false
    isLoading.value = false
  }
}

/**
 * 菜单选择处理
 */
const handleSelect = (index) => {
  console.log('选中菜单:', index)
  // 这里可以添加导航逻辑
  switch(index) {
    case '1':
      router.push('/')
      break
    case '2':
      router.push('/market')
      break
    case '3':
      router.push('/services')
      break
    case '4':
      router.push('/publish')
      break
  }
}

/**
 * 搜索处理
 */
const handleSearch = () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  console.log('搜索:', searchQuery.value)
  // 实际项目中这里应该跳转到搜索页面或触发搜索
}

/**
 * 发布按钮处理
 */
const handlePublish = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  console.log('点击发布')
  router.push('/publish')
}

/**
 * 登录跳转
 */
const handleLogin = () => {
  router.push('/login')
}

/**
 * 注册跳转
 */
const handleRegister = () => {
  router.push('/register')
}

/**
 * 跳转到个人中心
 */
const goToProfile = () => {
  router.push({ name: 'Profile' }) // 命名路由
}

/**
 * 退出登录
 */
const logout = () => {
  localStorage.removeItem('token')  // 清除token
  isLoggedIn.value = false         // 更新登录状态
  userInfo.value = {               // 清空用户信息
    username: '',
    nickname: '',
    avatar: ''
  }
  ElMessage.success('已退出登录')  // 提示信息
  router.push('/login')            // 跳转到登录页
}

// 组件挂载时获取用户信息
onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
/* 头部容器样式 */
.app-header {
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 1000;
}

/* 头部内容容器 */
.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  padding: 0 20px;
}

/* 左侧区域样式 */
.header-left {
  display: flex;
  align-items: center;
  height: 100%;
}

/* logo样式 */
.logo {
  display: flex;
  align-items: center;
  margin-right: 30px;
  cursor: pointer;
}

.logo img {
  height: 36px;
  margin-right: 8px;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  color: #ff5000;
}

/* 导航菜单样式 */
.nav-menu {
  border-bottom: none;
  height: 100%;
}

.nav-menu .el-menu-item {
  height: 100%;
  font-size: 16px;
  padding: 0 15px;
}

/* 中间搜索区域 */
.header-center {
  flex: 1;
  max-width: 500px;
  margin: 0 20px;
}

.search-input {
  width: 100%;
}

.search-input :deep(.el-input-group__append) {
  background-color: #ff5000;
  color: white;
  border-color: #ff5000;
}

/* 右侧区域样式 */
.header-right {
  display: flex;
  align-items: center;
}

/* 发布按钮样式 */
.publish-btn {
  margin-right: 20px;
  color: #ff5000;
  font-weight: bold;
}

.publish-btn span {
  margin-left: 5px;
}

/* 用户信息区域样式 */
.user-name {
  display: flex;
  align-items: center;
  cursor: pointer;
  margin-left: 15px;
}

.user-name .name {
  margin-left: 8px;
  font-size: 14px;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 加载动画 */
.loading-icon {
  animation: rotating 1s linear infinite;
  margin-right: 5px;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 登录/注册区域样式 */
.login-area {
  display: flex;
  align-items: center;
}

.divider {
  color: #ddd;
  margin: 0 10px;
}

.login-btn, .register-btn {
  padding: 0 5px;
  color: #666;
}

.login-btn:hover, .register-btn:hover {
  color: #ff5000;
}

/* 下拉菜单样式调整 */
.el-dropdown-menu__item {
  font-size: 14px;
  padding: 0 20px;
  height: 36px;
  line-height: 36px;
}
</style>