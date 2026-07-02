<template>
  <div class="list-page">
    <div class="search-bar">
      <span style="font-size: 16px; font-weight: 600;">投诉/建议/举报管理</span>
    </div>
    <div class="filter-bar">
      <el-select v-model="filters.type" placeholder="类型" clearable style="width: 120px">
        <el-option label="投诉" value="complaint" />
        <el-option label="建议" value="suggestion" />
        <el-option label="举报" value="report" />
        <el-option label="反映" value="reflection" />
      </el-select>
      <el-select v-model="filters.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="待受理" value="pending" />
        <el-option label="处理中" value="processing" />
        <el-option label="已办结" value="completed" />
        <el-option label="已退回" value="rejected" />
      </el-select>
      <el-input v-model="filters.keyword" placeholder="搜索标题/编号" clearable style="width: 200px" />
      <el-button type="primary" @click="loadComplaints">查询</el-button>
    </div>

    <!-- 列表 -->
    <div class="table-container">
      <el-table :data="list" v-loading="loading" border stripe class="fixed-table">
      <el-table-column prop="complaintNo" label="编号" width="160" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.type)" size="small">{{ getTypeLabel(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="submitterName" label="提交人" width="100" />
      <el-table-column prop="districtName" label="区域" width="120" />
      <el-table-column prop="deptName" label="处理部门" width="180" show-overflow-tooltip />
      <el-table-column prop="priority" label="紧急程度" width="100">
        <template #default="{ row }">
          <el-tag :type="row.priority === 'urgent' ? 'danger' : 'info'" size="small">
            {{ row.priority === 'urgent' ? '紧急' : '普通' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="160" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
          <el-button v-if="row.status === 'pending'" type="success" link @click="handleAccept(row)">受理</el-button>
          <el-button v-if="row.status === 'processing'" type="warning" link @click="openAssignDialog(row)">转办</el-button>
          <el-button v-if="row.status === 'processing'" type="primary" link @click="openCompleteDialog(row)">办结</el-button>
          <el-button v-if="row.status === 'processing'" type="danger" link @click="openRejectDialog(row)">退回</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="loadComplaints"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="详情" width="700px">
      <div v-loading="detailLoading">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="编号">{{ detail.complaintNo }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            <el-tag :type="getTypeTagType(detail.type)" size="small">{{ getTypeLabel(detail.type) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="标题" :span="2">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="内容" :span="2">{{ detail.content }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ detail.submitterName }}</el-descriptions-item>
          <el-descriptions-item label="区域">{{ detail.districtName }}</el-descriptions-item>
          <el-descriptions-item label="处理部门">{{ detail.deptName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="detail.priority === 'urgent' ? 'danger' : 'info'" size="small">
              {{ detail.priority === 'urgent' ? '紧急' : '普通' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(detail.status)" size="small">{{ getStatusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item label="处理时间">{{ detail.handleTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理结果" :span="2">{{ detail.handleResult || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处理人">{{ detail.handlerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="评分">
            <template v-if="detail.rating">
              <el-rate v-model="detail.rating" disabled />
            </template>
            <template v-else>-</template>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 附件 -->
        <div v-if="detail.attachUrls" class="attach-section">
          <h4>附件</h4>
          <div class="attach-list">
            <el-image
              v-for="(url, idx) in parseAttachUrls(detail.attachUrls)"
              :key="idx"
              :src="url"
              :preview-src-list="parseAttachUrls(detail.attachUrls)"
              fit="cover"
              style="width: 100px; height: 100px; margin-right: 8px"
            />
          </div>
        </div>

        <!-- 处理日志 -->
        <div class="log-section">
          <h4>处理日志</h4>
          <el-timeline v-if="logs.length > 0">
            <el-timeline-item
              v-for="log in logs"
              :key="log.id"
              :timestamp="log.createTime"
              placement="top"
            >
              <div class="log-item">
                <el-tag size="small">{{ getActionLabel(log.action) }}</el-tag>
                <span class="log-operator">{{ log.operatorName }}</span>
                <span class="log-content">{{ log.content }}</span>
              </div>
            </el-timeline-item>
          </el-timeline>
          <EmptyState v-else description="暂无日志" />
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 转办弹窗 -->
    <el-dialog v-model="assignVisible" title="转办" width="500px">
      <el-form label-width="80px">
        <el-form-item label="转办部门">
          <el-select v-model="assignForm.deptId" placeholder="请选择部门" style="width: 100%">
            <el-option v-for="d in deptList" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssign" :loading="assignSubmitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 办结弹窗 -->
    <el-dialog v-model="completeVisible" title="办结" width="500px">
      <el-form label-width="80px">
        <el-form-item label="处理结果">
          <el-input v-model="completeForm.result" type="textarea" :rows="4" placeholder="请输入处理结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComplete" :loading="completeSubmitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 退回弹窗 -->
    <el-dialog v-model="rejectVisible" title="退回" width="500px">
      <el-form label-width="80px">
        <el-form-item label="退回原因">
          <el-input v-model="rejectForm.reason" type="textarea" :rows="4" placeholder="请输入退回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReject" :loading="rejectSubmitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getComplaintList,
  getComplaintDetail,
  getComplaintLogs,
  acceptComplaint,
  assignComplaint,
  completeComplaint,
  rejectComplaint,
  getDeptList
} from '@/api'

const loading = ref(false)
const list = ref([])
const pagination = ref({ page: 1, size: 20, total: 0 })
const filters = ref({ type: '', status: '', keyword: '' })

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref({})
const logs = ref([])

const assignVisible = ref(false)
const assignSubmitting = ref(false)
const assignForm = ref({ id: null, deptId: null })
const deptList = ref([])

const completeVisible = ref(false)
const completeSubmitting = ref(false)
const completeForm = ref({ id: null, result: '' })

const rejectVisible = ref(false)
const rejectSubmitting = ref(false)
const rejectForm = ref({ id: null, reason: '' })

const loadComplaints = async () => {
  loading.value = true
  try {
    const res = await getComplaintList({
      page: pagination.value.page,
      size: pagination.value.size,
      type: filters.value.type || undefined,
      status: filters.value.status || undefined,
      keyword: filters.value.keyword || undefined
    })
    list.value = res.data.records || []
    pagination.value.total = res.data.total || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const viewDetail = async (row) => {
  detailVisible.value = true
  detailLoading.value = true
  try {
    const [detailRes, logsRes] = await Promise.all([
      getComplaintDetail(row.id),
      getComplaintLogs(row.id)
    ])
    detail.value = detailRes.data || {}
    logs.value = logsRes.data || []
  } catch (e) {
    ElMessage.error('加载详情失败')
  } finally {
    detailLoading.value = false
  }
}

const handleAccept = async (row) => {
  try {
    await ElMessageBox.confirm('确定受理该投诉吗？', '提示', { type: 'warning' })
    await acceptComplaint(row.id)
    ElMessage.success('受理成功')
    loadComplaints()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('受理失败')
  }
}

const openAssignDialog = async (row) => {
  assignForm.value = { id: row.id, deptId: null }
  try {
    const res = await getDeptList({})
    deptList.value = res.data || []
    assignVisible.value = true
  } catch (e) {
    ElMessage.error('加载部门列表失败')
  }
}

const submitAssign = async () => {
  if (!assignForm.value.deptId) {
    ElMessage.warning('请选择部门')
    return
  }
  assignSubmitting.value = true
  try {
    await assignComplaint(assignForm.value.id, { deptId: assignForm.value.deptId })
    ElMessage.success('转办成功')
    assignVisible.value = false
    loadComplaints()
  } catch (e) {
    ElMessage.error('转办失败')
  } finally {
    assignSubmitting.value = false
  }
}

const openCompleteDialog = (row) => {
  completeForm.value = { id: row.id, result: '' }
  completeVisible.value = true
}

const submitComplete = async () => {
  if (!completeForm.value.result) {
    ElMessage.warning('请输入处理结果')
    return
  }
  completeSubmitting.value = true
  try {
    await completeComplaint(completeForm.value.id, { result: completeForm.value.result })
    ElMessage.success('办结成功')
    completeVisible.value = false
    loadComplaints()
  } catch (e) {
    ElMessage.error('办结失败')
  } finally {
    completeSubmitting.value = false
  }
}

const openRejectDialog = (row) => {
  rejectForm.value = { id: row.id, reason: '' }
  rejectVisible.value = true
}

const submitReject = async () => {
  if (!rejectForm.value.reason) {
    ElMessage.warning('请输入退回原因')
    return
  }
  rejectSubmitting.value = true
  try {
    await rejectComplaint(rejectForm.value.id, { reason: rejectForm.value.reason })
    ElMessage.success('退回成功')
    rejectVisible.value = false
    loadComplaints()
  } catch (e) {
    ElMessage.error('退回失败')
  } finally {
    rejectSubmitting.value = false
  }
}

const getTypeLabel = (type) => {
  const map = { complaint: '投诉', suggestion: '建议', report: '举报', reflection: '反映' }
  return map[type] || type
}

const getTypeTagType = (type) => {
  const map = { complaint: 'danger', suggestion: 'success', report: 'warning', reflection: 'info' }
  return map[type] || ''
}

const getStatusLabel = (status) => {
  const map = { pending: '待受理', processing: '处理中', completed: '已办结', rejected: '已退回' }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = { pending: 'warning', processing: '', completed: 'success', rejected: 'danger' }
  return map[status] || ''
}

const getActionLabel = (action) => {
  const map = { submit: '提交', accept: '受理', assign: '转办', complete: '办结', reject: '退回' }
  return map[action] || action
}

const parseAttachUrls = (urls) => {
  if (!urls) return []
  try {
    return JSON.parse(urls)
  } catch {
    return []
  }
}

onMounted(() => {
  loadComplaints()
})
</script>

<style scoped>
.list-page {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}

.search-bar {
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  flex-shrink: 0;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  flex-shrink: 0;
}

.table-container {
  flex: 1;
  overflow: auto;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  min-height: 0;
}

.fixed-table {
  height: 100%;
}

.pagination-bar {
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  flex-shrink: 0;
}

.attach-section, .log-section {
  margin-top: 24px;
}

.attach-section h4, .log-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 12px;
}

.attach-list {
  display: flex;
  flex-wrap: wrap;
}

.log-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.log-operator {
  font-weight: 500;
  color: #666;
}

.log-content {
  color: #999;
}
</style>
