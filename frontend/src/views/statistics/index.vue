<template>
  <div class="app-container" v-loading="pageLoading">
    <!-- 页面头部：维度切换 -->
    <div class="page-header">
      <div class="header-left">
        <span class="page-title">统计分析</span>
        <el-radio-group v-model="dimension" size="small" @change="onDimensionChange">
          <el-radio-button
            v-for="opt in dimensionOptions"
            :key="opt.value"
            :value="opt.value"
          >{{ opt.label }}</el-radio-button>
        </el-radio-group>
      </div>
      <div class="header-right">
        <template v-if="dimension === 'global'">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            size="small"
            @change="fetchGlobalData"
          />
        </template>
        <template v-else-if="dimension === 'dept' && (userStore.roleCode === 'super_admin' || userStore.roleCode === 'city_admin')">
          <el-select
            v-model="selectedDeptId"
            filterable
            placeholder="请选择部门"
            size="small"
            style="width:220px"
            @change="fetchDeptData"
          >
            <el-option
              v-for="d in deptOptions"
              :key="d.id"
              :label="d.name"
              :value="d.id"
            />
          </el-select>
          <span v-if="selectedDeptName" class="selected-name">{{ selectedDeptName }}</span>
        </template>
        <template v-else-if="dimension === 'district' && (userStore.roleCode === 'super_admin' || userStore.roleCode === 'city_admin')">
          <el-select
            v-model="selectedDistrictId"
            filterable
            placeholder="请选择区域"
            size="small"
            style="width:220px"
            @change="fetchDistrictData"
          >
            <el-option
              v-for="d in districtOptions"
              :key="d.id"
              :label="d.name"
              :value="d.id"
            />
          </el-select>
          <span v-if="selectedDistrictName" class="selected-name">{{ selectedDistrictName }}</span>
        </template>
        <el-button
          v-if="dimension !== 'global'"
          type="primary"
          size="small"
          :icon="RefreshRight"
          @click="refreshCurrent"
        >刷新数据</el-button>
      </div>
    </div>

    <!-- ==================== 统计卡片 ==================== -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col v-for="card in statCards" :key="card.label" :xs="12" :sm="8" :md="4" :lg="dimension === 'global' ? 4 : 4">
        <div class="stat-card" :style="{ borderLeftColor: card.color }">
          <div class="stat-icon" :style="{ background: card.bg, color: card.color }">
            <el-icon :size="20"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- ==================== 全局统计 ==================== -->
    <template v-if="dimension === 'global'">
      <!-- 第一行图表 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">各区工单量对比</div>
            <div ref="districtBarRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">各部门办理量排行（Top10）</div>
            <div ref="deptBarRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 第二行图表 -->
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

      <!-- 月度趋势 -->
      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="24">
          <div class="chart-card">
            <div class="chart-card-header">月度趋势</div>
            <div ref="globalMonthlyTrendRef" class="chart-body" style="height:320px"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 各区详细统计表格 -->
      <div class="chart-card" style="margin-top:16px">
        <div class="chart-card-header">各区详细统计</div>
        <el-table :data="districtTableData" v-loading="tableLoading" stripe>
          <el-table-column prop="name" label="区" width="100" />
          <el-table-column prop="total" label="总工单" width="90" />
          <el-table-column prop="pendingAssign" label="待分配" width="80" />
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

    <!-- ==================== 部门统计 ==================== -->
    <template v-if="dimension === 'dept'">
      <!-- 图表区 2行2列 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">状态分布</div>
            <div ref="deptStatusPieRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">评分分布</div>
            <div ref="deptRatingBarRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="24">
          <div class="chart-card">
            <div class="chart-card-header">月度趋势</div>
            <div ref="deptMonthlyTrendRef" class="chart-body" style="height:320px"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 工单明细表格 -->
      <div class="chart-card" style="margin-top:16px">
        <div class="chart-card-header">工单明细</div>
        <el-table :data="deptOrderPage" v-loading="orderLoading" stripe>
          <el-table-column prop="orderNo" label="申请编号" width="180" />
          <el-table-column prop="title" label="事项标题" min-width="180" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="submitterName" label="提交人" width="100" />
          <el-table-column prop="createTime" label="提交时间" width="160" />
          <el-table-column prop="rating" label="评分" width="70" />
        </el-table>
        <div style="margin-top:12px;text-align:right">
          <el-pagination
            v-model:current-page="deptOrderPageNum"
            v-model:page-size="deptOrderPageSize"
            :page-sizes="[10, 20, 50]"
            :total="deptOrderTotal"
            layout="total, sizes, prev, pager, next"
            small
            @change="onDeptOrderPageChange"
          />
        </div>
      </div>

      <!-- 部门列表卡片（仅超管/市管可见） -->
      <div v-if="userStore.roleCode === 'super_admin' || userStore.roleCode === 'city_admin'" class="chart-card" style="margin-top:16px">
        <div class="chart-card-header">全部部门概览</div>
        <el-row :gutter="12">
          <el-col v-for="d in deptSummaryList" :key="d.id" :xs="24" :sm="12" :md="8" :lg="6" style="margin-bottom:12px">
            <div class="dept-summary-card" :class="{ active: d.id === selectedDeptId }" @click="selectDeptCard(d)">
              <div class="dept-card-name">{{ d.name }}</div>
              <div class="dept-card-district">{{ d.districtName || '-' }}</div>
              <el-row :gutter="8" style="margin-top:10px">
                <el-col :span="6">
                  <div class="dept-card-num">{{ d.total || 0 }}</div>
                  <div class="dept-card-sub">总工单</div>
                </el-col>
                <el-col :span="6">
                  <div class="dept-card-num blue">{{ d.processing || 0 }}</div>
                  <div class="dept-card-sub">处理中</div>
                </el-col>
                <el-col :span="6">
                  <div class="dept-card-num green">{{ d.completed || 0 }}</div>
                  <div class="dept-card-sub">已完成</div>
                </el-col>
                <el-col :span="6">
                  <div class="dept-card-num orange">{{ d.satisfactionRate || 0 }}%</div>
                  <div class="dept-card-sub">满意率</div>
                </el-col>
              </el-row>
            </div>
          </el-col>
        </el-row>
      </div>
    </template>

    <!-- ==================== 区域统计 ==================== -->
    <template v-if="dimension === 'district'">
      <!-- 图表区 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">状态分布</div>
            <div ref="districtStatusPieRef" class="chart-body"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="chart-card-header">评分分布</div>
            <div ref="districtRatingBarRef" class="chart-body"></div>
          </div>
        </el-col>
      </el-row>
      <el-row :gutter="16" style="margin-top:16px">
        <el-col :span="24">
          <div class="chart-card">
            <div class="chart-card-header">月度趋势</div>
            <div ref="districtMonthlyTrendRef" class="chart-body" style="height:320px"></div>
          </div>
        </el-col>
      </el-row>

      <!-- 工单明细表格 -->
      <div class="chart-card" style="margin-top:16px">
        <div class="chart-card-header">工单明细</div>
        <el-table :data="districtOrderPage" v-loading="orderLoading" stripe>
          <el-table-column prop="orderNo" label="申请编号" width="180" />
          <el-table-column prop="title" label="事项标题" min-width="180" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="submitterName" label="提交人" width="100" />
          <el-table-column prop="createTime" label="提交时间" width="160" />
          <el-table-column prop="rating" label="评分" width="70" />
        </el-table>
        <div style="margin-top:12px;text-align:right">
          <el-pagination
            v-model:current-page="districtOrderPageNum"
            v-model:page-size="districtOrderPageSize"
            :page-sizes="[10, 20, 50]"
            :total="districtOrderTotal"
            layout="total, sizes, prev, pager, next"
            small
            @change="onDistrictOrderPageChange"
          />
        </div>
      </div>

      <!-- 区域列表卡片（仅超管/市管可见） -->
      <div v-if="userStore.roleCode === 'super_admin' || userStore.roleCode === 'city_admin'" class="chart-card" style="margin-top:16px">
        <div class="chart-card-header">全部区域概览</div>
        <el-row :gutter="12">
          <el-col v-for="d in districtSummaryList" :key="d.id" :xs="24" :sm="12" :md="8" :lg="6" style="margin-bottom:12px">
            <div class="dept-summary-card" :class="{ active: d.id === selectedDistrictId }" @click="selectDistrictCard(d)">
              <div class="dept-card-name">{{ d.name }}</div>
              <div class="dept-card-district">区域统计</div>
              <el-row :gutter="8" style="margin-top:10px">
                <el-col :span="6">
                  <div class="dept-card-num">{{ d.total || 0 }}</div>
                  <div class="dept-card-sub">总工单</div>
                </el-col>
                <el-col :span="6">
                  <div class="dept-card-num blue">{{ d.processing || 0 }}</div>
                  <div class="dept-card-sub">处理中</div>
                </el-col>
                <el-col :span="6">
                  <div class="dept-card-num green">{{ d.completed || 0 }}</div>
                  <div class="dept-card-sub">已完成</div>
                </el-col>
                <el-col :span="6">
                  <div class="dept-card-num orange">{{ d.satisfactionRate || 0 }}%</div>
                  <div class="dept-card-sub">满意率</div>
                </el-col>
              </el-row>
            </div>
          </el-col>
        </el-row>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { RefreshRight, Document, Clock, Setting, CircleCheck, Star, WarningFilled, CircleClose } from '@element-plus/icons-vue'
