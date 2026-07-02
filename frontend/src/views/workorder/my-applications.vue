<template>
  <div class="gov-my-apps">
    <div class="page-header">
      <h2 class="page-title">我的办件</h2>
      <el-button type="primary" @click="$router.push('/workorder/create')">
        <el-icon><Plus /></el-icon>我要申请
      </el-button>
    </div>

    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待受理" value="待受理" />
            <el-option label="受理中" value="受理中" />
            <el-option label="审批中" value="审批中" />
            <el-option label="待办结" value="待办结" />
            <el-option label="已办结" value="已办结" />
            <el-option label="已驳回" value="已驳回" />
            <el-option label="已退回" value="已退回" />
            <el-option label="已完成" value="已完成" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList"><el-icon><Search /></el-icon>查询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table :data="list" border stripe v-loading="loading" class="fixed-table">
        <el-table-column prop="orderNo" label="申请编号" width="180" />
        <el-table-column prop="title" label="事项名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="deptName" label="受理部门" width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="当前状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openDetail(row)">查看详情</el-button>
            <el-button size="small" type="info" link @click="openRemark(row)">添加备注</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="fetchList" />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="办件详情" width="700px" destroy-on-close>
      <div v-loading="detailLoading">
        <div class="detail-status-header">
          <span class="detail-status-label">当前状态：</span>
          <el-tag :type="statusTagType(currentDetail.status)" size="large">{{ currentDetail.status }}</el-tag>
        </div>

        <!-- 进度 -->
        <div class="detail-section">
          <h4 class="detail-section-title">办理进度</h4>
          <div class="steps-vertical">
            <el-steps :active="detailCurrentStep" direction="vertical" finish-status="success">
              <el-step v-for="(s, idx) in detailSteps" :key="idx" :status="s.status">
                <template #title>
                  <span class="step-node-title">{{ s.title }}</span>
                  <el-tag v-if="s.tagType" :type="s.tagType" size="small" class="step-tag">{{ s.tagText }}</el-tag>
                </template>
                <template #description>
                  <div class="step-desc">
                    <template v-if="s.time">{{ s.time }}</template>
                    <template v-if="s.operator"><span class="step-operator">操作人：{{ s.operator }}</span></template>
                    <template v-if="s.opinion"><span class="step-opinion">{{ s.opinion }}</span></template>
                    <template v-if="s.pending"><span class="step-pending">待处理</span></template>
                  </div>
                </template>
              </el-step>
            </el-steps>
          </div>
        </div>

        <!-- 基本信息 -->
        <div class="detail-section">
          <h4 class="detail-section-title">基本信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="申请编号">{{ currentDetail.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="事项标题">{{ currentDetail.title }}</el-descriptions-item>
            <el-descriptions-item label="事项分类">{{ currentDetail.categoryName }}</el-descriptions-item>
            <el-descriptions-item label="紧急程度">
              <el-tag :type="currentDetail.urgency==='特急'?'danger':currentDetail.urgency==='紧急'?'warning':'info'" size="small">{{ currentDetail.urgency }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="办理区域">{{ currentDetail.districtName }}</el-descriptions-item>
            <el-descriptions-item label="受理部门">{{ currentDetail.deptName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="申请时间">{{ currentDetail.createTime }}</el-descriptions-item>
            <el-descriptions-item label="受理人">{{ currentDetail.assigneeName || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 评价 -->
        <div v-if="currentDetail.status === '已办结'" class="detail-section">
          <h4 class="detail-section-title">服务评价</h4>
          <el-button type="warning" @click="handleRateInDetail" :loading="rateLoading">
            <el-icon><Star /></el-icon>评价本次服务
          </el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="goDetail">查看完整详情</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Star } from '@element-plus/icons-vue'
import { getMyApplications, getWorkorderDetail, getProcessSteps, rateWorkorder, addRemark } from '@/api/index'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = ref({ page: 1, size: 20, status: '' })

// 详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const rateLoading = ref(false)
const currentDetail = ref({})
const detailProcessSteps = ref([])

const detailCurrentStep = computed(() => {
  const statusOrder = { '已办结': 4, '已驳回': 4, '待办结': 2, '审批中': 2, '受理中': 1, '待受理': 0, '已退回': 5, '已完成': 6 }
  return statusOrder[currentDetail.value.status] || 0
})

const detailSteps = computed(() => {
  const status = currentDetail.value.status
  
  // If we have actual process steps from API, use them to build the display
  if (detailProcessSteps.value.length > 0) {
    const apiSteps = detailProcessSteps.value
    const list = []
    
    // Always start with 提交申请 (step 0)
    const submitStep = apiSteps.find(s => s.stepOrder === 0 || s.stepName?.includes('提交'))
    list.push({
      title: submitStep?.stepName || '提交申请',
      tagType: 'success', tagText: '已完成', status: 'success',
      time: submitStep?.finishTime || submitStep?.createTime || currentDetail.value.createTime,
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
          time: acceptStep.finishTime || acceptStep.createTime || currentDetail.value.acceptTime, operator: acceptStep.operatorName })
      }
    } else if (status === '待受理') {
      list.push({ title: '窗口受理', tagType: '', tagText: '', status: 'wait', pending: true })
    } else {
      list.push({ title: '窗口受理', tagType: 'success', tagText: '已完成', status: 'success',
        time: currentDetail.value.acceptTime })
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
        time: currentDetail.value.approveTime })
    } else {
      list.push({ title: '部门审批', tagType: '', tagText: '', status: 'wait' })
    }
    
    // Find completion step
    const completeStep = apiSteps.find(s => s.stepOrder === 3 || s.stepName?.includes('办结'))
    if (completeStep) {
      list.push({ title: completeStep.stepName || '办结发证', tagType: 'success', tagText: '已完成', status: 'success',
        time: completeStep.finishTime || completeStep.createTime || currentDetail.value.completeTime, operator: completeStep.operatorName })
    } else if (status === '待办结') {
      list.push({ title: '办结发证', tagType: '', tagText: '', status: 'wait', pending: true })
    } else if (status === '已办结') {
      list.push({ title: '办结发证', tagType: 'success', tagText: '已完成', status: 'success',
        time: currentDetail.value.completeTime })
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
  if (currentDetail.value.createTime) list[0].time = currentDetail.value.createTime

  if (status === '已驳回') {
    list[1].tagType = 'danger'; list[1].tagText = '已驳回'; list[1].status = 'error'
    if (currentDetail.value.rejectReason) list[1].opinion = '驳回原因：' + currentDetail.value.rejectReason
  } else if (status === '待受理') {
    list[1].pending = true
  } else {
    list[1].tagType = 'success'; list[1].tagText = '已完成'; list[1].status = 'success'
    if (currentDetail.value.acceptTime) list[1].time = currentDetail.value.acceptTime
  }

  if (status === '受理中') { list[2].pending = true }
  else if (['待办结', '已办结'].includes(status)) {
    list[2].tagType = 'success'; list[2].tagText = '已完成'; list[2].status = 'success'
  }

  if (status === '待办结') { list[3].pending = true }
  else if (status === '已办结') {
    list[3].tagType = 'success'; list[3].tagText = '已完成'; list[3].status = 'success'
    if (currentDetail.value.completeTime) list[3].time = currentDetail.value.completeTime
  }

  return list
})

function statusTagType(status) {
  const m = { '待受理': 'warning', '受理中': 'primary', '审批中': 'primary', '待办结': 'warning', '已办结': 'success', '已驳回': 'danger', '已退回': 'warning', '已完成': 'success' }
  return m[status] || 'info'
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getMyApplications(query.value)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    const [dRes, sRes] = await Promise.all([
      getWorkorderDetail(row.id),
      getProcessSteps(row.id).catch(() => ({ data: [] }))
    ])
    currentDetail.value = dRes.data || {}
    detailProcessSteps.value = sRes.data || []
  } catch {
    try {
      const dRes = await getWorkorderDetail(row.id)
      currentDetail.value = dRes.data || {}
    } catch {}
  } finally {
    detailLoading.value = false
  }
}

function goDetail() {
  detailVisible.value = false
  router.push(`/workorder/${currentDetail.value.id}/detail`)
}

async function handleRateInDetail() {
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
  rateLoading.value = true
  try {
    await rateWorkorder({ orderId: currentDetail.value.id, rating, ratingComment: comment })
    ElMessage.success('评价提交成功，感谢您的反馈！')
    detailVisible.value = false
    fetchList()
  } catch {} finally { rateLoading.value = false }
}

async function openRemark(row) {
  try {
    const { value } = await ElMessageBox.prompt('请输入备注内容', '添加备注', {
      confirmButtonText: '保存',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请输入备注内容...'
    })
    if (value && value.trim()) {
      await addRemark({ orderId: row.id, remark: value })
      ElMessage.success('备注保存成功')
    }
  } catch {}
}

onMounted(fetchList)
</script>

<style scoped>
.gov-my-apps {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-shrink: 0;
}
.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e3a5f;
  margin: 0;
}
.search-bar {
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  flex-shrink: 0;
}
.table-container {
  flex: 1;
  overflow: auto;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  min-height: 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.fixed-table {
  height: 100%;
}
.pagination-bar {
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  display: flex;
  justify-content: flex-end;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

/* 详情弹窗 */
.detail-status-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.detail-status-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-right: 8px;
}
.detail-section {
  margin-bottom: 20px;
}
.detail-section-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e3a5f;
  margin: 0 0 10px;
  padding-bottom: 6px;
  border-bottom: 1px solid #e5e7eb;
}
.steps-vertical {
  padding: 4px 0;
}
.step-node-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}
.step-tag {
  margin-left: 8px;
}
.step-desc {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.6;
}
.step-operator {
  display: block;
  color: #606266;
}
.step-opinion {
  display: block;
  color: #606266;
  font-style: italic;
}
.step-pending {
  display: inline-block;
  color: #e6a23c;
  font-weight: 500;
}
</style>
