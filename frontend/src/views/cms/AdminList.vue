<template>
  <div class="cms-admin-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="栏目">
          <el-select v-model="query.columnId" placeholder="全部栏目" clearable style="width:160px">
            <el-option v-for="c in columns" :key="c.id" :label="c.columnName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="query.keyword" placeholder="标题/摘要搜索" clearable style="width:200px" @keyup.enter="doSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width:120px">
            <el-option label="草稿" value="draft" />
            <el-option label="待审核" value="pending" />
            <el-option label="已发布" value="published" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="已归档" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布部门">
          <el-input v-model="query.deptName" placeholder="部门名称" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="发布日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width:240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="doSearch"><el-icon><Search /></el-icon>查询</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
          <el-button type="success" @click="goEdit()"><el-icon><Plus /></el-icon>发布文章</el-button>
          <el-button @click="$router.push('/cms/admin/column')"><el-icon><Setting /></el-icon>栏目管理</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 文章列表 -->
    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading" style="height:100%">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="title" label="文章标题" min-width="280" show-overflow-tooltip>
          <template #default="{row}">
            <div class="title-cell">
              <el-tag v-if="row.isTop === 1" type="danger" size="small" effect="dark">置顶</el-tag>
              <el-tag v-if="row.isRecommend === 1" type="warning" size="small" effect="dark">推荐</el-tag>
              <el-tag v-if="row.isHot === 1" type="success" size="small" effect="dark">热门</el-tag>
              <span class="title-text" @click="preview(row)">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="columnName" label="栏目" width="100" />
        <el-table-column prop="authorName" label="发布人" width="100" />
        <el-table-column prop="deptName" label="部门" width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="priority" label="优先级" width="80" />
        <el-table-column prop="publishTime" label="发布时间" width="150">
          <template #default="{row}">{{ formatTime(row.publishTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="primary" link @click="goEdit(row.id)">编辑</el-button>
            <el-button v-if="canManage(row)" size="small" :type="row.isTop===1?'warning':'info'" link @click="toggleTop(row)">
              {{ row.isTop===1?'取消置顶':'置顶' }}
            </el-button>
            <el-button v-if="canManage(row)" size="small" :type="row.isRecommend===1?'warning':'info'" link @click="toggleRecommend(row)">
              {{ row.isRecommend===1?'取消推荐':'推荐' }}
            </el-button>
            <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, row)">
              <el-button size="small" type="primary" link>更多<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="home" v-if="canManage(row)">
                    {{ row.isHomeShow===1?'首页隐藏':'首页显示' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="carousel" v-if="canManage(row)">
                    {{ row.isCarousel===1?'取消轮播':'设为轮播' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="hot" v-if="canManage(row)">
                    {{ row.isHot===1?'取消热门':'设为热门' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="priority" v-if="canManage(row)">设置优先级</el-dropdown-item>
                  <el-dropdown-item v-if="canAudit(row) && row.status!=='published'" command="publish">发布</el-dropdown-item>
                  <el-dropdown-item v-if="canAudit(row) && row.status==='published'" command="unpublish">撤回</el-dropdown-item>
                  <el-dropdown-item v-if="canAudit(row) && row.status!=='rejected'" command="reject">驳回</el-dropdown-item>
                  <el-dropdown-item command="preview">预览</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <span style="color:#ef4444">删除</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @change="fetchData"
        background
      />
    </div>

    <!-- 设置优先级弹窗 -->
    <el-dialog v-model="priorityDialog" title="设置优先级" width="400px">
      <el-form label-width="100px">
        <el-form-item label="优先级">
          <el-input-number v-model="priorityValue" :min="0" :max="9999" style="width:200px" />
        </el-form-item>
        <div style="color:#999;font-size:12px;margin-top:8px">数字越大，排序越靠前（置顶优先）</div>
      </el-form>
      <template #footer>
        <el-button @click="priorityDialog=false">取消</el-button>
        <el-button type="primary" @click="savePriority">确定</el-button>
      </template>
    </el-dialog>

    <!-- 驳回弹窗 -->
    <el-dialog v-model="rejectDialog" title="驳回文章" width="450px">
      <el-form label-width="100px">
        <el-form-item label="驳回原因">
          <el-input v-model="rejectRemark" type="textarea" :rows="4" placeholder="请输入驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialog=false">取消</el-button>
        <el-button type="primary" @click="doReject">确定驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Setting, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getCmsAdminColumns, getCmsAdminArticles, deleteCmsArticle,
  toggleCmsArticleTop, toggleCmsArticleRecommend, toggleCmsArticleHomeShow,
  toggleCmsArticleCarousel, toggleCmsArticleHot, updateCmsArticlePriority,
  auditCmsArticle
} from '@/api/index'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const columns = ref([])
const dateRange = ref([])

const query = reactive({
  page: 1,
  pageSize: 10,
  columnId: null,
  keyword: '',
  status: null,
  deptName: '',
  startDate: '',
  endDate: ''
})

const priorityDialog = ref(false)
const priorityValue = ref(0)
const currentRow = ref(null)

const rejectDialog = ref(false)
const rejectRemark = ref('')

const canManage = (row) => ['super_admin', 'city_admin'].includes(userStore.roleCode)
const canAudit = (row) => ['super_admin', 'city_admin', 'district_admin'].includes(userStore.roleCode)

const statusType = (s) => ({
  draft: 'info', pending: 'warning', published: 'success', rejected: 'danger', archived: ''
}[s] || 'info')
const statusText = (s) => ({
  draft: '草稿', pending: '待审核', published: '已发布', rejected: '已驳回', archived: '已归档'
}[s] || s)

const formatTime = (d) => {
  if (!d) return ''
  return String(d).substring(0, 16).replace('T', ' ')
}

async function fetchData() {
  loading.value = true
  try {
    if (dateRange.value && dateRange.value.length === 2) {
      query.startDate = dateRange.value[0]
      query.endDate = dateRange.value[1]
    } else {
      query.startDate = ''
      query.endDate = ''
    }
    const params = { ...query }
    Object.keys(params).forEach(k => {
      if (params[k] === '' || params[k] === null) delete params[k]
    })
    const res = await getCmsAdminArticles(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

async function fetchColumns() {
  try {
    const res = await getCmsAdminColumns()
    columns.value = res.data || []
  } catch (e) { console.error(e) }
}

function doSearch() {
  query.page = 1
  fetchData()
}
function resetQuery() {
  Object.assign(query, { page: 1, pageSize: 10, columnId: null, keyword: '', status: null, deptName: '', startDate: '', endDate: '' })
  dateRange.value = []
  fetchData()
}

function goEdit(id) {
  if (id) router.push(`/cms/admin/edit/${id}`)
  else router.push('/cms/admin/edit')
}

function preview(row) {
  // 在新窗口打开预览
  const url = `${window.location.origin}/#/cms/detail/${row.id}`
  window.open(url, '_blank')
}

async function toggleTop(row) {
  try {
    await toggleCmsArticleTop(row.id)
    ElMessage.success('操作成功')
    fetchData()
  } catch (e) { console.error(e) }
}

async function toggleRecommend(row) {
  try {
    await toggleCmsArticleRecommend(row.id)
    ElMessage.success('操作成功')
    fetchData()
  } catch (e) { console.error(e) }
}

async function handleCommand(cmd, row) {
  currentRow.value = row
  if (cmd === 'home') {
    await toggleCmsArticleHomeShow(row.id)
    ElMessage.success('操作成功'); fetchData()
  } else if (cmd === 'carousel') {
    await toggleCmsArticleCarousel(row.id)
    ElMessage.success('操作成功'); fetchData()
  } else if (cmd === 'hot') {
    await toggleCmsArticleHot(row.id)
    ElMessage.success('操作成功'); fetchData()
  } else if (cmd === 'priority') {
    priorityValue.value = row.priority || 0
    priorityDialog.value = true
  } else if (cmd === 'publish') {
    await auditCmsArticle(row.id, { status: 'published' })
    ElMessage.success('已发布'); fetchData()
  } else if (cmd === 'unpublish') {
    await auditCmsArticle(row.id, { status: 'draft' })
    ElMessage.success('已撤回'); fetchData()
  } else if (cmd === 'reject') {
    rejectRemark.value = ''
    rejectDialog.value = true
  } else if (cmd === 'preview') {
    preview(row)
  } else if (cmd === 'delete') {
    try {
      await ElMessageBox.confirm(`确认删除文章《${row.title}》？`, '提示', { type: 'warning' })
      await deleteCmsArticle(row.id)
      ElMessage.success('已删除')
      fetchData()
    } catch (e) { /* cancelled */ }
  }
}

async function savePriority() {
  try {
    await updateCmsArticlePriority(currentRow.value.id, priorityValue.value)
    ElMessage.success('已更新优先级')
    priorityDialog.value = false
    fetchData()
  } catch (e) { console.error(e) }
}

async function doReject() {
  try {
    await auditCmsArticle(currentRow.value.id, { status: 'rejected', remark: rejectRemark.value })
    ElMessage.success('已驳回')
    rejectDialog.value = false
    fetchData()
  } catch (e) { console.error(e) }
}

onMounted(() => {
  fetchColumns()
  fetchData()
})
</script>

<style scoped>
.cms-admin-page {
  display: flex; flex-direction: column; flex: 1; min-height: 0;
  height: 100%;
}
.search-bar {
  background: #fff; padding: 16px; border-radius: 8px; margin-bottom: 12px;
  flex-shrink: 0;
}
.table-container {
  flex: 1; overflow: auto; background: #fff; border-radius: 8px;
  min-height: 0;
}
.pagination-bar {
  margin-top: 12px; display: flex; justify-content: flex-end;
  flex-shrink: 0;
}
.title-cell {
  display: flex; align-items: center; gap: 4px;
}
.title-text {
  cursor: pointer; color: #1a56db;
}
.title-text:hover { text-decoration: underline; }
</style>
