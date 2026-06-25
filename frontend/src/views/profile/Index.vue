<template>
  <div class="page-container">
    <el-card>
      <template #header><span>个人信息</span></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ userStore.userInfo?.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ userStore.userInfo?.realName }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag>{{ roleMap[userStore.userInfo?.role] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ userStore.userInfo?.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ userStore.userInfo?.email || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="userStore.userInfo?.collegeName" label="学院">{{ userStore.userInfo?.collegeName }}</el-descriptions-item>
        <el-descriptions-item v-if="userStore.userInfo?.majorName" label="专业">{{ userStore.userInfo?.majorName }}</el-descriptions-item>
        <el-descriptions-item v-if="userStore.userInfo?.className" label="班级">{{ userStore.userInfo?.className }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const roleMap = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }
</script>

<style scoped>
.page-container { max-width: 800px; }
</style>
