<template>
  <div class="app-container">
    <div class="page-header">
      <div class="header-left">
        <span class="page-title">统计分析</span>
        <el-radio-group v-model="dimension" size="small" @change="onDimensionChange">
          <el-radio-button
            v-for="opt in dimensionOptions"
            :key="opt.value"
            :label="opt.value"
          >{{ opt.label }}</el-radio-button>
        </el-radio-group>
      </div>
      <el-date-picker
        v-if="dimension === 'global'"
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        @change="fetchData"
      />
    </div>

    <!-- 数据卡片 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col v-for="card in statCards" :key="card.label" :xs="12" :sm="8" :md="6" :lg="4">
        <div class="mini-stat-card">
          <div class="mini-stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          <div class="mini-stat-label">{{ card.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 全局模式图表 -->
    <template v-if="dimension === 'global'">
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">各区工单量对比</div>
            <div ref="districtBarRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">各部门办理量排行</div>
            <div ref="deptBarRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-card-header">事项分类占比</div>
            <div ref="categoryPieRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-card-header">满意度分布</div>
            <div ref="satisfactionPieRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="chart-card-header">状态分布</div>
            <div ref="statusPieRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="24">
          <div class="chart-card">
            <div class="chart-card-header">月度趋势</div>
            <div ref="globalMonthlyTrendRef" class="chart-body" style="height:320px"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 数据明细表 -->
      <div class="chart-card" style="margin-top:16px">
        <div class="chart-card-header">各区详细统计</div>
        <el-table :data="districtTableData" v-loading="tableLoading" stripe>
          <el-table-column prop="name" label="区" width="100" />
          <el-table-column prop="total" label="总工单" width="90" />
          <el-table-column prop="pending" label="待分配" width="80" />
          <el-table-column prop="processing" label="处理中" width="80" />
          <el-table-column prop="completed" label="已完成" width="80" />
          <el-table-column prop="satisfactionRate" label="满意率" width="90">
            <template #default="{ row }">{{ row.satisfactionRate }}%</template>
          </el-table-column>
          <el-table-column prop="completionRate" label="办结率" width="80">
            <template #default="{ row }">{{ row.completionRate }}%</template>
          </el-table-column>
          <el-table-column prop="overdueCount" label="超期数" width="80" />
          <el-table-column prop="avgProcessTime" label="平均办理时长" width="120" />
        </el-table>
      </div>
    </template>

    <!-- 部门/区域模式图表 -->
    <template v-else>
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">评分分布</div>
            <div ref="ratingBarRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">月度趋势</div>
            <div ref="dimMonthlyTrendRef" class="chart-body" style="height:280px"></div>
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getStatistics } from '@/api/index'
import {
  getDeptStatistics,
  getDeptRatingStatistics,
  getDeptMonthlyStatistics,
  getDistrictStatistics,
  getDistrictRatingStatistics,
  getDistrictMonthlyStatistics
} from '@/api/index'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const dateRange = ref([])
const stats = ref({})
const districtTableData = ref([])
const tableLoading = ref(false)

// 维度：global / dept / district
const dimension = ref('global')

// 根据角色判断可用维度及默认维度
const dimensionOptions = computed(() => {
  const role = userStore.roleCode
  if (role === 'city_admin' || role === 'super_admin') {
    return [
      { value: 'global', label: '全局统计' },
      { value: 'dept', label: '部门统计' },
      { value: 'district', label: '区域统计' }
    ]
  }
  if (role === 'district_admin') {
    return [
      { value: 'district', label: '区域统计' },
      { value: 'global', label: '全局统计' }
    ]
  }
  // dept_admin / staff 默认部门统计
  return [
    { value: 'dept', label: '部门统计' },
    { value: 'global', label: '全局统计' }
  ]
})

function initDefaultDimension() {
  const role = userStore.roleCode
  if (role === 'district_admin') {
    dimension.value = 'district'
  } else if (role === 'dept_admin' || role === 'staff') {
    dimension.value = 'dept'
  } else {
    dimension.value = 'global'
  }
}

