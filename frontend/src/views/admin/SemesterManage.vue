<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>学期管理</span>
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增学期</el-button>
        </div>
      </template>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="semesterName" label="学期名称" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="isCurrent" label="当前学期" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isCurrent === 1" type="success">当前</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="row.isCurrent !== 1" type="success" link @click="setCurrent(row)">设为当前</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑学期' : '新增学期'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学期名称" prop="semesterName">
          <el-input v-model="form.semesterName" placeholder="如：2025-2026-1" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="form.startDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="form.endDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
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
import { getSemesters, createSemester, updateSemester, deleteSemester } from '@/api/admin'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, semesterName: '', startDate: '', endDate: '' })

const rules = {
  semesterName: [{ required: true, message: '请输入学期名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getSemesters()
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, semesterName: '', startDate: '', endDate: '' })
  }
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateSemester(form.id, form)
      ElMessage.success('修改成功')
    } else {
      await createSemester(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function setCurrent(row) {
  await updateSemester(row.id, { ...row, isCurrent: 1 })
  ElMessage.success('已设为当前学期')
  loadData()
}

async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除学期"${row.semesterName}"吗？`, '提示', { type: 'warning' })
  await deleteSemester(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.page-container { max-width: 900px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
