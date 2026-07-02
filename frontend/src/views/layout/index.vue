<template>
  <div class="layout-wrapper">
    <!-- 侧边栏 -->
    <div class="sidebar-container" :class="{ collapsed: isCollapse }">
      <div class="sidebar-logo">
        <img :src="SIDEBAR_LOGO" alt="智慧政务" class="logo-img" />
        <span v-show="!isCollapse" class="logo-text">智慧政务</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        :router="true"
        background-color="#1e3a5f"
        text-color="rgba(255,255,255,0.75)"
        active-text-color="#fff"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
            >
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>

    <!-- 右侧内容 -->
    <div class="main-container" :class="{ expanded: isCollapse }">
      <!-- 顶部导航 -->
      <div class="top-navbar">
        <div class="nav-left">
          <el-icon class="collapse-btn" @click="toggleSidebar">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle && currentTitle !== '工作台'">
              {{ currentTitle }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="nav-right">
          <el-badge :value="noticeCount" :hidden="noticeCount === 0" :max="99">
            <el-icon class="nav-item" @click="$router.push('/notice/list')">
              <Bell />
            </el-icon>
          </el-badge>
          <el-dropdown trigger="click" @command="handleUserCommand">
            <div class="user-dropdown">
              <el-avatar :size="32" :src="avatarUrl || DEFAULT_AVATAR">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 页面标签栏 -->
      <div class="tags-view" v-if="visitedViews.length > 0">
        <el-scrollbar>
          <el-tag
            v-for="tag in visitedViews"
            :key="tag.path"
            :closable="tag.path !== '/dashboard'"
            :type="tag.path === route.path ? '' : 'info'"
            :effect="tag.path === route.path ? 'dark' : 'plain'"
            class="tag-item"
            @click="$router.push(tag.path)"
            @close="closeTag(tag)"
          >
            {{ tag.title }}
          </el-tag>
        </el-scrollbar>
      </div>

      <!-- 主内容 -->
      <div class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <keep-alive :include="['Dashboard', 'WorkorderList', 'WorkorderMy', 'DeptList', 'UserList', 'NoticeList', 'Statistics']">
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled, List, Edit, UserFilled, OfficeBuilding, User,
  MapLocation, Bell, DataAnalysis, Setting, Fold, Expand,
  ArrowDown, SwitchButton
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getNoticeList } from '@/api/index'
import { SIDEBAR_LOGO, DEFAULT_AVATAR } from '@/assets/images'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const noticeCount = ref(0)
const visitedViews = ref([])
const avatarUrl = computed(() => userStore.avatar || '')

const currentTitle = computed(() => route.meta.title || '')

const role = computed(() => userStore.roles[0] || 'citizen')