import {
  getStatistics,
  getDeptSummary, getStatisticsDeptList, getDeptStatusDistribution, getDeptRatingDistribution,
  getDeptMonthlyTrend, getDeptWorkorderList,
  getDistrictSummary, getStatisticsDistrictList, getDistrictStatusDistribution, getDistrictRatingDistribution,
  getDistrictMonthlyTrend, getDistrictWorkorderList
} from '@/api/index'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// ==================== 维度相关 ====================
const dimension = ref('global')
const pageLoading = ref(false)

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
  return [
    { value: 'dept', label: '部门统计' },
    { value: 'global', label: '全局统计' }
  ]
})

function initDefaultDimension() {
  const role = userStore.roleCode
  if (role === 'district_admin') dimension.value = 'district'
  else if (role === 'dept_admin' || role === 'staff') dimension.value = 'dept'
  else dimension.value = 'global'
}

// ==================== 全局统计 ====================
const dateRange = ref([])
const stats = ref({})
const districtTableData = ref([])
const tableLoading = ref(false)

const statCards = computed(() => {
  const s = stats.value
  if (dimension.value === 'global') {
    return [
      { label: '总工单数', value: s.total || 0, icon: Document, color: '#3b82f6', bg: '#eff6ff' },
      { label: '待分配', value: s.pendingAssign || 0, icon: Clock, color: '#f59e0b', bg: '#fffbeb' },
      { label: '处理中', value: s.processing || 0, icon: Setting, color: '#8b5cf6', bg: '#f5f3ff' },
      { label: '已完成', value: s.completed || 0, icon: CircleCheck, color: '#10b981', bg: '#ecfdf5' },
      { label: '满意率', value: (s.satisfactionRate || 0) + '%', icon: Star, color: '#06b6d4', bg: '#ecfeff' },
      { label: '超期数', value: s.overdueCount || 0, icon: WarningFilled, color: '#ef4444', bg: '#fef2f2' }
    ]
  }
  return [
    { label: '总工单数', value: s.total || 0, icon: Document, color: '#3b82f6', bg: '#eff6ff' },
    { label: '待分配', value: s.pendingAssign || 0, icon: Clock, color: '#f59e0b', bg: '#fffbeb' },
    { label: '处理中', value: s.processing || 0, icon: Setting, color: '#8b5cf6', bg: '#f5f3ff' },
    { label: '已办结', value: s.completed || 0, icon: CircleCheck, color: '#10b981', bg: '#ecfdf5' },
    { label: '已驳回', value: s.rejected || 0, icon: CircleClose, color: '#ef4444', bg: '#fef2f2' },
    { label: '满意率', value: (s.satisfactionRate || 0) + '%', icon: Star, color: '#06b6d4', bg: '#ecfeff' }
  ]
})



