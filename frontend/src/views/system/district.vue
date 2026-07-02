<template>
  <div class="list-page">
    <div class="search-bar">
      <el-button type="success" @click="openAdd"><el-icon><Plus /></el-icon>新增区</el-button>
    </div>
    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading" row-key="id" class="fixed-table">
        <el-table-column prop="districtName" label="区名称" width="150" />
        <el-table-column prop="districtCode" label="区编码" width="120" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'启用':'停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="150" />
        <el-table-column label="操作" width="150">
          <template #default="{row}">
            <el-button size="small" type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" link @click="doToggle(row)">{{ row.status===1?'停用':'启用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="fetchData" />
    </div>

    <el-dialog :title="isEdit?'编辑区':'新增区'" v-model="dialogVisible" width="400px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="区名称" required><el-input v-model="form.districtName" /></el-form-item>
        <el-form-item label="区编码"><el-input v-model="form.districtCode" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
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
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getAllDistricts, createDistrict, updateDistrict } from '@/api/index'

const loading = ref(false); const tableData = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 20 })
const dialogVisible = ref(false); const isEdit = ref(false); const submitLoading = ref(false)
const form = reactive({ id: null, districtName: '', districtCode: '', sortOrder: 0, status: 1 })

async function fetchData() { loading.value = true; try { const r = await getAllDistricts({ page: query.page, size: query.size }); tableData.value = r.data?.records || r.data || []; total.value = r.data?.total || tableData.value.length } catch {} finally { loading.value = false } }
function openAdd() { isEdit.value = false; Object.keys(form).forEach(k => form[k] = null); form.sortOrder = 0; form.status = 1; dialogVisible.value = true }
function openEdit(row) { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
async function doSave() { submitLoading.value = true; try { if (isEdit.value) await updateDistrict(form); else await createDistrict(form); ElMessage.success('操作成功'); dialogVisible.value = false; fetchData() } catch {} finally { submitLoading.value = false } }
async function doToggle(row) { row.status = row.status === 1 ? 0 : 1; await updateDistrict(row); ElMessage.success('操作成功'); fetchData() }
onMounted(fetchData)
</script>
<style scoped>
.list-page {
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
