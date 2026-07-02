<template>
  <div class="cms-column-page">
    <div class="page-header">
      <div class="header-info">
        <h2>栏目管理</h2>
        <p class="header-tip">管理政务公开栏目分类，支持新增、编辑、删除、排序</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="openAdd"><el-icon><Plus /></el-icon>新增栏目</el-button>
      </div>
    </div>

    <div class="table-container">
      <el-table :data="tableData" border stripe v-loading="loading" style="height:100%">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="columnName" label="栏目名称" min-width="160">
          <template #default="{row}">
            <div class="column-name-cell">
              <el-icon :color="getColumnColor(row.icon)"><component :is="getIcon(row.icon)" /></el-icon>
              <span>{{ row.columnName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="columnCode" label="栏目编码" width="160" />
        <el-table-column prop="description" label="描述" min-width="240" show-overflow-tooltip />
        <el-table-column prop="articleCount" label="文章数" width="80">
          <template #default="{row}">{{ row.articleCount || 0 }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{row}">
            <el-tag :type="row.status===1?'success':'info'" size="small">{{ row.status===1?'启用':'停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{row, $index}">
            <el-button size="small" type="primary" link @click="moveUp($index)" :disabled="$index===0">上移</el-button>
            <el-button size="small" type="primary" link @click="moveDown($index)" :disabled="$index===tableData.length-1">下移</el-button>
            <el-button size="small" type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" link @click="doDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="save-bar">
      <el-button type="primary" @click="saveSort" :loading="sortSaving" :disabled="!sortChanged">保存排序</el-button>
      <span v-if="sortChanged" class="sort-tip">有未保存的排序变更</span>
    </div>

    <!-- 栏目新增/编辑弹窗 -->
    <el-dialog :title="isEdit?'编辑栏目':'新增栏目'" v-model="dialogVisible" width="500px">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="100px">
        <el-form-item label="栏目名称" prop="columnName">
          <el-input v-model="form.columnName" placeholder="如：政策法规" />
        </el-form-item>
        <el-form-item label="栏目编码" prop="columnCode">
          <el-input v-model="form.columnCode" placeholder="如：policy（小写英文）" />
        </el-form-item>
        <el-form-item label="栏目描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="栏目说明" />
        </el-form-item>
        <el-form-item label="栏目图标">
          <el-select v-model="form.icon" placeholder="选择图标" style="width:200px">
            <el-option v-for="opt in iconOptions" :key="opt.value" :label="opt.label" :value="opt.value">
              <span style="display:flex;align-items:center;gap:8px">
                <el-icon><component :is="opt.icon" /></el-icon>
                {{ opt.label }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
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
import {
  Document, Bell, OfficeBuilding, Briefcase, View, Guide, Money, User, Plus
} from '@element-plus/icons-vue'
import {
  getCmsAdminColumns, createCmsColumn, updateCmsColumn, deleteCmsColumn, sortCmsColumns
} from '@/api/index'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const sortChanged = ref(false)
const sortSaving = ref(false)
const formRef = ref()

const iconOptions = [
  { label: '文档', value: 'Document', icon: Document },
  { label: '通知', value: 'Bell', icon: Bell },
  { label: '部门', value: 'OfficeBuilding', icon: OfficeBuilding },
  { label: '公文包', value: 'Briefcase', icon: Briefcase },
  { label: '查看', value: 'View', icon: View },
  { label: '指南', value: 'Guide', icon: Guide },
  { label: '资金', value: 'Money', icon: Money },
  { label: '用户', value: 'User', icon: User }
]

const iconMap = { Document, Bell, OfficeBuilding, Briefcase, View, Guide, Money, User }
const getIcon = (name) => iconMap[name] || Document
const getColumnColor = (name) => {
  const colors = {
    Document: '#2563eb', Bell: '#ef4444', OfficeBuilding: '#10b981',
    Briefcase: '#f97316', View: '#8b5cf6', Guide: '#06b6d4',
    Money: '#f59e0b', User: '#6366f1'
  }
  return colors[name] || '#666'
}

const form = reactive({
  id: null,
  columnName: '',
  columnCode: '',
  description: '',
  icon: 'Document',
  sortOrder: 0,
  status: 1
})

const rules = {
  columnName: [{ required: true, message: '请输入栏目名称', trigger: 'blur' }],
  columnCode: [{ required: true, message: '请输入栏目编码', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getCmsAdminColumns()
    tableData.value = res.data || []
  } catch (e) { console.error(e) } finally { loading.value = false }
}

function openAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: null, columnName: '', columnCode: '', description: '',
    icon: 'Document', sortOrder: tableData.value.length + 1, status: 1
  })
  dialogVisible.value = true
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id, columnName: row.columnName, columnCode: row.columnCode,
    description: row.description || '', icon: row.icon || 'Document',
    sortOrder: row.sortOrder || 0, status: row.status
  })
  dialogVisible.value = true
}

async function doSave() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) { return }
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCmsColumn({ ...form })
    } else {
      await createCmsColumn({ ...form })
    }
    ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) { console.error(e) } finally { submitLoading.value = false }
}

async function doDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除栏目《${row.columnName}》？`, '提示', { type: 'warning' })
    await deleteCmsColumn(row.id)
    ElMessage.success('已删除')
    fetchData()
  } catch (e) { /* cancelled */ }
}

function moveUp(idx) {
  if (idx === 0) return
  const arr = tableData.value
  const tmp = arr[idx]
  arr[idx] = arr[idx - 1]
  arr[idx - 1] = tmp
  arr[idx].sortOrder = idx
  arr[idx - 1].sortOrder = idx - 1
  sortChanged.value = true
  tableData.value = [...arr]
}

function moveDown(idx) {
  if (idx === tableData.value.length - 1) return
  const arr = tableData.value
  const tmp = arr[idx]
  arr[idx] = arr[idx + 1]
  arr[idx + 1] = tmp
  arr[idx + 1].sortOrder = idx + 1
  arr[idx].sortOrder = idx
  sortChanged.value = true
  tableData.value = [...arr]
}

async function saveSort() {
  sortSaving.value = true
  try {
    const ids = tableData.value.map(c => c.id)
    await sortCmsColumns(ids)
    ElMessage.success('排序已保存')
    sortChanged.value = false
    fetchData()
  } catch (e) { console.error(e) } finally { sortSaving.value = false }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.cms-column-page {
  display: flex; flex-direction: column; flex: 1; min-height: 0;
  height: 100%;
}
.page-header {
  background: #fff; padding: 16px 20px; border-radius: 8px;
  margin-bottom: 12px; display: flex; align-items: center;
  justify-content: space-between; flex-shrink: 0;
}
.header-info h2 {
  margin: 0 0 4px; font-size: 16px; font-weight: 600; color: #1a1a1a;
}
.header-tip { margin: 0; font-size: 12px; color: #999; }
.header-actions { display: flex; gap: 8px; }

.table-container {
  flex: 1; overflow: auto; background: #fff; border-radius: 8px;
  min-height: 0;
}

.save-bar {
  margin-top: 12px; display: flex; align-items: center; gap: 12px;
  flex-shrink: 0;
}
.sort-tip { color: #f97316; font-size: 12px; }

.column-name-cell {
  display: flex; align-items: center; gap: 8px;
  font-weight: 500; color: #1a1a1a;
}
</style>
