<template>
  <el-popover placement="bottom-end" :width="380" trigger="click" @show="fetchList" popper-class="notify-popover">
    <template #reference>
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notify-badge">
        <el-icon :size="20" class="notify-icon" :class="{ 'has-unread': unreadCount > 0 }"><Bell /></el-icon>
      </el-badge>
    </template>

    <div class="notify-dropdown">
      <div class="notify-header">
        <span class="notify-title">消息通知</span>
        <el-button v-if="unreadCount > 0" link type="primary" size="small" @click="handleMarkAllRead">全部已读</el-button>
      </div>

      <div class="notify-body" v-if="list.length > 0">
        <div
          v-for="item in list"
          :key="item.id"
          class="notify-item"
          :class="{ unread: item.isRead === 0 }"
          @click="handleClick(item)"
        >
          <div class="notify-item-left">
            <el-icon :size="18" :color="item.isRead === 0 ? '#3b82f6' : '#909399'">
              <component :is="iconMap[item.icon] || Bell" />
            </el-icon>
          </div>
          <div class="notify-item-body">
            <div class="notify-item-title">
              <span>{{ item.title }}</span>
              <el-tag v-if="item.isRead === 0" size="small" type="danger" effect="plain">新</el-tag>
            </div>
            <div class="notify-item-content">{{ item.content }}</div>
            <div class="notify-item-time">{{ formatTime(item.createTime) }}</div>
          </div>
        </div>
      </div>

      <div class="notify-body notify-empty" v-else>
        <el-icon :size="40" color="#c0c4cc"><Bell /></el-icon>
        <p>暂无通知</p>
      </div>

      <div class="notify-footer">
        <el-button link type="primary" size="small" @click="$router.push('/notifications')">
          查看全部通知
        </el-button>
      </div>
    </div>
  </el-popover>
</template>

<script setup>
import { ref, onMounted, onUnmounted, inject } from 'vue'
import { Bell, DocumentChecked, Ticket, ChatLineRound, Setting, Warning, Clock, Star, Present, CircleCheck } from '@element-plus/icons-vue'
import { getNotifications, getUnreadCount, markRead, markAllRead } from '@/api'

const iconMap = {
  bell: Bell, 'document-checked': DocumentChecked, ticket: Ticket,
  'chat-line-round': ChatLineRound, setting: Setting, warning: Warning,
  clock: Clock, star: Star, present: Present, 'circle-check': CircleCheck
}

const list = ref([])
const unreadCount = ref(0)
let pollTimer = null

const fetchList = async () => {
  try {
    const res = await getNotifications({ page: 1, pageSize: 8, isRead: null })
    list.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

const fetchUnread = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch (e) { /* ignore */ }
}

const handleClick = async (item) => {
  if (item.isRead === 0) {
    try { await markRead(item.id); item.isRead = 1; unreadCount.value = Math.max(0, unreadCount.value - 1) } catch (e) {}
  }
  if (item.linkUrl) {
    const router = inject('router') || (await import('vue-router')).useRouter()
    // use window.$router if available
    const r = window.__router
    if (r) r.push(item.linkUrl)
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllRead()
    list.value.forEach(n => n.isRead = 1)
    unreadCount.value = 0
  } catch (e) {}
}

const formatTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return d.toLocaleDateString('zh-CN')
}

onMounted(() => {
  fetchUnread()
  pollTimer = setInterval(fetchUnread, 30000) // 30秒轮询
})

onUnmounted(() => {
  clearInterval(pollTimer)
})
</script>

<style scoped>
.notify-badge { cursor: pointer; }
.notify-icon { color: #606266; transition: color 0.2s; }
.notify-icon.has-unread { color: #f59e0b; }

.notify-dropdown { display: flex; flex-direction: column; max-height: 420px; }
.notify-header { display: flex; justify-content: space-between; align-items: center; padding: 0 0 10px; border-bottom: 1px solid #ebeef5; }
.notify-title { font-size: 15px; font-weight: 600; color: #1a1a1a; }

.notify-body { flex: 1; overflow-y: auto; }
.notify-body.notify-empty { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 30px 0; color: #909399; gap: 8px; }

.notify-item { display: flex; padding: 10px 0; border-bottom: 1px solid #f5f5f5; cursor: pointer; transition: background 0.15s; border-radius: 6px; padding: 10px 8px; }
.notify-item:hover { background: #f0f5ff; }
.notify-item.unread { background: #fafbff; }
.notify-item-left { margin-right: 10px; padding-top: 2px; flex-shrink: 0; }
.notify-item-body { flex: 1; min-width: 0; }
.notify-item-title { display: flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 500; color: #1a1a1a; margin-bottom: 4px; }
.notify-item-content { font-size: 12px; color: #606266; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 260px; }
.notify-item-time { font-size: 11px; color: #909399; margin-top: 4px; }

.notify-footer { text-align: center; padding-top: 8px; border-top: 1px solid #ebeef5; margin-top: 4px; }
</style>

<style>
.notify-popover { padding: 12px 16px !important; }
</style>
