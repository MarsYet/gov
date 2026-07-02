<template>
  <div class="list-page">
    <div class="search-bar">
      <span style="font-size: 16px; font-weight: 600;">角色管理</span>
    </div>
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" stripe border class="fixed-table">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="roleCode" label="角色编码" width="150" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="description" label="描述" min-width="200">
          <template #default="{ row }">
            <template v-if="editingId === row.id">
              <el-input v-model="editForm.description" size="small" />
            </template>
            <template v-else>{{ row.description }}</template>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center" v-if="isSuperAdmin">
          <template #default="{ row }">
            <template v-if="editingId === row.id">
              <el-button type="primary" size="small" link @click="saveRole(row)">保存</el-button>
              <el-button size="small" link @click="cancelEdit">取消</el-button>
            </template>
            <template v-else>
              <el-button type="primary" size="small" link @click="startEdit(row)">编辑</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getRoleList, updateRole } from '@/api'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const isSuperAdmin = computed(() => userStore.roles.includes('super_admin'))

const loading = ref(false)
const tableData = ref([])
const editingId = ref(null)
const editForm = ref({ description: '' })

onMounted(() => {
  fetchData()
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getRoleList()
    tableData.value = res.data || []
  } catch {
    // ignore
  } finally {
    loading.value = false
  }
}

function startEdit(row) {
  editingId.value = row.id
  editForm.value = { description: row.description }
}

function cancelEdit() {
  editingId.value = null
}

async function saveRole(row) {
  try {
    await updateRole({ id: row.id, description: editForm.value.description })
    row.description = editForm.value.description
    ElMessage.success('保存成功')
    editingId.value = null
  } catch {
    ElMessage.error('保存失败')
  }
}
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
  min-height: 0;
}
.fixed-table {
  height: 100%;
}
</style>
