<template>
  <div class="complaint-detail-page">
    <div class="page-header">
      <el-button text @click="$router.back()"><el-icon><ArrowLeft /></el-icon>返回</el-button>
      <h2 v-if="detail">投诉详情 #{{ detail.complaintNo }}</h2>
    </div>
    <el-card v-loading="loading" v-if="detail" style="max-width:800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="投诉编号">{{ detail.complaintNo }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="statusTag(detail.status)">{{ statusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="投诉类型">{{ typeLabel(detail.type) }}</el-descriptions-item>
        <el-descriptions-item label="受理部门">{{ detail.deptName || '系统分配' }}</el-descriptions-item>
        <el-descriptions-item label="投诉内容" :span="2">{{ detail.content }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>

      <!-- 处理日志 -->
      <div v-if="logs.length > 0" class="log-section">
        <h4>处理记录</h4>
        <el-timeline>
          <el-timeline-item v-for="log in logs" :key="log.id" :timestamp="log.createTime" :type="logType(log.action)">
            <p>{{ log.content || log.action }}</p>
            <span v-if="log.operatorName" class="log-op">{{ log.operatorName }}</span>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
    <EmptyState v-else-if="!loading" description="投诉未找到" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getComplaintDetail, getComplaintLogs } from '@/api/index'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const detail = ref(null), logs = ref([]), loading = ref(false)

const typeLabel = (t) => { const m = { 'complaint': '投诉', 'suggestion': '建议', 'report': '举报', 'reflection': '反映' }; return m[t] || t || '其他' }
const statusLabel = (s) => { const m = { 'pending': '待受理', 'processing': '受理中', 'completed': '已办结', 'rejected': '已退回' }; return m[s] || s }
const statusTag = (s) => {
  const m = { 'pending': 'warning', 'processing': 'primary', 'completed': 'success', 'rejected': 'danger' }
  return m[s] || 'info'
}
const logType = (a) => {
  const m = { 'submit': 'primary', 'accept': 'primary', 'assign': 'warning', 'handle': 'info', 'complete': 'success', 'reject': 'danger' }
  return m[a] || 'info'
}

onMounted(async () => {
  loading.value = true
  try {
    const [d, l] = await Promise.all([
      getComplaintDetail(route.params.id),
      getComplaintLogs(route.params.id).catch(() => ({ data: [] }))
    ])
    detail.value = d.data
    logs.value = l.data || []
  } catch {} finally { loading.value = false }
})
</script>

<style scoped>
.complaint-detail-page { max-width: 900px; margin: 0 auto; }
.page-header { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.page-header h2 { font-size: 18px; margin: 0; }
.log-section { margin-top: 20px; }
.log-section h4 { font-size: 15px; margin-bottom: 12px; }
.log-op { font-size: 12px; color: #909399; }
</style>
