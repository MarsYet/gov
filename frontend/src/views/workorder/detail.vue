<template>
  <div class="workorder-detail-page">
    <!-- 顶部横幅 -->
    <div class="detail-banner">
      <div class="banner-inner">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/portal' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>办件详情</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <!-- 标题信息卡 -->
    <div class="page-body">
      <div class="detail-wrap">
        <div class="detail-header-card" v-if="detail.title || detail.orderNo">
          <div class="header-top">
            <h1 class="header-title">{{ detail.title || '办件详情' }}</h1>
            <el-tag :type="statusTagType(detail.status)" size="large" effect="dark" class="header-status">
              {{ detail.status }}
            </el-tag>
          </div>
          <div class="header-meta">
            <span class="meta-item"><el-icon><Document /></el-icon> 申请编号：{{ detail.orderNo || '-' }}</span>
            <span class="meta-item"><el-icon><Clock /></el-icon> 申请时间：{{ detail.createTime || '-' }}</span>
            <span class="meta-item" v-if="detail.categoryName"><el-icon><FolderOpened /></el-icon> {{ detail.categoryName }}</span>
            <span class="meta-item" v-if="detail.districtName"><el-icon><MapLocation /></el-icon> {{ detail.districtName }}</span>
          </div>
        </div>

        <div v-loading="loading">
      <!-- 办件进度 -->
      <div class="detail-card">
        <div class="detail-title">
          <el-icon><Clock /></el-icon>
          <span>办理进度</span>
        </div>
        <div class="steps-vertical">
          <el-timeline>
            <el-timeline-item
              v-for="(s, idx) in stepsList"
              :key="idx"
              :type="getTimelineType(s.status)"
              :hollow="s.status === 'wait'"
              :timestamp="s.time || ''"
              placement="top"
            >
              <div class="timeline-content">
                <div class="timeline-header">
                  <span class="step-title">{{ s.title }}</span>
                  <el-tag v-if="s.tagType" :type="s.tagType" size="small" effect="plain">{{ s.tagText }}</el-tag>
                </div>
                <div class="timeline-body" v-if="s.operator || s.opinion || s.pending">
                  <div v-if="s.operator" class="step-info">
                    <el-icon><User /></el-icon>
                    <span>操作人：{{ s.operator }}</span>
                  </div>
                  <div v-if="s.opinion" class="step-opinion">
                    <el-icon><ChatDotSquare /></el-icon>
                    <span>{{ s.opinion }}</span>
                  </div>
                  <div v-if="s.pending" class="step-pending">
                    <el-icon><Loading /></el-icon>
                    <span>待处理</span>
                  </div>
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>

      <!-- 基本信息 -->
      <div class="detail-card">
        <div class="detail-title">基本信息</div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="申请编号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="事项标题">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="事项分类">{{ detail.categoryName }}</el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="detail.urgency==='特急'?'danger':detail.urgency==='紧急'?'warning':'info'" size="small">{{ detail.urgency }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="办理区域">{{ detail.districtName }}</el-descriptions-item>
          <el-descriptions-item label="受理部门">{{ detail.deptName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ detail.contactName || detail.applicantName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detail.contactPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="受理人">{{ detail.assigneeName || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="detail.content" class="desc-block">
          <h4>申请内容</h4>
          <div class="desc-text">{{ detail.content }}</div>
        </div>
      </div>

      <!-- 材料清单 -->
      <div class="detail-card" v-if="attachList.length > 0">
        <div class="detail-title">材料清单</div>
        <div class="attach-grid">
          <div v-for="(file, idx) in attachList" :key="idx" class="attach-item">
            <el-image v-if="isImage(file.url || file)" :src="file.url || file" :preview-src-list="imageList" :initial-index="idx"
              style="width:100px;height:100px;border-radius:6px" fit="cover" />
            <div v-else class="attach-file-icon">
              <el-icon :size="36"><Document /></el-icon>
              <span class="attach-file-name">{{ file.name || getFileName(file.url || file) }}</span>
            </div>
            <div class="attach-actions">
              <el-button link type="primary" size="small" @click="downloadFile(file.url || file)">
                <el-icon><Download /></el-icon>下载
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作区 -->
      <div class="detail-card" v-if="showActions">
        <div class="detail-title">操作</div>

        <!-- 管理员：受理 / 驳回（待受理） -->
        <div v-if="canAccept" class="action-row">
          <el-button type="primary" @click="doAccept" :loading="actionLoading">
            <el-icon><Check /></el-icon>受理
          </el-button>
          <el-button type="danger" @click="doReject" :loading="actionLoading">
            <el-icon><Close /></el-icon>驳回
          </el-button>
        </div>

        <!-- 管理员：审批（受理中） -->
        <div v-if="canApprove" class="action-row">
          <el-button type="primary" @click="doApprove" :loading="actionLoading">
            <el-icon><Edit /></el-icon>审批
          </el-button>
        </div>

        <!-- 管理员：办结（待办结） -->
        <div v-if="canComplete" class="action-row">
          <el-button type="success" @click="doComplete" :loading="actionLoading">
            <el-icon><CircleCheck /></el-icon>{{ completeButtonText }}
          </el-button>
        </div>

        <!-- 管理员：退回（待受理或受理中） -->
        <div v-if="canReturn" class="action-row">
          <el-button type="warning" @click="doReturn" :loading="actionLoading">
            <el-icon><Back /></el-icon>退回
          </el-button>
        </div>

        <!-- 市民：评价（已办结） -->
        <div v-if="canRate" class="action-row">
          <el-button type="warning" @click="doRate" :loading="actionLoading">
            <el-icon><Star /></el-icon>评价
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, Close, Edit, CircleCheck, Star, Document, Download, Back, User, ChatDotSquare, Loading, Clock } from '@element-plus/icons-vue'
import {
  getWorkorderDetail, getProcessSteps,
  acceptOrder, rejectOrder, approveOrder, completeWorkorder, rateWorkorder, returnWorkorder
} from '@/api/index'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()
const id = computed(() => route.params.id)

const loading = ref(false)
const actionLoading = ref(false)
const detail = ref({})
const processSteps = ref([])

const role = computed(() => userStore.roleCode)
const currentUserId = computed(() => userStore.userId)

// 判断当前用户是否为管理员
const isAdmin = computed(() => ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'].includes(role.value))

// 权限判断
const canAccept = computed(() => isAdmin.value && detail.value.status === '待受理')
const canApprove = computed(() => isAdmin.value && detail.value.status === '受理中')
const canComplete = computed(() => isAdmin.value && detail.value.status === '待办结')
const canReturn = computed(() => isAdmin.value && ['待受理', '受理中'].includes(detail.value.status))
const canRate = computed(() => detail.value.status === '已办结' && detail.value.submitterId === currentUserId.value)
const showActions = computed(() => canAccept.value || canApprove.value || canComplete.value || canReturn.value || canRate.value)
const completeButtonText = computed(() => detail.value.serviceType === '证件' ? '办结发证' : '办结')

const attachList = computed(() => {
  try {
    const data = JSON.parse(detail.value.attachUrls || '[]')
    // 支持两种格式：字符串数组或对象数组 {url, name}
    return data.map(item => {
      if (typeof item === 'string') {
        return { url: item, name: getFileName(item) }
      }
      return item
    })
  } catch { return [] }
})

const imageList = computed(() => {
  return attachList.value.filter(f => isImage(f.url)).map(f => f.url)
})

function isImage(url) {
  return /\.(jpg|jpeg|png|gif|webp)(\?|$)/i.test(url)
}

function getFileName(url) {
  const parts = url.split('/')
  return parts[parts.length - 1] || '文件'
}

function downloadFile(url) {
  if (!url) return
  // 直接打开 OSS 链接进行下载
  window.open(url, '_blank')
}

// 从 API 获取的流程步骤转换为展示数据
const currentStep = computed(() => {
  if (!processSteps.value.length) return 0
  const statusOrder = { '已办结': 4, '已驳回': 4, '待办结': 2, '审批中': 2, '受理中': 1, '待受理': 0, '已退回': 5, '已完成': 6 }
  return statusOrder[detail.value.status] || 0
})

const stepsList = computed(() => {
  const status = detail.value.status
  
  // If we have actual process steps from API, use them to build the display
  if (processSteps.value.length > 0) {
    const apiSteps = processSteps.value
    const list = []
    
    // Always start with 提交申请 (step 0)
    const submitStep = apiSteps.find(s => s.stepOrder === 0 || s.stepName?.includes('提交'))
    list.push({
      title: submitStep?.stepName || '提交申请',
      tagType: 'success', tagText: '已完成', status: 'success',
      time: submitStep?.finishTime || submitStep?.createTime || detail.value.createTime,
      operator: submitStep?.operatorName
    })
    
    // Find acceptance step
    const acceptStep = apiSteps.find(s => s.stepOrder === 1 || s.stepName?.includes('受理'))
    if (acceptStep) {
      if (acceptStep.status === '已驳回') {
        list.push({ title: acceptStep.stepName || '窗口受理', tagType: 'danger', tagText: '已驳回', status: 'error',
          time: acceptStep.finishTime || acceptStep.createTime, operator: acceptStep.operatorName,
          opinion: acceptStep.opinion ? '驳回原因：' + acceptStep.opinion : '' })
      } else {
        list.push({ title: acceptStep.stepName || '窗口受理', tagType: 'success', tagText: '已完成', status: 'success',
          time: acceptStep.finishTime || acceptStep.createTime || detail.value.acceptTime, operator: acceptStep.operatorName })
      }
    } else if (status === '待受理') {
      list.push({ title: '窗口受理', tagType: '', tagText: '', status: 'wait', pending: true })
    } else {
      list.push({ title: '窗口受理', tagType: 'success', tagText: '已完成', status: 'success',
        time: detail.value.acceptTime })
    }
    
    // Find approval step
    const approveStep = apiSteps.find(s => s.stepOrder === 2 || s.stepName?.includes('审批'))
    if (approveStep) {
      list.push({ title: approveStep.stepName || '部门审批', tagType: 'success', tagText: '已完成', status: 'success',
        time: approveStep.finishTime || approveStep.createTime, operator: approveStep.operatorName,
        opinion: approveStep.opinion ? '审批意见：' + approveStep.opinion : '' })
    } else if (status === '受理中') {
      list.push({ title: '部门审批', tagType: '', tagText: '', status: 'wait', pending: true })
    } else if (['待办结', '已办结'].includes(status)) {
      list.push({ title: '部门审批', tagType: 'success', tagText: '已完成', status: 'success',
        time: detail.value.approveTime })
    } else {
      list.push({ title: '部门审批', tagType: '', tagText: '', status: 'wait' })
    }
    
    // Find completion step
    const completeStep = apiSteps.find(s => s.stepOrder === 3 || s.stepName?.includes('办结'))
    if (completeStep) {
      list.push({ title: completeStep.stepName || '办结发证', tagType: 'success', tagText: '已完成', status: 'success',
        time: completeStep.finishTime || completeStep.createTime || detail.value.completeTime, operator: completeStep.operatorName })
    } else if (status === '待办结') {
      list.push({ title: '办结发证', tagType: '', tagText: '', status: 'wait', pending: true })
    } else if (status === '已办结') {
      list.push({ title: '办结发证', tagType: 'success', tagText: '已完成', status: 'success',
        time: detail.value.completeTime })
    } else {
      list.push({ title: '办结发证', tagType: '', tagText: '', status: 'wait' })
    }
    
    // Add any extra steps from API (for items with more than 4 steps)
    apiSteps.forEach(s => {
      if (s.stepOrder >= 4 || (s.stepOrder !== 0 && s.stepOrder !== 1 && s.stepOrder !== 2 && s.stepOrder !== 3 && !s.stepName?.includes('提交') && !s.stepName?.includes('受理') && !s.stepName?.includes('审批') && !s.stepName?.includes('办结'))) {
        list.splice(list.length - 1, 0, {
          title: s.stepName,
          tagType: s.status === '已完成' || s.finishTime ? 'success' : '',
          tagText: s.status === '已完成' || s.finishTime ? '已完成' : '',
          status: s.finishTime ? 'success' : 'wait',
          time: s.finishTime || s.createTime,
          operator: s.operatorName,
          opinion: s.opinion
        })
      }
    })
    
    return list
  }
  
  // Fallback: default 4-step flow based on status
  const list = [
    { title: '提交申请', tagType: 'success', tagText: '已完成', status: 'success' },
    { title: '窗口受理', tagType: '', tagText: '', status: 'wait' },
    { title: '部门审批', tagType: '', tagText: '', status: 'wait' },
    { title: '办结发证', tagType: '', tagText: '', status: 'wait' }
  ]
  if (detail.value.createTime) list[0].time = detail.value.createTime

  if (status === '已驳回') {
    list[1].tagType = 'danger'; list[1].tagText = '已驳回'; list[1].status = 'error'
    if (detail.value.rejectReason) list[1].opinion = '驳回原因：' + detail.value.rejectReason
  } else if (status === '待受理') {
    list[1].pending = true
  } else {
    list[1].tagType = 'success'; list[1].tagText = '已完成'; list[1].status = 'success'
    if (detail.value.acceptTime) list[1].time = detail.value.acceptTime
  }

  if (status === '受理中') { list[2].pending = true }
  else if (['待办结', '已办结'].includes(status)) {
    list[2].tagType = 'success'; list[2].tagText = '已完成'; list[2].status = 'success'
  }

  if (status === '待办结') { list[3].pending = true }
  else if (status === '已办结') {
    list[3].tagType = 'success'; list[3].tagText = '已完成'; list[3].status = 'success'
    if (detail.value.completeTime) list[3].time = detail.value.completeTime
  }

  return list
})

function statusTagType(status) {
  const m = { '待受理': 'warning', '受理中': 'primary', '审批中': 'primary', '待办结': 'warning', '已办结': 'success', '已驳回': 'danger' }
  return m[status] || 'info'
}

function getTimelineType(status) {
  const map = {
    'success': 'success',
    'error': 'danger',
    'wait': 'info',
    'process': 'primary'
  }
  return map[status] || 'info'
}

async function fetchDetail() {
  loading.value = true
  try {
    const [dRes, sRes] = await Promise.all([
      getWorkorderDetail(id.value),
      getProcessSteps(id.value).catch(() => ({ data: [] }))
    ])
    detail.value = dRes.data || {}
    processSteps.value = sRes.data || []
  } catch (e) {
    console.error(e)
    // 如果 steps API 不存在，用 detail 数据直接展示
    try {
      const dRes = await getWorkorderDetail(id.value)
      detail.value = dRes.data || {}
    } catch {}
  } finally {
    loading.value = false
  }
}

// 受理
async function doAccept() {
  try {
    await ElMessageBox.confirm('确认受理该办件？', '受理确认', { type: 'info' })
  } catch { return }
  actionLoading.value = true
  try {
    await acceptOrder(id.value)
    ElMessage.success('已受理')
    fetchDetail()
  } catch {} finally { actionLoading.value = false }
}

// 驳回
async function doReject() {
  let reason = ''
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回办件', {
      confirmButtonText: '确定驳回',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请填写驳回原因...',
      inputValidator: (val) => { if (!val || !val.trim()) return '请输入驳回原因'; return true }
    })
    reason = value
  } catch { return }
  actionLoading.value = true
  try {
    await rejectOrder(id.value, reason)
    ElMessage.success('已驳回')
    fetchDetail()
  } catch {} finally { actionLoading.value = false }
}

// 审批
async function doApprove() {
  let opinion = ''
  try {
    const { value } = await ElMessageBox.prompt('请输入审批意见', '部门审批', {
      confirmButtonText: '确认审批',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请填写审批意见...'
    })
    opinion = value || ''
  } catch { return }
  actionLoading.value = true
  try {
    await approveOrder(id.value, { opinion })
    ElMessage.success('审批完成')
    fetchDetail()
  } catch {} finally { actionLoading.value = false }
}

// 办结
async function doComplete() {
  const isCert = detail.value.serviceType === '证件'
  const action = isCert ? '办结并发放证照' : '办结'
  try {
    await ElMessageBox.confirm(`确认${action}？`, '办结确认', { type: 'warning' })
  } catch { return }
  actionLoading.value = true
  try {
    await completeWorkorder({ orderId: id.value, result: isCert ? '已办结发证' : '已办结' })
    ElMessage.success(isCert ? '已办结发证' : '已办结')
    fetchDetail()
  } catch {} finally { actionLoading.value = false }
}

// 退回
async function doReturn() {
  let reason = ''
  try {
    const { value } = await ElMessageBox.prompt('请输入退回原因', '退回办件', {
      confirmButtonText: '确定退回',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请填写退回原因...',
      inputValidator: (val) => { if (!val || !val.trim()) return '请输入退回原因'; return true }
    })
    reason = value
  } catch { return }
  actionLoading.value = true
  try {
    await returnWorkorder(id.value, { reason })
    ElMessage.success('已退回')
    fetchDetail()
  } catch {} finally { actionLoading.value = false }
}

// 评价
async function doRate() {
  let rating = 0
  try {
    const { value } = await ElMessageBox.prompt('请输入评分（1-5星）', '服务评分', {
      confirmButtonText: '下一步',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入 1-5 的数字',
      inputValidator: (val) => {
        const n = Number(val)
        if (!val || isNaN(n) || n < 1 || n > 5 || !Number.isInteger(n)) return '请输入 1-5 的整数'
        return true
      }
    })
    rating = Number(value)
  } catch { return }
  let comment = ''
  try {
    const { value: c } = await ElMessageBox.prompt('请输入您的评价意见（可选）', '服务评价', {
      confirmButtonText: '提交评价',
      cancelButtonText: '跳过',
      inputType: 'textarea',
      inputPlaceholder: '请输入您的评价意见...'
    })
    comment = c || ''
  } catch { /* 跳过评价意见 */ }
  actionLoading.value = true
  try {
    await rateWorkorder({ orderId: id.value, rating, ratingComment: comment })
    ElMessage.success('评价提交成功，感谢您的反馈！')
    fetchDetail()
  } catch {} finally { actionLoading.value = false }
}

onMounted(() => fetchDetail())
</script>

<style scoped>
.gov-detail {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

/* 面包屑导航 */
.breadcrumb-bar {
  padding: 16px 0;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  margin-bottom: 20px;
}

:deep(.el-breadcrumb__inner) {
  font-size: 14px;
  color: #666;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #1890ff;
  font-weight: 500;
}

/* 页面标题区 - 政务系统风格 */
.page-title-section {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 8px;
  padding: 28px 32px;
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.2);
}

.title-main {
  flex: 1;
}

.main-title {
  font-size: 22px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 12px 0;
  letter-spacing: 0.5px;
}

.title-meta {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
}

.meta-item .el-icon {
  font-size: 14px;
}

.title-status {
  flex-shrink: 0;
}

.status-badge {
  padding: 8px 20px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 4px;
  letter-spacing: 1px;
}

.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 28px;
  margin-bottom: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  border: 1px solid #e8e8e8;
}

