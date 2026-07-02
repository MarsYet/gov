<template>
  <div class="workorder-detail-page">
    <!-- 顶部蓝色横幅 - 简洁面包屑 -->
    <div class="detail-banner">
      <div class="banner-inner">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/portal' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>办件详情</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <!-- 主体内容 -->
    <div class="page-body">
      <div class="detail-wrap">
        <!-- 办件信息卡片 -->
        <div class="info-card" v-if="detail.title || detail.orderNo">
          <div class="info-header">
            <div class="info-title-row">
              <h1 class="info-title">{{ detail.title || '办件详情' }}</h1>
              <el-tag :type="statusTagType(detail.status)" size="large" effect="dark" class="status-tag">
                {{ detail.status }}
              </el-tag>
              <el-tag v-if="detail.urgency" :type="detail.urgency==='特急'?'danger':detail.urgency==='紧急'?'warning':''" size="default" effect="plain" class="urgency-tag">
                {{ detail.urgency }}
              </el-tag>
            </div>
            <div class="info-meta">
              <div class="meta-item" v-if="detail.orderNo">
                <el-icon><Document /></el-icon>
                <span class="meta-label">申请编号：</span>
                <span class="meta-value">{{ detail.orderNo }}</span>
              </div>
              <div class="meta-item" v-if="detail.createTime">
                <el-icon><Clock /></el-icon>
                <span class="meta-label">申请时间：</span>
                <span class="meta-value">{{ formatTime(detail.createTime) }}</span>
              </div>
              <div class="meta-item" v-if="detail.categoryName">
                <el-icon><FolderOpened /></el-icon>
                <span class="meta-label">事项分类：</span>
                <span class="meta-value">{{ detail.categoryName }}</span>
              </div>
              <div class="meta-item" v-if="detail.districtName">
                <el-icon><MapLocation /></el-icon>
                <span class="meta-label">办理区域：</span>
                <span class="meta-value">{{ detail.districtName }}</span>
              </div>
            </div>
          </div>
          <div class="info-progress" v-if="detail.status">
            <div class="progress-header">
              <span class="progress-label">办理进度</span>
              <span class="progress-pct">{{ getProgressPct(detail.status) }}%</span>
            </div>
            <div class="progress-track">
              <div class="progress-bar-fill" :style="{ width: getProgressWidth(detail.status) }"></div>
            </div>
          </div>
        </div>

        <div v-loading="loading">
          <!-- 办件进度 -->
          <div class="detail-card">
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">办理进度</span>
            </div>
            <div class="steps-vertical">
              <el-timeline>
                <el-timeline-item
                  v-for="(s, idx) in stepsList"
                  :key="idx"
                  :type="getTimelineType(s.status)"
                  :hollow="s.status === 'wait'"
                  :timestamp="formatTime(s.time)"
                  placement="top"
                  :class="'step-' + s.status"
                >
                  <div class="step-content">
                    <div class="step-header">
                      <span class="step-title">{{ s.title }}</span>
                      <el-tag v-if="s.tagType" :type="s.tagType" size="small" effect="plain">{{ s.tagText }}</el-tag>
                    </div>
                    <div class="step-detail" v-if="s.operator || s.opinion || s.pending">
                      <div v-if="s.operator" class="operator-row">
                        <div class="operator-badge">
                          <el-icon><User /></el-icon>
                          <span class="operator-label">操作人</span>
                          <span class="operator-name">{{ s.operator }}</span>
                        </div>
                      </div>
                      <div v-if="s.opinion" class="opinion-row">
                        <div class="opinion-box">
                          <el-icon><ChatDotSquare /></el-icon>
                          <span>{{ s.opinion }}</span>
                        </div>
                      </div>
                      <div v-if="s.pending" class="pending-row">
                        <div class="pending-badge">
                          <el-icon><Loading /></el-icon>
                          <span>待处理</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </div>
          </div>

          <!-- 基本信息 -->
          <div class="detail-card">
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">基本信息</span>
            </div>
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
              <el-descriptions-item label="申请时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="受理人">{{ detail.assigneeName || '-' }}</el-descriptions-item>
              <!-- 个人申请差异化信息 -->
              <template v-if="detail.targetAudience === '个人'">
                <el-descriptions-item label="身份证号">{{ detail.applicantIdCard || '-' }}</el-descriptions-item>
              </template>
              <!-- 企业申请差异化信息 -->
              <template v-if="detail.targetAudience === '企业' || detail.targetAudience === '法人'">
                <el-descriptions-item label="企业名称">{{ detail.companyName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="法人代表">{{ detail.legalPerson || '-' }}</el-descriptions-item>
                <el-descriptions-item label="营业执照号">{{ detail.businessLicense || '-' }}</el-descriptions-item>
                <el-descriptions-item label="经办人">{{ detail.contactName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="经办人身份证">{{ detail.applicantIdCard || '-' }}</el-descriptions-item>
              </template>
              <el-descriptions-item label="详细地址" :span="2">{{ detail.address || '-' }}</el-descriptions-item>
            </el-descriptions>
            <div v-if="detail.content" class="desc-block">
              <h4>申请内容</h4>
              <div class="desc-text">{{ detail.content }}</div>
            </div>
          </div>

          <!-- 事项信息 -->
          <div class="detail-card" v-if="serviceItem.itemName">
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">事项信息</span>
            </div>
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="事项名称">{{ serviceItem.itemName }}</el-descriptions-item>
              <el-descriptions-item label="事项编码">{{ serviceItem.itemCode || '-' }}</el-descriptions-item>
              <el-descriptions-item label="服务对象">
                <el-tag :type="serviceItem.targetAudience === '企业' ? 'danger' : 'primary'" size="small">{{ serviceItem.targetAudience || '个人' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="服务类型">
                <el-tag type="info" size="small">{{ serviceItem.serviceType || '-' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="办理时限">{{ serviceItem.processingTime || '-' }}</el-descriptions-item>
              <el-descriptions-item label="办理地点">{{ serviceItem.officeAddress || '-' }}</el-descriptions-item>
              <el-descriptions-item label="受理部门">{{ serviceItem.deptName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="咨询电话">{{ serviceItem.contactPhone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="事项详情" :span="2">
                <div class="item-desc-text">{{ serviceItem.itemDesc || '-' }}</div>
              </el-descriptions-item>
            </el-descriptions>
            
            <div v-if="serviceItem.applyConditions" class="desc-block">
              <h4>办理条件</h4>
              <div class="desc-text">{{ serviceItem.applyConditions }}</div>
            </div>
            
            <div v-if="requiredMaterials.length > 0" class="desc-block">
              <h4>所需材料</h4>
              <div class="materials-list">
                <div v-for="(m, i) in requiredMaterials" :key="i" class="material-item">
                  <span class="material-num">{{ i + 1 }}</span>
                  <span class="material-name">{{ m }}</span>
                </div>
              </div>
            </div>
            
            <div v-if="flowSteps.length > 0" class="desc-block">
              <h4>办理流程</h4>
              <div class="flow-steps">
                <div v-for="(s, i) in flowSteps" :key="i" class="flow-step">
                  <span class="flow-step-num">{{ i + 1 }}</span>
                  <span class="flow-step-name">{{ s }}</span>
                  <span v-if="i < flowSteps.length - 1" class="flow-arrow">→</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 快捷入口 -->
          <div class="detail-card">
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">快捷入口</span>
            </div>
            <div class="quick-entries">
              <div class="entry-item" @click="$router.push('/workorder/my-applications')">
                <div class="entry-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                  <el-icon :size="24"><Document /></el-icon>
                </div>
                <div class="entry-info">
                  <div class="entry-title">我的办件</div>
                  <div class="entry-desc">查看所有申请办件</div>
                </div>
              </div>
              <div class="entry-item" @click="$router.push('/convenience')">
                <div class="entry-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                  <el-icon :size="24"><FolderOpened /></el-icon>
                </div>
                <div class="entry-info">
                  <div class="entry-title">事项查询</div>
                  <div class="entry-desc">浏览政务服务事项</div>
                </div>
              </div>
              <div class="entry-item" @click="$router.push('/my-certificates')">
                <div class="entry-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                  <el-icon :size="24"><OfficeBuilding /></el-icon>
                </div>
                <div class="entry-info">
                  <div class="entry-title">我的证照</div>
                  <div class="entry-desc">查看已发放证照</div>
                </div>
              </div>
            </div>
          </div>

          <!-- 材料清单 -->
          <div class="detail-card" v-if="attachList.length > 0">
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">材料清单</span>
            </div>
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
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">操作</span>
            </div>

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

            <!-- 备注按钮（所有用户可见） -->
            <div class="action-row">
              <el-button type="info" @click="showRemarkDialog" :loading="actionLoading">
                <el-icon><ChatDotSquare /></el-icon>{{ detail.userRemark ? '修改备注' : '添加备注' }}
              </el-button>
            </div>
          </div>

          <!-- 备注信息卡片 -->
          <div class="detail-card" v-if="detail.userRemark">
            <div class="card-header">
              <span class="header-bar"></span>
              <span class="header-text">备注信息</span>
            </div>
            <div class="remark-content">
              <div class="remark-text">{{ detail.userRemark }}</div>
              <div class="remark-actions">
                <el-button type="primary" link size="small" @click="showRemarkDialog">
                  <el-icon><Edit /></el-icon>编辑备注
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 备注弹窗 -->
    <el-dialog v-model="remarkDialogVisible" title="添加备注" width="500px">
      <el-form :model="remarkForm" label-width="80px">
        <el-form-item label="备注内容" required>
          <el-input
            v-model="remarkForm.remark"
            type="textarea"
            :rows="6"
            placeholder="请输入备注内容..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="remarkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRemark" :loading="remarkLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Check, Close, Edit, CircleCheck, Star, Document, Download, Back,
  User, ChatDotSquare, Loading, Clock, FolderOpened, MapLocation, OfficeBuilding
} from '@element-plus/icons-vue'
import {
  getWorkorderDetail, getProcessSteps,
  acceptOrder, rejectOrder, approveOrder, completeWorkorder, rateWorkorder, returnWorkorder,
  getServiceItemDetail, addRemark
} from '@/api/index'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()
const id = computed(() => route.params.id)

const loading = ref(false)
const actionLoading = ref(false)
const detail = ref({})
const processSteps = ref([])
const serviceItem = ref({})

// 备注弹窗相关
const remarkDialogVisible = ref(false)
const remarkLoading = ref(false)
const remarkForm = reactive({
  remark: ''
})

const role = computed(() => userStore.roleCode)
const currentUserId = computed(() => userStore.userId)

const isAdmin = computed(() => ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'].includes(role.value))

const canAccept = computed(() => isAdmin.value && detail.value.status === '待受理')
const canApprove = computed(() => isAdmin.value && detail.value.status === '受理中')
const canComplete = computed(() => isAdmin.value && detail.value.status === '待办结')
const canReturn = computed(() => isAdmin.value && ['待受理', '受理中'].includes(detail.value.status))
const canRate = computed(() => detail.value.status === '已办结' && detail.value.submitterId === currentUserId.value)
const showActions = computed(() => canAccept.value || canApprove.value || canComplete.value || canReturn.value || canRate.value)
const completeButtonText = computed(() => detail.value.serviceType === '证件' ? '办结发证' : '办结')

// 事项相关计算属性
const requiredMaterials = computed(() => {
  if (!serviceItem.value.requiredMaterials) return []
  try {
    const parsed = typeof serviceItem.value.requiredMaterials === 'string'
      ? JSON.parse(serviceItem.value.requiredMaterials)
      : serviceItem.value.requiredMaterials
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

const flowSteps = computed(() => {
  if (!serviceItem.value.processingFlow) return []
  try {
    const parsed = typeof serviceItem.value.processingFlow === 'string'
      ? JSON.parse(serviceItem.value.processingFlow)
      : serviceItem.value.processingFlow
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

function formatTime(d) {
  if (!d) return ''
  return String(d).substring(0, 16).replace('T', ' ')
}

const attachList = computed(() => {
  try {
    const data = JSON.parse(detail.value.attachUrls || '[]')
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
  window.open(url, '_blank')
}

const stepsList = computed(() => {
  const status = detail.value.status

  if (processSteps.value.length > 0) {
    const apiSteps = processSteps.value
    const list = []

    const submitStep = apiSteps.find(s => s.stepOrder === 0 || s.stepName?.includes('提交'))
    list.push({
      title: submitStep?.stepName || '提交申请',
      tagType: 'success', tagText: '已完成', status: 'success',
      time: submitStep?.finishTime || submitStep?.createTime || detail.value.createTime,
      operator: submitStep?.operatorName
    })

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
  const m = { '待受理': 'warning', '受理中': 'primary', '审批中': 'primary', '待办结': 'warning', '已办结': 'success', '已办结发证': 'success', '已驳回': 'danger' }
  return m[status] || 'info'
}

function statusClass(status) {
  if (status === '已办结' || status === '已办结发证') return 'done'
  if (status === '已驳回') return 'rejected'
  if (status === '待受理') return 'pending'
  return 'processing'
}

function getProgressPct(status) {
  const map = { '待受理': 25, '已驳回': 25, '受理中': 50, '审批中': 50, '待办结': 75, '已办结': 100, '已办结发证': 100 }
  return map[status] || 0
}

function getProgressWidth(status) {
  const map = { '待受理': '25%', '已驳回': '25%', '受理中': '50%', '审批中': '50%', '待办结': '75%', '已办结': '100%', '已办结发证': '100%' }
  return map[status] || '0%'
}

const progressLabels = computed(() => {
  const status = detail.value.status
  const steps = [
    { label: '提交', done: true },
    { label: '受理', done: false, active: false },
    { label: '审批', done: false, active: false },
    { label: '办结', done: false, active: false }
  ]
  if (status === '待受理') { steps[1].active = true }
  else if (status === '受理中' || status === '审批中') { steps[1].done = true; steps[2].active = true }
  else if (status === '待办结') { steps[1].done = true; steps[2].done = true; steps[3].active = true }
  else if (status === '已办结' || status === '已办结发证') { steps[1].done = true; steps[2].done = true; steps[3].done = true }
  else if (status === '已驳回') { steps[1].done = false; steps[1].active = false }
  return steps
})

function getTimelineType(status) {
  const map = { 'success': 'success', 'error': 'danger', 'wait': 'info', 'process': 'primary' }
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
    
    // 加载关联的事项详情
    if (detail.value.itemId) {
      try {
        const itemRes = await getServiceItemDetail(detail.value.itemId)
        if (itemRes.data) {
          serviceItem.value = itemRes.data
        }
      } catch (e) {
        console.error('加载事项详情失败:', e)
      }
    }
  } catch (e) {
    console.error(e)
    try {
      const dRes = await getWorkorderDetail(id.value)
      detail.value = dRes.data || {}
    } catch {}
  } finally {
    loading.value = false
  }
}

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

// 备注功能
function showRemarkDialog() {
  remarkForm.remark = detail.value.userRemark || ''
  remarkDialogVisible.value = true
}

async function submitRemark() {
  if (!remarkForm.remark || !remarkForm.remark.trim()) {
    ElMessage.warning('请输入备注内容')
    return
  }
  remarkLoading.value = true
  try {
    await addRemark({ orderId: id.value, remark: remarkForm.remark })
    ElMessage.success('备注保存成功')
    remarkDialogVisible.value = false
    fetchDetail()
  } catch (e) {
    ElMessage.error('备注保存失败')
  } finally {
    remarkLoading.value = false
  }
}

onMounted(() => fetchDetail())
</script>

<style scoped>
.workorder-detail-page {
  background: #f5f7fa;
  min-height: 100vh;
}

/* ========== 顶部蓝色横幅 ========== */
.detail-banner {
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 100%);
  padding: 16px 0;
}
.detail-banner .banner-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}
.detail-banner :deep(.el-breadcrumb__inner),
.detail-banner :deep(.el-breadcrumb__separator),
.detail-banner :deep(.el-breadcrumb__inner a) {
  color: rgba(255, 255, 255, 0.85) !important;
  font-size: 13px;
}

/* ========== 办件信息卡片 ========== */
.info-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 28px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}
.info-header {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.info-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.info-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  flex: 1;
  min-width: 0;
}
.status-tag {
  padding: 6px 20px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 4px;
  letter-spacing: 1px;
  flex-shrink: 0;
}
.urgency-tag {
  padding: 4px 12px;
  font-size: 13px;
  font-weight: 500;
  border-radius: 4px;
  flex-shrink: 0;
}
.info-meta {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
}
.meta-item .el-icon {
  font-size: 15px;
  color: #1a56db;
}
.meta-label {
  color: #999;
}
.meta-value {
  color: #333;
  font-weight: 500;
}
.info-progress {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}
.progress-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.progress-label {
  font-size: 13px;
  color: #999;
}
.progress-pct {
  font-size: 18px;
  font-weight: 700;
  color: #1a56db;
}
.progress-track {
  width: 100%;
  height: 8px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}
.progress-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #1a56db 0%, #52c41a 100%);
  border-radius: 4px;
  transition: width 0.4s ease;
}

/* ========== 主体 ========== */
.page-body {
  padding: 16px 0 40px;
}
.detail-wrap {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

/* ========== 内容卡片 ========== */
.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 28px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f0f0;
}
.header-bar {
  width: 3px;
  height: 16px;
  background: #1a56db;
  border-radius: 2px;
}
.header-text {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

/* ========== 时间线 - 政务流程风格 ========== */
.steps-vertical {
  padding: 8px 0 0;
}

:deep(.el-timeline) {
  padding-left: 0;
  margin: 0;
}

:deep(.el-timeline-item) {
  position: relative;
  display: block;
}

:deep(.el-timeline-item:last-child) {
  padding-bottom: 0;
}

/* 隐藏默认连线和圆点，完全自定义 */
:deep(.el-timeline-item__tail) {
  display: none !important;
}
:deep(.el-timeline-item__node) {
  display: none !important;
}

/* 内容区 - 留出左侧空间给圆点和连线 */
:deep(.el-timeline-item__wrapper) {
  padding: 0 0 28px 36px !important;
  position: relative;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 12px;
  color: #999;
  margin-top: 0;
  margin-bottom: 6px;
  line-height: 1;
  display: block;
}

/* 步骤内容 */
.step-content {
  position: relative;
  padding: 2px 0;
}

/* 圆点 - 用 wrapper 的 ::before */
:deep(.el-timeline-item__wrapper::before) {
  content: '';
  position: absolute;
  left: 3px;
  top: 4px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 3px solid #d9d9d9;
  background: #fff;
  box-sizing: border-box;
  z-index: 2;
}

/*
 * 连线 - 用 wrapper 的 ::after
 * 圆点中心: top 4 + (14/2) = 11px
 * wrapper padding-bottom: 28px
 * 连线从当前圆点中心延伸到下一个圆点中心
 * 下一个圆点中心 = 当前 wrapper 底部 + 11px = bottom: -(28px - 11px) = -17px
 */
:deep(.el-timeline-item__wrapper::after) {
  content: '';
  position: absolute;
  left: 9px;
  top: 11px;
  bottom: -17px;
  width: 2px;
  background: #e0e0e0;
  z-index: 0;
}

/* 最后一个节点不画线 */
:deep(.el-timeline-item:last-child .el-timeline-item__wrapper::after) {
  display: none !important;
}

/* 已完成节点 - 实心绿点 + 绿色连线 */
:deep(.step-success .el-timeline-item__wrapper::before) {
  border-color: #52c41a !important;
  background: #52c41a !important;
}
:deep(.step-success .el-timeline-item__wrapper::after) {
  background: #95de64 !important;
}

/* 已驳回节点 - 实心红点 + 红色连线 */
:deep(.step-error .el-timeline-item__wrapper::before) {
  border-color: #ff4d4f !important;
  background: #ff4d4f !important;
}
:deep(.step-error .el-timeline-item__wrapper::after) {
  background: #ffccc7 !important;
}

/* 进行中节点 - 蓝色实心点 */
:deep(.step-process .el-timeline-item__wrapper::before) {
  border-color: #1a56db !important;
  background: #1a56db !important;
}

/* 待处理节点 - 蓝色空心点 */
:deep(.step-wait .el-timeline-item__wrapper::before) {
  border-color: #1a56db !important;
  background: #fff !important;
}

.step-header {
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
.step-detail {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 4px;
}

/* 操作人徽章 */
.operator-row {
  display: flex;
  align-items: center;
}
.operator-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  background: linear-gradient(135deg, #f0f5ff 0%, #e6f0ff 100%);
  border-radius: 16px;
  border: 1px solid #d4e4ff;
  font-size: 13px;
}
.operator-badge .el-icon {
  font-size: 14px;
  color: #1a56db;
}
.operator-label {
  color: #666;
  font-weight: 400;
}
.operator-name {
  color: #1a56db;
  font-weight: 600;
}

/* 意见框 - 显示在操作人下方 */
.opinion-row {
  display: flex;
  align-items: flex-start;
}
.opinion-box {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 13px;
  color: #555;
  padding: 8px 12px;
  background: #f0f5ff;
  border-radius: 4px;
  border-left: 3px solid #1a56db;
  line-height: 1.5;
}
.opinion-box .el-icon {
  font-size: 14px;
  color: #1a56db;
  flex-shrink: 0;
  margin-top: 2px;
}

/* 待处理徽章 */
.pending-row {
  display: flex;
  align-items: center;
}
.pending-badge {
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
.pending-badge .el-icon {
  font-size: 14px;
  animation: rotate 1.5s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* ========== 描述列表 ========== */
:deep(.el-descriptions) {
  border-radius: 8px;
  overflow: hidden;
}
:deep(.el-descriptions__label) {
  font-weight: 600;
  color: #555;
  background: #fafafa;
  width: 120px;
}
:deep(.el-descriptions__content) {
  color: #333;
  font-weight: 500;
}

.desc-block {
  margin-top: 20px;
  padding: 16px 20px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
}
.desc-block h4 {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 10px;
  padding-left: 10px;
  border-left: 3px solid #1a56db;
}
.desc-text {
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 6px;
  padding: 14px 18px;
  color: #444;
  line-height: 1.8;
  white-space: pre-wrap;
  font-size: 14px;
}

/* ========== 材料清单 ========== */
.attach-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
}
.attach-item {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  transition: all 0.2s;
}
.attach-item:hover {
  border-color: #1a56db;
  box-shadow: 0 2px 8px rgba(26, 86, 219, 0.12);
  transform: translateY(-2px);
}
.attach-file-icon {
  width: 120px;
  height: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #1a56db;
  background: #f0f5ff;
  gap: 8px;
}
.attach-file-name {
  font-size: 11px;
  color: #666;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}
.attach-actions {
  padding: 6px;
  background: #fafafa;
  border-top: 1px solid #f0f0f0;
  text-align: center;
}
.attach-actions .el-button {
  font-size: 12px;
  font-weight: 600;
}

/* ========== 操作区 ========== */
.action-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  padding: 4px 0;
}
.action-row .el-button {
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 6px;
}

/* ========== 事项信息板块 ========== */
.item-desc-text {
  line-height: 1.6;
  color: #444;
  white-space: pre-wrap;
}

.materials-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.material-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: #fff;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
  font-size: 14px;
  color: #333;
}

.material-num {
  width: 22px;
  height: 22px;
  background: #1a56db;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.material-name {
  flex: 1;
}

.flow-steps {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.flow-step {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: #fff;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
  font-size: 14px;
  color: #333;
}

.flow-step-num {
  width: 22px;
  height: 22px;
  background: #1a56db;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.flow-step-name {
  font-weight: 500;
}

.flow-arrow {
  color: #999;
  font-size: 16px;
  font-weight: 600;
}

/* ========== 快捷入口板块 ========== */
.quick-entries {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.entry-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 18px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;
}

.entry-item:hover {
  background: #fff;
  border-color: #1a56db;
  box-shadow: 0 2px 8px rgba(26, 86, 219, 0.12);
  transform: translateY(-2px);
}

.entry-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.entry-info {
  flex: 1;
  min-width: 0;
}

.entry-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 4px;
}

.entry-desc {
  font-size: 12px;
  color: #999;
  line-height: 1.4;
}

/* ========== 备注信息 ========== */
.remark-content {
  padding: 16px 20px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
}

.remark-text {
  color: #333;
  font-size: 14px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  margin-bottom: 12px;
}

.remark-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid #e8e8e8;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .detail-wrap {
    padding: 0 12px;
  }
  .detail-card {
    padding: 16px 20px;
  }
  .banner-title {
    font-size: 18px;
  }
  .banner-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .banner-right {
    margin-left: 0;
  }
  .meta-strip {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 14px 16px;
  }
  .meta-item {
    padding: 0;
  }
  .meta-divider {
    display: none;
  }
  .attach-grid {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  }
  .quick-entries {
    grid-template-columns: 1fr;
  }
  .flow-steps {
    flex-direction: column;
    align-items: flex-start;
  }
  .flow-arrow {
    transform: rotate(90deg);
    margin: 4px 0;
  }
}
</style>
