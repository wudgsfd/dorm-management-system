<template>
  <!-- 学生个人版工作台 -->
  <div v-if="isPersonal" class="dashboard">
    <div class="stat-grid">
      <div v-for="card in myCards" :key="card.key" class="stat-card" :style="{ background: card.color }">
        <div class="stat-icon">
          <el-icon><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ personalStats[card.key] ?? 0 }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </div>
      </div>
    </div>

    <div class="panel-row">
      <div class="col col-6">
        <el-card shadow="never" class="panel-card">
          <template #header>我的宿舍</template>
          <el-descriptions v-if="myLive" :column="1" border>
            <el-descriptions-item label="学号">{{ stats.studentNo }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ stats.studentName }}</el-descriptions-item>
            <el-descriptions-item label="班级">{{ stats.className || '—' }}</el-descriptions-item>
            <el-descriptions-item label="房间号">{{ myLive.roomNo || '—' }}</el-descriptions-item>
            <el-descriptions-item label="床位号">{{ myLive.bedNo || '—' }}</el-descriptions-item>
            <el-descriptions-item label="入住时间">{{ formatTime(myLive.checkInTime) }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag type="success" size="small">在住</el-tag>
            </el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="尚未分配宿舍" :image-size="70" />
        </el-card>
      </div>
      <div class="col col-6">
        <el-card shadow="never" class="panel-card">
          <template #header>我的费用</template>
          <el-table :data="myFees" border stripe size="small">
            <el-table-column prop="feeType" label="费用类型" />
            <el-table-column prop="period" label="账期" />
            <el-table-column prop="amount" label="金额(元)" />
            <el-table-column label="缴费状态">
              <template #default="{ row }">
                <el-tag :type="row.payStatus === 1 ? 'success' : 'warning'" size="small">
                  {{ row.payStatus === 1 ? '已缴' : '未缴' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!myFees.length" description="暂无费用记录" :image-size="60" />
        </el-card>
      </div>
    </div>

    <div class="panel-row">
      <div class="col col-6">
        <el-card shadow="never" class="panel-card">
          <template #header>我的报修</template>
          <div v-for="r in recentRepairs" :key="r.id" class="list-item">
            <div class="list-main">
              <span class="list-title">{{ r.orderNo }} · {{ r.faultType }}</span>
              <span class="list-sub">{{ r.description }}</span>
            </div>
            <el-tag :type="repairTag(r.status)" size="small">{{ statusMap[r.status] }}</el-tag>
          </div>
          <el-empty v-if="!recentRepairs.length" description="暂无报修记录" :image-size="60" />
        </el-card>
      </div>
      <div class="col col-6">
        <el-card shadow="never" class="panel-card">
          <template #header>最新公告</template>
          <div v-for="n in recentNotices" :key="n.id" class="list-item notice-item" @click="openNotice(n)">
            <div class="list-main">
              <span class="list-title notice-link">{{ n.title }}</span>
              <span class="list-sub">{{ formatTime(n.publishTime) }}</span>
            </div>
            <el-icon class="notice-arrow"><ArrowRight /></el-icon>
          </div>
          <el-empty v-if="!recentNotices.length" description="暂无公告" :image-size="60" />
        </el-card>
      </div>
    </div>
  </div>

  <!-- 管理端全局工作台 -->
  <div v-else class="dashboard">
    <div class="stat-grid">
      <div v-for="card in cards" :key="card.key" class="stat-card" :style="{ background: card.color }">
        <div class="stat-icon">
          <el-icon><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats[card.key] ?? 0 }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </div>
      </div>
    </div>

    <div class="panel-row">
      <div class="col col-4">
        <el-card shadow="never" class="panel-card">
          <template #header>床位状态分布</template>
          <div ref="bedPieRef" class="chart"></div>
        </el-card>
      </div>
      <div class="col col-4">
        <el-card shadow="never" class="panel-card">
          <template #header>各楼栋入住情况</template>
          <div ref="buildingBarRef" class="chart"></div>
        </el-card>
      </div>
      <div class="col col-4">
        <el-card shadow="never" class="panel-card">
          <template #header>报修类型占比</template>
          <div ref="typePieRef" class="chart"></div>
        </el-card>
      </div>
    </div>

    <div class="panel-row">
      <div class="col col-4">
        <el-card shadow="never" class="panel-card">
          <template #header>近 7 天报修趋势</template>
          <div ref="trendRef" class="chart"></div>
        </el-card>
      </div>
      <div class="col col-4">
        <el-card shadow="never" class="panel-card">
          <template #header>最新报修</template>
          <div v-for="r in recentRepairs" :key="r.id" class="list-item">
            <div class="list-main">
              <span class="list-title">{{ r.orderNo }} · {{ r.faultType }}</span>
              <span class="list-sub">{{ r.description }}</span>
            </div>
            <el-tag :type="repairTag(r.status)" size="small">{{ statusMap[r.status] }}</el-tag>
          </div>
          <el-empty v-if="!recentRepairs.length" description="暂无报修" :image-size="60" />
        </el-card>
      </div>
      <div class="col col-4">
        <el-card shadow="never" class="panel-card">
          <template #header>最新公告</template>
          <div v-for="n in recentNotices" :key="n.id" class="list-item notice-item" @click="openNotice(n)">
            <div class="list-main">
              <span class="list-title notice-link">{{ n.title }}</span>
              <span class="list-sub">{{ formatTime(n.publishTime) }}</span>
            </div>
            <el-icon class="notice-arrow"><ArrowRight /></el-icon>
          </div>
          <el-empty v-if="!recentNotices.length" description="暂无公告" :image-size="60" />
        </el-card>
      </div>
    </div>
  </div>

  <!-- 公告详情弹窗 -->
  <el-dialog v-model="noticeVisible" title="公告详情" width="560px" append-to-body>
    <div v-loading="noticeLoading" class="notice-detail">
      <h3 class="notice-title">{{ currentNotice.title || '—' }}</h3>
      <div class="notice-meta">
        <span>发布人：{{ currentNotice.publisher || '—' }}</span>
        <span>发布时间：{{ formatTime(currentNotice.publishTime) }}</span>
      </div>
      <el-divider />
      <div class="notice-content">{{ currentNotice.content || '暂无内容' }}</div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts/core'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([PieChart, BarChart, LineChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])
import { dashboardApi, noticeApi } from '@/api'

const stats = ref({})
const isPersonal = ref(false)
const myLive = ref(null)
const myFees = ref([])
const bedStatusPie = ref([])
const buildingOccupancy = ref([])
const repairTypePie = ref([])
const repairTrend = ref([])
const recentRepairs = ref([])
const recentNotices = ref([])

const bedPieRef = ref()
const buildingBarRef = ref()
const typePieRef = ref()
const trendRef = ref()
let charts = []

const noticeVisible = ref(false)
const noticeLoading = ref(false)
const currentNotice = ref({})

const statusMap = { 0: '待受理', 1: '维修中', 2: '已完成', 3: '已评价' }

const cards = [
  { label: '学生总数', key: 'studentTotal', icon: 'User', color: 'linear-gradient(135deg,#5470c6,#7c9bd8)' },
  { label: '在住床位', key: 'bedOccupied', icon: 'House', color: 'linear-gradient(135deg,#91cc75,#aedda1)' },
  { label: '待处理报修', key: 'pendingRepair', icon: 'Tools', color: 'linear-gradient(135deg,#ee6666,#f39191)' },
  { label: '未缴费用', key: 'unpaidFee', icon: 'Money', color: 'linear-gradient(135deg,#fac858,#f9d98b)' },
  { label: '违纪记录', key: 'violationTotal', icon: 'Warning', color: 'linear-gradient(135deg,#73c0de,#9bd6e8)' },
  { label: '访客登记', key: 'visitorTotal', icon: 'Connection', color: 'linear-gradient(135deg,#9a60b4,#b98bc9)' }
]

const myCards = computed(() => [
  { label: '住宿状态', key: 'hasDormText', icon: 'House', color: 'linear-gradient(135deg,#91cc75,#aedda1)' },
  { label: '待处理报修', key: 'myRepairPending', icon: 'Tools', color: 'linear-gradient(135deg,#ee6666,#f39191)' },
  { label: '未缴费用', key: 'unpaidFee', icon: 'Money', color: 'linear-gradient(135deg,#fac858,#f9d98b)' },
  { label: '违纪记录', key: 'violationCount', icon: 'Warning', color: 'linear-gradient(135deg,#73c0de,#9bd6e8)' },
  { label: '查寝记录', key: 'inspectionCount', icon: 'MoonNight', color: 'linear-gradient(135deg,#9a60b4,#b98bc9)' }
])

// 让“住宿状态”卡片显示文字而非数字
const personalStats = computed(() => ({
  ...stats.value,
  hasDormText: stats.value.hasDorm === 1 ? '在住' : '未分配'
}))

function repairTag(s) {
  return ['warning', 'primary', 'success', 'info'][s] || 'info'
}

function formatTime(t) {
  if (!t) return '—'
  return String(t).replace('T', ' ').slice(0, 16)
}

async function openNotice(n) {
  currentNotice.value = { ...n }
  noticeVisible.value = true
  noticeLoading.value = true
  try {
    const res = await noticeApi.get(n.id)
    if (res.data) currentNotice.value = res.data
  } finally {
    noticeLoading.value = false
  }
}

async function load() {
  const res = await dashboardApi.overview()
  const d = res.data || {}
  stats.value = d.stats || {}
  recentRepairs.value = d.recentRepairs || []
  recentNotices.value = d.recentNotices || []
  if (d.scope === 'PERSONAL') {
    isPersonal.value = true
    myLive.value = d.myLive || null
    myFees.value = d.myFees || []
    return
  }
  bedStatusPie.value = d.bedStatusPie || []
  buildingOccupancy.value = d.buildingOccupancy || []
  repairTypePie.value = d.repairTypePie || []
  repairTrend.value = d.repairTrend || []
}

function initChart(el, option) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption(option)
  charts.push(chart)
}

function renderAll() {
  charts.forEach((c) => c.dispose())
  charts = []

  initChart(bedPieRef.value, {
    tooltip: { trigger: 'item', formatter: '{b}：{c} 个（{d}%）' },
    legend: { bottom: 0 },
    color: ['#91cc75', '#5470c6', '#fac858'],
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '45%'],
      label: { formatter: '{b}\n{c}' },
      data: bedStatusPie.value
    }]
  })

  initChart(buildingBarRef.value, {
    tooltip: { trigger: 'axis' },
    legend: { data: ['已住床位', '床位总数'], bottom: 0 },
    grid: { left: 40, right: 20, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: buildingOccupancy.value.map((b) => b.building),
      axisLabel: { interval: 0, formatter: (v) => (v.length > 6 ? v.slice(0, 6) + '…' : v) }
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '已住床位', type: 'bar', barWidth: 18, itemStyle: { color: '#5470c6' }, data: buildingOccupancy.value.map((b) => b.occupied) },
      { name: '床位总数', type: 'bar', barWidth: 18, itemStyle: { color: '#d9dce1' }, data: buildingOccupancy.value.map((b) => b.total) }
    ]
  })

  initChart(typePieRef.value, {
    tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
    legend: { bottom: 0, type: 'scroll' },
    color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de'],
    series: [{
      type: 'pie',
      radius: '62%',
      center: ['50%', '45%'],
      label: { formatter: '{b}: {c}' },
      data: repairTypePie.value
    }]
  })

  initChart(trendRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: repairTrend.value.map((t) => t.date.slice(5)) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '报修数',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.15 },
      itemStyle: { color: '#5470c6' },
      data: repairTrend.value.map((t) => t.count)
    }]
  })
}

