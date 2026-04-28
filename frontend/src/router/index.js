import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'portfolio',
        name: 'PortfolioList',
        component: () => import('@/views/portfolio/index.vue'),
        meta: { title: '成长档案', requiresAuth: true }
      },
      {
        path: 'portfolio/create',
        name: 'PortfolioCreate',
        component: () => import('@/views/portfolio/create.vue'),
        meta: { title: '新建档案', requiresAuth: true, roles: ['student', 'teacher'] }
      },
      {
        path: 'portfolio/:id',
        name: 'PortfolioDetail',
        component: () => import('@/views/portfolio/detail.vue'),
        meta: { title: '档案详情', requiresAuth: true }
      },
      {
        path: 'comment',
        name: 'CommentList',
        component: () => import('@/views/comment/index.vue'),
        meta: { title: '教师评语', requiresAuth: true }
      },
      {
        path: 'feedback',
        name: 'FeedbackList',
        component: () => import('@/views/feedback/index.vue'),
        meta: { title: '家长反馈', requiresAuth: true }
      },
      {
        path: 'review',
        name: 'ReviewList',
        component: () => import('@/views/review/index.vue'),
        meta: { title: '审核管理', requiresAuth: true, roles: ['auditor', 'teacher', 'admin'] }
      },
      {
        path: 'evaluation',
        name: 'EvaluationList',
        component: () => import('@/views/evaluation/index.vue'),
        meta: { title: '综合评价', requiresAuth: true }
      },
      {
        path: 'archive',
        name: 'ArchiveList',
        component: () => import('@/views/archive/index.vue'),
        meta: { title: '学期归档', requiresAuth: true }
      },
      {
        path: 'student-profile',
        name: 'StudentProfile',
        component: () => import('@/views/student/profile.vue'),
        meta: { title: '学生画像', requiresAuth: true }
      },
      {
        path: 'trend',
        name: 'TrendAnalysis',
        component: () => import('@/views/trend/index.vue'),
        meta: { title: '趋势分析', requiresAuth: true }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: ['admin'] }
      },
      {
        path: 'dimensions',
        name: 'DimensionManage',
        component: () => import('@/views/dimension/index.vue'),
        meta: { title: '评价维度', requiresAuth: true, roles: ['admin'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 学生成长档案平台` : '学生成长档案平台'

  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.roles && to.meta.roles.length > 0) {
    const userRole = userStore.user?.role
    const roleMap = {
      1: 'admin',
      2: 'teacher',
      3: 'student',
      4: 'parent',
      5: 'auditor'
    }
    const currentRole = roleMap[userRole]
    if (!to.meta.roles.includes(currentRole)) {
      next({ name: 'Dashboard' })
      return
    }
  }

  if (to.name === 'Login' && token) {
    next({ name: 'Dashboard' })
    return
  }

  next()
})

export default router