// 菜单配置
const allMenus = {
  super_admin: [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
    {
      path: '/workorder', title: '工单管理', icon: 'List',
      children: [
        { path: '/workorder/list', title: '工单列表', icon: 'List' },
        { path: '/workorder/my', title: '我的工单', icon: 'UserFilled' }
      ]
    },
    { path: '/dept/list', title: '部门管理', icon: 'OfficeBuilding' },
    { path: '/district/list', title: '区管理', icon: 'MapLocation' },
    { path: '/user/list', title: '人员管理', icon: 'User' },
    { path: '/notice/list', title: '公告管理', icon: 'Bell' },
    { path: '/system/role', title: '角色管理', icon: 'Key' },
    { path: '/statistics', title: '统计分析', icon: 'DataAnalysis' },
    { path: '/system/log', title: '操作日志', icon: 'DocumentChecked' },
    { path: '/system/config', title: '系统设置', icon: 'Setting' }
  ],
  city_admin: [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
    {
      path: '/workorder', title: '工单管理', icon: 'List',
      children: [
        { path: '/workorder/list', title: '工单列表', icon: 'List' },
        { path: '/workorder/my', title: '我的工单', icon: 'UserFilled' }
      ]
    },
    { path: '/dept/list', title: '部门管理', icon: 'OfficeBuilding' },
    { path: '/district/list', title: '区管理', icon: 'MapLocation' },
    { path: '/user/list', title: '人员管理', icon: 'User' },
    { path: '/notice/list', title: '公告管理', icon: 'Bell' },
    { path: '/system/role', title: '角色管理', icon: 'Key' },
    { path: '/statistics', title: '统计分析', icon: 'DataAnalysis' },
    { path: '/system/log', title: '操作日志', icon: 'DocumentChecked' },
    { path: '/system/config', title: '系统设置', icon: 'Setting' }
  ],
  district_admin: [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
    {
      path: '/workorder', title: '工单管理', icon: 'List',
      children: [
        { path: '/workorder/list', title: '工单列表', icon: 'List' },
        { path: '/workorder/my', title: '我的工单', icon: 'UserFilled' }
      ]
    },
    { path: '/dept/list', title: '部门管理', icon: 'OfficeBuilding' },
    { path: '/user/list', title: '人员管理', icon: 'User' },
    { path: '/notice/list', title: '公告管理', icon: 'Bell' },
    { path: '/statistics', title: '统计分析', icon: 'DataAnalysis' }
  ],
  dept_admin: [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
    {
      path: '/workorder', title: '工单管理', icon: 'List',
      children: [
        { path: '/workorder/list', title: '工单列表', icon: 'List' },
        { path: '/workorder/my', title: '我的工单', icon: 'UserFilled' }
      ]
    },
    { path: '/user/list', title: '人员管理', icon: 'User' },
    { path: '/statistics', title: '统计分析', icon: 'DataAnalysis' }
  ],
  staff: [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
    { path: '/workorder/my', title: '我的工单', icon: 'UserFilled' }
  ],
  citizen: [
    { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
    { path: '/workorder/create', title: '提交工单', icon: 'Edit' },
    { path: '/workorder/my', title: '我的工单', icon: 'UserFilled' }
  ]
}

const menuItems = computed(() => allMenus[role.value] || allMenus.citizen)

const activeMenu = computed(() => {
  const { path } = route
  if (path.startsWith('/workorder/list') || path.startsWith('/workorder/detail')) return '/workorder/list'
  return path
})

function toggleSidebar() {
  isCollapse.value = !isCollapse.value
}

function handleUserCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}

// 标签页
watch(
  () => route.path,
  (path) => {
    if (path === '/dashboard' || path === '/') return
    const exists = visitedViews.value.find(v => v.path === path)
    if (!exists) {
      visitedViews.value.push({
        path,
        title: route.meta.title || path
      })
    }
    if (visitedViews.value.length > 8) {
      visitedViews.value.shift()
    }
  },
  { immediate: true }
)

function closeTag(tag) {
  const idx = visitedViews.value.findIndex(v => v.path === tag.path)
  if (idx > -1) {
    visitedViews.value.splice(idx, 1)
    if (route.path === tag.path) {
      const prev = visitedViews.value[idx - 1]
      router.push(prev ? prev.path : '/dashboard')
    }
  }
}

// 获取公告未读数
async function fetchNoticeCount() {
  try {
    const res = await getNoticeList({ page: 1, pageSize: 1, status: 'published' })
    noticeCount.value = res.data?.total || 0
  } catch (e) {
    // ignore
  }
}

fetchNoticeCount()
</script>

<style lang="scss" scoped>
.layout-wrapper {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.sidebar-container {
  width: 220px;
  height: 100%;
  background: #1e3a5f;
  transition: width 0.3s;
  flex-shrink: 0;
  overflow-y: auto;
  overflow-x: hidden;

  &.collapsed {
    width: 64px;
  }

  .sidebar-logo {
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: #fff;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);

    .logo-img {
      width: 28px;
      height: 28px;
      border-radius: 6px;
      object-fit: cover;
      flex-shrink: 0;
    }

    .logo-text {
      font-size: 16px;
      font-weight: 600;
      white-space: nowrap;
    }
  }

  .el-menu {
    border-right: none;
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.tags-view {
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  padding: 6px 12px;

  .tag-item {
    margin-right: 6px;
    cursor: pointer;
  }
}

.app-main {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f3f4f6;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
