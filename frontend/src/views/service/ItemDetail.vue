<template>
  <div class="item-detail-page" v-loading="loading">
    <!-- 面包屑 -->
    <div class="breadcrumb-bar">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/portal' }">办事大厅</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/service/items', query: { categoryId: item.categoryId, categoryName: item.categoryName } }">{{ item.categoryName }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ item.itemName }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 顶部信息卡 -->
    <div class="detail-hero">
      <div class="hero-main">
        <h1>{{ item.itemName }}</h1>
        <div class="hero-tags">
          <el-tag effect="plain" size="small">{{ item.itemCode }}</el-tag>
          <el-tag type="info" effect="plain" size="small">{{ item.categoryName }}</el-tag>
        </div>
        <p class="hero-desc">{{ item.description || '暂无描述' }}</p>
        <div class="hero-stats">
          <div class="stat-item">
            <div class="stat-label">办理时限</div>
            <div class="stat-value">{{ item.processingTime || '5个工作日' }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">办理地点</div>
            <div class="stat-value">{{ item.officeAddress || '政务服务中心' }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">咨询电话</div>
            <div class="stat-value">{{ item.contactPhone || '12345' }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">办公时间</div>
            <div class="stat-value">{{ item.officeHours || '周一至周五 9:00-17:00' }}</div>
          </div>
        </div>
      </div>
      <div class="hero-action">
        <el-button type="primary" size="large" @click="goToApply">
          立即申请
        </el-button>
        <el-button :type="isFavorited ? 'warning' : 'default'" size="large" @click="handleToggleFavorite" :loading="favLoading">
          <el-icon style="margin-right:4px"><Star v-if="!isFavorited" /><StarFilled v-else /></el-icon>
          {{ isFavorited ? '已收藏' : '收藏' }}
        </el-button>
      </div>
    </div>

    <!-- 详情内容 -->
    <div class="detail-body">
      <!-- 办理条件 -->
      <div class="detail-section" v-if="item.applyConditions">
        <div class="section-title">
          <span class="title-icon">📝</span>
          <h2>办理条件</h2>
        </div>
        <div class="conditions-text">{{ item.applyConditions }}</div>
      </div>

      <!-- 所需材料 + 办理流程 并排 -->
      <div class="detail-section">
        <div class="two-columns">
          <!-- 材料 -->
          <div class="column">
            <div class="section-title">
              <span class="title-icon">📋</span>
              <h2>所需材料</h2>
            </div>
            <div class="materials-grid" v-if="materials.length > 0">
              <div v-for="(material, index) in materials" :key="index" class="material-tag">
                <span class="mat-num">{{ index + 1 }}</span>{{ material }}
              </div>
            </div>
            <div v-else class="empty-text">暂无材料要求</div>
          </div>
          <!-- 流程 -->
          <div class="column">
            <div class="section-title">
              <span class="title-icon">📊</span>
              <h2>办理流程</h2>
            </div>
            <div class="flow-horizontal" v-if="flowSteps.length > 0">
              <template v-for="(step, index) in flowSteps" :key="index">
                <div class="flow-node">
                  <div class="fn-num">{{ index + 1 }}</div>
                  <div class="fn-text">{{ step }}</div>
                </div>
                <div v-if="index < flowSteps.length - 1" class="flow-arrow">→</div>
              </template>
            </div>
            <div v-else class="empty-text">暂无流程说明</div>
          </div>
        </div>
      </div>

      <!-- 法律依据 -->
      <div class="detail-section" v-if="item.legalBasis">
        <div class="section-title">
          <span class="title-icon">⚖️</span>
          <h2>法律依据</h2>
        </div>
        <p class="legal-text">{{ item.legalBasis }}</p>
      </div>

      <!-- 办理地点 -->
      <div class="detail-section">
        <div class="section-title">
          <span class="title-icon">📍</span>
          <h2>办理地点</h2>
        </div>
        <div class="location-info">
          <div class="info-item">
            <span class="label">办理地址：</span>
            <span class="value">{{ item.officeAddress || '政务服务中心' }}</span>
          </div>
          <div class="info-item">
            <span class="label">办公时间：</span>
            <span class="value">{{ item.officeHours || '周一至周五 9:00-17:00' }}</span>
          </div>
          <div class="info-item">
            <span class="label">咨询电话：</span>
            <span class="value">{{ item.contactPhone || '12345' }}</span>
          </div>
        </div>
      </div>

      <!-- 底部操作 -->
      <div class="detail-footer">
        <el-button @click="goBack" size="large">返回</el-button>
        <el-button :type="isFavorited ? 'warning' : 'default'" size="large" @click="toggleFavorite">
          <el-icon style="margin-right:4px"><Star v-if="!isFavorited" /><StarFilled v-else /></el-icon>
          {{ isFavorited ? '已收藏' : '收藏' }}
        </el-button>
        <el-button type="primary" size="large" @click="goToApply">立即申请</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import { getServiceItemDetail, checkFavorite, toggleFavorite } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const item = ref({})

// 收藏状态
const isFavorited = ref(false)
const favLoading = ref(false)

const materials = computed(() => {
  if (!item.value.requiredMaterials) return []
  try {
    return JSON.parse(item.value.requiredMaterials)
  } catch {
    return item.value.requiredMaterials.split(',').map(s => s.trim())
  }
})

const flowSteps = computed(() => {
  if (!item.value.processingFlow) return []
  try {
    return JSON.parse(item.value.processingFlow)
  } catch {
    return item.value.processingFlow.split(',').map(s => s.trim())
  }
})

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getServiceItemDetail(route.params.id)
    item.value = res.data
    // 已登录用户检查收藏状态
    if (userStore.token) {
      try {
        const favRes = await checkFavorite(route.params.id)
        isFavorited.value = !!favRes.data
      } catch {}
    }
  } catch (error) {
    console.error('加载事项详情失败:', error)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const goToApply = () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后再申请')
    router.push('/login')
    return
  }
  router.push({
    path: '/workorder/create',
    query: {
      itemId: item.value.id,
      itemName: item.value.itemName,
      categoryId: item.value.categoryId,
      categoryName: item.value.categoryName
    }
  })
}

const handleToggleFavorite = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录后再收藏')
    return
  }
  favLoading.value = true
  try {
    const res = await toggleFavorite(route.params.id)
    isFavorited.value = !!res.data?.favorited
    ElMessage.success(isFavorited.value ? '已加入收藏' : '已取消收藏')
  } catch (error) {
    ElMessage.error('操作失败，请重试')
  } finally {
    favLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.item-detail-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px 24px;
}

