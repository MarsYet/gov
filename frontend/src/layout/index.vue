<template>
  <component :is="currentLayout" />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
import AdminLayout from './AdminLayout.vue'
import UserLayout from './UserLayout.vue'
import PublicLayout from './PublicLayout.vue'

const userStore = useUserStore()

const currentLayout = computed(() => {
  if (userStore.isLoggedIn && userStore.isStaff) return AdminLayout
  if (userStore.isLoggedIn) return UserLayout
  // 未登录用户访问政务公开等公开页面
  return PublicLayout
})
</script>