const statCards = computed(() => {
  const s = stats.value
  if (dimension.value === 'global') {
    return [
      { label: '总工单数', value: s.total || 0, color: '#3b82f6' },
      { label: '已完成', value: s.completed || 0, color: '#10b981' },
      { label: '处理中', value: s.processing || 0, color: '#8b5cf6' },
      { label: '满意率', value: (s.satisfactionRate || 0) + '%', color: '#f59e0b' },
      { label: '办结率', value: (s.completionRate || 0) + '%', color: '#06b6d4' },
      { label: '超期数', value: s.overdueCount || 0, color: '#ef4444' }
    ]
  }
  // 部门/区域统计卡片
  return [
    { label: '总工单数', value: s.total || 0, color: '#3b82f6' },
    { label: '待受理', value: s.pending || 0, color: '#f59e0b' },
    { label: '处理中', value: s.processing || 0, color: '#8b5cf6' },
    { label: '已完成', value: s.completed || 0, color: '#10b981' },
    { label: '已驳回', value: s.rejected || 0, color: '#ef4444' },
    { label: '平均评分', value: Number(s.avgRating || 0).toFixed(1), color: '#06b6d4' }
  ]
})

// 图表 refs
const districtBarRef = ref(null)
const deptBarRef = ref(null)
const categoryPieRef = ref(null)
const satisfactionPieRef = ref(null)
const statusPieRef = ref(null)
const globalMonthlyTrendRef = ref(null)

// 部门/区域维度图表 refs
const ratingBarRef = ref(null)
const dimMonthlyTrendRef = ref(null)

let charts = []

function initDistrictBar(data) {
  if (!districtBarRef.value) return
  const chart = echarts.init(districtBarRef.value)
  charts.push(chart)
  const xData = (data || []).map(d => d.name)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10px', containLabel: true },
    xAxis: { type: 'category', data: xData, axisLabel: { rotate: 30, fontSize: 10 } },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: (data || []).map(d => d.count || d.total),
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#3b82f6' }, { offset: 1, color: '#93c5fd' }
        ])
      }
    }]
  })
}

function initDeptBar(data) {
  if (!deptBarRef.value) return
  const chart = echarts.init(deptBarRef.value)
  charts.push(chart)
  const sorted = (data || []).sort((a, b) => (b.count || b.total || 0) - (a.count || a.total || 0)).slice(0, 10)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10px', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: sorted.map(d => d.name).reverse(), inverse: true,
      axisLabel: { fontSize: 10 } },
    series: [{
      type: 'bar',
      data: sorted.map(d => d.count || d.total).reverse(),
      itemStyle: {
        borderRadius: [0, 4, 4, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#8b5cf6' }, { offset: 1, color: '#a78bfa' }
        ])
      }
    }]
  })
}

function initPie(ref, data, title) {
  if (!ref.value) return
  const chart = echarts.init(ref.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { fontSize: 10 } },
    series: [{
      name: title,
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      data: (data || []).map(d => ({ name: d.name, value: d.count || d.value })),
      label: { show: false },
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }
    }]
  })
}

function initGlobalMonthlyTrend(data) {
  if (!globalMonthlyTrendRef.value) return
  const chart = echarts.init(globalMonthlyTrendRef.value)
  charts.push(chart)
  const arr = data || []
  const months = arr.map(d => d.month || '')
  const counts = arr.map(d => d.count || d.total || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['提交量'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '10%', top: '10px', containLabel: true },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series: [
      {
        name: '提交量', type: 'line', smooth: true,
        data: counts,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1,
          [{ offset: 0, color: 'rgba(59,130,246,0.3)' }, { offset: 1, color: 'rgba(59,130,246,0.02)' }]) },
        itemStyle: { color: '#3b82f6' }
      }
    ]
  })
}

// 评分分布柱状图
function initRatingBar(data) {
  if (!ratingBarRef.value) return
  const chart = echarts.init(ratingBarRef.value)
  charts.push(chart)
  const arr = data || []
  const xData = arr.map(d => d.rating + '星')
  const counts = arr.map(d => d.count || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10px', containLabel: true },
    xAxis: { type: 'category', data: xData },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: counts,
      barWidth: '40%',
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#f59e0b' }, { offset: 1, color: '#fcd34d' }
        ])
      },
      label: { show: true, position: 'top', fontSize: 11 }
    }]
  })
}

// 部门/区域月度趋势
function initDimMonthlyTrend(data) {
  if (!dimMonthlyTrendRef.value) return
  const chart = echarts.init(dimMonthlyTrendRef.value)
  charts.push(chart)
  const arr = data || []
  const months = arr.map(d => d.month || '')
  const counts = arr.map(d => d.count || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['工单量'], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '10%', top: '10px', containLabel: true },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series: [
      {
        name: '工单量', type: 'line', smooth: true,
        data: counts,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1,
          [{ offset: 0, color: 'rgba(139,92,246,0.3)' }, { offset: 1, color: 'rgba(139,92,246,0.02)' }]) },
        itemStyle: { color: '#8b5cf6' }
      }
    ]
  })
}

