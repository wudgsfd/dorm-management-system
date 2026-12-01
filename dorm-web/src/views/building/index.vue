<template>
  <CrudPage :api="buildingApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { buildingApi } from '@/api'

const columns = [
  { prop: 'buildingNo', label: '楼栋编号', width: 110 },
  { prop: 'name', label: '楼栋名称', width: 180 },
  { prop: 'floors', label: '楼层数', width: 90 },
  { prop: 'genderLimit', label: '性别限制', width: 90 },
  { prop: 'manager', label: '宿管员', width: 100 },
  { prop: 'phone', label: '联系电话', width: 130 },
  { prop: 'remark', label: '备注' }
]

const fields = [
  { prop: 'buildingNo', label: '楼栋编号' },
  { prop: 'name', label: '楼栋名称' },
  { prop: 'floors', label: '楼层数', type: 'number' },
  { prop: 'genderLimit', label: '性别限制', type: 'select', options: [{ label: '男', value: '男' }, { label: '女', value: '女' }] },
  { prop: 'manager', label: '宿管员' },
  { prop: 'phone', label: '联系电话' },
  { prop: 'remark', label: '备注' }
]
</script>
