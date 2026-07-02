<template>
  <div class="public-layout">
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
          <div class="login-prompt" @click="$router.push('/login')">
            <el-icon :size="16"><UserFilled /></el-icon>
            <span>点击登录</span>
          </div>
        </div>
      </div>
    </header>

    <main class="main">
      <div class="content">
        <div class="page-fill">
          <router-view v-slot="{ Component }">
            <transition name="page-fade" mode="out-in">
              <component :is="Component" />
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
import { UserFilled, ChatDotSquare } from '@element-plus/icons-vue'
import SiteFooter from '@/components/SiteFooter.vue'
</script>

<style scoped>
.public-layout { height: 100vh; display: flex; flex-direction: column; background: #f5f7fa; overflow: hidden; }
.header { background: #fff; border-bottom: 1px solid #e8ecf1; flex-shrink: 0; z-index: 100; }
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
.header-right { margin-left: auto; display: flex; align-items: center; }
.login-prompt {
  display: flex; align-items: center; gap: 6px;
  padding: 6px 16px; border-radius: 20px;
  background: linear-gradient(135deg, #1a56db 0%, #2563eb 100%);
  color: #fff; font-size: 13px; font-weight: 500;
  cursor: pointer; transition: all 0.2s;
  box-shadow: 0 2px 8px rgba(26,86,219,0.3);
}
.login-prompt:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(26,86,219,0.4);
}
.main { flex: 1; min-height: 0; display: flex; flex-direction: column; }
.content { flex: 1; overflow: auto; min-height: 0; display: flex; flex-direction: column; }
.page-fill { flex: 1; }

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
