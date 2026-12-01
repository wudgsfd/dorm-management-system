<template>
  <CrudPage :api="feeApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { feeApi } from '@/api'

const columns = [
  { prop: 'roomId', label: '房间ID', width: 90 },
  { prop: 'feeType', label: '费用类型', width: 90 },
  { prop: 'period', label: '账期', width: 100 },
  { prop: 'amount', label: '金额(元)', width: 100 },
  { prop: 'payStatus', label: '缴费状态', width: 100 },
  { prop: 'remark', label: '备注' }
]

const fields = [
  { prop: 'roomId', label: '房间ID', type: 'number' },
  { prop: 'feeType', label: '费用类型', type: 'select', options: [{ label: '水费', value: '水费' }, { label: '电费', value: '电费' }] },
  { prop: 'period', label: '账期(YYYY-MM)' },
  { prop: 'amount', label: '金额(元)', type: 'number' },
  { prop: 'payStatus', label: '缴费状态', type: 'select', options: [{ label: '未缴', value: 0 }, { label: '已缴', value: 1 }] },
  { prop: 'remark', label: '备注' }
]
</script>
