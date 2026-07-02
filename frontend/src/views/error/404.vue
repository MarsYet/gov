<template>
  <div class="error-page">
    <h1>404</h1>
    <p>页面不存在</p>
    <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
  </div>
</template>

<style scoped>
.error-page {
  text-align: center; padding: 100px 0;
}
.error-page h1 {
  font-size: 72px; font-weight: 700; color: #1a56db; margin: 0;
}
.error-page p {
  font-size: 18px; color: #888; margin: 12px 0 24px;
}
</style>
