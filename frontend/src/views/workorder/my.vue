<template>
  <div class="app-container">
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待分配" value="待分配" /><el-option label="处理中" value="处理中" />
            <el-option label="待反馈" value="待反馈" /><el-option label="已完成" value="已完成" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList"><el-icon><Search /></el-icon>查询</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="table-container">
      <el-table :data="list" border stripe v-loading="loading" class="fixed-table">
        <el-table-column prop="orderNo" label="工单编号" width="180" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="deptName" label="办理部门" width="160" show-overflow-tooltip />
        <el-table-column prop="assigneeName" label="办理人" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="$router.push(`/workorder/${row.id}/detail`)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="fetchList" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyWorkorders } from '@/api/index'
import { Search } from '@element-plus/icons-vue'
const loading = ref(false); const list = ref([]); const total = ref(0)
const query = ref({ page: 1, size: 20, status: '' })
async function fetchList() {
  loading.value = true
  try { const res = await getMyWorkorders(query.value); list.value = res.data?.records || []; total.value = res.data?.total || 0 } catch {} finally { loading.value = false }
}
function statusType(s) { const m = { '待分配': 'warning', '处理中': 'primary', '待反馈': 'success', '已完成': 'info' }; return m[s] || 'info' }
onMounted(fetchList)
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
.table-container {
  flex: 1;
  overflow: auto;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  min-height: 0;
}
.fixed-table {
  height: 100%;
}
.pagination-bar {
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  display: flex;
  justify-content: flex-end;
  flex-shrink: 0;
}
</style>
