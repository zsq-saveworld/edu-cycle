<template>
  <el-aside width="220px" class="app-sidebar" :class="{ 'collapsed': collapsed }">
    <div class="logo">
      <img :style="{width: collapsed ? '36px' : '60px'}" src="@/assets/logo.png">
      <h1 v-show="!collapsed">校易淘</h1>
    </div>

    <!-- 导航菜单 -->
    <el-menu
    :collapse="collapsed"
      :collapse-transition="false"
      router
      :default-active="$route.path"
    >
      <!-- 工作台菜单 -->
      <el-menu-item index="/home/workbench">
        <el-icon><Monitor /></el-icon>
        <span>工作台</span>
      </el-menu-item>

      <!-- 商品管理 -->
      <el-sub-menu index="goods-management">
        <template #title>
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </template>
        <el-menu-item index="/home/goods/list">
          <el-icon><List /></el-icon>
          <span>我的发布</span>
        </el-menu-item>
        <el-menu-item index="/home/goods/publish">
          <el-icon><CirclePlus /></el-icon>
          <span>新品发布</span>
        </el-menu-item>
        <el-menu-item index="/home/goods/review">
          <el-icon><Finished /></el-icon>
          <span>商品审核</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 交易管理 -->
      <el-menu-item index="/home/orders">
        <el-icon><SoldOut /></el-icon>
        <span>交易订单</span>
      </el-menu-item>

      <!-- 数据统计 -->
      <el-sub-menu index="data-analysis">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>数据分析</span>
        </template>
        <el-menu-item index="/home/data/daily">每日统计</el-menu-item>
        <el-menu-item index="/home/data/weekly">周度报表</el-menu-item>
      </el-sub-menu>

      <!-- 个人中心 -->
      <el-menu-item index="/home/profile">
        <el-icon><User /></el-icon>
        <span>个人中心</span>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup>
import {
  Monitor,
  Goods,
  List,
  CirclePlus,
  Finished,
  SoldOut,
  DataAnalysis,
  User
} from '@element-plus/icons-vue'
defineProps({
  collapsed: Boolean
})
</script>

<style scoped>
.app-sidebar {
  background: #fff;
  border-right: 1px solid #e6e6e6;
  height: 90vh;
  transition: width 0.3s ease;
}

.logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #eee;
  
  img {
    width: 60px;
    margin-bottom: 15px;
    transition: transform 0.3s ease;
  }
  
  h1 {
    font-size: 18px;
    color: #303133;
    margin: 0;
    font-weight: 600;
  }
}

.sidebar-menu {
  border-right: none;
}

.el-menu-item.is-active {
  background-color: #f0f7ff !important;
}

.el-menu-item:hover {
  background-color: #f5f7fa;
}
</style>