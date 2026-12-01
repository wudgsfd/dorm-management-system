<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button type="primary" @click="openSubmit">提交报修</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="orderNo" label="工单编号" width="180" />
      <el-table-column prop="faultType" label="故障类型" width="110" />
      <el-table-column label="紧急程度" width="90">
        <template #default="{ row }">{{ row.urgency === 1 ? '紧急' : '普通' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="repairTag(row.status)" size="small">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="workerName" label="维修人" width="100" />
      <el-table-column prop="description" label="故障描述" show-overflow-tooltip />
      <el-table-column prop="createTime" label="提交时间" width="170" />
    </el-table>
    <el-empty v-if="!tableData.length" description="暂无报修记录" :image-size="70" />
  </el-card>

  <el-dialog v-model="submitVisible" title="提交报修" width="480px">
    <el-form label-width="100px">
      <el-form-item label="故障类型">
        <el-select v-model="submitForm.faultType" style="width: 100%">
          <el-option v-for="t in faultTypes" :key="t" :label="t" :value="t" />
        </el-select>
      </el-form-item>
      <el-form-item label="紧急程度">
        <el-select v-model="submitForm.urgency" style="width: 100%">
          <el-option label="普通" :value="0" />
          <el-option label="紧急" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="故障描述">
        <el-input v-model="submitForm.description" type="textarea" :rows="3" placeholder="请描述具体故障情况" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRepair">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { repairApi } from '@/api'

const loading = ref(false)
const tableData = ref([])
const submitVisible = ref(false)
const submitForm = ref({ faultType: '', urgency: 0, description: '' })
const faultTypes = ['水管', '电路', '门锁', '家具', '空调', '灯具', '其他']
const statusMap = { 0: '待受理', 1: '维修中', 2: '已完成', 3: '已评价' }

function repairTag(s) {
  return ['warning', 'primary', 'success', 'info'][s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await repairApi.my({ pageNum: 1, pageSize: 20 })
    tableData.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

function openSubmit() {
  submitForm.value = { faultType: '', urgency: 0, description: '' }
  submitVisible.value = true
}

async function submitRepair() {
  if (!submitForm.value.faultType) {
    ElMessage.warning('请选择故障类型')
    return
  }
  await repairApi.save(submitForm.value)
  ElMessage.success('报修已提交')
  submitVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
</style>
