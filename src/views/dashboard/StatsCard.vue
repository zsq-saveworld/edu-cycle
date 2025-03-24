<template>
    <el-card class="stats-card">
      <div class="card-content">
        <div class="text">
          <div class="title">{{ title }}</div>
          <div class="value">{{ value }}</div>
        </div>
        <el-icon :color="color" :size="40">
          <component :is="iconMap[icon]" />
        </el-icon>
      </div>
    </el-card>
  </template>
  
  <script setup>
  import {
    Money,
    Document,
    Goods
  } from '@element-plus/icons-vue'
  
  const props = defineProps({
    title: String,
    value: [String, Number],
    icon: String,
    color: String
  })
  
  const iconMap = {
    money: Money,
    document: Document,
    goods: Goods
  }
  </script>
  
  <style scoped>
  .stats-card {
    margin-bottom: 20px;
    
    :deep(.el-card__body) {
      padding: 20px;
    }
  }
  
  .card-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .title {
    color: #909399;
    font-size: 14px;
  }
  
  .value {
    font-size: 24px;
    font-weight: bold;
    margin-top: 8px;
  }
  </style>