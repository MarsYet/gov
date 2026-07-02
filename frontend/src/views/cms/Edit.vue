<template>
  <div class="cms-edit-page">
    <div class="page-header">
      <div class="header-title">
        <el-button link @click="goBack"><el-icon><ArrowLeft /></el-icon>返回</el-button>
        <span>{{ isEdit ? '编辑文章' : '发布文章' }}</span>
      </div>
      <div class="header-actions">
        <el-button @click="save('draft')" :loading="submitting">存为草稿</el-button>
        <el-button v-if="canPublish" type="warning" @click="save('pending')" :loading="submitting">提交审核</el-button>
        <el-button v-if="canDirectPublish" type="success" @click="save('published')" :loading="submitting">直接发布</el-button>
      </div>
    </div>

    <div class="edit-body">
      <el-form :model="form" ref="formRef" :rules="rules" label-width="100px">
        <div class="form-card">
          <el-form-item label="所属栏目" prop="columnId">
            <el-select v-model="form.columnId" placeholder="选择栏目" style="width:280px" @change="onColumnChange">
              <el-option v-for="c in columns" :key="c.id" :label="c.columnName" :value="c.id" />
            </el-select>
          </el-form-item>

          <el-form-item label="文章标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入文章标题（最多100字）" maxlength="200" show-word-limit style="max-width:780px" />
          </el-form-item>

          <el-form-item label="副标题">
            <el-input v-model="form.subTitle" placeholder="选填" maxlength="200" style="max-width:780px" />
          </el-form-item>

          <el-form-item label="摘要" prop="summary">
            <el-input
              v-model="form.summary"
              type="textarea" :rows="3"
              placeholder="文章摘要，将显示在列表和详情页（选填）"
              maxlength="500" show-word-limit
              style="max-width:780px"
            />
          </el-form-item>

          <el-form-item label="封面图片" prop="coverUrl">
            <div class="cover-uploader" @click="triggerCoverUpload">
              <img v-if="form.coverUrl" :src="form.coverUrl" class="cover-preview" alt="封面图" />
              <div v-else class="cover-placeholder">
                <el-icon :size="32" color="#909399"><Plus /></el-icon>
                <span>点击上传封面图</span>
                <em>建议尺寸 1200×675 (16:9)</em>
              </div>
              <div v-if="form.coverUrl" class="cover-actions">
                <el-button size="small" type="primary" link @click.stop="triggerCoverUpload">更换</el-button>
                <el-button size="small" type="danger" link @click.stop="form.coverUrl = ''">删除</el-button>
              </div>
            </div>
            <input ref="coverInputRef" type="file" accept="image/*" style="display:none" @change="handleCoverUpload" />
          </el-form-item>
        </div>

        <div class="form-card">
          <el-form-item label="正文内容" prop="content">
            <RichEditor v-model="form.content" :show-error="!form.content" height="500px" />
          </el-form-item>
        </div>

        <div class="form-card">
          <el-form-item label="发布部门">
            <el-input v-model="form.deptName" placeholder="发布部门名称（选填）" style="width:320px" />
          </el-form-item>

          <el-form-item label="来源">
            <el-input v-model="form.source" placeholder="文章来源（选填）" style="width:320px" />
          </el-form-item>

          <el-form-item label="标签">
            <el-input v-model="form.tags" placeholder="多个标签用英文逗号分隔（选填）" style="width:520px" />
          </el-form-item>

          <el-form-item label="附件">
            <div class="attachment-area">
              <el-upload
                :before-upload="beforeAttachmentUpload"
                :http-request="handleAttachmentUpload"
                :show-file-list="false"
                multiple
              >
                <el-button type="primary" plain><el-icon><Upload /></el-icon>上传附件</el-button>
              </el-upload>
              <div class="attachment-tip">支持 PDF、Word、Excel、PPT、压缩包等，单个文件不超过 50MB</div>
              <ul v-if="form.attachments && form.attachments.length" class="attachment-list">
                <li v-for="(att, idx) in form.attachments" :key="idx" class="attachment-row">
                  <div class="att-info">
                    <el-icon :color="getFileColor(att.fileType)"><Document /></el-icon>
                    <span class="att-name">{{ att.fileName }}</span>
                    <span class="att-size">{{ formatSize(att.fileSize) }}</span>
                  </div>
                  <el-button type="danger" link size="small" @click="removeAttachment(idx)">移除</el-button>
                </li>
              </ul>
            </div>
          </el-form-item>

          <el-form-item label="展示设置">
            <div class="display-settings">
              <el-checkbox v-model="form.isTop" :true-value="1" :false-value="0">置顶</el-checkbox>
              <el-checkbox v-model="form.isRecommend" :true-value="1" :false-value="0">推荐</el-checkbox>
              <el-checkbox v-model="form.isHot" :true-value="1" :false-value="0">热门</el-checkbox>
              <el-checkbox v-model="form.isHomeShow" :true-value="1" :false-value="0">首页显示</el-checkbox>
              <el-checkbox v-model="form.isCarousel" :true-value="1" :false-value="0">轮播展示</el-checkbox>
              <span class="setting-tip">（置顶、推荐、热门、轮播 需要管理员权限才会生效）</span>
            </div>
          </el-form-item>

          <el-form-item label="优先级">
            <el-input-number v-model="form.priority" :min="0" :max="9999" />
            <span style="margin-left:8px;color:#999;font-size:12px">数字越大，在列表中越靠前（置顶优先）</span>
          </el-form-item>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus, Upload, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import RichEditor from '@/components/RichEditor.vue'
