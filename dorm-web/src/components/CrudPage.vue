<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-if="searchProp"
          v-model="query.keyword"
          placeholder="关键字检索"
          clearable
          style="width: 220px"
          @keyup.enter="load"
        />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <div class="spacer" />
        <el-button v-if="canAdd" type="primary" @click="openAdd">新增</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column
          v-for="col in columns"
          :key="col.prop"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :show-overflow-tooltip="true"
        />
        <el-table-column v-if="canEdit || canDelete" label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canEdit" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canDelete" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑' : '新增'" width="540px">
      <el-form ref="formRef" :model="form" label-width="110px">
        <el-form-item v-for="f in formFields" :key="f.prop" :label="f.label">
          <el-input v-if="f.type === 'input' || !f.type" v-model="form[f.prop]" />
          <el-input-number v-else-if="f.type === 'number'" v-model="form[f.prop]" style="width: 100%" />
          <el-date-picker
            v-else-if="f.type === 'date'"
            v-model="form[f.prop]"
            type="date"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
          <el-select v-else-if="f.type === 'select'" v-model="form[f.prop]" style="width: 100%">
            <el-option v-for="o in f.options" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const props = defineProps({
  api: { type: Object, required: true },
  columns: { type: Array, required: true },
  formFields: { type: Array, required: true },
  searchProp: { type: String, default: 'keyword' },
  extraQuery: { type: Object, default: () => ({}) },
  canAdd: { type: Boolean, default: true },
  canEdit: { type: Boolean, default: true },
  canDelete: { type: Boolean, default: true }
})

const userStore = useUserStore()
const isStudent = computed(() => userStore.roleCode === 'STUDENT')
const canAdd = computed(() => props.canAdd && !isStudent.value)
const canEdit = computed(() => props.canEdit && !isStudent.value)
const canDelete = computed(() => props.canDelete && !isStudent.value)

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const dialogVisible = ref(false)
const editing = ref(false)
const form = ref({})
const formRef = ref()

async function load() {
  loading.value = true
  try {
    const params = { ...query, ...props.extraQuery }
    const res = await props.api.page(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function reset() {
  query.keyword = ''
  query.pageNum = 1
  load()
}

function openAdd() {
  editing.value = false
  form.value = {}
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

async function submit() {
  if (editing.value) {
    await props.api.update(form.value)
    ElMessage.success('修改成功')
  } else {
    await props.api.save(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除该条记录吗？', '提示', { type: 'warning' })
  await props.api.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
  align-items: center;
}
.spacer { flex: 1; }
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
