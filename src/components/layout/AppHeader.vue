<template>
  <header class="app-header">
    <div class="header-content">
      <el-button text class="menu-btn" @click="toggleSidebar">
        <el-icon :size="20">
          <!-- 确保使用正确的图标组件 -->
          <Fold v-if="!isCollapsed" />
          <Expand v-else />
        </el-icon>
      </el-button>
      <h1 class="title">校易淘</h1>
      <div class="user-info">
        <el-dropdown>
          <span class="user-name">
            <el-avatar 
              :size="32" 
              :src="userInfo.avatar ? getAvatarUrl(userInfo.avatar) : '@/assets/user.png'"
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
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading, Fold, Expand } from '@element-plus/icons-vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'
import config from '@/config'
const router = useRouter()
const emit = defineEmits(['toggle-sidebar'])

// 修改头像URL处理方法
const getAvatarUrl = (path) => {
  if (!path) return '@/assets/user.png'
  if (path.startsWith('http')) return path
  // 规范化路径：移除开头的斜杠
  const normalizedPath = path.replace(/^\//, '')
  // 修改：移除路径中的"avatar/"
  return `${config.OSS_BASE_URL}/${normalizedPath}`
}

// 用户信息状态
const userInfo = ref({
  username: '',
  nickname: '',
  avatar: '@/assets/user.png'
})
const isLoading = ref(true)
const isCollapsed = ref(false)

// 计算显示名称
const displayName = computed(() => {
  if (isLoading.value) return '加载中...'
  return userInfo.value.nickname || userInfo.value.username || '未知用户'
})

// 获取用户信息方法
const fetchUserInfo = async () => {
  try {
    const response = await axios.get('/api/user/info')
    console.log('[调试] 完整响应:', response)

    const backendData = response
    console.log('[调试] 用户数据:', backendData)

    userInfo.value = {
      username: backendData?.username || '未知用户',
      nickname: backendData?.nickname || backendData?.username || '新用户',
      avatar: backendData?.avatar || '@/assets/user.png'
    }
    
    isLoading.value = false
  } catch (error) {
    console.error('获取用户信息失败:', error)
    userInfo.value.username = localStorage.getItem('username') || '未知用户'
    isLoading.value = false
  }
}

// 退出登录
const logout = () => {
  // 1. 清除本地存储
  localStorage.removeItem('token')
  
  // 2. 显示退出反馈
  ElMessage.success('已退出登录')
  
  // 3. 强制刷新页面确保状态清除
  window.location.href = '/login'
}

// 导航到个人中心
const goToProfile = () => {
  router.push('/home/profile')
}

// 侧边栏切换
const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
  emit('toggle-sidebar')
}

onMounted(() => {
  console.log('组件挂载，开始获取用户信息')
  fetchUserInfo()
})
</script>

<style scoped>
.loading-icon {
  animation: rotating 1s linear infinite;
  margin-right: 5px;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.app-header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}

.header-content {
  display: flex;
  align-items: center;
  height: 60px;
}
.menu-btn {
  font-size: 20px;
  margin-right: 20px;
}
.title {
  font-size: 18px;
  color: #333;
  flex: 1;
}
.user-info {
  display: flex;
  align-items: center;
}
.user-name {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.name {
  margin-left: 8px;
}
</style>