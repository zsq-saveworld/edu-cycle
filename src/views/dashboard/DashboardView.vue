<template>
  <div class="dashboard-view">
    <el-row :gutter="20">
      <el-col :span="8" v-for="stat in stats" :key="stat.title">
        <stats-card v-bind="stat" />
      </el-col>
    </el-row>
    
    <el-card class="chart-card">
      <h3>交易趋势分析</h3>
      <line-chart :data="chartData" />
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import StatsCard from '@/components/dashboard/StatsCard.vue'
import LineChart from '@/components/charts/LineChart.vue'

const stats = ref([
  { title: '总交易额', value: '¥12,450', icon: 'money', color: '#67C23A' },
  { title: '待处理订单', value: 3, icon: 'document', color: '#E6A23C' },
  { title: '在售商品', value: 28, icon: 'goods', color: '#409EFF' }
])

const chartData = ref({
  labels: ['1月', '2月', '3月', '4月', '5月', '6月'],
  datasets: [{
    label: '交易金额',
    data: [6500, 5900, 8000, 8100, 5600, 10500],
    borderColor: '#409EFF'
  }]
})
</script>