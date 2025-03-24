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
              <el-avatar :size="32" :src="userAvatar" />
              <span class="name">校小二</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
  </template>
  
  <script setup>
  import { Expand } from '@element-plus/icons-vue'
  
  const emit = defineEmits(['toggle-sidebar'])
  
  const toggleSidebar = () => {
    emit('toggle-sidebar')
  }
  
  const logout = () => {
    // 退出登录逻辑
    localStorage.removeItem('token')
    window.location.href = '/login'
  }
  
  // 用户头像（示例）
  const userAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
  </script>
  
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