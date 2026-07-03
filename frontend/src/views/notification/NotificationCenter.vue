<template>
  <div class="notify-page">
    <div class="page-header">
      <h2>消息通知</h2>
      <div class="header-actions">
        <el-button v-if="unreadCount > 0" type="primary" size="small" @click="handleMarkAllRead">
          <el-icon><Check /></el-icon>全部已读
        </el-button>
        <el-button v-if="selectedIds.length > 0" type="danger" size="small" plain @click="handleDeleteBatch">
          <el-icon><Delete /></el-icon>删除选中 ({{ selectedIds.length }})
        </el-button>
      </div>
    </div>

    <div class="category-tabs">
      <el-radio-group v-model="activeCategory" size="small" @change="fetchList">
        <el-radio-button value="all">
          全部 <el-badge v-if="stats.total > 0" :value="stats.total" class="tab-badge" :max="99" />
        </el-radio-button>
        <el-radio-button value="workorder">
          工单 <el-badge v-if="stats.workorder > 0" :value="stats.workorder" class="tab-badge" type="warning" :max="99" />
        </el-radio-button>
        <el-radio-button value="certificate">
          证件 <el-badge v-if="stats.certificate > 0" :value="stats.certificate" class="tab-badge" type="success" :max="99" />
        </el-radio-button>
        <el-radio-button value="complaint">
          投诉 <el-badge v-if="stats.complaint > 0" :value="stats.complaint" class="tab-badge" type="danger" :max="99" />
        </el-radio-button>
        <el-radio-button value="system">
          系统 <el-badge v-if="stats.system > 0" :value="stats.system" class="tab-badge" type="info" :max="99" />
        </el-radio-button>
      </el-radio-group>
    </div>

    <div class="notify-list" v-loading="loading">
      <template v-if="list.length > 0">
        <div v-for="item in list" :key="item.id" class="notify-card" :class="{ unread: item.isRead === 0 }">
          <div class="card-select">
            <el-checkbox v-model="selectedIds" :value="item.id" />
          </div>
          <div class="card-icon">
            <el-icon :size="22" :color="item.isRead === 0 ? '#3b82f6' : '#909399'">
              <component :is="iconMap[item.icon] || Bell" />
            </el-icon>
          </div>
          <div class="card-body" @click="handleClick(item)">
            <div class="card-title">
              <span>{{ item.title }}</span>
              <el-tag v-if="item.isRead === 0" size="small" type="danger" effect="dark">未读</el-tag>
              <el-tag v-else size="small" type="info" effect="plain">已读</el-tag>
            </div>
            <div class="card-content">{{ item.content }}</div>
            <div class="card-meta">
              <span class="card-time">{{ formatTime(item.createTime) }}</span>
              <span class="card-category">{{ categoryLabel(item.category) }}</span>
            </div>
          </div>
          <div class="card-actions">
            <el-button v-if="item.isRead === 0" link type="primary" size="small" @click="handleMarkOne(item)">标为已读</el-button>
            <el-button link type="danger" size="small" @click="handleDeleteOne(item)"><el-icon><Delete /></el-icon></el-button>
          </div>
        </div>
      </template>
      <EmptyState v-else description="暂无通知" />
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
        layout="prev, pager, next, total" @current-change="fetchList" background small />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, DocumentChecked, Ticket, ChatLineRound, Setting, Warning, Clock, Star, Present, CircleCheck, Check, Delete } from '@element-plus/icons-vue'
import { getNotifications, getUnreadStats, markRead, markAllRead, deleteNotification, deleteNotificationBatch } from '@/api'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const iconMap = { bell: Bell, 'document-checked': DocumentChecked, ticket: Ticket, 'chat-line-round': ChatLineRound, setting: Setting, warning: Warning, clock: Clock, star: Star, present: Present, 'circle-check': CircleCheck }

