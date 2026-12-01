<template>
  <CrudPage :api="roomApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { roomApi } from '@/api'

const columns = [
  { prop: 'buildingId', label: '楼栋ID', width: 90 },
  { prop: 'roomNo', label: '房间号', width: 110 },
  { prop: 'floor', label: '楼层', width: 80 },
  { prop: 'roomType', label: '房型', width: 100 },
  { prop: 'bedCount', label: '床位数', width: 90 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'remark', label: '备注' }
]

const fields = [
  { prop: 'buildingId', label: '楼栋ID', type: 'number' },
  { prop: 'roomNo', label: '房间号' },
  { prop: 'floor', label: '楼层', type: 'number' },
  {
    prop: 'roomType', label: '房型', type: 'select',
    options: [{ label: '二人间', value: '二人间' }, { label: '四人间', value: '四人间' }, { label: '六人间', value: '六人间' }]
  },
  { prop: 'bedCount', label: '床位数', type: 'number' },
  { prop: 'status', label: '状态', type: 'select', options: [{ label: '可用', value: 1 }, { label: '停用', value: 0 }] },
  { prop: 'remark', label: '备注' }
]
</script>
