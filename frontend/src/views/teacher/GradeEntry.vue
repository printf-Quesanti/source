<template>
  <div class="page-container">
    <el-card>
      <template #header><span>成绩录入</span></template>
      <el-row :gutter="20">
        <el-col :span="24">
          <p v-if="!selectedTc" style="color:#909399">请选择一个授课课程开始录入成绩</p>
        </el-col>
      </el-row>
      <el-table :data="courseList" stripe @row-click="selectCourse" highlight-current-row v-loading="loadingList">
        <el-table-column prop="teacherCourseId" label="ID" width="80" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="semesterName" label="学期" width="130" />
        <el-table-column prop="classNames" label="授课班级" />
        <el-table-column label="录入进度">
          <template #default="{ row }">
            <el-progress :percentage="row.totalStudents > 0 ? Math.round(row.gradedCount / row.totalStudents * 100) : 0" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click.stop="selectCourse(row)">录入</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="selectedTc" style="margin-top:20px">
      <template #header>
        <div class="card-header">
          <span>{{ selectedTc.courseName }} - 成绩录入</span>
          <div>
            <el-button @click="autoCalc" style="margin-right:10px">自动计算总评</el-button>
            <el-button type="primary" @click="saveAll" :loading="saving">全部保存</el-button>
            <el-button @click="selectedTc = null">返回列表</el-button>
          </div>
        </div>
      </template>
      <el-table :data="students" stripe v-loading="loadingDetail">
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="180" />
        <el-table-column label="平时成绩(30%)" width="150">
          <template #default="{ row }">
            <el-input-number v-model="row.usualScore" :min="0" :max="100" :step="0.5" size="small" controls-position="right" />
          </template>
        </el-table-column>
        <el-table-column label="考试成绩(70%)" width="150">
          <template #default="{ row }">
            <el-input-number v-model="row.examScore" :min="0" :max="100" :step="0.5" size="small" controls-position="right" />
          </template>
        </el-table-column>
        <el-table-column label="总评成绩" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.finalScore != null && row.finalScore < 60 ? '#F56C6C' : '#303133', fontWeight: 'bold' }">
              {{ row.finalScore ?? '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="80">
          <template #default="{ row }">{{ row.gpaPoint ?? '-' }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getGradeEntryList, getGradeEntryDetail, batchSaveGrades } from '@/api/business'

const courseList = ref([])
const students = ref([])
const selectedTc = ref(null)
const loadingList = ref(false)
const loadingDetail = ref(false)
const saving = ref(false)

async function loadList() {
  loadingList.value = true
  try {
    const res = await getGradeEntryList()
    courseList.value = res.data
  } finally { loadingList.value = false }
}

async function selectCourse(row) {
  selectedTc.value = row
  loadingDetail.value = true
  try {
    const res = await getGradeEntryDetail(row.teacherCourseId)
    students.value = res.data.students
  } finally { loadingDetail.value = false }
}

function autoCalc() {
  for (const s of students.value) {
    if (s.usualScore != null && s.examScore != null) {
      s.finalScore = Math.round((s.usualScore * 0.3 + s.examScore * 0.7) * 10) / 10
      s.gpaPoint = calcGpa(s.finalScore)
    }
  }
  ElMessage.success('总评成绩已计算')
}

function calcGpa(score) {
  if (score >= 95) return 4.0
  if (score >= 90) return 3.7
  if (score >= 85) return 3.3
  if (score >= 80) return 3.0
  if (score >= 75) return 2.7
  if (score >= 70) return 2.3
  if (score >= 65) return 2.0
  if (score >= 60) return 1.0
  return 0
}

async function saveAll() {
  saving.value = true
  try {
    const scores = students.value.map(s => ({
      studentId: s.studentId,
      usualScore: s.usualScore,
      examScore: s.examScore,
      finalScore: s.finalScore
    }))
    await batchSaveGrades({ teacherCourseId: selectedTc.value.teacherCourseId, scores })
    ElMessage.success('成绩保存成功')
    loadList()
  } finally { saving.value = false }
}

loadList()
</script>

<style scoped>
.page-container { max-width: 1400px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