function disposeCharts() {
  charts.forEach(c => c.dispose())
  charts = []
}

// 全局统计
async function fetchData() {
  const params = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }

  try {
    const res = await getStatistics(params)
    const data = res.data || {}

    // Map backend field names to frontend expected names
    const mappedData = {
      ...data,
      total: data.totalOrders || data.total || 0,
      overdueCount: data.overdue || data.overdueCount || 0,
      satisfactionRate: data.satisfactionRate || 0,
      completionRate: data.completionRate || 0
    }
    stats.value = mappedData

    nextTick(() => {
      // 后端字段映射：districtStats → 区统计, deptStats → 部门统计
      const districtBarData = (data.districtStats || []).map(d => ({ name: d.districtName, count: d.total, ...d }))
      const deptBarData = (data.deptStats || []).map(d => ({ name: d.name, count: d.value, ...d }))
      // ratingDistribution → 满意度统计
      const satisfactionData = (data.ratingDistribution || []).map(d => ({ name: d.rating, count: d.count }))
      // 状态统计：从顶层状态计数构建
      const statusData = [
        { name: '待分配', count: data.pendingAssign || 0 },
        { name: '处理中', count: data.processing || 0 },
        { name: '待反馈', count: data.pendingFeedback || 0 },
        { name: '已完成', count: data.completed || 0 }
      ]

      initDistrictBar(districtBarData)
      initDeptBar(deptBarData)
      initPie(categoryPieRef, data.categoryStats || [], '事项分类')
      initPie(satisfactionPieRef, satisfactionData, '满意度')
      initPie(statusPieRef, statusData, '状态')
      initGlobalMonthlyTrend(data.monthlyTrend)
    })
  } catch (e) { /* ignore */ }

  // 区统计表格数据来自 statistics 接口的 districtStats
  districtTableData.value = (stats.value?.districtStats || []).map(d => ({
    ...d,
    name: d.districtName || d.name,
    completionRate: d.total > 0 ? Math.round((d.completed || 0) / d.total * 100) : 0,
    overdueCount: d.overdue || d.overdueCount || 0,
    avgProcessTime: d.avgProcessTime || '-'
  }))
}

// 部门/区域维度统计
async function fetchDimensionStats() {
  disposeCharts()
  stats.value = {}
  const isDept = dimension.value === 'dept'
  const id = isDept ? userStore.deptId : userStore.districtId

  if (!id) {
    stats.value = { total: 0, pending: 0, processing: 0, completed: 0, rejected: 0, avgRating: 0 }
    nextTick(() => {
      initRatingBar([])
      initDimMonthlyTrend([])
    })
    return
  }

  try {
    const [statsRes, ratingRes, monthlyRes] = await Promise.all([
      isDept ? getDeptStatistics(id) : getDistrictStatistics(id),
      isDept ? getDeptRatingStatistics(id) : getDistrictRatingStatistics(id),
      isDept ? getDeptMonthlyStatistics(id) : getDistrictMonthlyStatistics(id)
    ])
    stats.value = statsRes.data || {}
    const ratingData = ratingRes.data || []
    const monthlyData = monthlyRes.data || []

    nextTick(() => {
      initRatingBar(ratingData)
      initDimMonthlyTrend(monthlyData)
    })
  } catch (e) {
    console.error('加载维度统计失败:', e)
  }
}

// 维度切换
function onDimensionChange() {
  disposeCharts()
  if (dimension.value === 'global') {
    fetchData()
  } else {
    fetchDimensionStats()
  }
}

onMounted(() => {
  initDefaultDimension()
  if (dimension.value === 'global') {
    fetchData()
  } else {
    fetchDimensionStats()
  }
})
onUnmounted(() => disposeCharts())
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.mini-stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  .mini-stat-value {
    font-size: 28px;
    font-weight: 700;
  }
  .mini-stat-label {
    font-size: 12px;
    color: #6b7280;
    margin-top: 4px;
  }
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);

  .chart-card-header {
    font-size: 14px;
    font-weight: 600;
    color: #1f2937;
    margin-bottom: 12px;
  }

  .chart-body {
    width: 100%;
    height: 280px;
  }
}
</style>
