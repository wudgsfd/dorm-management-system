import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { authApi } from '@/api'

const ADMIN = 'ADMIN'
const MANAGER = 'MANAGER'
const COUNSELOR = 'COUNSELOR'
const STUDENT = 'STUDENT'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '工作台', icon: 'Odometer', roles: [ADMIN, MANAGER, COUNSELOR, STUDENT] } },
      { path: 'student', name: 'Student', component: () => import('@/views/student/index.vue'), meta: { title: '学生档案', icon: 'User', roles: [ADMIN, MANAGER, COUNSELOR] } },
      { path: 'building', name: 'Building', component: () => import('@/views/building/index.vue'), meta: { title: '楼栋管理', icon: 'OfficeBuilding', roles: [ADMIN, MANAGER] } },
      { path: 'room', name: 'Room', component: () => import('@/views/room/index.vue'), meta: { title: '房间管理', icon: 'House', roles: [ADMIN, MANAGER] } },
      { path: 'bed', name: 'Bed', component: () => import('@/views/bed/index.vue'), meta: { title: '床位管理', icon: 'Grid', roles: [ADMIN, MANAGER] } },
      { path: 'live', name: 'Live', component: () => import('@/views/live/index.vue'), meta: { title: '住宿记录', icon: 'Notebook', roles: [ADMIN, MANAGER, COUNSELOR] } },
      { path: 'repair', name: 'Repair', component: () => import('@/views/repair/index.vue'), meta: { title: '报修工单', icon: 'Tools', roles: [ADMIN, MANAGER] } },
      { path: 'inspection', name: 'Inspection', component: () => import('@/views/inspection/index.vue'), meta: { title: '查寝记录', icon: 'MoonNight', roles: [ADMIN, MANAGER, COUNSELOR] } },
      { path: 'violation', name: 'Violation', component: () => import('@/views/violation/index.vue'), meta: { title: '违纪记录', icon: 'Warning', roles: [ADMIN, COUNSELOR] } },
      { path: 'hygiene', name: 'Hygiene', component: () => import('@/views/hygiene/index.vue'), meta: { title: '卫生检查', icon: 'Trophy', roles: [ADMIN, MANAGER] } },
      { path: 'visitor', name: 'Visitor', component: () => import('@/views/visitor/index.vue'), meta: { title: '访客登记', icon: 'Connection', roles: [ADMIN, MANAGER] } },
      { path: 'fee', name: 'Fee', component: () => import('@/views/fee/index.vue'), meta: { title: '费用管理', icon: 'Money', roles: [ADMIN, MANAGER] } },
      { path: 'notice', name: 'Notice', component: () => import('@/views/notice/index.vue'), meta: { title: '公告管理', icon: 'Bell', roles: [ADMIN, MANAGER, COUNSELOR] } },
      { path: 'my-dorm', name: 'MyDorm', component: () => import('@/views/my/dorm.vue'), meta: { title: '我的宿舍', icon: 'House', roles: [STUDENT] } },
      { path: 'my-repair', name: 'MyRepair', component: () => import('@/views/my/repair.vue'), meta: { title: '我的报修', icon: 'Tools', roles: [STUDENT] } },
      { path: 'my-fee', name: 'MyFee', component: () => import('@/views/my/fee.vue'), meta: { title: '我的费用', icon: 'Money', roles: [STUDENT] } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  // 已登录用户访问登录页，直接进工作台；未登录才放行到登录页
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
    return
  }

  if (!token) {
    next('/login')
    return
  }

  if (!userStore.roleCode) {
    try {
      const res = await authApi.info()
      userStore.setRole(res.data.roleCode)
      if (!userStore.user) {
        userStore.user = {
          username: res.data.username,
          realName: res.data.realName,
          roleCode: res.data.roleCode
        }
      }
    } catch (e) {
      userStore.logout()
      next('/login')
      return
    }
  }
  if (to.meta.roles && !to.meta.roles.includes(userStore.roleCode)) {
    next('/dashboard')
    return
  }
  next()
})

export default router
