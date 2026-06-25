<template>
  <div class="page-container">
    <el-card>
      <template #header><span>成绩查询</span></template>
      <el-row :gutter="20">
        <el-col :span="24">
          <p style="color:#909399">请先选择课程查看成绩统计</p>
        </el-col>
      </el-row>
      <el-table :data="courseList" stripe @row-click="selectCourse">
        <el-table-column prop="teacherCourseId" label="ID" width="80" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="semesterName" label="学期" />
        <el-table-column prop="classNames" label="授课班级" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click.stop="selectCourse(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="stats" style="margin-top:20px">
      <template #header><span>成绩分析 - {{ selectedCourse?.courseName }}</span></template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="总人数" :value="stats.total" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="平均分" :value="stats.avgScore" suffix="分" />
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <el-statistic title="及格率" :value="Math.round(stats.passRate * 10) / 10" suffix="%" />
        </el-col>
      </el-row>
      <div ref="chartRef" style="height:350px;margin-top:20px"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getGradeEntryList, getGradeStatistics } from '@/api/business'
import * as echarts from 'echarts'

const courseList = ref([])
const selectedCourse = ref(null)
const stats = ref(null)
const chartRef = ref(null)
let chart = null

async function loadList() {
  const res = await getGradeEntryList()
  courseList.value = res.data
}

async function selectCourse(row) {
  selectedCourse.value = row
  const res = await getGradeStatistics(row.teacherCourseId)
  stats.value = res.data
  await nextTick()
  initChart()
}

function initChart() {
  if (!chartRef.value || !stats.value) return
  chart?.dispose()
  chart = echarts.init(chartRef.value)
  const dist = stats.value.distribution
  const names = Object.keys(dist)
  const values = Object.values(dist)
  chart.setOption({
    tooltip: {},
    legend: { data: ['分数分布'] },
    xAxis: { data: names.map(n => n + '分'), name: '分数段' },
    yAxis: { name: '人数' },
    series: [
      {
        name: '分数分布', type: 'bar',
        data: values,
        itemStyle: {
          color: function(params) {
            const colors = ['#67C23A', '#409EFF', '#E6A23C', '#909399', '#F56C6C']
            return colors[params.dataIndex]
          }
        },
        label: { show: true, position: 'top' }
      }
    ]
  })
}

onUnmounted(() => { chart?.dispose() })
loadList()
</script>

<style scoped>
.page-container { max-width: 1200px; }
</style>
