<template>
  <div class="my-certificates">
    <div class="page-header">
      <h1 class="page-title">我的证件</h1>
      <p class="page-subtitle">查看已办理的证件及邮寄状态</p>
    </div>

    <!-- 证件列表 -->
    <div class="certificate-list" v-if="certificates.length > 0">
      <div
        v-for="cert in certificates"
        :key="cert.id"
        class="certificate-card"
      >
        <div class="cert-header">
          <div class="cert-icon">
            <img :src="CERTIFICATE_SEAL" alt="证件" class="cert-seal-img" />
          </div>
          <div class="cert-info">
            <h3 class="cert-title">{{ cert.certName }}</h3>
            <p class="cert-no">证件编号：{{ cert.certNo }}</p>
          </div>
          <div class="cert-status" :class="getStatusClass(cert.status)">
            {{ getStatusText(cert.status) }}
          </div>
        </div>

        <div class="cert-body">
          <div class="cert-detail">
            <div class="detail-item">
              <span class="label">办理事项：</span>
              <span class="value">{{ cert.itemName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">办理部门：</span>
              <span class="value">{{ cert.deptName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">办结时间：</span>
              <span class="value">{{ formatDate(cert.completeTime) }}</span>
            </div>
          </div>

          <!-- 邮寄状态 -->
          <div class="delivery-section" v-if="cert.deliveryInfo">
            <div class="delivery-header">
              <el-icon><Van /></el-icon>
              <span>邮寄信息</span>
            </div>
            <div class="delivery-info">
              <div class="delivery-item">
                <span class="label">快递公司：</span>
                <span class="value">{{ cert.deliveryInfo.company }}</span>
              </div>
              <div class="delivery-item">
                <span class="label">快递单号：</span>
                <span class="value">{{ cert.deliveryInfo.trackingNo }}</span>
              </div>
              <div class="delivery-item">
                <span class="label">邮寄状态：</span>
                <el-tag :type="getDeliveryStatusType(cert.deliveryInfo.status)" size="small">
                  {{ getDeliveryStatusText(cert.deliveryInfo.status) }}
                </el-tag>
              </div>
            </div>
            <!-- 物流进度 -->
            <div class="delivery-progress" v-if="cert.deliveryInfo.trackingRecords">
              <el-timeline>
                <el-timeline-item
                  v-for="(record, index) in cert.deliveryInfo.trackingRecords"
                  :key="index"
                  :timestamp="record.time"
                  :type="index === 0 ? 'primary' : ''"
                >
                  {{ record.content }}
                </el-timeline-item>
              </el-timeline>
            </div>
          </div>
        </div>

        <div class="cert-footer">
          <el-button type="primary" size="small" @click="viewDetail(cert)">
            查看详情
          </el-button>
          <el-button size="small" @click="downloadCert(cert)" v-if="cert.status === 'completed'">
            下载电子证照
          </el-button>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <EmptyState v-else description="暂无证件" />

    <!-- 证件详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      title="证件详情"
      width="640px"
      destroy-on-close
    >
      <div v-loading="detailLoading">
        <el-descriptions v-if="currentDetail" :column="2" border>
          <el-descriptions-item label="证件编号">{{ currentDetail.certNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="证件名称">{{ currentDetail.certName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="持证人">{{ currentDetail.userName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="办理事项">{{ currentDetail.itemName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="办理部门">{{ currentDetail.deptName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <span :class="getStatusClass(currentDetail.status)">{{ getStatusText(currentDetail.status) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="发证时间" :span="2">{{ formatDate(currentDetail.completeTime) }}</el-descriptions-item>
          <el-descriptions-item label="电子证照" :span="2">
            <el-link
              v-if="currentDetail.electronicCertUrl"
              type="primary"
              :href="currentDetail.electronicCertUrl"
              target="_blank"
            >
              点击查看 / 下载电子证照
            </el-link>
            <span v-else>暂无电子证照</span>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 邮寄信息 -->
        <div v-if="currentDetail && currentDetail.deliveryInfo" class="detail-delivery">
          <div class="detail-delivery-header">
            <el-icon><Van /></el-icon>
            <span>邮寄信息</span>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="快递公司">{{ currentDetail.deliveryInfo.company || '-' }}</el-descriptions-item>
            <el-descriptions-item label="快递单号">{{ currentDetail.deliveryInfo.trackingNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮寄状态" :span="2">
              <el-tag :type="getDeliveryStatusType(currentDetail.deliveryInfo.status)" size="small">
                {{ getDeliveryStatusText(currentDetail.deliveryInfo.status) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Van } from '@element-plus/icons-vue'
import { getMyCertificates, getCertificateDetail } from '@/api'
import { ElMessage } from 'element-plus'
import { CERTIFICATE_SEAL } from '@/assets/images'
import EmptyState from '@/components/EmptyState.vue'

const certificates = ref([])

// 证件详情弹窗
const detailVisible = ref(false)
const detailLoading = ref(false)
const currentDetail = ref(null)

// 加载证件列表
const loadCertificates = async () => {
  try {
    const res = await getMyCertificates()
    certificates.value = res.data || []
  } catch (error) {
    console.error('加载证件失败:', error)
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    processing: '办理中',
    completed: '已办结',
    delivered: '已邮寄',
    received: '已签收'
  }
  return statusMap[status] || status
}

// 获取状态类名
const getStatusClass = (status) => {
  return `status-${status}`
}

// 获取邮寄状态类型
const getDeliveryStatusType = (status) => {
  const typeMap = {
    pending: 'info',
    shipped: 'warning',
    in_transit: '',
    delivered: 'success',
    signed: 'success'
  }
  return typeMap[status] || 'info'
}

// 获取邮寄状态文本
const getDeliveryStatusText = (status) => {
  const statusMap = {
    pending: '待发货',
    shipped: '已发货',
    in_transit: '运输中',
    delivered: '已送达',
    signed: '已签收'
  }
  return statusMap[status] || status
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

// 查看详情
const viewDetail = async (cert) => {
  detailVisible.value = true
  detailLoading.value = true
  currentDetail.value = null
  try {
    const res = await getCertificateDetail(cert.id)
    const detail = res.data || {}
    // 后端 detail 接口返回的 deliveryInfo 是 JSON 字符串，需要解析
    if (detail.deliveryInfo && typeof detail.deliveryInfo === 'string') {
      try {
        detail.deliveryInfo = JSON.parse(detail.deliveryInfo)
      } catch (e) {
        detail.deliveryInfo = null
      }
    }
    currentDetail.value = detail
  } catch (error) {
    console.error('加载证件详情失败:', error)
    ElMessage.error('加载证件详情失败')
  } finally {
    detailLoading.value = false
  }
}

// 下载电子证照
const downloadCert = (cert) => {
  if (cert.electronicCertUrl) {
    window.open(cert.electronicCertUrl, '_blank')
  } else {
    ElMessage.warning('电子证照暂未生成')
  }
}

onMounted(() => {
  loadCertificates()
})
</script>

<style scoped>
.my-certificates {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px;
  width: 100%;
}

.page-header {
  margin-bottom: 32px;
  flex-shrink: 0;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 14px;
  color: #666;
}

.certificate-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.certificate-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid #e8ecf1;
  transition: all 0.3s;
}

.certificate-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.cert-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.cert-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}
.cert-seal-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}

.cert-info {
  flex: 1;
}

.cert-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 4px;
}

.cert-no {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.cert-status {
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
}

.status-processing {
  background: #fff7ed;
  color: #ea580c;
}

.status-completed {
  background: #ecfdf5;
  color: #059669;
}

.status-delivered {
  background: #eff6ff;
  color: #2563eb;
}

.status-received {
  background: #f0fdf4;
  color: #16a34a;
}

.cert-body {
  padding: 20px 0;
}

.cert-detail {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  gap: 8px;
  font-size: 14px;
}

.detail-item .label {
  color: #666;
  flex-shrink: 0;
}

.detail-item .value {
  color: #1a1a1a;
}

.delivery-section {
  background: #f8fafc;
  border-radius: 8px;
  padding: 16px;
  margin-top: 16px;
}

.delivery-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12px;
}

.delivery-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}

.delivery-item {
  display: flex;
  gap: 8px;
  font-size: 14px;
}

.delivery-item .label {
  color: #666;
  flex-shrink: 0;
}

.delivery-item .value {
  color: #1a1a1a;
}

.delivery-progress {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e8ecf1;
}

.cert-footer {
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.detail-delivery {
  margin-top: 20px;
}

.detail-delivery-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12px;
}
</style>
