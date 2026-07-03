<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sb-brand" @click="$router.push('/dashboard')">
        <svg width="22" height="22" viewBox="0 0 36 36" fill="none">
          <rect width="36" height="36" rx="9" fill="#1a56db"/>
          <path d="M8 18l6 6 14-12" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <span>智慧政务·成都</span>
      </div>

      <nav class="sb-nav">
        <template v-for="item in sideMenus" :key="item.path || item.group">
          <div v-if="item.group" class="sb-group-label">{{ item.group }}</div>
          <router-link v-else :to="item.path" class="sb-item" :class="{ 'sb-item-active': isActive(item) }">
            <el-icon :size="16"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </router-link>
        </template>
      </nav>

      <div class="sb-footer">
        <div class="sb-user">
          <span class="sb-avatar">{{ (userStore.realName || 'A').charAt(0) }}</span>
          <div class="sb-user-info">
            <span class="sb-name">{{ userStore.realName }}</span>
            <span class="sb-role">{{ roleLabel }}</span>
            <span v-if="userStore.deptName" class="sb-dept">{{ userStore.deptName }}</span>
          </div>
        </div>
      </div>
    </aside>

    <!-- 主区域 -->
    <div class="main">
      <header class="topbar">
        <div class="topbar-left">
          <span class="crumb-current">{{ pageTitle }}</span>
        </div>
        <div class="topbar-right">
          <NotificationBell />
          <el-badge :value="noticeCount" :hidden="noticeCount===0" :max="99">
            <el-icon class="topbar-icon" @click="$router.push('/notice/list')"><Bell /></el-icon>
          </el-badge>
          <span class="topbar-user">
            {{ userStore.realName }}
            <span v-if="userStore.deptName" class="topbar-dept">{{ userStore.deptName }}</span>
          </span>
          <router-link to="/profile" class="profile-btn">
            <el-icon :size="16"><UserFilled /></el-icon>
          </router-link>
          <button class="logout-btn" @click="handleLogout">退出</button>
        </div>
      </header>

      <div class="content" ref="contentRef">
        <div class="page-fill">
          <router-view v-slot="{ Component, route }">
            <transition name="page-fade" mode="out-in">
              <keep-alive :include="['Dashboard', 'WorkorderList', 'WorkorderMy', 'WorkorderMyApplications', 'DeptList', 'UserList', 'NoticeList', 'Statistics']">
                <component :is="Component" :key="route.path" />
              </keep-alive>
            </transition>
          </router-view>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled, FolderOpened, DataAnalysis, List, UserFilled,
  OfficeBuilding, MapLocation, Bell, Setting, Key,
  Edit, DocumentChecked, ChatDotSquare, Document, Files
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getNoticeList } from '@/api/index'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const noticeCount = ref(0)
const contentRef = ref(null)

// 路由变化时滚动到顶部
router.afterEach(() => {
  if (contentRef.value) {
    contentRef.value.scrollTop = 0
  }
})

const pageTitle = computed(() => route.meta?.title || '')

const roleLabel = computed(() => {
  const m = { super_admin:'超级管理员', city_admin:'市级管理员', district_admin:'区管理员', dept_admin:'部门管理员', staff:'工作人员' }
  return m[userStore.roleCode] || '工作人员'
})

function isActive(item) {
  if (route.path === item.path) return true
  if (item.activePath && route.path.startsWith(item.activePath)) return true
  return false
}