// 全局图表 refs
const districtBarRef = ref(null)
const deptBarRef = ref(null)
const categoryPieRef = ref(null)
const satisfactionPieRef = ref(null)
const statusPieRef = ref(null)
const globalMonthlyTrendRef = ref(null)

// 部门图表 refs
const deptStatusPieRef = ref(null)
const deptRatingBarRef = ref(null)
const deptMonthlyTrendRef = ref(null)

// 区域图表 refs
const districtStatusPieRef = ref(null)
const districtRatingBarRef = ref(null)
const districtMonthlyTrendRef = ref(null)

let charts = []

function disposeCharts() {
  charts.forEach(c => { try { c.dispose() } catch (e) { /* ignore */ } })
  charts = []
}

// ==================== 图表初始化函数 ====================

function initBarChart(elRef, data, xKey, yKey, gradientColors, horizontal = false) {
  if (!elRef.value) return
  const chart = echarts.init(elRef.value)
  charts.push(chart)
  const arr = data || []
  const xData = arr.map(d => d[xKey])
  const yData = arr.map(d => d[yKey] || d.count || d.total || 0)
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '10px', containLabel: true },
    series: [{
      type: 'bar',
      data: yData,
      barWidth: horizontal ? '50%' : undefined,
      itemStyle: {
        borderRadius: horizontal ? [0, 4, 4, 0] : [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(
          horizontal ? 0 : 0, horizontal ? 0 : 0, horizontal ? 1 : 0, horizontal ? 0 : 1,
          [
            { offset: 0, color: gradientColors[0] },
            { offset: 1, color: gradientColors[1] }
          ]
        )
      }
    }]
  }
  if (horizontal) {
    option.xAxis = { type: 'value' }
    option.yAxis = { type: 'category', data: xData.reverse(), inverse: true, axisLabel: { fontSize: 10 } }
    option.series[0].data = yData.reverse()
  } else {
    option.xAxis = { type: 'category', data: xData, axisLabel: { rotate: xData.length > 6 ? 30 : 0, fontSize: 10 } }
    option.yAxis = { type: 'value' }
  }
  chart.setOption(option)
}