const list = ref([]), loading = ref(false), page = ref(1), pageSize = ref(12), total = ref(0)
const activeCategory = ref('all'), selectedIds = ref([]), unreadCount = ref(0)
const stats = reactive({ total: 0, workorder: 0, certificate: 0, complaint: 0, system: 0 })

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getNotifications({ page: page.value, pageSize: pageSize.value, category: activeCategory.value === 'all' ? null : activeCategory.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { console.error(e) }
  loading.value = false
}

const fetchStats = async () => {
  try { const res = await getUnreadStats(); if (res.data) { Object.assign(stats, res.data); unreadCount.value = res.data.total || 0 } } catch (e) {}
}

const handleClick = (item) => { if (item.isRead === 0) handleMarkOne(item); if (item.linkUrl) router.push(item.linkUrl) }

const handleMarkOne = async (item) => {
  try { await markRead(item.id); item.isRead = 1; unreadCount.value = Math.max(0, unreadCount.value - 1); fetchStats() } catch (e) {}
}

const handleMarkAllRead = async () => {
  try { await markAllRead(); list.value.forEach(n => n.isRead = 1); unreadCount.value = 0; stats.total = stats.workorder = stats.certificate = stats.complaint = stats.system = 0; ElMessage.success('已全部标为已读') } catch (e) {}
}

const handleDeleteOne = async (item) => {
  try { await ElMessageBox.confirm('确定删除这条通知？', '提示', { type: 'warning' }); await deleteNotification(item.id); list.value = list.value.filter(n => n.id !== item.id); total.value--; ElMessage.success('已删除') } catch (e) {}
}

const handleDeleteBatch = async () => {
  try { await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条通知？`, '提示', { type: 'warning' }); await deleteNotificationBatch(selectedIds.value); list.value = list.value.filter(n => !selectedIds.value.includes(n.id)); total.value -= selectedIds.value.length; selectedIds.value = []; ElMessage.success('已删除') } catch (e) {}
}

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t), diff = Date.now() - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 259200000) return Math.floor(diff / 86400000) + '天前'
  return d.toLocaleDateString('zh-CN')
}

const categoryLabel = (c) => ({ workorder: '工单', certificate: '证件', complaint: '投诉', system: '系统', notice: '公告' }[c] || c)

onMounted(() => { fetchList(); fetchStats() })
</script>

<style scoped>
.notify-page { max-width: 860px; margin: 0 auto; padding: 24px 20px; display: flex; flex-direction: column; gap: 16px; }
.page-header { display: flex; justify-content: space-between; align-items: center; }
.page-header h2 { font-size: 20px; font-weight: 700; color: #1a1a1a; margin: 0; }
.header-actions { display: flex; gap: 8px; }
.category-tabs { display: flex; }
.tab-badge { margin-left: 6px; }
.notify-list { display: flex; flex-direction: column; gap: 8px; min-height: 200px; }
.notify-card { display: flex; align-items: flex-start; gap: 12px; background: #fff; border-radius: 10px; padding: 14px 16px; border: 1px solid #eee; transition: all 0.15s; }
.notify-card:hover { border-color: #c7d2fe; box-shadow: 0 2px 8px rgba(59,130,246,0.06); }
.notify-card.unread { border-left: 3px solid #3b82f6; background: #fafbff; }
.card-select { padding-top: 4px; }
.card-icon { padding-top: 2px; flex-shrink: 0; }
.card-body { flex: 1; min-width: 0; cursor: pointer; }
.card-title { display: flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600; color: #1a1a1a; margin-bottom: 6px; }
.card-content { font-size: 13px; color: #555; line-height: 1.5; margin-bottom: 8px; }
.card-meta { display: flex; align-items: center; gap: 12px; }
.card-time { font-size: 12px; color: #999; }
.card-category { font-size: 11px; color: #667eea; background: #f0f4ff; padding: 1px 8px; border-radius: 4px; }
.card-actions { display: flex; flex-direction: column; gap: 4px; flex-shrink: 0; padding-top: 4px; }
.pagination-wrap { display: flex; justify-content: center; padding: 16px 0; }
</style>
