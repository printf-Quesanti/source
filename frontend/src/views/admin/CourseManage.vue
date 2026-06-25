<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程管理</span>
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增课程</el-button>
        </div>
      </template>
      <div class="filter-bar">
        <el-select v-model="filterCollegeId" placeholder="学院筛选" clearable @change="loadData" style="width:180px">
          <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
        </el-select>
        <el-select v-model="filterCourseType" placeholder="课程类型" clearable @change="loadData" style="width:150px;margin-left:10px">
          <el-option label="必修课" value="REQUIRED" />
          <el-option label="选修课" value="ELECTIVE" />
          <el-option label="公共课" value="PUBLIC" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索" clearable @input="loadData" style="width:200px;margin-left:10px" />
      </div>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:12px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="courseCode" label="课程代码" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="hours" label="学时" width="80" />
        <el-table-column prop="courseType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.courseType === 'REQUIRED' ? 'danger' : row.courseType === 'ELECTIVE' ? 'warning' : 'info'">
              {{ courseTypeMap[row.courseType] || row.courseType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课程' : '新增课程'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程代码" prop="courseCode">
          <el-input v-model="form.courseCode" placeholder="请输入课程代码" />
        </el-form-item>
        <el-form-item label="学分" prop="credit">
          <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" style="width:100%" />
        </el-form-item>
        <el-form-item label="学时" prop="hours">
          <el-input-number v-model="form.hours" :min="1" :max="200" style="width:100%" />
        </el-form-item>
        <el-form-item label="课程类型" prop="courseType">
          <el-select v-model="form.courseType" style="width:100%">
            <el-option label="必修课" value="REQUIRED" />
            <el-option label="选修课" value="ELECTIVE" />
            <el-option label="公共课" value="PUBLIC" />
          </el-select>
        </el-form-item>
        <el-form-item label="开课学院">
          <el-select v-model="form.collegeId" placeholder="选择学院" clearable style="width:100%">
            <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" placeholder="请输入描述" />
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
import { getCourses, getAllColleges, createCourse, updateCourse, deleteCourse } from '@/api/admin'

const tableData = ref([])
const colleges = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const filterCollegeId = ref(null)
const filterCourseType = ref('')
const keyword = ref('')
const formRef = ref(null)
const form = reactive({ id: null, courseName: '', courseCode: '', credit: 3, hours: 48, courseType: 'REQUIRED', collegeId: null, description: '' })
const courseTypeMap = { REQUIRED: '必修课', ELECTIVE: '选修课', PUBLIC: '公共课' }

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  courseCode: [{ required: true, message: '请输入课程代码', trigger: 'blur' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'change' }],
  hours: [{ required: true, message: '请输入学时', trigger: 'change' }],
  courseType: [{ required: true, message: '请选择课程类型', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCourses({ page: 1, size: 200, collegeId: filterCollegeId.value, courseType: filterCourseType.value, keyword: keyword.value })
    tableData.value = res.data.rows
  } finally {
    loading.value = false
  }
}

async function loadColleges() {
  const res = await getAllColleges()
  colleges.value = res.data
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, courseName: '', courseCode: '', credit: 3, hours: 48, courseType: 'REQUIRED', collegeId: null, description: '' })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateCourse(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createCourse(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除课程"${row.courseName}"吗？`, '提示', { type: 'warning' })
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadData(); loadColleges() })
</script>

<style scoped>
.page-container { max-width: 1400px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-bar { display: flex; flex-wrap: wrap; }
</style>