.breadcrumb-bar {
  margin-bottom: 16px;
}

/* 顶部信息卡 */
.detail-hero {
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 100%);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 24px;
  color: #fff;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
}

.hero-main {
  flex: 1;
}

.hero-main h1 {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 12px;
}

.hero-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.hero-tags .el-tag {
  background: rgba(255,255,255,0.15);
  border-color: rgba(255,255,255,0.3);
  color: #fff;
}

.hero-desc {
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
  margin: 0 0 24px;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.stat-item {
  background: rgba(255,255,255,0.1);
  border-radius: 8px;
  padding: 12px 16px;
}

.stat-label {
  font-size: 12px;
  opacity: 0.7;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 14px;
  font-weight: 500;
}

.hero-action {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.hero-action .el-button {
  background: #fff;
  color: #1a56db;
  border: none;
  font-weight: 600;
  padding: 12px 32px;
}

.hero-action .el-button:hover {
  background: #f0f7ff;
}

/* 详情内容 */
.detail-body {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.detail-section {
  margin-bottom: 40px;
}

.detail-section:last-of-type {
  margin-bottom: 32px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.title-icon {
  font-size: 20px;
}

.section-title h2 {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0;
}

/* 材料+流程两栏并排 */
.two-columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
}

.column {
  min-width: 0;
}

/* 材料网格 */
.materials-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.material-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  background: #f0f4ff;
  border: 1px solid #d6e4ff;
  border-radius: 6px;
  font-size: 13px;
  color: #333;
  white-space: nowrap;
}

.mat-num {
  width: 18px;
  height: 18px;
  background: #1a56db;
  color: #fff;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 600;
  flex-shrink: 0;
}

/* 流程横向 */
.flow-horizontal {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  gap: 4px;
}

.flow-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  min-width: 60px;
  flex: 0 0 auto;
}

.fn-num {
  width: 28px;
  height: 28px;
  background: #1a56db;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}

.fn-text {
  font-size: 12px;
  color: #555;
  text-align: center;
  line-height: 1.3;
  word-break: keep-all;
}

.flow-arrow {
  color: #c0c8d6;
  font-size: 14px;
  font-weight: 700;
  margin-top: 6px;
  flex-shrink: 0;
}

/* 办理条件 */
.conditions-text {
  font-size: 14px;
  color: #555;
  line-height: 1.8;
  margin: 0;
  padding: 16px;
  background: #f0f9ff;
  border-radius: 8px;
  border: 1px solid #e0f2fe;
  color: #0369a1;
}

/* 办理地点 */
.location-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  gap: 8px;
  font-size: 14px;
  padding: 10px 16px;
  background: #f8fafc;
  border-radius: 6px;
}

.info-item .label {
  color: #666;
  flex-shrink: 0;
  min-width: 80px;
}

.info-item .value {
  color: #1a1a1a;
}

/* 法律依据 */
.legal-text {
  font-size: 14px;
  color: #555;
  line-height: 1.8;
  margin: 0;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e8ecf0;
}

.empty-text {
  font-size: 14px;
  color: #999;
  text-align: center;
  padding: 24px;
}

/* 底部操作 */
.detail-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 32px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .detail-hero {
    flex-direction: column;
  }
  .hero-stats {
    grid-template-columns: 1fr;
  }
  .two-columns {
    grid-template-columns: 1fr;
  }
}
</style>
