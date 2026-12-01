<template>
  <CrudPage :api="noticeApi" :columns="columns" :form-fields="fields" />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { noticeApi } from '@/api'

const columns = [
  { prop: 'title', label: '标题', width: 220 },
  { prop: 'targetType', label: '发布范围', width: 100 },
  { prop: 'publisher', label: '发布人', width: 110 },
  { prop: 'topFlag', label: '置顶', width: 80 },
  { prop: 'publishTime', label: '发布时间', width: 170 },
  { prop: 'status', label: '状态', width: 80 }
]

const fields = [
  { prop: 'title', label: '标题' },
  { prop: 'content', label: '内容' },
  { prop: 'targetType', label: '发布范围', type: 'select', options: [{ label: '全院', value: 'ALL' }, { label: '指定楼栋', value: 'BUILDING' }] },
  { prop: 'targetId', label: '楼栋ID', type: 'number' },
  { prop: 'topFlag', label: '置顶(1是0否)', type: 'number' },
  { prop: 'publisher', label: '发布人' },
  { prop: 'status', label: '状态', type: 'select', options: [{ label: '发布', value: 1 }, { label: '草稿', value: 0 }] }
]
</script>
