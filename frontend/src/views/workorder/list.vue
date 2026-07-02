<template>
  <div class="gov-list">
    <div class="page-header">
      <h2 class="page-title">办件列表</h2>
    </div>

    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="编号/标题/申请人" clearable style="width:200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
            <el-option label="待受理" value="待受理" />
            <el-option label="受理中" value="受理中" />
            <el-option label="审批中" value="审批中" />
            <el-option label="待办结" value="待办结" />
            <el-option label="已办结" value="已办结" />
            <el-option label="已驳回" value="已驳回" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部" clearable style="width:150px">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束"
            value-format="YYYY-MM-DD" style="width:250px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table :data="list" border stripe v-loading="loading" class="fixed-table">
        <el-table-column prop="orderNo" label="申请编号" width="180" />
        <el-table-column prop="title" label="事项名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="submitterName" label="申请人" width="90" />
        <el-table-column prop="deptName" label="受理部门" width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="当前状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="urgency" label="紧急程度" width="90">
          <template #default="{ row }">
            <el-tag :type="row.urgency==='特急'?'danger':row.urgency==='紧急'?'warning':'info'" size="small">{{ row.urgency }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="$router.push(`/workorder/${row.id}/detail`)">详情</el-button>
            <el-button v-if="row.status === '待受理' && isAdmin" size="small" type="success" link @click="doAccept(row)">受理</el-button>
            <el-button v-if="row.status === '待受理' && isAdmin" size="small" type="danger" link @click="doReject(row)">驳回</el-button>
            <el-button v-if="row.status === '受理中' && isAdmin" size="small" type="warning" link @click="doApprove(row)">审批</el-button>
            <el-button v-if="row.status === '待办结' && isAdmin" size="small" type="success" link @click="doComplete(row)">办结</el-button>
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
import { ref, computed, onMounted } from 'vue'
import { getWorkorderList, getCategories, acceptOrder, rejectOrder, approveOrder, completeWorkorder } from '@/api/index'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const categories = ref([])
const dateRange = ref([])

const query = ref({ page: 1, size: 20, keyword: '', status: '', categoryId: null })

const isAdmin = computed(() => ['super_admin', 'city_admin', 'district_admin', 'dept_admin', 'staff'].includes(userStore.roleCode))

async function fetchList() {
  loading.value = true
  try {
    const params = { ...query.value }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    } else {
      params.startDate = null; params.endDate = null
    }
    const res = await getWorkorderList(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function resetQuery() {
  query.value = { page: 1, size: 20, keyword: '', status: '', categoryId: null }
  dateRange.value = []
  fetchList()
}

function statusTagType(status) {
  const m = { '待受理': 'warning', '受理中': 'primary', '审批中': 'primary', '待办结': 'warning', '已办结': 'success', '已驳回': 'danger', '已退回': 'warning', '已完成': 'success' }
  return m[status] || 'info'
}

async function doAccept(row) {
  try {
    await ElMessageBox.confirm('确认受理该办件？', '受理确认', { type: 'info' })
  } catch { return }
  try {
    await acceptOrder(row.id)
    ElMessage.success('已受理')
    fetchList()
  } catch {}
}

async function doReject(row) {
  let reason = ''
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回办件', {
      confirmButtonText: '确定驳回', cancelButtonText: '取消',
      inputType: 'textarea', inputPlaceholder: '请填写驳回原因...',
      inputValidator: (val) => { if (!val || !val.trim()) return '请输入驳回原因'; return true }
    })
    reason = value
  } catch { return }
  try {
    await rejectOrder(row.id, reason)
    ElMessage.success('已驳回')
    fetchList()
  } catch {}
}

async function doApprove(row) {
  let opinion = ''
  try {
    const { value } = await ElMessageBox.prompt('请输入审批意见', '部门审批', {
      confirmButtonText: '确认审批', cancelButtonText: '取消',
      inputType: 'textarea', inputPlaceholder: '请填写审批意见...'
    })
    opinion = value || ''
  } catch { return }
  try {
    await approveOrder(row.id, { opinion })
    ElMessage.success('审批完成')
    fetchList()
  } catch {}
}

async function doComplete(row) {
  try {
    await ElMessageBox.confirm('确认办结并发放证照？', '办结确认', { type: 'warning' })
  } catch { return }
  try {
    await completeWorkorder({ orderId: row.id, result: '已办结发证' })
    ElMessage.success('已办结发证')
    fetchList()
  } catch {}
}

onMounted(async () => {
  fetchList()
  try { const res = await getCategories(); categories.value = res.data || [] } catch {}
})
</script>

<style scoped>
.gov-list {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-shrink: 0;
}
.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e3a5f;
  margin: 0;
}
.search-bar {
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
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