function onResize() {
  charts.forEach((c) => c.resize())
}

onMounted(async () => {
  await load()
  if (!isPersonal.value) {
    await nextTick()
    renderAll()
  }
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach((c) => c.dispose())
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 统计卡片：等宽网格，自动换行对齐 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  border-radius: 12px;
  padding: 18px;
  color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.12);
}
.stat-icon { font-size: 30px; opacity: 0.9; }
.stat-info { display: flex; flex-direction: column; }
.stat-value { font-size: 26px; font-weight: 700; line-height: 1.2; }
.stat-label { font-size: 13px; opacity: 0.9; margin-top: 2px; }

/* 内容面板：12 列网格，同行卡片等高对齐 */
.panel-row {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 16px;
}
.col { min-width: 0; }
.col-12 { grid-column: span 12; }
.col-6 { grid-column: span 6; }
.col-4 { grid-column: span 4; }
@media (max-width: 768px) {
  .col-6, .col-4 { grid-column: span 12; }
}
.panel-card { height: 100%; }
.chart { height: 280px; }

.list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}
.list-main { display: flex; flex-direction: column; gap: 4px; overflow: hidden; }
.list-title {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.list-sub { font-size: 12px; color: #909399; }

/* 公告条目：可点击 */
.notice-item { cursor: pointer; }
.notice-item:hover .notice-link { color: #409eff; }
.notice-link { color: #303133; }
.notice-arrow { flex-shrink: 0; color: #c0c4cc; }

/* 公告详情弹窗 */
.notice-title { margin: 0 0 10px; font-size: 18px; color: #303133; }
.notice-meta {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #909399;
}
.notice-content {
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-line;
}
</style>
