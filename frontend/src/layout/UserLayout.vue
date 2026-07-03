<template>
  <div class="user-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-inner">
        <div class="header-brand" @click="$router.push('/portal')">
          <svg width="22" height="22" viewBox="0 0 36 36" fill="none">
            <rect width="36" height="36" rx="9" fill="#1a56db"/>
            <path d="M8 18l6 6 14-12" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>智慧政务 · 成都</span>
        </div>

        <nav class="header-nav">
          <router-link to="/portal" class="nav-link" active-class="nav-link-active">办事大厅</router-link>
          <router-link to="/convenience" class="nav-link" active-class="nav-link-active">便民服务</router-link>
          <router-link to="/cms/list" class="nav-link" active-class="nav-link-active">政务公开</router-link>
          <router-link to="/profile" class="nav-link" active-class="nav-link-active">个人中心</router-link>
        </nav>

        <div class="header-right">
          <NotificationBell />
          <el-dropdown trigger="click">
            <div class="header-user">
              <span class="user-avatar">{{ (userStore.realName || 'U').charAt(0) }}</span>
              <span class="user-name">{{ userStore.realName }}</span>
              <el-icon :size="12" class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 内容区 -->
    <main class="main">
      <div class="content" ref="contentRef">
        <div class="page-fill">
          <router-view v-slot="{ Component, route }">
            <transition name="page-fade" mode="out-in">
              <component :is="Component" :key="route.path" />
            </transition>
          </router-view>
        </div>
        <SiteFooter />
      </div>
    </main>

    <!-- 左侧悬浮投诉建议入口 -->
    <div class="complaint-fab" @click="$router.push('/complaint/submit')">
      <el-icon class="fab-icon"><ChatDotSquare /></el-icon>
      <span class="fab-text">投诉建议</span>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ArrowDown, User, Lock, SwitchButton, ChatDotSquare } from '@element-plus/icons-vue'
import SiteFooter from '@/components/SiteFooter.vue'
import NotificationBell from '@/components/NotificationBell.vue'

const router = useRouter()
const userStore = useUserStore()
const contentRef = ref(null)

// 路由变化时滚动到顶部
router.afterEach(() => {
  if (contentRef.value) {
    contentRef.value.scrollTop = 0
  }
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-layout { height: 100vh; display: flex; flex-direction: column; background: #f5f7fa; overflow: hidden; }
.header {
  background: #fff; border-bottom: 1px solid #e8ecf1;
  flex-shrink: 0; z-index: 100;
}
.header-inner {
  max-width: 1200px; margin: 0 auto;
  display: flex; align-items: center; padding: 0 24px; height: 52px;
}
.header-brand {
  display: flex; align-items: center; gap: 8px;
  font-size: 16px; font-weight: 700; color: #1a1a1a;
  cursor: pointer; user-select: none; margin-right: 32px;
}
.header-nav { display: flex; gap: 4px; }
.nav-link {
  padding: 6px 14px; border-radius: 8px;
  font-size: 14px; color: #555; text-decoration: none; transition: .15s;
}
.nav-link:hover { background: #f0f5ff; color: #1a56db; }
.nav-link-active { background: #e8f0fe; color: #1a56db; font-weight: 600; }
.header-right { margin-left: auto; display: flex; align-items: center; gap: 14px; }
.header-user {
  display: flex; align-items: center; gap: 6px;
  cursor: pointer; padding: 4px 8px; border-radius: 8px; transition: .15s;
}
.header-user:hover { background: #f5f7fa; }
.user-avatar {
  width: 28px; height: 28px; border-radius: 50%;
  background: #1a56db; color: #fff; font-size: 12px; font-weight: 600;
  display: flex; align-items: center; justify-content: center;
}
.user-name { font-size: 13px; color: #666; }
.arrow { color: #999; }
.main { flex: 1; width: 100%; display: flex; flex-direction: column; min-height: 0; }
.content { flex: 1; width: 100%; overflow: auto; display: flex; flex-direction: column; }
.page-fill { padding: 24px; flex: 1; width: 100%; }


.page-fade-enter-active { transition: all 0.2s ease; }
.page-fade-leave-active { transition: all 0.12s ease; }
.page-fade-enter-from { opacity: 0; transform: translateY(3px); }
.page-fade-leave-to { opacity: 0; transform: translateY(-3px); }

/* 左侧悬浮投诉建议入口 */
.complaint-fab {
  position: fixed;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 8px;
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 100%);
  color: #fff;
  border-radius: 0 12px 12px 0;
  box-shadow: 2px 4px 16px rgba(26, 86, 219, 0.35);
  cursor: pointer;
  user-select: none;
  z-index: 200;
  transition: all 0.25s ease;
  writing-mode: vertical-rl;
  letter-spacing: 2px;
}
.complaint-fab:hover {
  background: linear-gradient(135deg, #1e40af 0%, #1d4ed8 100%);
  padding-right: 12px;
  box-shadow: 2px 6px 20px rgba(26, 86, 219, 0.5);
  transform: translateY(-50%) translateX(4px);
}
.complaint-fab .fab-icon {
  font-size: 20px;
  writing-mode: horizontal-tb;
}
.complaint-fab .fab-text {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.2;
}
</style>
