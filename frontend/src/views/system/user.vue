<template>
  <div class="app-container">
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="姓名/账号/手机" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="所属区">
          <el-select v-model="query.districtId" placeholder="全部" clearable style="width:130px">
            <el-option v-for="d in districts" :key="d.id" :label="d.districtName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.roleCode" placeholder="全部" clearable style="width:130px">
            <el-option label="超级管理员" value="super_admin" /><el-option label="市级管理员" value="city_admin" />
            <el-option label="区管理员" value="district_admin" /><el-option label="部门管理员" value="dept_admin" />
            <el-option label="工作人员" value="staff" /><el-option label="市民" value="citizen" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="success" @click="openAdd"><el-icon><Plus /></el-icon>新增</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="realName" label="姓名" width="80" />
      <el-table-column prop="username" label="账号" width="120" />
      <el-table-column prop="workNo" label="工号" width="100" />
      <el-table-column prop="phone" label="手机号" width="120" />
      <el-table-column prop="districtName" label="所属区" width="80" />
      <el-table-column prop="deptName" label="部门" width="160" show-overflow-tooltip />
      <el-table-column prop="roleName" label="角色" width="100" />
      <el-table-column prop="status" label="状态" width="70">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'在职':'离职' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="150" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{row}">
          <el-button size="small" type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="warning" link @click="doResetPwd(row)">重置密码</el-button>
          <el-button size="small" :type="row.status===1?'danger':'success'" link @click="doToggle(row)">{{ row.status===1?'停用':'启用' }}</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top:16px;text-align:right">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next" @change="fetchData" />
    </div>

    <el-dialog :title="isEdit?'编辑人员':'新增人员'" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" label-width="90px">
        <el-form-item label="账号" required><el-input v-model="form.username" placeholder="登录账号" /></el-form-item>
        <el-form-item label="姓名" required><el-input v-model="form.realName" placeholder="真实姓名" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="角色"><el-select v-model="form.roleCode" style="width:100%">
          <el-option label="市级管理员" value="city_admin" /><el-option label="区管理员" value="district_admin" />
          <el-option label="部门管理员" value="dept_admin" /><el-option label="工作人员" value="staff" />
          <el-option label="市民" value="citizen" />
        </el-select></el-form-item>
        <el-form-item label="所属区"><el-select v-model="form.districtId" style="width:100%" @change="onDistrictChange">
          <el-option v-for="d in districts" :key="d.id" :label="d.districtName" :value="d.id" />
        </el-select></el-form-item>
        <el-form-item label="部门" v-if="form.roleCode==='dept_admin'||form.roleCode==='staff'">
          <el-select v-model="form.deptId" style="width:100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位"><el-input v-model="form.position" /></el-form-item>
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
import { getUserList, createUser, updateUser, resetPassword, toggleUserStatus, getDistrictList, getDeptList } from '@/api/index'

const loading = ref(false); const tableData = ref([]); const total = ref(0)
const districts = ref([]); const depts = ref([])
const query = reactive({ page: 1, size: 20, keyword: '', districtId: null, roleCode: '' })
const dialogVisible = ref(false); const isEdit = ref(false); const submitLoading = ref(false)
const form = reactive({ id: null, username: '', realName: '', phone: '', email: '', roleCode: 'staff', districtId: null, deptId: null, deptName: '', position: '' })

async function fetchData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size, keyword: query.keyword || undefined, districtId: query.districtId || undefined, roleCode: query.roleCode || undefined }
    const res = await getUserList(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}
function resetQuery() { query.keyword = ''; query.districtId = null; query.roleCode = ''; query.page = 1; fetchData() }
function openAdd() { isEdit.value = false; Object.keys(form).forEach(k => form[k] = null); form.roleCode = 'staff'; dialogVisible.value = true }
function openEdit(row) { isEdit.value = true; Object.assign(form, { id: row.id, username: row.username, realName: row.realName, phone: row.phone, email: row.email, roleCode: row.roleCode, districtId: row.districtId, deptId: row.deptId, position: row.position }); dialogVisible.value = true }
async function doSave() {
  submitLoading.value = true
  try {
    if (form.deptId) { const d = depts.value.find(x => x.id === form.deptId); form.deptName = d?.deptName || '' }
    if (isEdit.value) await updateUser(form)
    else await createUser(form)
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false; fetchData()
  } catch {} finally { submitLoading.value = false }
}
async function doResetPwd(row) { try { await ElMessageBox.confirm('重置密码为123456？', '提示'); await resetPassword(row.id); ElMessage.success('已重置') } catch {} }
async function doToggle(row) { try { await toggleUserStatus(row.id); ElMessage.success('操作成功'); fetchData() } catch {} }
async function onDistrictChange(val) {
  try { const r = await getDeptList({ districtId: val }); depts.value = r.data || [] } catch {}
}
onMounted(async () => {
  fetchData()
  try { const r = await getDistrictList(); districts.value = r.data || [] } catch {}
})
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
