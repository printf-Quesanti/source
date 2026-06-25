<template>
  <el-container class="main-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse">🎓 成绩管理系统</span>
        <span v-else>🎓</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <el-icon><component :is="item.meta.icon" /></el-icon>
              <span>{{ item.meta.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              <el-icon><component :is="child.meta.icon" /></el-icon>
              <span>{{ child.meta.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="item.meta.icon" /></el-icon>
            <span>{{ item.meta.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20">
            <Fold v-if="!isCollapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" style="margin-right:8px">{{ userStore.userInfo?.realName?.charAt(0) || 'U' }}</el-avatar>
              <span>{{ userStore.userInfo?.realName || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)

const currentTitle = computed(() => route.meta.title)

const activeMenu = computed(() => route.path)

const allRoutes = [
  { path: '/dashboard', meta: { title: '仪表盘', icon: 'Odometer' } },
  {
    path: '/admin',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      { path: '/admin/colleges', meta: { title: '学院管理', icon: 'School' } },
      { path: '/admin/majors', meta: { title: '专业管理', icon: 'Collection' } },
      { path: '/admin/classes', meta: { title: '班级管理', icon: 'Grid' } },
      { path: '/admin/courses', meta: { title: '课程管理', icon: 'Notebook' } },
      { path: '/admin/semesters', meta: { title: '学期管理', icon: 'Calendar' } },
      { path: '/admin/users', meta: { title: '用户管理', icon: 'User' } },
      { path: '/admin/teacher-courses', meta: { title: '授课安排', icon: 'Connection' } },
      { path: '/admin/grade-statistics', meta: { title: '成绩统计', icon: 'DataAnalysis' } }
    ]
  },
  {
    path: '/teacher',
    meta: { title: '教师工作台', icon: 'Monitor' },
    children: [
      { path: '/teacher/grade-entry', meta: { title: '成绩录入', icon: 'EditPen' } },
      { path: '/teacher/grade-query', meta: { title: '成绩查询', icon: 'Search' } },
      { path: '/teacher/grade-statistics', meta: { title: '成绩统计', icon: 'DataAnalysis' } }
    ]
  },
  {
    path: '/student',
    meta: { title: '学生中心', icon: 'UserFilled' },
    children: [
      { path: '/student/course-selection', meta: { title: '在线选课', icon: 'Plus' } },
      { path: '/student/my-grades', meta: { title: '我的成绩', icon: 'Document' } },
      { path: '/student/gpa-trend', meta: { title: 'GPA趋势', icon: 'TrendCharts' } }
    ]
  }
]

const menuItems = computed(() => {
  const role = userStore.role
  if (role === 'ADMIN') {
    return allRoutes
  }
  if (role === 'TEACHER') {
    return allRoutes.filter(r => r.path === '/dashboard' || r.path === '/teacher')
  }
  if (role === 'STUDENT') {
    return allRoutes.filter(r => r.path === '/dashboard' || r.path === '/student')
  }
  return [allRoutes[0]]
})

function handleCommand(command) {
  if (command === 'logout') {
    userStore.doLogout()
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<script>
import { ref } from 'vue'
import router from '@/router'
export default {
  name: 'MainLayout'
}
</script>

<style scoped>
.main-container {
  height: 100%;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  padding: 0 20px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 4px;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  min-height: calc(100vh - 60px);
}
</style>
