<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">宿舍管理系统</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#001529"
        text-color="#c0c4cc"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="m in menus" :key="m.path" :index="'/' + m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="title">{{ route.meta.title || '工作台' }}</div>
        <el-dropdown @command="onCommand">
          <span class="user">
            <el-tag size="small" type="info">{{ roleLabel }}</el-tag>
            {{ user?.realName || user?.username || '用户' }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)

const roleLabelMap = { ADMIN: '管理员', MANAGER: '宿管员', COUNSELOR: '辅导员', STUDENT: '学生' }
const roleLabel = computed(() => roleLabelMap[userStore.roleCode] || '用户')

const menus = computed(() => {
  const layout = router.options.routes.find((r) => r.path === '/')
  const role = userStore.roleCode
  if (!layout) return []
  return layout.children
    .filter((c) => !c.meta.roles || c.meta.roles.includes(role))
    .map((c) => ({ path: c.path, ...c.meta }))
})

function onCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout { height: 100%; }
.aside { background: #001529; }
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
}
.aside :deep(.el-menu) { border-right: none; }
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #eee;
}
.title { font-size: 16px; font-weight: 600; }
.user { cursor: pointer; display: flex; align-items: center; gap: 4px; }
</style>
