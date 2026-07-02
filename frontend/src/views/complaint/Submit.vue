<template>
  <div class="complaint-submit">
    <div class="page-header">
      <h1 class="page-title">投诉/建议/举报/反映</h1>
      <p class="page-subtitle">请如实反映问题，我们将尽快处理</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="submit-form">
      <!-- 类型选择 -->
      <el-form-item label="类型" prop="type">
        <el-radio-group v-model="form.type" size="large">
          <el-radio-button value="complaint">
            <el-icon><Warning /></el-icon> 投诉
          </el-radio-button>
          <el-radio-button value="suggestion">
            <el-icon><ChatLineSquare /></el-icon> 建议
          </el-radio-button>
          <el-radio-button value="report">
            <el-icon><Document /></el-icon> 举报
          </el-radio-button>
          <el-radio-button value="reflection">
            <el-icon><InfoFilled /></el-icon> 反映
          </el-radio-button>
        </el-radio-group>
      </el-form-item>

      <!-- 标题 -->
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入标题" maxlength="100" show-word-limit />
      </el-form-item>

      <!-- 内容 -->
      <el-form-item label="详细内容" prop="content">
        <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请详细描述问题或建议..." maxlength="2000" show-word-limit />
      </el-form-item>

      <!-- 区域 -->
      <el-form-item label="所属区域" prop="districtId">
        <el-select v-model="form.districtId" placeholder="请选择区域" style="width: 100%">
          <el-option v-for="d in districts" :key="d.id" :label="d.districtName" :value="d.id" />
        </el-select>
      </el-form-item>

      <!-- 分类 -->
      <el-form-item label="问题分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
        </el-select>
      </el-form-item>

      <!-- 优先级 -->
      <el-form-item label="紧急程度">
        <el-radio-group v-model="form.priority">
          <el-radio value="normal">普通</el-radio>
          <el-radio value="urgent">紧急</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 附件 -->
      <el-form-item label="附件">
        <el-upload
          :action="uploadUrl"
          :headers="uploadHeaders"
          :before-upload="beforeUpload"
          :on-success="onUploadSuccess"
          :on-remove="onUploadRemove"
          :file-list="fileList"
          list-type="picture-card"
          accept="image/*"
        >
          <el-icon><Plus /></el-icon>
        </el-upload>
        <div class="upload-tip">支持 JPG、PNG 格式，单张不超过 5MB</div>
      </el-form-item>

      <!-- 提交按钮 -->
      <el-form-item>
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
          提交
        </el-button>
        <el-button size="large" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Warning, ChatLineSquare, Document, InfoFilled, Plus } from '@element-plus/icons-vue'
import { getDistricts, getCategories, submitComplaint, uploadImage } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const submitting = ref(false)
const districts = ref([])
const categories = ref([])
const fileList = ref([])
const attachUrls = ref([])

const form = ref({
  type: 'complaint',
  title: '',
  content: '',
  districtId: null,
  categoryId: null,
  priority: 'normal'
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入详细内容', trigger: 'blur' }],
  districtId: [{ required: true, message: '请选择区域', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const uploadUrl = uploadImage ? '/api/upload/image' : ''
const uploadHeaders = { Authorization: `Bearer ${userStore.token}` }

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const onUploadSuccess = (response) => {
  if (response.code === 200) {
    attachUrls.value.push(response.data.url)
  }
}

const onUploadRemove = (file) => {
  const url = file.response?.data?.url
  if (url) {
    attachUrls.value = attachUrls.value.filter(u => u !== url)
  }
}

const loadDistricts = async () => {
  try {
    const res = await getDistricts()
    districts.value = res.data || []
  } catch (e) {
    console.error('加载区域失败', e)
  }
}

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = {
        ...form.value,
        attachUrls: attachUrls.value.length > 0 ? JSON.stringify(attachUrls.value) : null
      }
      await submitComplaint(data)
      ElMessage.success('提交成功，我们将尽快处理')
      router.push('/complaint/my')
    } catch (e) {
      ElMessage.error('提交失败：' + (e.message || '未知错误'))
    } finally {
      submitting.value = false
    }
  })
}

const handleReset = () => {
  formRef.value?.resetFields()
  fileList.value = []
  attachUrls.value = []
}

onMounted(() => {
  loadDistricts()
  loadCategories()
})
</script>

<style scoped>
.complaint-submit {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 8px;
}

.page-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.submit-form {
  background: #fff;
  padding: 32px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}
</style>
