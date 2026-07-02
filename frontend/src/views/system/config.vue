<template>
  <div class="config-page">
    <el-card>
      <template #header>系统设置</template>
      <el-form :model="form" label-width="150px" style="max-width: 600px">
        <el-form-item label="系统名称">
          <el-input v-model="form.systemName" />
        </el-form-item>
        <el-form-item label="工单超期天数">
          <el-input-number v-model="form.orderTimeout" :min="1" :max="30" />
        </el-form-item>
        <el-form-item label="上传文件限制(MB)">
          <el-input-number v-model="form.uploadMaxSize" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="工作开始时间">
          <el-time-picker v-model="form.workStart" />
        </el-form-item>
        <el-form-item label="工作结束时间">
          <el-time-picker v-model="form.workEnd" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getConfigList, updateConfig } from '@/api'
import { ElMessage } from 'element-plus'

const form = ref({
  systemName: '成都市智慧政务工单管理系统',
  orderTimeout: 7,
  uploadMaxSize: 10,
  workStart: '',
  workEnd: ''
})

onMounted(async () => {
  try {
    const res = await getConfigList()
    const configs = res.data || []
    configs.forEach(c => {
      switch (c.configKey) {
        case 'system_name': form.value.systemName = c.configValue; break
        case 'order_timeout_days': form.value.orderTimeout = parseInt(c.configValue); break
        case 'upload_max_size': form.value.uploadMaxSize = parseInt(c.configValue); break
      }
    })
  } catch (e) { console.error(e) }
})

async function save() {
  try {
    await updateConfig({ key: 'system_name', value: form.value.systemName })
    await updateConfig({ key: 'order_timeout_days', value: String(form.value.orderTimeout) })
    await updateConfig({ key: 'upload_max_size', value: String(form.value.uploadMaxSize) })
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}
</script>