function initPieChart(elRef, data, nameKey = 'name', valueKey = 'count') {
  if (!elRef.value) return
  const chart = echarts.init(elRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { fontSize: 10 } },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      data: (data || []).map(d => ({ name: d[nameKey], value: d[valueKey] || d.value || 0 })),
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }
    }]
  })
}

function initLineChart(elRef, data, name = '工单量', color = '#3b82f6', xKey = 'month', yKey = 'count') {
  if (!elRef.value) return
  const chart = echarts.init(elRef.value)
  charts.push(chart)
  const arr = data || []
  const months = arr.map(d => d[xKey] || '')
  const counts = arr.map(d => d[yKey] || d.total || 0)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: [name], bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '10%', top: '10px', containLabel: true },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series: [{
      name,
      type: 'line',
      smooth: true,
      data: counts,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: color.replace(')', ',0.3)').replace('rgb', 'rgba') },
          { offset: 1, color: color.replace(')', ',0.02)').replace('rgb', 'rgba') }
        ])
      },
      itemStyle: { color }
    }]
  })
}

// ==================== 状态标签 ====================
// 数据库状态值已是中文，直接显示
function statusLabel(status) {
  return status || '-'
}

function statusTagType(status) {
  const map = {
    '待分配': 'info',
    '待受理': 'warning',
    '受理中': '',
    '审批中': '',
    '待办结': 'warning',
    '已办结': 'success',
    '已完成': 'success',
    '已驳回': 'danger',
    '已退回': 'danger'
  }
  return map[status] || 'info'
}

