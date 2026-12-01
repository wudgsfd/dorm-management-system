<template>
  <CrudPage :api="inspectionApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { inspectionApi } from '@/api'

const columns = [
  { prop: 'studentId', label: '学生ID', width: 90 },
  { prop: 'bedId', label: '床位ID', width: 90 },
  { prop: 'inspectDate', label: '查寝日期', width: 120 },
  { prop: 'result', label: '结果', width: 110 },
  { prop: 'inspector', label: '检查人', width: 100 },
  { prop: 'remark', label: '备注' }
]

const fields = [
  { prop: 'studentId', label: '学生ID', type: 'number' },
  { prop: 'bedId', label: '床位ID', type: 'number' },
  { prop: 'inspectDate', label: '查寝日期', type: 'date' },
  {
    prop: 'result', label: '结果', type: 'select',
    options: [{ label: '在寝', value: '在寝' }, { label: '晚归', value: '晚归' }, { label: '夜不归宿', value: '夜不归宿' }, { label: '请假', value: '请假' }]
  },
  { prop: 'inspector', label: '检查人' },
  { prop: 'remark', label: '备注' }
]
</script>
