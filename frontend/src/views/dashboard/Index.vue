<template>
  <div>
    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :xs="24" :sm="12" :md="6" v-for="card in statCards" :key="card.title">
        <el-card shadow="hover" :body-style="{ padding: '20px' }">
          <div style="display:flex;align-items:center;justify-content:space-between">
            <div>
              <p style="color:#909399;font-size:14px;margin-bottom:8px">{{ card.title }}</p>
              <p style="font-size:28px;font-weight:bold;color:#303133">{{ card.value }}</p>
            </div>
            <el-icon :size="48" :color="card.color">
              <component :is="card.icon" />
            </el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :md="16">
        <el-card>
          <template #header><span>最近操作日志</span></template>
          <el-table :data="logs" stripe style="width:100%" size="small">
            <el-table-column prop="content" label="操作内容" />
            <el-table-column prop="operator" label="操作人" width="100" />
            <el-table-column prop="time" label="时间" width="160" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card>
          <template #header><span>快捷入口</span></template>
          <div class="quick-links">
            <el-button v-for="link in quickLinks" :key="link.path" :icon="link.icon" @click="$router.push(link.path)" style="width:100%;margin-bottom:10px">
              {{ link.label }}
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { User, School, Notebook, DataAnalysis } from '@element-plus/icons-vue'

const userStore = useUserStore()
const role = computed(() => userStore.role)

const adminCards = [
  { title: '学生总数', value: '526', icon: 'User', color: '#409EFF' },
  { title: '教师总数', value: '30', icon: 'UserFilled', color: '#67C23A' },
  { title: '课程总数', value: '68', icon: 'Notebook', color: '#E6A23C' },
  { title: '学院数量', value: '6', icon: 'School', color: '#F56C6C' }
]

const teacherCards = [
  { title: '授课课程', value: '4', icon: 'Notebook', color: '#409EFF' },
  { title: '授课班级', value: '8', icon: 'Grid', color: '#67C23A' },
  { title: '学生人数', value: '186', icon: 'User', color: '#E6A23C' },
  { title: '待录成绩', value: '3', icon: 'EditPen', color: '#F56C6C' }
]

const studentCards = [
  { title: '已选课程', value: '6', icon: 'Notebook', color: '#409EFF' },
  { title: '已获学分', value: '22', icon: 'Collection', color: '#67C23A' },
  { title: '平均绩点', value: '3.2', icon: 'TrendCharts', color: '#E6A23C' },
  { title: '本学期GPA', value: '3.5', icon: 'DataAnalysis', color: '#F56C6C' }
]

const statCards = computed(() => {
  if (role.value === 'ADMIN') return adminCards
  if (role.value === 'TEACHER') return teacherCards
  return studentCards
})

const adminQuickLinks = [
  { label: '用户管理', path: '/admin/users', icon: 'User' },
  { label: '课程管理', path: '/admin/courses', icon: 'Notebook' },
  { label: '授课安排', path: '/admin/teacher-courses', icon: 'Connection' },
  { label: '成绩统计', path: '/admin/grade-statistics', icon: 'DataAnalysis' }
]

const teacherQuickLinks = [
  { label: '成绩录入', path: '/teacher/grade-entry', icon: 'EditPen' },
  { label: '成绩查询', path: '/teacher/grade-query', icon: 'Search' },
  { label: '成绩统计', path: '/teacher/grade-statistics', icon: 'DataAnalysis' }
]

const studentQuickLinks = [
  { label: '在线选课', path: '/student/course-selection', icon: 'Plus' },
  { label: '我的成绩', path: '/student/my-grades', icon: 'Document' },
  { label: 'GPA趋势', path: '/student/gpa-trend', icon: 'TrendCharts' }
]

const quickLinks = computed(() => {
  if (role.value === 'ADMIN') return adminQuickLinks
  if (role.value === 'TEACHER') return teacherQuickLinks
  return studentQuickLinks
})

const logs = ref([
  { content: '管理员 录入学生成绩 - 数据结构', operator: '张三', time: '2025-06-25 14:30:00' },
  { content: '学生 李四 选修了 Java程序设计', operator: '李四', time: '2025-06-25 10:15:00' },
  { content: '教师 王五 修改了成绩 - 操作系统', operator: '王五', time: '2025-06-24 16:45:00' },
  { content: '管理员 新增课程 - Python数据分析', operator: '张三', time: '2025-06-24 09:00:00' },
  { content: '学生 赵六 退选了 大学物理实验', operator: '赵六', time: '2025-06-23 15:20:00' }
])
</script>