import {
  getCmsAdminColumns, getCmsAdminArticleDetail,
  createCmsArticle, updateCmsArticle, uploadCmsImage
} from '@/api/index'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)
const columns = ref([])
const formRef = ref()
const coverInputRef = ref()

const canPublish = computed(() => ['district_admin', 'dept_admin', 'staff'].includes(userStore.roleCode))
const canDirectPublish = computed(() => ['super_admin', 'city_admin'].includes(userStore.roleCode))

const form = reactive({
  id: null,
  columnId: null,
  columnName: '',
  title: '',
  subTitle: '',
  summary: '',
  content: '',
  coverUrl: '',
  deptName: userStore.deptName || '',
  source: '',
  tags: '',
  priority: 0,
  isTop: 0,
  isRecommend: 0,
  isHot: 0,
  isHomeShow: 1,
  isCarousel: 0,
  status: 'draft',
  attachments: []
})

const rules = {
  columnId: [{ required: true, message: '请选择栏目', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  summary: [{ required: false, message: '请输入摘要', trigger: 'blur' }],
  coverUrl: [{ required: false, message: '请上传封面图', trigger: 'change' }],
  content: [{ required: false, message: '请输入正文内容', trigger: 'change' }]
}

const onColumnChange = (val) => {
  const c = columns.value.find(x => x.id === val)
  if (c) form.columnName = c.columnName
}

const triggerCoverUpload = () => {
  coverInputRef.value?.click()
}

const handleCoverUpload = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('封面图不能超过10MB')
    return
  }
  try {
    const res = await uploadCmsImage(file)
    if (res.code === 200 && res.data?.url) {
      form.coverUrl = res.data.url
      ElMessage.success('封面图上传成功')
    }
  } catch (err) {
    ElMessage.error('封面图上传失败')
  } finally {
    // 重置 input，允许重新上传同一文件
    e.target.value = ''
  }
}

const beforeAttachmentUpload = (file) => {
  if (file.size > 50 * 1024 * 1024) {
    ElMessage.warning('单个附件不能超过50MB')
    return false
  }
  return true
}

const handleAttachmentUpload = async (options) => {
  const file = options.file
  try {
    const res = await uploadCmsImage(file)
    if (res.code === 200 && res.data?.url) {
      const ext = file.name.split('.').pop().toLowerCase()
      form.attachments.push({
        fileName: file.name,
        fileUrl: res.data.url,
        fileSize: file.size,
        fileType: ext,
        downloadCount: 0,
        sortOrder: form.attachments.length + 1
      })
      ElMessage.success(`附件《${file.name}》上传成功`)
    }
  } catch (err) {
    ElMessage.error(`附件《${file.name}》上传失败`)
  }
}

const removeAttachment = (idx) => {
  form.attachments.splice(idx, 1)
}

const getFileColor = (type) => {
  if (!type) return '#666'
  const t = type.toLowerCase()
  if (t === 'pdf') return '#ef4444'
  if (t === 'doc' || t === 'docx') return '#2563eb'
  if (t === 'xls' || t === 'xlsx') return '#10b981'
  if (t === 'ppt' || t === 'pptx') return '#f97316'
  if (t === 'zip' || t === 'rar') return '#6366f1'
  return '#666'
}

