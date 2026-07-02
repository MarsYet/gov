<template>
  <div class="app-container">
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="标题搜索" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData"><el-icon><Search /></el-icon>查询</el-button>
          <el-button type="success" @click="openAdd"><el-icon><Plus /></el-icon>发布公告</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="title" label="标题" min-width="250" show-overflow-tooltip />
      <el-table-column prop="noticeType" label="类型" width="80" />
      <el-table-column prop="publisherName" label="发布人" width="100" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'已发布':'草稿' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="150" />
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" link @click="doDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top:16px;text-align:right">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="fetchData" />
    </div>

    <el-dialog :title="isEdit?'编辑公告':'发布公告'" v-model="dialogVisible" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型"><el-select v-model="form.noticeType"><el-option label="通知" value="通知" /><el-option label="公告" value="公告" /><el-option label="提醒" value="提醒" /></el-select></el-form-item>
        <el-form-item label="内容" required><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="1">发布</el-radio><el-radio :value="0">草稿</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="doSave" :loading="submitLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getNoticeList, createNotice, updateNotice, deleteNotice } from '@/api/index'

const loading = ref(false); const tableData = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 20, keyword: '' })
const dialogVisible = ref(false); const isEdit = ref(false); const submitLoading = ref(false)
const form = reactive({ id: null, title: '', content: '', noticeType: '通知', status: 1 })

async function fetchData() {
  loading.value = true
  try { const res = await getNoticeList({ page: query.page, size: query.size, keyword: query.keyword || undefined }); tableData.value = res.data?.records || []; total.value = res.data?.total || 0 } catch {} finally { loading.value = false }
}
function openAdd() { isEdit.value = false; Object.keys(form).forEach(k => form[k] = null); form.noticeType = '通知'; form.status = 1; dialogVisible.value = true }
function openEdit(row) { isEdit.value = true; Object.assign(form, { id: row.id, title: row.title, content: row.content, noticeType: row.noticeType, status: row.status }); dialogVisible.value = true }
async function doSave() {
  submitLoading.value = true
  try { if (isEdit.value) await updateNotice(form); else await createNotice(form); ElMessage.success(isEdit.value ? '更新成功' : '发布成功'); dialogVisible.value = false; fetchData() } catch {} finally { submitLoading.value = false }
}
async function doDelete(row) { try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteNotice(row.id); ElMessage.success('已删除'); fetchData() } catch {} }
onMounted(fetchData)
</script>
<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}
.search-bar {
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  flex-shrink: 0;
}
:deep(.el-table) {
  flex: 1;
  overflow: auto;
}
:deep(.el-pagination) {
  margin-top: 16px;
  flex-shrink: 0;
}
</style>