.detail-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-title .el-icon {
  color: #1890ff;
  font-size: 18px;
}

/* 时间线样式 - 政务流程风格 */
.steps-vertical {
  padding: 10px 0;
}

:deep(.el-timeline) {
  padding-left: 0;
}

:deep(.el-timeline-item) {
  padding-bottom: 20px;
}

:deep(.el-timeline-item__wrapper) {
  padding-left: 20px;
}

:deep(.el-timeline-item__tail) {
  left: 6px;
  border-left: 2px solid #d9d9d9;
}

:deep(.el-timeline-item__node) {
  left: 0;
  width: 14px;
  height: 14px;
  border: 2px solid;
}

:deep(.el-timeline-item__node--normal) {
  border-color: #1890ff;
  background: #fff;
}

:deep(.el-timeline-item__node--success) {
  border-color: #52c41a;
  background: #52c41a;
}

:deep(.el-timeline-item__node--danger) {
  border-color: #ff4d4f;
  background: #ff4d4f;
}

:deep(.el-timeline-item__node--info) {
  border-color: #d9d9d9;
  background: #fff;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.timeline-content {
  padding: 4px 0;
}

.timeline-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.step-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
}

.timeline-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-left: 2px;
}

.step-info {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
}

.step-info .el-icon {
  font-size: 14px;
  color: #1890ff;
}

