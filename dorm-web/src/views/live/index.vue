<template>
  <el-card shadow="never">
    <div class="toolbar">
      <el-button type="primary" @click="openCheckIn">入住登记</el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="studentId" label="学生ID" width="90" />
      <el-table-column prop="bedId" label="床位ID" width="90" />
      <el-table-column prop="roomId" label="房间ID" width="90" />
      <el-table-column prop="buildingId" label="楼栋ID" width="90" />
      <el-table-column prop="checkInTime" label="入住时间" width="170" />
      <el-table-column prop="checkOutTime" label="退宿时间" width="170" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ statusMap[row.status] }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="warning" @click="checkOut(row)">退宿</el-button>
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

  <el-dialog v-model="dialogVisible" title="入住登记" width="480px">
    <el-form label-width="100px">
      <el-form-item label="学生">
        <el-select v-model="form.studentId" filterable style="width: 100%">
          <el-option v-for="s in students" :key="s.id" :label="`${s.name}(${s.studentNo})`" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="床位">
        <el-select v-model="form.bedId" filterable style="width: 100%">
          <el-option v-for="b in beds" :key="b.id" :label="b.bedNo" :value="b.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitCheckIn">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { liveApi, studentApi, bedApi } from '@/api'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const dialogVisible = ref(false)
const form = ref({ studentId: null, bedId: null })
const students = ref([])
const beds = ref([])

const statusMap = { 1: '在住', 2: '已退宿', 3: '已调宿' }

async function load() {
  loading.value = true
  try {
    const res = await liveApi.page(query)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function openCheckIn() {
  form.value = { studentId: null, bedId: null }
  const [sRes, bRes] = await Promise.all([studentApi.list(), bedApi.list({ status: 0 })])
  students.value = sRes.data || []
  beds.value = bRes.data || []
  dialogVisible.value = true
}

async function submitCheckIn() {
  await liveApi.checkIn(form.value)
  ElMessage.success('入住成功')
  dialogVisible.value = false
  load()
}

async function checkOut(row) {
  await ElMessageBox.confirm('确认为该学生办理退宿吗？', '提示', { type: 'warning' })
  await liveApi.checkOut(row.id)
  ElMessage.success('已办理退宿')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
