<template>
  <CrudPage :api="bedApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { bedApi } from '@/api'

const columns = [
  { prop: 'roomId', label: '房间ID', width: 100 },
  { prop: 'bedNo', label: '床位号', width: 130 },
  { prop: 'status', label: '状态', width: 100 },
  { prop: 'remark', label: '备注' }
]

const fields = [
  { prop: 'roomId', label: '房间ID', type: 'number' },
  { prop: 'bedNo', label: '床位号' },
  {
    prop: 'status', label: '状态', type: 'select',
    options: [{ label: '空闲', value: 0 }, { label: '已住', value: 1 }, { label: '维修', value: 2 }]
  },
  { prop: 'remark', label: '备注' }
]
</script>
