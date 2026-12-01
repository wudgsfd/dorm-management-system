<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button type="primary" @click="openSubmit">提交报修</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="orderNo" label="工单编号" width="160" />
      <el-table-column prop="faultType" label="故障类型" width="110" />
      <el-table-column prop="roomId" label="房间ID" width="90" />
      <el-table-column prop="studentId" label="学生ID" width="90" />
      <el-table-column label="紧急程度" width="90">
        <template #default="{ row }">{{ row.urgency === 1 ? '紧急' : '普通' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ statusMap[row.status] }}</template>
      </el-table-column>
      <el-table-column prop="workerName" label="维修人" width="100" />
      <el-table-column prop="createTime" label="提交时间" width="170" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="primary" @click="openAssign(row)">派单</el-button>
          <el-button v-if="row.status === 1" link type="success" @click="finish(row)">完成</el-button>
          <el-button v-if="row.status === 2" link type="warning" @click="openEvaluate(row)">评价</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      layout="total, sizes, prev, pager, next"
      :total="total"
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :page-sizes="[10, 20, 50]"
      @size-change="load"
      @current-change="load"
    />
  </el-card>

  <el-dialog v-model="submitVisible" title="提交报修" width="480px">
    <el-form label-width="100px">
      <el-form-item label="房间ID"><el-input-number v-model="submitForm.roomId" /></el-form-item>
      <el-form-item label="学生ID"><el-input-number v-model="submitForm.studentId" /></el-form-item>
      <el-form-item label="故障类型"><el-input v-model="submitForm.faultType" placeholder="如：水管/电路/门锁/家具" /></el-form-item>
      <el-form-item label="紧急程度">
        <el-select v-model="submitForm.urgency" style="width: 100%">
          <el-option label="普通" :value="0" />
          <el-option label="紧急" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="故障描述"><el-input v-model="submitForm.description" type="textarea" :rows="3" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRepair">提交</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="assignVisible" title="工单派单" width="420px">
    <el-form label-width="100px">
      <el-form-item label="维修人">
        <el-select v-model="assignForm.workerId" style="width: 100%">
          <el-option v-for="w in workers" :key="w.id" :label="`${w.name}（${w.skill || '综合'}）`" :value="w.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="assignVisible = false">取消</el-button>
      <el-button type="primary" @click="doAssign">确认派单</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="evalVisible" title="评价工单" width="420px">
    <el-form label-width="100px">
      <el-form-item label="评分"><el-input-number v-model="evalForm.score" :min="1" :max="5" /></el-form-item>
      <el-form-item label="备注"><el-input v-model="evalForm.comment" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="evalVisible = false">取消</el-button>
      <el-button type="primary" @click="doEvaluate">提交评价</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { repairApi, workerApi } from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

const submitVisible = ref(false)
const submitForm = ref({ roomId: null, studentId: null, faultType: '', urgency: 0, description: '' })

const assignVisible = ref(false)
const assignForm = ref({ id: null, workerId: null })
const workers = ref([])

const evalVisible = ref(false)
const evalForm = ref({ id: null, score: 5, comment: '' })

const statusMap = { 0: '待受理', 1: '维修中', 2: '已完成', 3: '已评价' }

async function load() {
  loading.value = true
  try {
    const res = await repairApi.page(query)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function openSubmit() {
  submitForm.value = { roomId: null, studentId: null, faultType: '', urgency: 0, description: '' }
  submitVisible.value = true
}

async function submitRepair() {
  await repairApi.save(submitForm.value)
  ElMessage.success('报修已提交')
  submitVisible.value = false
  load()
}

async function openAssign(row) {
  assignForm.value = { id: row.id, workerId: null }
  const wRes = await workerApi.list()
  workers.value = wRes.data || []
  assignVisible.value = true
}

async function doAssign() {
  await repairApi.assign(assignForm.value)
  ElMessage.success('派单成功')
  assignVisible.value = false
  load()
}

async function finish(row) {
  await ElMessageBox.confirm('确认该工单已维修完成？', '提示', { type: 'warning' })
  await repairApi.finish(row.id)
  ElMessage.success('工单已完成')
  load()
}

function openEvaluate(row) {
  evalForm.value = { id: row.id, score: 5, comment: '' }
  evalVisible.value = true
}

async function doEvaluate() {
  await repairApi.evaluate(evalForm.value)
  ElMessage.success('评价成功')
  evalVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
