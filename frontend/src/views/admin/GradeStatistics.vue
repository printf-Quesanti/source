<template>
  <div class="page-container">
    <el-card>
      <template #header><span>成绩统计（全校）</span></template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="平均成绩" :value="72.5" suffix="分" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="优秀率(≥90分)" :value="15.3" suffix="%" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="及格率" :value="88.7" suffix="%" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="不及格人数" :value="56" suffix="人" />
        </el-col>
      </el-row>
      <div ref="chartRef" style="height:400px;margin-top:30px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const chartRef = ref(null)
let chart = null

function initChart() {
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '各学院成绩分布概览' },
    tooltip: {},
    legend: { data: ['优秀', '良好', '中等', '及格', '不及格'] },
    xAxis: { data: ['计算机学院', '数学学院', '物理学院', '外语学院', '经管学院', '文学院'] },
    yAxis: {},
    series: [
      { name: '优秀', type: 'bar', data: [45, 32, 28, 22, 18, 15], color: '#67C23A' },
      { name: '良好', type: 'bar', data: [38, 35, 30, 28, 32, 25], color: '#409EFF' },
      { name: '中等', type: 'bar', data: [25, 22, 20, 18, 22, 20], color: '#E6A23C' },
      { name: '及格', type: 'bar', data: [12, 15, 18, 16, 14, 15], color: '#909399' },
      { name: '不及格', type: 'bar', data: [8, 12, 10, 14, 16, 12], color: '#F56C6C' }
    ]
  })
}

onMounted(initChart)
onUnmounted(() => { chart?.dispose() })
</script>

<style scoped>
.page-container { max-width: 1200px; }
</style>
