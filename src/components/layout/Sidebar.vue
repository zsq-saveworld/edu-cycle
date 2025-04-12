<template>
   <el-aside width="230px" class="app-sidebar" :class="{ 'collapsed': collapsed }">
    <div class="logo">
      <img class="logo-main" src="@/assets/logo.png">
      <img class="logo-text" src="@/assets/logofont.png" v-show="!collapsed"/>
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
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative; /* 新增，为子元素定位提供基准 */
  height: 120px; /* 增加高度以容纳重叠的图片 */
}

.logo-main {
  width: 80px; /* 放大主logo */
  height: 80px;
  object-fit: contain;
  position: relative; /* 允许z-index生效 */
  z-index: 2; /* 主logo在上层 */
  margin-bottom: 10px; /* 让文字logo向上移动20px */
  transition: all 0.3s ease;
}

.logo-text {
  width: 100px; /* 放大文字logo */
  height: auto; /* 保持原始比例 */
  object-fit: contain;
  position: relative;
  z-index: 1; /* 文字logo在下层 */
  transition: all 0.3s ease;
}

/* 折叠状态下的调整 */
.app-sidebar.collapsed .logo {
  padding: 15px;
  height: 80px; /* 折叠时减小高度 */
}

.app-sidebar.collapsed .logo-main {
  width: 50px !important;
  height: 50px !important;
  margin-bottom: 0; /* 折叠时取消重叠 */
}

.app-sidebar.collapsed .logo-text {
  display: none; /* 折叠时隐藏文字logo */
}
  
  h1 {
    font-size: 18px;
    color: #303133;
    margin: 0;
    font-weight: 600;
    text-align: center; /* 确保文字居中 */
    width: 100%; /* 占据整行 */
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