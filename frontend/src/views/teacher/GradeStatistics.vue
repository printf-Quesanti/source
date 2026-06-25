<template>
  <div class="page-container">
    <el-card>
      <template #header><span>成绩统计分析</span></template>
      <el-table :data="courseList" stripe @row-click="selectCourse">
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="semesterName" label="学期" />
        <el-table-column prop="classNames" label="授课班级" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click.stop="selectCourse(row)">查看分析</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="stats" style="margin-top:20px">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="平均分" :value="stats.avgScore" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="及格率" :value="Math.round(stats.passRate * 10) / 10 + '%'" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="总人数" :value="stats.total" />
        </el-col>
      </el-row>
      <div ref="pieChartRef" style="height:350px;margin-top:20px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onUnmounted } from 'vue'
import { getGradeEntryList, getGradeStatistics } from '@/api/business'
import * as echarts from 'echarts'

const courseList = ref([])
const stats = ref(null)
const pieChartRef = ref(null)
let pieChart = null

async function loadList() {
  const res = await getGradeEntryList()
  courseList.value = res.data
}

async function selectCourse(row) {
  const res = await getGradeStatistics(row.teacherCourseId)
  stats.value = res.data
  await nextTick()
  initCharts()
}

function initCharts() {
  pieChart?.dispose()
  if (!pieChartRef.value || !stats.value) return
  pieChart = echarts.init(pieChartRef.value)

  const dist = stats.value.distribution
  const pieData = Object.entries(dist).map(([name, value]) => ({ name: name + '分', value }))

  pieChart.setOption({
    title: { text: '分数段分布', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%' },
    series: [{
      type: 'pie', radius: ['40%', '70%'], center: ['50%', '50%'],
      data: pieData,
      label: { formatter: '{b}\n{c}人 ({d}%)' },
      itemStyle: {
        color: function(params) {
          const colors = ['#67C23A', '#409EFF', '#E6A23C', '#909399', '#F56C6C']
          return colors[params.dataIndex]
        }
      }
    }]
  })
}

onUnmounted(() => { pieChart?.dispose() })
loadList()
</script>

<style scoped>
.page-container { max-width: 1200px; }
</style>