const formatSize = (bytes) => {
  if (!bytes) return ''
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

const goBack = () => {
  router.back()
}

const save = async (status) => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    ElMessage.warning('请检查必填项')
    return
  }

  if (!form.content || form.content.trim() === '<p><br></p>') {
    ElMessage.warning('请输入正文内容')
    return
  }

  submitting.value = true
  try {
    const payload = { ...form, status }
    if (isEdit.value) {
      await updateCmsArticle(payload)
      ElMessage.success('更新成功')
    } else {
      await createCmsArticle(payload)
      ElMessage.success(status === 'published' ? '发布成功' : '保存成功')
    }
    router.push('/cms/admin/list')
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const fetchDetail = async (id) => {
  try {
    const res = await getCmsAdminArticleDetail(id)
    const data = res.data
    if (data) {
      Object.assign(form, {
        id: data.id,
        columnId: data.columnId,
        columnName: data.columnName,
        title: data.title,
        subTitle: data.subTitle || '',
        summary: data.summary || '',
        content: data.content || '',
        coverUrl: data.coverUrl || '',
        deptName: data.deptName || '',
        source: data.source || '',
        tags: data.tags || '',
        priority: data.priority || 0,
        isTop: data.isTop || 0,
        isRecommend: data.isRecommend || 0,
        isHot: data.isHot || 0,
        isHomeShow: data.isHomeShow === null ? 1 : data.isHomeShow,
        isCarousel: data.isCarousel || 0,
        status: data.status || 'draft',
        attachments: data.attachments || []
      })
    }
  } catch (e) {
    ElMessage.error('加载文章失败')
  }
}

onMounted(async () => {
  try {
    const res = await getCmsAdminColumns()
    columns.value = res.data || []
  } catch (e) { console.error(e) }
  if (route.params.id) {
    fetchDetail(route.params.id)
  }
})
</script>

<style scoped>
.cms-edit-page {
  display: flex; flex-direction: column; flex: 1; min-height: 0;
  height: 100%;
}
.page-header {
  background: #fff; padding: 12px 20px; border-radius: 8px;
  margin-bottom: 12px; display: flex; align-items: center;
  justify-content: space-between; flex-shrink: 0;
}
.header-title {
  display: flex; align-items: center; gap: 12px;
  font-size: 16px; font-weight: 600; color: #1a1a1a;
}
.header-actions { display: flex; gap: 8px; }

.edit-body {
  flex: 1; overflow: auto; padding-right: 4px;
}

.form-card {
  background: #fff; padding: 20px 24px;
  border-radius: 8px; margin-bottom: 12px;
}

.cover-uploader {
  position: relative; width: 360px; height: 200px;
  border: 1px dashed #d9d9d9; border-radius: 8px;
  cursor: pointer; overflow: hidden; transition: all 0.2s;
  display: flex; align-items: center; justify-content: center;
  background: #fafafa;
}
.cover-uploader:hover { border-color: #1a56db; background: #f0f5ff; }
.cover-preview { width: 100%; height: 100%; object-fit: cover; }
.cover-placeholder {
  display: flex; flex-direction: column; align-items: center; gap: 6px;
  color: #909399; font-size: 13px;
}
.cover-placeholder em {
  font-style: normal; font-size: 11px; color: #c0c4cc;
}
.cover-actions {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: rgba(0,0,0,0.5); padding: 6px 12px;
  display: flex; justify-content: center; gap: 12px;
  opacity: 0; transition: opacity 0.15s;
}
.cover-uploader:hover .cover-actions { opacity: 1; }

.attachment-area { width: 100%; }
.attachment-tip { color: #999; font-size: 12px; margin-top: 6px; }
.attachment-list { list-style: none; padding: 0; margin: 12px 0 0; width: 100%; }
.attachment-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 8px 12px; background: #fafbff; border-radius: 6px;
  margin-bottom: 6px;
}
.att-info { display: flex; align-items: center; gap: 8px; }
.att-name { font-size: 13px; color: #333; }
.att-size { font-size: 12px; color: #999; }

.display-settings { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; }
.setting-tip { color: #999; font-size: 12px; }
</style>
