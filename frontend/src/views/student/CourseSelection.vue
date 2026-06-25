<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>在线选课</span>
          <el-tag type="success">当前学期：{{ currentSemester }}</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="course in courses" :key="course.teacherCourseId">
          <el-card shadow="hover" class="course-card">
            <h4>{{ course.courseName }}</h4>
            <p class="course-code">{{ course.courseCode }}</p>
            <div class="course-meta">
              <el-tag size="small" :type="course.courseType === 'REQUIRED' ? 'danger' : course.courseType === 'ELECTIVE' ? 'warning' : 'info'">
                {{ typeMap[course.courseType] || course.courseType }}
              </el-tag>
              <span>学分: {{ course.credit }}</span>
              <span>学时: {{ course.hours }}</span>
            </div>
            <p class="teacher-info">👨‍🏫 {{ course.teacherName }}</p>
            <el-button
              :type="course.selected ? 'danger' : 'primary'"
              :disabled="course.selected && !course.studentCourseId"
              @click="course.selected ? dropCourse(course) : doSelect(course)"
              style="width:100%;margin-top:10px"
            >
              {{ course.selected ? '退选' : '选课' }}
            </el-button>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top:20px">
      <template #header><span>我的已选课程</span></template>
      <el-table :data="myCourses" stripe v-loading="loadingMy">
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="courseCode" label="课程代码" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.courseType === 'REQUIRED' ? 'danger' : 'warning'">{{ typeMap[row.courseType] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="100" />
        <el-table-column prop="semesterName" label="学期" width="130" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="dropCourse(row)">退课</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAvailableCourses, getMyCourses, selectCourse as doSelectCourse, dropCourse as doDropCourse } from '@/api/business'

const courses = ref([])
const myCourses = ref([])
const loadingMy = ref(false)
const currentSemester = ref('')
const typeMap = { REQUIRED: '必修课', ELECTIVE: '选修课', PUBLIC: '公共课' }

async function loadAvailable() {
  const res = await getAvailableCourses()
  courses.value = res.data
  if (res.data.length > 0) currentSemester.value = res.data[0].semesterName
}

async function loadMy() {
  loadingMy.value = true
  try {
    const res = await getMyCourses()
    myCourses.value = res.data
  } finally { loadingMy.value = false }
}

async function doSelect(course) {
  await doSelectCourse(course.teacherCourseId)
  ElMessage.success('选课成功')
  loadAvailable()
  loadMy()
}

async function dropCourse(course) {
  await ElMessageBox.confirm(`确定退选"${course.courseName}"吗？`, '提示', { type: 'warning' })
  if (course.studentCourseId) {
    await doDropCourse(course.studentCourseId)
  } else if (course.teacherCourseId) {
    // Find my course with matching teacherCourseId
    const mc = myCourses.value.find(c => c.teacherCourseId === course.teacherCourseId)
    if (mc) await doDropCourse(mc.studentCourseId)
  }
  ElMessage.success('退课成功')
  loadAvailable()
  loadMy()
}

onMounted(() => { loadAvailable(); loadMy() })
</script>

<style scoped>
.page-container { max-width: 1400px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.course-card { margin-bottom: 20px; }
.course-card h4 { margin-bottom: 4px; }
.course-code { color: #909399; font-size: 13px; margin-bottom: 10px; }
.course-meta { display: flex; gap: 8px; align-items: center; margin-bottom: 8px; font-size: 13px; color: #606266; }
.teacher-info { font-size: 13px; color: #909399; }
</style>
