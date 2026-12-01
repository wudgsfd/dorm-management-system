<template>
  <CrudPage :api="visitorApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { visitorApi } from '@/api'

const columns = [
  { prop: 'visitorName', label: '来访人', width: 100 },
  { prop: 'visitorPhone', label: '联系电话', width: 130 },
  { prop: 'studentId', label: '被访学生ID', width: 110 },
  { prop: 'visitTime', label: '来访时间', width: 170 },
  { prop: 'leaveTime', label: '离开时间', width: 170 },
  { prop: 'reason', label: '事由' },
  { prop: 'operator', label: '登记人', width: 100 }
]

const fields = [
  { prop: 'visitorName', label: '来访人' },
  { prop: 'visitorPhone', label: '联系电话' },
  { prop: 'studentId', label: '被访学生ID', type: 'number' },
  { prop: 'reason', label: '事由' },
  { prop: 'operator', label: '登记人' }
]
</script>
