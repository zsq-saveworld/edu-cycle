<template>
  <el-aside width="230px" class="app-sidebar" :class="{ 'collapsed': collapsed }">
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
        
      </el-sub-menu>

      <!-- 交易管理 -->
      <el-menu-item index="/home/orders">
        <el-icon><SoldOut /></el-icon>
        <span>交易订单</span>
      </el-menu-item>

        <!-- 新增的二手市场 -->
        <el-menu-item index="/shopping">
        <el-icon><ShoppingCart /></el-icon>
        <span>二手市场</span>
      </el-menu-item>
      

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
  SoldOut,
  User,
  ShoppingCart
} from '@element-plus/icons-vue'
defineProps({
  collapsed: Boolean
})
</script>

<style scoped>
.logo {
  padding: 20px;
  border-bottom: 1px solid #eee;
  /* 新增flex布局设置 */
  display: flex;
  flex-direction: column;
  align-items: center; /* 水平居中 */
  justify-content: center; /* 垂直居中 */
  
  img {
    width: 60px;
    height: 60px; /* 固定高宽 */
    margin-bottom: 15px;
    transition: all 0.3s ease; /* 过渡所有属性 */
    object-fit: contain; /* 保持图片比例 */
    /* 移除不必要的flex设置 */
  }
  
  h1 {
    font-size: 18px;
    color: #303133;
    margin: 0;
    font-weight: 600;
    text-align: center; /* 确保文字居中 */
    width: 100%; /* 占据整行 */
  }
}

/* 折叠状态下的调整 */
.app-sidebar.collapsed .logo {
  padding: 12px; /* 缩小间距 */
  
  img {
    width: 36px !important;
    height: 36px !important;
    margin-bottom: 0; /* 折叠时移除下边距 */
  }
}
</style>