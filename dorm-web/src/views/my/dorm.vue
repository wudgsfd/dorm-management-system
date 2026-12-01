<template>
  <el-card shadow="never">
    <template #header>我的宿舍信息</template>
    <el-descriptions v-if="live" :column="2" border>
      <el-descriptions-item label="姓名">{{ user?.realName || user?.username }}</el-descriptions-item>
      <el-descriptions-item label="房间号">{{ live.roomNo || '—' }}</el-descriptions-item>
      <el-descriptions-item label="床位号">{{ live.bedNo || '—' }}</el-descriptions-item>
      <el-descriptions-item label="入住时间">{{ live.checkInTime || '—' }}</el-descriptions-item>
      <el-descriptions-item label="当前状态">
        <el-tag type="success" size="small">在住</el-tag>
      </el-descriptions-item>
    </el-descriptions>
    <el-empty v-else description="尚未分配宿舍，请联系宿管员" :image-size="80" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { liveApi } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const user = userStore.user
const live = ref(null)

async function load() {
  const res = await liveApi.my({ pageNum: 1, pageSize: 5 })
  const records = res.data?.records || []
  live.value = records.find((r) => r.status === 1) || records[0] || null
}

onMounted(load)
</script>
