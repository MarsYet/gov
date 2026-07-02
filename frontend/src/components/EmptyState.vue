<template>
  <div class="custom-empty">
    <img :src="EMPTY_STATE" alt="暂无数据" class="empty-img" :style="{ width: size + 'px', height: size + 'px' }" />
    <p class="empty-desc">{{ description }}</p>
  </div>
</template>

<script setup>
import { EMPTY_STATE } from '@/assets/images'

defineProps({
  description: {
    type: String,
    default: '暂无数据'
  },
  size: {
    type: Number,
    default: 120
  }
})
</script>

<style scoped>
.custom-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
}
.empty-img {
  object-fit: contain;
  opacity: 0.85;
}
.empty-desc {
  margin-top: 12px;
  font-size: 14px;
  color: #909399;
}
</style>
