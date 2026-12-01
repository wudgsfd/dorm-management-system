<template>
  <el-card shadow="never">
    <template #header>我的费用</template>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="feeType" label="费用类型" />
      <el-table-column prop="period" label="账期" width="160" />
      <el-table-column prop="amount" label="金额(元)" width="120" />
      <el-table-column label="缴费状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.payStatus === 1 ? 'success' : 'warning'" size="small">
            {{ row.payStatus === 1 ? '已缴' : '未缴' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="feeTime" label="生成时间" />
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
    </el-table>
    <el-empty v-if="!tableData.length" description="暂无费用记录" :image-size="70" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { feeApi } from '@/api'

const loading = ref(false)
const tableData = ref([])

async function load() {
  loading.value = true
  try {
    const res = await feeApi.my()
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
