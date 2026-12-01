<template>
  <CrudPage :api="violationApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { violationApi } from '@/api'

const columns = [
  { prop: 'studentId', label: '学生ID', width: 90 },
  { prop: 'type', label: '违纪类型', width: 130 },
  { prop: 'points', label: '扣分', width: 80 },
  { prop: 'handleResult', label: '处理结果' },
  { prop: 'recordDate', label: '登记日期', width: 120 },
  { prop: 'operator', label: '登记人', width: 100 }
]

const fields = [
  { prop: 'studentId', label: '学生ID', type: 'number' },
  { prop: 'type', label: '违纪类型' },
  { prop: 'points', label: '扣分', type: 'number' },
  { prop: 'handleResult', label: '处理结果' },
  { prop: 'recordDate', label: '登记日期', type: 'date' },
  { prop: 'operator', label: '登记人' }
]
</script>