// ==================== 全局数据加载 ====================
async function fetchGlobalData() {
  pageLoading.value = true
  disposeCharts()
  const params = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  try {
    const res = await getStatistics(params)
    const data = res.data || {}
    stats.value = {
      ...data,
      total: data.totalOrders || data.total || 0,
      overdueCount: data.overdue || data.overdueCount || 0,
      satisfactionRate: data.satisfactionRate || 0,
      completionRate: data.completionRate || 0
    }

    districtTableData.value = (data.districtStats || []).map(d => ({
      ...d,
      name: d.districtName || d.name,
      completionRate: d.total > 0 ? Math.round((d.completed || 0) / d.total * 100) : 0,
      overdueCount: d.overdue || d.overdueCount || 0,
      avgProcessTime: d.avgProcessTime || '-'
    }))

    await nextTick()
    const districtBarData = (data.districtStats || []).map(d => ({ name: d.districtName || d.name, count: d.total || 0 }))
    const deptBarData = (data.deptStats || []).map(d => ({ name: d.name, count: d.value || d.total || 0 })).sort((a, b) => b.count - a.count).slice(0, 10)
    const categoryData = (data.categoryStats || []).map(d => ({ name: d.categoryName || d.name, count: d.count || d.total || 0 }))
    const satisfactionData = (data.ratingDistribution || []).map(d => ({ name: d.rating + '分' || d.name, count: d.count || 0 }))
    const statusPieData = [
      { name: '待分配', value: data.pendingAssign || 0 },
      { name: '处理中', value: data.processing || 0 },
      { name: '待办结', value: data.pendingFeedback || 0 },
      { name: '已办结', value: data.completed || 0 }
    ]

    initBarChart(districtBarRef, districtBarData, 'name', 'count', ['#3b82f6', '#93c5fd'])
    initBarChart(deptBarRef, deptBarData, 'name', 'count', ['#8b5cf6', '#a78bfa'], true)
    initPieChart(categoryPieRef, categoryData, 'name', 'count')
    initPieChart(satisfactionPieRef, satisfactionData, 'name', 'count')
    initPieChart(statusPieRef, statusPieData, 'name', 'count')
    initLineChart(globalMonthlyTrendRef, data.monthlyTrend || [], '提交量')
  } catch (e) {
    console.error('加载全局统计失败:', e)
  } finally {
    pageLoading.value = false
  }
}

// ==================== 部门数据 ====================
const selectedDeptId = ref(null)
const selectedDeptName = ref('')
const deptOptions = ref([])
const deptSummaryList = ref([])

// 部门工单分页
const deptOrderAll = ref([])
const deptOrderPageNum = ref(1)
const deptOrderPageSize = ref(10)
const deptOrderTotal = computed(() => deptOrderAll.value.length)
const deptOrderPage = computed(() => {
  const start = (deptOrderPageNum.value - 1) * deptOrderPageSize.value
  return deptOrderAll.value.slice(start, start + deptOrderPageSize.value)
})
function onDeptOrderPageChange() {
  // el-pagination 自动更新 v-model，无需额外操作
}

const orderLoading = ref(false)

async function fetchDeptData() {
  pageLoading.value = true
  disposeCharts()
  const deptId = selectedDeptId.value
  if (!deptId) {
    stats.value = { total: 0, pendingAssign: 0, processing: 0, completed: 0, rejected: 0, satisfactionRate: 0 }
    deptOrderAll.value = []
    pageLoading.value = false
    return
  }

  try {
    const [summaryRes, statusRes, ratingRes, monthlyRes, ordersRes] = await Promise.all([
      getDeptSummary(deptId),
      getDeptStatusDistribution(deptId),
      getDeptRatingDistribution(deptId),
      getDeptMonthlyTrend(deptId),
      getDeptWorkorderList({ deptId, page: 1, pageSize: 999 })
    ])

    stats.value = summaryRes.data || {}
    deptOrderAll.value = (ordersRes.data?.records || ordersRes.data || [])
    deptOrderPageNum.value = 1

    await nextTick()
    const statusData = (statusRes.data || []).map(d => ({ name: d.statusName || d.name, count: d.count || 0 }))
    const ratingData = (ratingRes.data || []).map(d => ({ name: (d.rating || d.score) + '星', count: d.count || 0 }))
    const monthlyData = (monthlyRes.data || []).map(d => ({ month: d.month, count: d.count || 0 }))

    initPieChart(deptStatusPieRef, statusData, 'name', 'count')
    initBarChart(deptRatingBarRef, ratingData, 'name', 'count', ['#f59e0b', '#fcd34d'])
    initLineChart(deptMonthlyTrendRef, monthlyData, '工单量', '#8b5cf6')
  } catch (e) {
    console.error('加载部门统计失败:', e)
  } finally {
    pageLoading.value = false
  }
}

