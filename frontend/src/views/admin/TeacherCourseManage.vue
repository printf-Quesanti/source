<template>
  <div class="page-container">
    <el-card>
      <template #header><span>授课安排</span></template>
      <div class="filter-bar">
        <el-select v-model="filterSemesterId" placeholder="学期筛选" clearable @change="loadData" style="width:200px">
          <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
        </el-select>
        <el-button type="primary" :icon="Plus" @click="openDialog()" style="margin-left:auto">新增授课安排</el-button>
      </div>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:12px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="teacherName" label="教师" width="100" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="semesterName" label="学期" width="130" />
        <el-table-column label="授课班级">
          <template #default="{ row }">
            <el-tag v-for="name in row.classNames" :key="name" size="small" style="margin:2px">{{ name }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="currentPage" :page-size="20" :total="total" layout="total, prev, pager, next" @current-change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑授课安排' : '新增授课安排'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="选择教师" filterable style="width:100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="选择课程" filterable style="width:100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseName} (${c.courseCode})`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期" prop="semesterId">
          <el-select v-model="form.semesterId" placeholder="选择学期" style="width:100%">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课班级" prop="classIdsStr">
          <el-select v-model="form.classIdsStr" multiple placeholder="选择授课班级" style="width:100%">
            <el-option v-for="c in allClasses" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getTeacherCourses, getTeachers, getAllCourses, getSemesters, getAllClasses, createTeacherCourse, updateTeacherCourse, deleteTeacherCourse } from '@/api/admin'

const tableData = ref([])
const teachers = ref([])
const courses = ref([])
const semesters = ref([])
const allClasses = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const currentPage = ref(1)
const total = ref(0)
const filterSemesterId = ref(null)
const formRef = ref(null)

const form = reactive({ id: null, teacherId: null, courseId: null, semesterId: null, classIdsStr: [] })

const rules = {
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  semesterId: [{ required: true, message: '请选择学期', trigger: 'change' }],
  classIdsStr: [{ required: true, type: 'array', min: 1, message: '请选择授课班级', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getTeacherCourses({ page: currentPage.value, size: 20, semesterId: filterSemesterId.value })
    tableData.value = res.data.rows
    total.value = res.data.total
  } finally { loading.value = false }
}

async function loadOptions() {
  const [t, c, s, cl] = await Promise.all([getTeachers(), getAllCourses(), getSemesters(), getAllClasses()])
  teachers.value = t.data
  courses.value = c.data
  semesters.value = s.data
  allClasses.value = cl.data
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    form.id = row.id
    form.teacherId = row.teacherId
    form.courseId = row.courseId
    form.semesterId = row.semesterId
    // Parse classIds from string
    try { form.classIdsStr = JSON.parse(row.classIds) || [] } catch { form.classIdsStr = [] }
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, teacherId: null, courseId: null, semesterId: null, classIdsStr: [] })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const data = {
      teacherId: form.teacherId, courseId: form.courseId,
      semesterId: form.semesterId, classIds: JSON.stringify(form.classIdsStr)
    }
    if (isEdit.value) {
      await updateTeacherCourse(form.id, data)
      ElMessage.success('修改成功')
    } else {
      await createTeacherCourse(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除此授课安排吗？', '提示', { type: 'warning' })
  await deleteTeacherCourse(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadData(); loadOptions() })
</script>

<style scoped>
.page-container { max-width: 1400px; }
.filter-bar { display: flex; align-items: center; }
</style>
