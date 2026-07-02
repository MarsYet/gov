<template>
  <div class="list-page">
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="所属区">
          <el-select v-model="query.districtId" placeholder="全部" clearable style="width:150px" @change="fetchData">
            <el-option v-for="d in districts" :key="d.id" :label="d.districtName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData"><el-icon><Search /></el-icon>查询</el-button>
          <el-button type="success" @click="openAdd"><el-icon><Plus /></el-icon>新增</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading" row-key="id" class="fixed-table">
        <el-table-column prop="deptName" label="部门名称" min-width="200" />
        <el-table-column prop="districtName" label="所属区" width="100" />
        <el-table-column prop="deptType" label="部门类型" width="160" />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'启用':'停用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="150" />
        <el-table-column label="操作" width="150">
          <template #default="{row}">
            <el-button size="small" type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" link @click="doDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="fetchData" />
    </div>

    <el-dialog :title="isEdit?'编辑部门':'新增部门'" v-model="dialogVisible" width="450px">
      <el-form ref="formRef" :model="form" label-width="90px">
        <el-form-item label="部门名称" required><el-input v-model="form.deptName" /></el-form-item>
        <el-form-item label="所属区" required>
          <el-select v-model="form.districtId" style="width:100%" @change="onDistChange">
            <el-option v-for="d in districts" :key="d.id" :label="d.districtName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门类型"><el-input v-model="form.deptType" /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getDeptList, createDept, updateDept, deleteDept, getDistrictList } from '@/api/index'

const loading = ref(false); const tableData = ref([]); const total = ref(0); const districts = ref([])
const query = reactive({ page: 1, size: 20, districtId: null })
const dialogVisible = ref(false); const isEdit = ref(false); const submitLoading = ref(false)
const form = reactive({ id: null, deptName: '', districtId: null, districtName: '', deptType: '', sortOrder: 0 })

async function fetchData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.districtId) params.districtId = query.districtId
    const res = await getDeptList(params)
    tableData.value = res.data?.records || res.data || []
    total.value = res.data?.total || tableData.value.length
  } catch {} finally { loading.value = false }
}
function openAdd() { isEdit.value = false; Object.keys(form).forEach(k => form[k] = null); form.sortOrder = 0; dialogVisible.value = true }
function openEdit(row) { isEdit.value = true; Object.assign(form, { id: row.id, deptName: row.deptName, districtId: row.districtId, districtName: row.districtName, deptType: row.deptType, sortOrder: row.sortOrder }); dialogVisible.value = true }
function onDistChange(val) { const d = districts.value.find(x => x.id === val); form.districtName = d?.districtName || '' }
async function doSave() {
  submitLoading.value = true
  try {
    if (isEdit.value) await updateDept(form); else await createDept(form)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false; fetchData()
  } catch {} finally { submitLoading.value = false }
}
async function doDelete(row) {
  try { await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }); await deleteDept(row.id); ElMessage.success('已删除'); fetchData() } catch {}
}
onMounted(async () => {
  fetchData()
  try { const r = await getDistrictList(); districts.value = r.data || [] } catch {}
})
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
