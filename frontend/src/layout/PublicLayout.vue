<template>
  <div class="public-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-inner">
        <div class="header-brand" @click="goHome">
          <svg width="22" height="22" viewBox="0 0 36 36" fill="none">
            <rect width="36" height="36" rx="9" fill="#1a56db"/>
            <path d="M8 18l6 6 14-12" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>智慧政务 · 成都</span>
        </div>

        <nav class="header-nav">
          <router-link to="/cms/list" class="nav-link" active-class="nav-link-active">政务公开</router-link>
        </nav>

        <div class="header-right">
          <el-button type="primary" plain size="small" @click="goLogin">登录</el-button>
        </div>
      </div>
    </header>

    <main class="main">
      <div class="content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
        <SiteFooter />
      </div>
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import SiteFooter from '@/components/SiteFooter.vue'
const router = useRouter()
function goHome() { router.push('/cms/list') }
function goLogin() { router.push('/login') }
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
.header-right { margin-left: auto; }
.main { flex: 1; min-height: 0; }
.content { height: 100%; overflow: auto; }

.page-fade-enter-active { transition: all 0.2s ease; }
.page-fade-leave-active { transition: all 0.12s ease; }
.page-fade-enter-from { opacity: 0; transform: translateY(3px); }
.page-fade-leave-to { opacity: 0; transform: translateY(-3px); }
</style>
