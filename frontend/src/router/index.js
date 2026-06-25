import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      // 管理员路由
      {
        path: 'admin/colleges',
        name: 'CollegeManage',
        component: () => import('@/views/admin/CollegeManage.vue'),
        meta: { title: '学院管理', icon: 'School', roles: ['ADMIN'] }
      },
      {
        path: 'admin/majors',
        name: 'MajorManage',
        component: () => import('@/views/admin/MajorManage.vue'),
        meta: { title: '专业管理', icon: 'Collection', roles: ['ADMIN'] }
      },
      {
        path: 'admin/classes',
        name: 'ClassManage',
        component: () => import('@/views/admin/ClassManage.vue'),
        meta: { title: '班级管理', icon: 'Grid', roles: ['ADMIN'] }
      },
      {
        path: 'admin/courses',
        name: 'CourseManage',
        component: () => import('@/views/admin/CourseManage.vue'),
        meta: { title: '课程管理', icon: 'Notebook', roles: ['ADMIN'] }
      },
      {
        path: 'admin/semesters',
        name: 'SemesterManage',
        component: () => import('@/views/admin/SemesterManage.vue'),
        meta: { title: '学期管理', icon: 'Calendar', roles: ['ADMIN'] }
      },
      {
        path: 'admin/users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'admin/teacher-courses',
        name: 'TeacherCourseManage',
        component: () => import('@/views/admin/TeacherCourseManage.vue'),
        meta: { title: '授课安排', icon: 'Connection', roles: ['ADMIN'] }
      },
      {
        path: 'admin/grade-statistics',
        name: 'AdminGradeStatistics',
        component: () => import('@/views/admin/GradeStatistics.vue'),
        meta: { title: '成绩统计', icon: 'DataAnalysis', roles: ['ADMIN'] }
      },
      // 教师路由
      {
        path: 'teacher/grade-entry',
        name: 'GradeEntry',
        component: () => import('@/views/teacher/GradeEntry.vue'),
        meta: { title: '成绩录入', icon: 'EditPen', roles: ['TEACHER'] }
      },
      {
        path: 'teacher/grade-query',
        name: 'GradeQuery',
        component: () => import('@/views/teacher/GradeQuery.vue'),
        meta: { title: '成绩查询', icon: 'Search', roles: ['TEACHER'] }
      },
      {
        path: 'teacher/grade-statistics',
        name: 'TeacherGradeStatistics',
        component: () => import('@/views/teacher/GradeStatistics.vue'),
        meta: { title: '成绩统计', icon: 'DataAnalysis', roles: ['TEACHER'] }
      },
      // 学生路由
      {
        path: 'student/course-selection',
        name: 'CourseSelection',
        component: () => import('@/views/student/CourseSelection.vue'),
        meta: { title: '在线选课', icon: 'Plus', roles: ['STUDENT'] }
      },
      {
        path: 'student/my-grades',
        name: 'MyGrades',
        component: () => import('@/views/student/MyGrades.vue'),
        meta: { title: '我的成绩', icon: 'Document', roles: ['STUDENT'] }
      },
      {
        path: 'student/gpa-trend',
        name: 'GpaTrend',
        component: () => import('@/views/student/GpaTrend.vue'),
        meta: { title: 'GPA趋势', icon: 'TrendCharts', roles: ['STUDENT'] }
      },
      // 公共路由
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/Index.vue'),
        meta: { title: '个人信息', icon: 'UserFilled' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 大学成绩管理系统` : '大学成绩管理系统'

  const userStore = useUserStore()
  const token = userStore.token

  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  if (!token) {
    next('/login')
    return
  }

  // 角色权限检查
  const roles = to.meta.roles
  if (roles && !roles.includes(userStore.userInfo?.role)) {
    next('/dashboard')
    return
  }

  next()
})

export default router
