<template>
  <div class="page-container">
    <el-card>
      <template #header><span>GPA趋势</span></template>
      <div ref="chartRef" style="height:400px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getTranscript } from '@/api/business'
import * as echarts from 'echarts'

const chartRef = ref(null)
let chart = null

onMounted(async () => {
  const res = await getTranscript()
  const semesters = res.data.semesters || []
  const names = semesters.map(s => s.semesterName)
  const gpas = semesters.map(s => s.semesterGpa)

  if (chartRef.value) {
    chart = echarts.init(chartRef.value)
    chart.setOption({
      title: { text: '各学期GPA走势' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: names, name: '学期' },
      yAxis: { type: 'value', name: 'GPA', min: 0, max: 4.0 },
      series: [{
        data: gpas, type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(64,158,255,0.2)' },
        markLine: {
          data: [{ type: 'average', name: '平均值' }],
          lineStyle: { color: '#E6A23C' }
        },
        label: { show: true },
        itemStyle: { color: '#409EFF' }
      }]
    })
  }
})

onUnmounted(() => { chart?.dispose() })
</script>

<style scoped>
.page-container { max-width: 1000px; }
</style>
