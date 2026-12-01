<template>
  <CrudPage :api="hygieneApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { hygieneApi } from '@/api'

const columns = [
  { prop: 'roomId', label: '房间ID', width: 90 },
  { prop: 'checkDate', label: '检查日期', width: 120 },
  { prop: 'score', label: '评分', width: 80 },
  { prop: 'checker', label: '检查人', width: 100 },
  { prop: 'civilized', label: '文明宿舍', width: 100 },
  { prop: 'remark', label: '备注' }
]

const fields = [
  { prop: 'roomId', label: '房间ID', type: 'number' },
  { prop: 'checkDate', label: '检查日期', type: 'date' },
  { prop: 'score', label: '评分', type: 'number' },
  { prop: 'checker', label: '检查人' },
  { prop: 'civilized', label: '文明宿舍(1是0否)', type: 'number' },
  { prop: 'remark', label: '备注' }
]
</script>
