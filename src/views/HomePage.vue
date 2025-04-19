<template>
  <el-container class="home-container">
    <!-- 侧边栏必须包裹在 el-aside 中 -->
    <el-aside :width="asideWidth">
      <sidebar :collapsed="isCollapsed" />
    </el-aside>

    <!-- 主容器 -->
    <el-container direction="vertical">
      <!-- 顶部导航栏 -->
      <el-header height="60px">
        <app-header @toggle-sidebar="handleToggleSidebar" />
      </el-header>

      <!-- 内容区域 -->
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import Sidebar from '@/components/layout/Sidebar.vue'
import AppHeader from '@/components/layout/AppHeader.vue'
import { ref, computed } from 'vue'
const isCollapsed = ref(false)
const asideWidth = computed(() => isCollapsed.value ? '64px' : '220px')
const handleToggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
}
</script>

<style scoped>
.home-container {
  height: 100vh;
}

.el-aside {
  background: #ffffff;
  border-right: 1px solid #e6e6e6;
  transition: width 0.1s ease-in-out; /* 控制动画时间 */
}

.el-header {
  background: #ffffff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  z-index: 1;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto; /* 添加滚动控制 */
}
</style>