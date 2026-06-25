<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的成绩单</span>
          <el-tag v-if="overallGpa" type="success" size="large">累计GPA: {{ overallGpa }}</el-tag>
        </div>
      </template>

      <div v-for="(sem, idx) in semesters" :key="idx" style="margin-bottom:30px">
        <h3 style="margin-bottom:12px;color:#303133">
          {{ sem.semesterName }}
          <el-tag size="small" style="margin-left:8px">学期GPA: {{ sem.semesterGpa }}</el-tag>
          <el-tag size="small" type="info" style="margin-left:4px">学分: {{ sem.totalCredits }}</el-tag>
        </h3>
        <el-table :data="sem.grades" stripe size="small">
          <el-table-column prop="courseName" label="课程名称" />
          <el-table-column prop="courseCode" label="代码" width="100" />
          <el-table-column prop="credit" label="学分" width="60" />
          <el-table-column label="课程类型" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="row.courseType === 'REQUIRED' ? 'danger' : 'warning'">
                {{ row.courseType === 'REQUIRED' ? '必修' : '选修' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usualScore" label="平时" width="70" />
          <el-table-column prop="examScore" label="考试" width="70" />
          <el-table-column prop="finalScore" label="总评" width="80">
            <template #default="{ row }">
              <span :style="{ color: row.finalScore < 60 ? '#F56C6C' : '#303133', fontWeight: 'bold' }">
                {{ row.finalScore }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="gpaPoint" label="绩点" width="60" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTranscript } from '@/api/business'

const semesters = ref([])
const overallGpa = ref(null)

onMounted(async () => {
  const res = await getTranscript()
  semesters.value = res.data.semesters || []
  overallGpa.value = res.data.overallGpa
})
</script>

<style scoped>
.page-container { max-width: 1200px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
