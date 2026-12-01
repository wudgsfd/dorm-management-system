<template>
  <CrudPage :api="studentApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { studentApi } from '@/api'

const columns = [
  { prop: 'studentNo', label: '学号', width: 120 },
  { prop: 'name', label: '姓名', width: 100 },
  { prop: 'gender', label: '性别', width: 70 },
  { prop: 'college', label: '学院', width: 160 },
  { prop: 'major', label: '专业', width: 150 },
  { prop: 'className', label: '班级', width: 110 },
  { prop: 'phone', label: '联系电话', width: 130 },
  { prop: 'status', label: '状态', width: 80 }
]

const fields = [
  { prop: 'studentNo', label: '学号' },
  { prop: 'name', label: '姓名' },
  { prop: 'gender', label: '性别', type: 'select', options: [{ label: '男', value: '男' }, { label: '女', value: '女' }] },
  { prop: 'college', label: '学院' },
  { prop: 'major', label: '专业' },
  { prop: 'className', label: '班级' },
  { prop: 'phone', label: '联系电话' },
  { prop: 'idCard', label: '身份证号' },
  {
    prop: 'status', label: '状态', type: 'select',
    options: [{ label: '在读', value: '在读' }, { label: '休学', value: '休学' }, { label: '毕业', value: '毕业' }, { label: '退学', value: '退学' }]
  },
  { prop: 'remark', label: '备注' }
]
</script>
