<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>班级管理</span>
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增班级</el-button>
        </div>
      </template>
      <div class="filter-bar">
        <el-select v-model="filterMajorId" placeholder="选择专业" clearable @change="onMajorChange" style="width:200px">
          <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索" clearable @input="loadData" style="width:200px;margin-left:10px" />
      </div>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:12px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="className" label="班级名称" />
        <el-table-column prop="classCode" label="班级代码" />
        <el-table-column prop="majorId" label="专业ID" width="80" />
        <el-table-column prop="gradeYear" label="入学年份" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑班级' : '新增班级'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="班级代码" prop="classCode">
          <el-input v-model="form.classCode" placeholder="请输入班级代码" />
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="选择专业" style="width:100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份" prop="gradeYear">
          <el-input-number v-model="form.gradeYear" :min="2020" :max="2030" style="width:100%" />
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
import { getClasses, getAllMajors, createClass, updateClass, deleteClass } from '@/api/admin'

const tableData = ref([])
const majors = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const filterMajorId = ref(null)
const keyword = ref('')
const formRef = ref(null)
const form = reactive({ id: null, className: '', classCode: '', majorId: null, gradeYear: 2025 })

const rules = {
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  classCode: [{ required: true, message: '请输入班级代码', trigger: 'blur' }],
  majorId: [{ required: true, message: '请选择专业', trigger: 'change' }],
  gradeYear: [{ required: true, message: '请选择入学年份', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getClasses({ page: 1, size: 200, majorId: filterMajorId.value, keyword: keyword.value })
    tableData.value = res.data.rows
  } finally {
    loading.value = false
  }
}

async function loadMajors() {
  const res = await getAllMajors()
  majors.value = res.data
}

function onMajorChange() { loadData() }

function openDialog(row) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, className: '', classCode: '', majorId: null, gradeYear: 2025 })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateClass(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createClass(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除班级"${row.className}"吗？`, '提示', { type: 'warning' })
  await deleteClass(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadData(); loadMajors() })
</script>

<style scoped>
.page-container { max-width: 1200px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-bar { display: flex; }
</style>
