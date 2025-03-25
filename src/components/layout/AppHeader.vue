<template>
  <header class="app-header">
    <div class="header-content">
      <el-button text class="menu-btn" @click="toggleSidebar">
        <el-icon><Expand /></el-icon>
      </el-button>
      <h1 class="title">校易淘</h1>
      <div class="user-info">
        <el-dropdown>
          <span class="user-name">
            <el-avatar :size="32" :src="userInfo.avatar" />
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
import { Expand, Loading } from '@element-plus/icons-vue'
import axios from '@/utils/axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const emit = defineEmits(['toggle-sidebar'])

// 用户信息状态
const userInfo = ref({
  username: '',
  nickname: '',
  avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
})
const isLoading = ref(true)

// 计算显示名称
const displayName = computed(() => {
  if (isLoading.value) return '加载中...'
  return userInfo.value.nickname || userInfo.value.username || '未知用户'
})

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    console.log('开始获取用户信息...')
    const { data } = await axios.get('/user/info')
    console.log('接口响应数据:', data)
    
    if (!data) throw new Error('空响应数据')
    
    userInfo.value = {
      username: data.username || '未设置用户名',
      nickname: data.nickname || data.username || '未设置昵称',
      avatar: data.avatar || userInfo.value.avatar
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('用户信息加载失败')
  } finally {
    isLoading.value = false
    console.log('当前用户信息:', userInfo.value)
  }
}

// 退出登录（保留原始逻辑并优化）
const logout = () => {
  // 1. 清除本地存储
  localStorage.removeItem('token')
  
  // 2. 显示退出反馈
  ElMessage.success('已退出登录')
  
  // 3. 强制刷新页面确保状态清除
  window.location.href = '/login'
  
  // 可选：如果希望使用路由跳转（不强制刷新）
  // router.replace('/login').then(() => window.location.reload())
}

// 导航到个人中心
const goToProfile = () => {
  router.push('/home/profile')
}

// 侧边栏切换
const toggleSidebar = () => {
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

/* 原有样式保持不变 */
</style>

<!-- 样式保持不变 -->
  
  <style scoped>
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