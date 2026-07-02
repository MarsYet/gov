<template>
  <div class="section-page">
    <!-- 面包屑导航 -->
    <div class="breadcrumb-bar">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/portal' }">办事大厅</el-breadcrumb-item>
        <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-main">
        <h1>{{ pageTitle }}</h1>
        <p class="header-desc">共 {{ total }} 项政务服务事项</p>
      </div>
    </div>

    <!-- 事项列表 -->
    <div class="item-list-container">
      <div class="list-header">
        <span class="list-title">事项列表</span>
      </div>

      <div class="item-list" v-loading="loading">
        <div
          v-for="item in items"
          :key="item.id"
          class="item-card"
          @click="goToDetail(item.id)"
        >
          <div class="card-main">
            <div class="card-header">
              <h3 class="item-name">{{ item.itemName }}</h3>
              <el-tag size="small" type="info" effect="plain">{{ item.itemCode }}</el-tag>
            </div>
            <p class="item-desc">{{ item.description || '暂无描述' }}</p>
            <div class="item-meta">
              <div class="meta-item">
                <el-icon><Clock /></el-icon>
                <span>办理时限：{{ item.processingTime || '5个工作日' }}</span>
              </div>
              <div class="meta-item" v-if="item.officeAddress">
                <el-icon><MapLocation /></el-icon>
                <span>办理地点：{{ item.officeAddress }}</span>
              </div>
              <div class="meta-item" v-if="item.contactPhone">
                <el-icon><Phone /></el-icon>
                <span>咨询电话：{{ item.contactPhone }}</span>
              </div>
            </div>
          </div>
          <div class="card-actions">
            <el-button type="primary" plain size="small" @click.stop="goToDetail(item.id)">
              查看详情
            </el-button>
            <el-button type="primary" size="small" @click.stop="goToApply(item)">
              立即申请
            </el-button>
          </div>
        </div>

        <EmptyState v-if="!loading && items.length === 0" description="暂无事项" />
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadItems"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Clock, MapLocation, Phone } from '@element-plus/icons-vue'
import { getServiceItemList } from '@/api'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()

const dimension = ref(route.query.dimension)
const value = ref(route.query.value)
const items = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const loading = ref(false)

const pageTitle = computed(() => {
  if (dimension.value === 'type') {
    const typeMap = {
      'personal': '个人服务',
      'enterprise': '企业服务'
    }
    return typeMap[value.value] || '事项列表'
  } else if (dimension.value === 'dept') {
    return value.value || '部门事项'
  } else if (dimension.value === 'theme') {
    return value.value || '主题事项'
  }
  return '事项列表'
})

const loadItems = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    
    if (dimension.value === 'type') {
      // 个人服务/企业服务按 targetAudience 过滤
      const audienceMap = { 'personal': '个人', 'enterprise': '企业' }
      params.targetAudience = audienceMap[value.value] || value.value
    } else if (dimension.value === 'dept') {
      params.deptName = value.value
    } else if (dimension.value === 'theme') {
      params.themeTag = value.value
    }
    
    const res = await getServiceItemList(params)
    items.value = res.data?.records || res.data || []
    total.value = res.data?.total || items.value.length
  } catch (error) {
    console.error('加载事项列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/service/item/${id}`)
}

const goToApply = (item) => {
  router.push({
    path: '/workorder/create',
    query: {
      itemId: item.id,
      itemName: item.itemName,
      categoryId: item.categoryId,
      categoryName: item.categoryName
    }
  })
}

onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.section-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 24px;
}

.breadcrumb-bar {
  margin-bottom: 16px;
}

.page-header {
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 100%);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 24px;
  color: #fff;
}

.header-main h1 {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px;
}

.header-desc {
  font-size: 14px;
  opacity: 0.85;
  margin: 0;
}

.item-list-container {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.list-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.list-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.item-list {
  min-height: 300px;
}

.item-card {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 24px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;
}

.item-card:hover {
  background: #fafbff;
  margin: 0 -16px;
  padding-left: 16px;
  padding-right: 16px;
  border-radius: 8px;
}

.item-card:last-child {
  border-bottom: none;
}

.card-main {
  flex: 1;
  min-width: 0;
  padding-right: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.item-name {
  font-size: 18px;
  font-weight: 500;
  color: #1a1a1a;
  margin: 0;
  flex: 1;
}

.item-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #999;
}

.card-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  padding-top: 4px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}
</style>