// 动态菜单——按角色
const sideMenus = computed(() => {
  const m = []
  const r = userStore.roleCode

  if (r === 'super_admin') {
    m.push({ group: '总览' })
    m.push({ label: '工作台', icon: HomeFilled, path: '/dashboard' })
    m.push({ group: '政务服务' })
    m.push({ label: '办件列表', icon: FolderOpened, path: '/workorder/list', activePath: '/workorder' })
    m.push({ label: '我的工单', icon: List, path: '/workorder/my' })
    m.push({ label: '投诉管理', icon: ChatDotSquare, path: '/complaint/manage' })
    m.push({ label: '统计分析', icon: DataAnalysis, path: '/statistics' })
    m.push({ group: '政务公开' })
    m.push({ label: '文章管理', icon: Document, path: '/cms/admin/list', activePath: '/cms/admin' })
    m.push({ label: '栏目管理', icon: Files, path: '/cms/admin/column' })
    m.push({ group: '系统管理' })
    m.push({ label: '区管理', icon: MapLocation, path: '/district/list' })
    m.push({ label: '部门管理', icon: OfficeBuilding, path: '/dept/list' })
    m.push({ label: '人员管理', icon: UserFilled, path: '/user/list' })
    m.push({ label: '公告管理', icon: Bell, path: '/notice/list' })
    m.push({ label: '角色管理', icon: Key, path: '/system/role' })
    m.push({ label: '操作日志', icon: DocumentChecked, path: '/system/log' })
    m.push({ label: '系统设置', icon: Setting, path: '/system/config' })
  } else if (r === 'city_admin') {
    m.push({ group: '总览' })
    m.push({ label: '工作台', icon: HomeFilled, path: '/dashboard' })
    m.push({ group: '政务服务' })
    m.push({ label: '办件列表', icon: FolderOpened, path: '/workorder/list', activePath: '/workorder' })
    m.push({ label: '我的工单', icon: List, path: '/workorder/my' })
    m.push({ label: '投诉管理', icon: ChatDotSquare, path: '/complaint/manage' })
    m.push({ label: '统计分析', icon: DataAnalysis, path: '/statistics' })
    m.push({ group: '政务公开' })
    m.push({ label: '文章管理', icon: Document, path: '/cms/admin/list', activePath: '/cms/admin' })
    m.push({ label: '栏目管理', icon: Files, path: '/cms/admin/column' })
    m.push({ group: '系统管理' })
    m.push({ label: '区管理', icon: MapLocation, path: '/district/list' })
    m.push({ label: '部门管理', icon: OfficeBuilding, path: '/dept/list' })
    m.push({ label: '人员管理', icon: UserFilled, path: '/user/list' })
    m.push({ label: '公告管理', icon: Bell, path: '/notice/list' })
    m.push({ label: '角色管理', icon: Key, path: '/system/role' })
    m.push({ label: '操作日志', icon: DocumentChecked, path: '/system/log' })
    m.push({ label: '系统设置', icon: Setting, path: '/system/config' })
  } else if (r === 'district_admin') {
    m.push({ group: '总览' })
    m.push({ label: '工作台', icon: HomeFilled, path: '/dashboard' })
    m.push({ group: '政务服务' })
    m.push({ label: '办件列表', icon: FolderOpened, path: '/workorder/list', activePath: '/workorder' })
    m.push({ label: '我的工单', icon: List, path: '/workorder/my' })
    m.push({ label: '投诉管理', icon: ChatDotSquare, path: '/complaint/manage' })
    m.push({ label: '统计分析', icon: DataAnalysis, path: '/statistics' })
    m.push({ group: '政务公开' })
    m.push({ label: '文章管理', icon: Document, path: '/cms/admin/list', activePath: '/cms/admin' })
    m.push({ group: '系统管理' })
    m.push({ label: '部门管理', icon: OfficeBuilding, path: '/dept/list' })
    m.push({ label: '人员管理', icon: UserFilled, path: '/user/list' })
    m.push({ label: '公告管理', icon: Bell, path: '/notice/list' })
  } else if (r === 'dept_admin') {
    m.push({ group: '总览' })
    m.push({ label: '工作台', icon: HomeFilled, path: '/dashboard' })
    m.push({ group: '政务服务' })
    m.push({ label: '办件列表', icon: FolderOpened, path: '/workorder/list', activePath: '/workorder' })
    m.push({ label: '我的工单', icon: List, path: '/workorder/my' })
    m.push({ label: '投诉管理', icon: ChatDotSquare, path: '/complaint/manage' })
    m.push({ label: '统计分析', icon: DataAnalysis, path: '/statistics' })
    m.push({ group: '政务公开' })
    m.push({ label: '文章管理', icon: Document, path: '/cms/admin/list', activePath: '/cms/admin' })
    m.push({ group: '系统管理' })
    m.push({ label: '人员管理', icon: UserFilled, path: '/user/list' })
  } else {
    // staff
    m.push({ group: '总览' })
    m.push({ label: '工作台', icon: HomeFilled, path: '/dashboard' })
    m.push({ group: '政务服务' })
    m.push({ label: '我的工单', icon: List, path: '/workorder/my' })
    m.push({ label: '投诉管理', icon: ChatDotSquare, path: '/complaint/manage' })
    m.push({ group: '政务公开' })
    m.push({ label: '文章管理', icon: Document, path: '/cms/admin/list', activePath: '/cms/admin' })
  }
  return m
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

// 获取未读公告
async function fetchNoticeCount() {
  try {
    const res = await getNoticeList({ page: 1, size: 1 })
    noticeCount.value = res.data?.total || 0
  } catch {}
}
fetchNoticeCount()
</script>

<style scoped>
.admin-layout {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  color: #1a1a1a; -webkit-font-smoothing: antialiased;
}

/* 侧边栏 */
.sidebar {
  position: fixed; left: 0; top: 0; bottom: 0; width: 220px;
  background: #1a1a1e; display: flex; flex-direction: column; z-index: 200;
}
.sb-brand {
  display: flex; align-items: center; gap: 10px;
  padding: 24px 20px; cursor: pointer; flex-shrink: 0;
}
.sb-brand span { font-size: 16px; font-weight: 600; color: #fff; letter-spacing: -0.01em; }
.sb-nav { flex: 1; padding: 6px 10px; overflow-y: auto; }
.sb-group-label {
  font-size: 10px; font-weight: 600; color: #555;
  text-transform: uppercase; letter-spacing: 0.08em;
  padding: 14px 12px 6px;
}
.sb-item {
  display: flex; align-items: center; gap: 10px;
  padding: 9px 12px; margin: 1px 0; border-radius: 8px;
  font-size: 13px; font-weight: 450; color: #999;
  text-decoration: none; transition: all 0.12s ease; position: relative;
}
.sb-item:hover { background: rgba(255,255,255,0.06); color: #ddd; }
.sb-item-active, .sb-item.router-link-active {
  background: rgba(255,255,255,0.12); color: #fff; font-weight: 500;
}
.sb-footer { padding: 16px 20px; flex-shrink: 0; border-top: 1px solid #2a2a2e; }
.sb-user { display: flex; align-items: center; gap: 10px; }
.sb-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  background: #1a56db; color: #fff; font-size: 13px;
  font-weight: 600; display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.sb-user-info { line-height: 1.3; }
.sb-name { font-size: 13px; color: #ccc; display: block; }
.sb-role { font-size: 11px; color: #666; }
.sb-dept { font-size: 10px; color: #555; display: block; }

/* 主区域 */
.admin-layout { height: 100vh; display: flex; overflow: hidden; }
.sidebar { flex-shrink: 0; }
.main { margin-left: 220px; flex: 1; display: flex; flex-direction: column; background: #f5f5f7; min-height: 0; }
.topbar {
  flex-shrink: 0;
  height: 48px; display: flex; align-items: center; justify-content: space-between;
  padding: 0 32px;
  background: rgba(255,255,255,0.6);
  backdrop-filter: blur(18px); -webkit-backdrop-filter: blur(18px);
  border-bottom: 1px solid rgba(0,0,0,0.04);
}
.topbar-left { display: flex; align-items: baseline; gap: 8px; }
.crumb-current { font-size: 15px; font-weight: 600; color: #1a1a1a; }
.topbar-right { display: flex; align-items: center; gap: 14px; }
.topbar-icon { font-size: 18px; color: #666; cursor: pointer; transition: .15s; }
.topbar-icon:hover { color: #1a56db; }
.topbar-user { font-size: 13px; color: #666; }
.topbar-dept { color: #999; margin-left: 6px; }
.profile-btn {
  display: flex; align-items: center; justify-content: center;
  width: 30px; height: 30px; border-radius: 50%;
  background: #f0f5ff; color: #1a56db; text-decoration: none; transition: .15s;
}
.profile-btn:hover { background: #dbe8ff; }
.logout-btn {
  font-size: 12px; font-weight: 500; color: #999; background: none; border: none;
  cursor: pointer; padding: 5px 12px; border-radius: 8px;
  font-family: inherit; transition: all 0.12s;
}
.logout-btn:hover { color: #dc2626; background: rgba(220,38,38,0.06); }
.content { flex: 1; padding: 20px 32px 32px; overflow: auto; }


/* 过渡 */
.page-fade-enter-active { transition: all 0.2s ease; }
.page-fade-leave-active { transition: all 0.12s ease; }
.page-fade-enter-from { opacity: 0; transform: translateY(3px); }
.page-fade-leave-to { opacity: 0; transform: translateY(-3px); }
</style>
