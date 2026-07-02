<template>
  <component :is="currentLayout" />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
import UserLayout from './UserLayout.vue'
import AdminLayout from './AdminLayout.vue'

const userStore = useUserStore()

const currentLayout = computed(() => {
  return userStore.isCitizen ? UserLayout : AdminLayout
})
</script>
