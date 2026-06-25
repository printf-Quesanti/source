<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>专业管理</span>
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增专业</el-button>
        </div>
      </template>
      <div class="filter-bar">
        <el-select v-model="filterCollegeId" placeholder="选择学院" clearable @change="loadData" style="width:200px">
          <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索" clearable @input="loadData" style="width:200px;margin-left:10px" />
      </div>
      <el-table :data="tableData" stripe v-loading="loading" style="margin-top:12px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="majorName" label="专业名称" />
        <el-table-column prop="majorCode" label="专业代码" />
        <el-table-column prop="collegeId" label="所属学院ID" width="100" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑专业' : '新增专业'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="专业代码" prop="majorCode">
          <el-input v-model="form.majorCode" placeholder="请输入专业代码" />
        </el-form-item>
        <el-form-item label="所属学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="选择学院" style="width:100%">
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
import { getMajors, getAllColleges, createMajor, updateMajor, deleteMajor } from '@/api/admin'

const tableData = ref([])
const colleges = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const filterCollegeId = ref(null)
const keyword = ref('')
const formRef = ref(null)
const form = reactive({ id: null, majorName: '', majorCode: '', collegeId: null, description: '' })

const rules = {
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  majorCode: [{ required: true, message: '请输入专业代码', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择学院', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMajors({ page: 1, size: 100, collegeId: filterCollegeId.value, keyword: keyword.value })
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
    Object.assign(form, { id: null, majorName: '', majorCode: '', collegeId: null, description: '' })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateMajor(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createMajor(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除专业"${row.majorName}"吗？`, '提示', { type: 'warning' })
  await deleteMajor(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadData(); loadColleges() })
</script>

<style scoped>
.page-container { max-width: 1200px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-bar { display: flex; }
</style>
