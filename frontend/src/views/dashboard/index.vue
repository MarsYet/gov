<template>
  <div class="dashboard">
    <div class="welcome-card">
      <div class="welcome-info">
        <h2>欢迎回来，{{ userStore.realName }}</h2>
        <p><el-tag :type="roleTagType" size="small">{{ roleLabel }}</el-tag>
          <span class="date-text">{{ currentDate }}</span>
        </p>
      </div>
      <div class="welcome-decoration"><img :src="DASHBOARD_WELCOME" alt="工作台" class="welcome-img" /></div>
    </div>

    <el-row :gutter="16" class="stat-row">
      <el-col v-for="card in statCards" :key="card.label" :xs="12" :sm="8" :md="6" :lg="4">
        <div class="stat-card" :class="card.color">
          <div class="stat-icon"><el-icon :size="24"><component :is="card.icon" /></el-icon></div>
          <div class="stat-info">
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="16">
        <el-card><template #header>近30天工单趋势</template>
          <div ref="trendChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card><template #header>各区工单分布</template>
          <div ref="districtChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="14">
        <el-card><template #header>最近工单</template>
          <el-table :data="recentOrders" size="small" v-loading="loading">
            <el-table-column prop="orderNo" label="编号" width="160" />
            <el-table-column prop="title" label="标题" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{row}"><el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="140" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card><template #header>最新公告</template>
          <div v-if="notices.length===0" class="empty-text">暂无公告</div>
          <div v-for="n in notices" :key="n.id" class="notice-item">
            <span class="notice-title">{{ n.title }}</span>
            <span class="notice-time">{{ n.createTime }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { DataBoard, Tickets, Check, Clock, Star, Plus, UserFilled, Collection, Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getDashboard } from '@/api/index'
import dayjs from 'dayjs'
import { DASHBOARD_WELCOME } from '@/assets/images'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const currentDate = computed(() => dayjs().format('YYYY年MM月DD日 dddd'))
const role = computed(() => userStore.roleCode || 'citizen')

const roleLabel = computed(() => {
  const m = { super_admin: '超级管理员', city_admin: '市级管理员', district_admin: '区管理员', dept_admin: '部门管理员', staff: '工作人员', citizen: '市民' }
  return m[role.value] || '市民'
})
const roleTagType = computed(() => {
  const m = { super_admin: 'danger', city_admin: 'danger', district_admin: 'warning', dept_admin: 'warning', staff: 'success', citizen: '' }
  return m[role.value] || ''
})

const trendChartRef = ref(null)
const districtChartRef = ref(null)
const statCards = ref([])
const recentOrders = ref([])
const notices = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const res = await getDashboard()
    const d = res.data || {}
    buildStatCards(d)
    recentOrders.value = d.recentOrders || []
    notices.value = d.recentNotices || []
    await nextTick()
    initCharts(d)
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})

function buildStatCards(d) {
  if (['super_admin', 'city_admin', 'district_admin'].includes(role.value)) {
    statCards.value = [
      { label: '工单总数', value: d.totalOrders || 0, icon: Tickets, color: 'blue' },
      { label: '待分配', value: d.pendingAssign || 0, icon: Clock, color: 'orange' },
      { label: '处理中', value: d.processing || 0, icon: Plus, color: 'purple' },
      { label: '已完成', value: d.completed || 0, icon: Check, color: 'green' },
      { label: '满意率', value: (d.satisfactionRate||0) + '%', icon: Star, color: 'red' }
    ]
  } else if (role.value === 'dept_admin') {
    statCards.value = [
      { label: '部门工单', value: d.totalOrders || 0, icon: Tickets, color: 'blue' },
      { label: '待分配', value: d.pendingAssign || 0, icon: Clock, color: 'orange' },
      { label: '处理中', value: d.processing || 0, icon: Plus, color: 'purple' },
      { label: '已完成', value: d.completed || 0, icon: Check, color: 'green' }
    ]
  } else if (role.value === 'staff') {
    statCards.value = [
      { label: '待办工单', value: d.pendingAssign || 0, icon: Clock, color: 'orange' },
      { label: '处理中', value: d.processing || 0, icon: Plus, color: 'purple' },
      { label: '已完成', value: d.completed || 0, icon: Check, color: 'green' },
      { label: '今日新增', value: d.todayNew || 0, icon: Plus, color: 'blue' }
    ]
  } else {
    statCards.value = [
      { label: '我的工单', value: d.totalOrders || 0, icon: Tickets, color: 'blue' },
      { label: '处理中', value: d.processing || 0, icon: Clock, color: 'orange' },
      { label: '已完成', value: d.completed || 0, icon: Check, color: 'green' },
      { label: '待评价', value: d.pendingFeedback || 0, icon: Star, color: 'red' }
    ]
  }
}

function initCharts(d) {
  if (trendChartRef.value) {
    const chart = echarts.init(trendChartRef.value)
    const data = d.monthlyTrend || []
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: data.map(i => i.date), boundaryGap: false },
      yAxis: { type: 'value' },
      series: [{ type: 'line', smooth: true, data: data.map(i => i.count), areaStyle: { color: 'rgba(64,158,255,0.2)' }, itemStyle: { color: '#409EFF' } }]
    })
  }
  if (districtChartRef.value) {
    const chart = echarts.init(districtChartRef.value)
    const data = d.districtDistribution || []
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{ type: 'pie', radius: ['45%', '70%'], data: data.map(i => ({ name: i.name, value: i.value })), label: { formatter: '{b}\n{d}%' } }]
    })
  }
}

function statusType(s) { const m = { '待分配': 'warning', '处理中': 'primary', '待反馈': 'success', '已完成': 'info' }; return m[s] || 'info' }
</script>

<style scoped>
.dashboard { padding:0; }
.welcome-card { background:linear-gradient(135deg,#1e3a5f,#2563eb); border-radius:8px; padding:20px 24px; display:flex; justify-content:space-between; align-items:center; color:#fff; margin-bottom:16px; }
.welcome-decoration { width:120px; height:90px; border-radius:8px; overflow:hidden; flex-shrink:0; }
.welcome-img { width:100%; height:100%; object-fit:cover; border-radius:8px; }
.welcome-info h2 { margin:0 0 6px; font-size:20px; }
.date-text { margin-left:12px; font-size:13px; opacity:.8; }
.stat-row { margin-top:0; }
.stat-card { background:#fff; border-radius:8px; padding:16px; display:flex; align-items:center; gap:12px; box-shadow:0 1px 3px rgba(0,0,0,.08); margin-bottom:16px; min-height:80px; }
.stat-card.blue .stat-icon { background:#eff6ff; color:#3b82f6; }
.stat-card.green .stat-icon { background:#f0fdf4; color:#22c55e; }
.stat-card.orange .stat-icon { background:#fff7ed; color:#f97316; }
.stat-card.purple .stat-icon { background:#f5f3ff; color:#8b5cf6; }
.stat-card.red .stat-icon { background:#fef2f2; color:#ef4444; }
.stat-icon { width:48px; height:48px; border-radius:12px; display:flex; align-items:center; justify-content:center; }
.stat-label { font-size:13px; color:#6b7280; }
.stat-value { font-size:22px; font-weight:700; color:#1f2937; }
.notice-item { display:flex; justify-content:space-between; padding:8px 0; border-bottom:1px solid #f3f4f6; }
.notice-title { color:#374151; font-size:13px; flex:1; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; }
.notice-time { font-size:12px; color:#9ca3af; margin-left:8px; }
.empty-text { text-align:center; padding:20px; color:#9ca3af; }
</style>