async function loadDeptOptions() {
  try {
    const res = await getStatisticsDeptList()
    deptOptions.value = res.data || []
  } catch (e) {
    console.error('加载部门列表失败:', e)
  }
}

async function loadDeptSummaryList() {
  try {
    const res = await getStatisticsDeptList()
    deptSummaryList.value = res.data || []
  } catch (e) {
    console.error('加载部门概览列表失败:', e)
  }
}

function selectDeptCard(d) {
  selectedDeptId.value = d.id
  selectedDeptName.value = d.name
  fetchDeptData()
}

// ==================== 区域数据 ====================
const selectedDistrictId = ref(null)
const selectedDistrictName = ref('')
const districtOptions = ref([])
const districtSummaryList = ref([])

// 区域工单分页
const districtOrderAll = ref([])
const districtOrderPageNum = ref(1)
const districtOrderPageSize = ref(10)
const districtOrderTotal = computed(() => districtOrderAll.value.length)
const districtOrderPage = computed(() => {
  const start = (districtOrderPageNum.value - 1) * districtOrderPageSize.value
  return districtOrderAll.value.slice(start, start + districtOrderPageSize.value)
})
function onDistrictOrderPageChange() {}

async function fetchDistrictData() {
  pageLoading.value = true
  disposeCharts()
  const districtId = selectedDistrictId.value
  if (!districtId) {
    stats.value = { total: 0, pendingAssign: 0, processing: 0, completed: 0, rejected: 0, satisfactionRate: 0 }
    districtOrderAll.value = []
    pageLoading.value = false
    return
  }

  try {
    const [summaryRes, statusRes, ratingRes, monthlyRes, ordersRes] = await Promise.all([
      getDistrictSummary(districtId),
      getDistrictStatusDistribution(districtId),
      getDistrictRatingDistribution(districtId),
      getDistrictMonthlyTrend(districtId),
      getDistrictWorkorderList({ districtId, page: 1, pageSize: 999 })
    ])

    stats.value = summaryRes.data || {}
    districtOrderAll.value = (ordersRes.data?.records || ordersRes.data || [])
    districtOrderPageNum.value = 1

    await nextTick()
    const statusData = (statusRes.data || []).map(d => ({ name: d.statusName || d.name, count: d.count || 0 }))
    const ratingData = (ratingRes.data || []).map(d => ({ name: (d.rating || d.score) + '星', count: d.count || 0 }))
    const monthlyData = (monthlyRes.data || []).map(d => ({ month: d.month, count: d.count || 0 }))

    initPieChart(districtStatusPieRef, statusData, 'name', 'count')
    initBarChart(districtRatingBarRef, ratingData, 'name', 'count', ['#f59e0b', '#fcd34d'])
    initLineChart(districtMonthlyTrendRef, monthlyData, '工单量', '#8b5cf6')
  } catch (e) {
    console.error('加载区域统计失败:', e)
  } finally {
    pageLoading.value = false
  }
}

async function loadDistrictOptions() {
  try {
    const res = await getStatisticsDistrictList()
    districtOptions.value = res.data || []
  } catch (e) {
    console.error('加载区域列表失败:', e)
  }
}

async function loadDistrictSummaryList() {
  try {
    const res = await getStatisticsDistrictList()
    districtSummaryList.value = res.data || []
  } catch (e) {
    console.error('加载区域概览列表失败:', e)
  }
}

function selectDistrictCard(d) {
  selectedDistrictId.value = d.id
  selectedDistrictName.value = d.name
  fetchDistrictData()
}

// ==================== 维度切换 ====================
function onDimensionChange() {
  disposeCharts()
  stats.value = {}
  deptOrderAll.value = []
  districtOrderAll.value = []
  if (dimension.value === 'global') {
    fetchGlobalData()
  } else if (dimension.value === 'dept') {
    initDeptMode()
  } else if (dimension.value === 'district') {
    initDistrictMode()
  }
}

function refreshCurrent() {
  if (dimension.value === 'dept') fetchDeptData()
  else if (dimension.value === 'district') fetchDistrictData()
}