.step-opinion {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 13px;
  color: #666;
  padding: 8px 12px;
  background: #f6f8fa;
  border-radius: 4px;
  border-left: 3px solid #1890ff;
}

.step-opinion .el-icon {
  font-size: 14px;
  color: #1890ff;
  flex-shrink: 0;
  margin-top: 1px;
}

.step-pending {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #fa8c16;
  font-weight: 500;
  padding: 4px 12px;
  background: #fff7e6;
  border-radius: 4px;
  border: 1px solid #ffd591;
}

.step-pending .el-icon {
  font-size: 14px;
  animation: rotate 1.5s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

:deep(.el-descriptions) {
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
  color: #5a6c7d;
  background: #f8f9fa;
  width: 140px;
}

:deep(.el-descriptions__content) {
  color: #2c3e50;
  font-weight: 500;
}

.desc-block {
  margin-top: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 1px solid #e9ecef;
}

.desc-block h4 {
  font-size: 15px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.desc-block h4::before {
  content: '📝';
  font-size: 18px;
}

.desc-text {
  background: #fff;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 16px 20px;
  color: #495057;
  line-height: 1.8;
  white-space: pre-wrap;
  font-size: 14px;
}

.attach-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
}

.attach-item {
  border: 2px solid #e9ecef;
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  transition: all 0.3s;
  position: relative;
}

.attach-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
  transform: translateY(-4px);
}

.attach-file-icon {
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #667eea;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 100%);
  gap: 8px;
}

.attach-file-name {
  font-size: 11px;
  color: #5a6c7d;
  margin-top: 4px;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}

.attach-actions {
  padding: 8px;
  background: #f8f9fa;
  border-top: 1px solid #e9ecef;
  text-align: center;
}

.attach-actions .el-button {
  font-size: 12px;
  font-weight: 600;
}

.action-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  padding: 8px 0;
}

.action-row .el-button {
  padding: 12px 28px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
}

.action-row .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

@media (max-width: 768px) {
  .gov-detail {
    padding: 0 12px;
  }
  
  .page-header {
    padding: 20px;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .detail-card {
    padding: 20px;
  }
  
  .attach-grid {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  }
  
  .action-row .el-button {
    padding: 10px 20px;
    font-size: 14px;
  }
}
</style>