async function initDeptMode() {
  const role = userStore.roleCode
  if (role === 'super_admin' || role === 'city_admin') {
    await loadDeptOptions()
    await loadDeptSummaryList()
    if (deptOptions.value.length > 0 && !selectedDeptId.value) {
      selectedDeptId.value = deptOptions.value[0].id
      selectedDeptName.value = deptOptions.value[0].name
    }
  } else {
    selectedDeptId.value = userStore.deptId
    selectedDeptName.value = userStore.deptName
  }
  await nextTick()
  fetchDeptData()
}

async function initDistrictMode() {
  const role = userStore.roleCode
  if (role === 'super_admin' || role === 'city_admin') {
    await loadDistrictOptions()
    await loadDistrictSummaryList()
    if (districtOptions.value.length > 0 && !selectedDistrictId.value) {
      selectedDistrictId.value = districtOptions.value[0].id
      selectedDistrictName.value = districtOptions.value[0].name
    }
  } else {
    selectedDistrictId.value = userStore.districtId
    selectedDistrictName.value = userStore.districtName
  }
  await nextTick()
  fetchDistrictData()
}

// ==================== 生命周期 ====================
onMounted(async () => {
  initDefaultDimension()
  if (dimension.value === 'global') {
    fetchGlobalData()
  } else if (dimension.value === 'dept') {
    await initDeptMode()
  } else if (dimension.value === 'district') {
    await initDistrictMode()
  }
})

onUnmounted(() => {
  disposeCharts()
})
</script>

<style lang="scss" scoped>
.app-container {
  padding: 16px;
}

// ==================== 页面头部 ====================
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.selected-name {
  font-size: 13px;
  color: #6b7280;
  white-space: nowrap;
}

// ==================== 统计卡片 ====================
.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 16px;
  border-radius: 10px;
  background: #fff;
  border-left: 4px solid #e5e7eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06), 0 1px 2px rgba(0, 0, 0, 0.04);
  transition: box-shadow 0.2s ease, transform 0.2s ease;
  cursor: default;
  height: 100%;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  }

  .stat-icon {
    width: 46px;
    height: 46px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    font-size: 22px;
  }

  .stat-info {
    flex: 1;
    min-width: 0;
  }

  .stat-value {
    font-size: 24px;
    font-weight: 700;
    line-height: 1.2;
    color: #111827;
    letter-spacing: -0.3px;
  }

  .stat-label {
    font-size: 13px;
    color: #6b7280;
    margin-top: 4px;
    font-weight: 500;
  }
}

// ==================== 图表卡片 ====================
.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  margin-bottom: 0;

  .chart-card-header {
    font-size: 15px;
    font-weight: 600;
    color: #1f2937;
    margin-bottom: 16px;
    padding-bottom: 10px;
    border-bottom: 1px solid #f3f4f6;
    display: flex;
    align-items: center;

    &::before {
      content: '';
      display: inline-block;
      width: 4px;
      height: 16px;
      background: #3b82f6;
      border-radius: 2px;
      margin-right: 8px;
    }
  }

  .chart-body {
    width: 100%;
    height: 280px;
  }
}

// ==================== 部门/区域概览卡片 ====================
.dept-summary-card {
  background: #f9fafb;
  border: 2px solid transparent;
  border-radius: 10px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #3b82f6;
    box-shadow: 0 2px 8px rgba(59, 130, 246, 0.15);
  }

  &.active {
    border-color: #3b82f6;
    background: #eff6ff;
  }

  .dept-card-name {
    font-size: 15px;
    font-weight: 600;
    color: #1f2937;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .dept-card-district {
    font-size: 12px;
    color: #9ca3af;
    margin-top: 2px;
  }

  .dept-card-num {
    font-size: 18px;
    font-weight: 700;
    color: #374151;
    text-align: center;

    &.blue { color: #3b82f6; }
    &.green { color: #10b981; }
    &.orange { color: #f59e0b; }
  }

  .dept-card-sub {
    font-size: 10px;
    color: #9ca3af;
    text-align: center;
    margin-top: 2px;
  }
}

// ==================== 响应式 ====================
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .stat-card {
    padding: 14px 12px;

    .stat-value {
      font-size: 22px;
    }
  }
}
</style>
