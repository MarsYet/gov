<template>
  <div class="gov-apply">
    <div class="gov-apply-header">
      <h2 class="gov-apply-title">政务服务事项申请</h2>
      <p class="gov-apply-subtitle">请按步骤填写申请信息，* 为必填项</p>
      <div v-if="serviceItem.itemName" class="selected-item">
        <el-tag type="primary" size="large">
          <el-icon><Document /></el-icon> {{ serviceItem.itemName }}
        </el-tag>
        <el-tag v-if="serviceItem.targetAudience" :type="audienceTagType" size="small" style="margin-left:8px">
          {{ serviceItem.targetAudience }}
        </el-tag>
        <el-tag v-if="serviceItem.serviceType" type="info" size="small" style="margin-left:4px">
          {{ serviceItem.serviceType }}
        </el-tag>
      </div>
    </div>

    <!-- 事项信息卡片 -->
    <div v-if="serviceItem.itemName" class="item-info-card">
      <div class="info-row">
        <span class="info-label">办理时限：</span>
        <span class="info-value">{{ serviceItem.processingTime || '5个工作日' }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">办理地点：</span>
        <span class="info-value">{{ serviceItem.officeAddress || '政务服务中心' }}</span>
      </div>
      <div class="info-row" v-if="serviceItem.applyConditions">
        <span class="info-label">办理条件：</span>
        <span class="info-value">{{ serviceItem.applyConditions }}</span>
      </div>
      <div class="info-row" v-if="requiredMaterials.length > 0">
        <span class="info-label">所需材料：</span>
        <div class="materials-tags">
          <el-tag v-for="(m, i) in requiredMaterials" :key="i" size="small" effect="plain" type="warning">{{ m }}</el-tag>
        </div>
      </div>
      <!-- 流程节点预览 -->
      <div class="info-row" v-if="flowSteps.length > 0">
        <span class="info-label">办理流程：</span>
        <div class="flow-preview">
          <div v-for="(s, i) in flowSteps" :key="i" class="flow-node">
            <span class="flow-node-num">{{ i + 1 }}</span>
            <span class="flow-node-text">{{ s }}</span>
            <span v-if="i < flowSteps.length - 1" class="flow-arrow">→</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 进度条 -->
    <div class="progress-wrapper">
      <div class="progress-steps">
        <span :class="['progress-step', { done: step > 0, active: step === 0 }]">选择区域</span>
        <span class="progress-dash" :class="{ done: step > 0 }" />
        <span :class="['progress-step', { done: step > 1, active: step === 1 }]">填写信息</span>
        <span class="progress-dash" :class="{ done: step > 1 }" />
        <span :class="['progress-step', { done: step > 2, active: step === 2 }]">上传材料</span>
        <span class="progress-dash" :class="{ done: step > 2 }" />
        <span :class="['progress-step', { done: step > 3, active: step === 3 }]">确认提交</span>
      </div>
      <el-progress :percentage="progressPercent" :stroke-width="6" :show-text="false" />
    </div>

    <!-- 步骤0：选择区域 -->
    <div v-show="step === 0" class="step-panel">
      <el-card shadow="never" class="step-card">
        <template #header><span class="step-card-title">选择办理区域</span></template>
        <el-form label-width="100px">
          <el-form-item label="办理区域" required>
            <el-select v-model="form.districtId" placeholder="请选择办理区域" style="width:100%" @change="onDistrictChange" filterable>
              <el-option v-for="d in districts" :key="d.id" :label="d.districtName" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="受理部门">
            <div class="auto-dept-info">
              <el-icon><InfoFilled /></el-icon>
              <span>系统将根据事项类型自动分配对应部门（{{ serviceItem.deptName || '自动匹配' }}）</span>
            </div>
          </el-form-item>
        </el-form>
        <div v-if="form.districtId" class="selected-tags">
          <el-tag type="success" size="large" closable @close="form.districtId=null;form.districtName=''">
            <el-icon><MapLocation /></el-icon> {{ form.districtName }}
          </el-tag>
        </div>
      </el-card>
      <div class="step-actions">
        <el-button type="primary" size="large" @click="nextStep" :disabled="!form.districtId">
          下一步 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 步骤1：填写申请信息（根据服务对象差异化） -->
    <div v-show="step === 1" class="step-panel">
      <el-card shadow="never" class="step-card">
        <template #header>
          <span class="step-card-title">填写申请信息</span>
          <el-tag :type="audienceTagType" size="small" style="margin-left:12px">{{ isEnterprise ? '企业服务' : '个人服务' }}</el-tag>
        </template>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width:700px">
          <!-- 企业表单 -->
          <template v-if="isEnterprise">
            <el-form-item label="企业名称" prop="companyName">
              <el-input v-model="form.companyName" placeholder="请输入企业全称" />
            </el-form-item>
            <el-form-item label="法人代表" prop="legalPerson">
              <el-input v-model="form.legalPerson" placeholder="请输入法人代表姓名" />
            </el-form-item>
            <el-form-item label="营业执照号" prop="businessLicense">
              <el-input v-model="form.businessLicense" placeholder="请输入统一社会信用代码" maxlength="18" />
            </el-form-item>
            <el-form-item label="联系人" prop="applicantName">
              <el-input v-model="form.applicantName" placeholder="请输入经办人姓名" />
            </el-form-item>
            <el-form-item label="联系人身份证" prop="idCard">
              <div style="display:flex;gap:8px;width:100%">
                <el-input v-model="form.idCard" placeholder="经办人身份证号码" maxlength="18" style="flex:1" />
                <el-button type="primary" @click="startFaceRecognition" :loading="faceRecognizing">
                  <el-icon><Camera /></el-icon>人脸识别
                </el-button>
              </div>
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="所在地区" prop="region">
              <el-cascader
                v-model="form.region"
                :options="regionData"
                :props="{ expandTrigger: 'hover', emitPath: true }"
                placeholder="请选择省/市/区"
                clearable filterable
                style="width:100%"
              />
            </el-form-item>
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入街道、楼栋、门牌号" />
            </el-form-item>
          </template>
          <!-- 个人表单 -->
          <template v-else>
            <el-form-item label="申请人姓名" prop="applicantName">
              <el-input v-model="form.applicantName" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="身份证号" prop="idCard">
              <div style="display:flex;gap:8px;width:100%">
                <el-input v-model="form.idCard" placeholder="18位身份证号码" maxlength="18" style="flex:1" />
                <el-button type="primary" @click="startFaceRecognition" :loading="faceRecognizing">
                  <el-icon><Camera /></el-icon>人脸识别
                </el-button>
              </div>
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="所在地区" prop="region">
              <el-cascader
                v-model="form.region"
                :options="regionData"
                :props="{ expandTrigger: 'hover', emitPath: true }"
                placeholder="请选择省/市/区"
                clearable filterable
                style="width:100%"
              />
            </el-form-item>
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入街道、楼栋、门牌号等详细信息" />
            </el-form-item>
          </template>
          <el-form-item label="申请内容" prop="content">
            <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请详细描述申请事项的具体内容..." maxlength="2000" show-word-limit />
          </el-form-item>
          <el-form-item label="紧急程度" prop="urgency">
            <el-radio-group v-model="form.urgency">
              <el-radio-button value="普通">普通</el-radio-button>
              <el-radio-button value="紧急">紧急</el-radio-button>
              <el-radio-button value="特急">特急</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </el-card>
      <div class="step-actions">
        <el-button size="large" @click="step--">上一步</el-button>
        <el-button type="primary" size="large" @click="validateStep1">
          下一步 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 步骤2：上传材料（显示所需材料清单） -->
    <div v-show="step === 2" class="step-panel">
      <el-card shadow="never" class="step-card">
        <template #header><span class="step-card-title">上传申请材料</span></template>
        <!-- 所需材料清单 -->
        <div v-if="requiredMaterials.length > 0" class="materials-checklist">
          <h4>📋 本事项所需材料（共{{ requiredMaterials.length }}项）</h4>
          <div class="materials-list">
            <div v-for="(m, i) in requiredMaterials" :key="i" class="material-check-item">
              <el-icon :color="isMaterialUploaded(m) ? '#67c23a' : '#e6a23c'">
                <component :is="isMaterialUploaded(m) ? 'CircleCheck' : 'Warning'" />
              </el-icon>
              <span :class="{ uploaded: isMaterialUploaded(m) }">{{ i + 1 }}. {{ m }}</span>
            </div>
          </div>
        </div>
        <div class="upload-section">
          <el-upload
            ref="uploadRef"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :before-upload="beforeUpload"
            :on-success="onUploadSuccess"
            :on-error="onUploadError"
            :file-list="fileList"
            :limit="10"
            multiple
            drag
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 jpg/png/pdf/doc 格式，单个文件不超过 10MB，最多 10 个文件
              </div>
            </template>
          </el-upload>
          <div v-if="uploadedFiles.length > 0" class="uploaded-files">
            <h4>已上传文件 ({{ uploadedFiles.length }})</h4>
            <div v-for="(file, index) in uploadedFiles" :key="index" class="file-item">
              <el-icon><Document /></el-icon>
              <span class="file-name">{{ file.name }}</span>
              <el-button type="danger" size="small" @click="removeFile(index)">删除</el-button>
            </div>
          </div>
        </div>
      </el-card>
      <div class="step-actions">
        <el-button size="large" @click="step--">上一步</el-button>
        <el-button type="primary" size="large" @click="nextStep">
          下一步 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 步骤3：确认提交 -->
    <div v-show="step === 3" class="step-panel">
      <el-card shadow="never" class="step-card">
        <template #header><span class="step-card-title">确认申请信息</span></template>
        <div class="confirm-info">
          <h4>基本信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="事项名称">{{ serviceItem.itemName || '未选择' }}</el-descriptions-item>
            <el-descriptions-item label="服务对象">
              <el-tag :type="audienceTagType" size="small">{{ serviceItem.targetAudience || '个人' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="办理区域">{{ form.districtName }}</el-descriptions-item>
            <el-descriptions-item label="受理部门">{{ serviceItem.deptName || '系统自动分配' }}</el-descriptions-item>
            <template v-if="isEnterprise">
              <el-descriptions-item label="企业名称">{{ form.companyName }}</el-descriptions-item>
              <el-descriptions-item label="法人代表">{{ form.legalPerson }}</el-descriptions-item>
              <el-descriptions-item label="营业执照号">{{ form.businessLicense }}</el-descriptions-item>
              <el-descriptions-item label="经办人">{{ form.applicantName }}</el-descriptions-item>
            </template>
            <template v-else>
              <el-descriptions-item label="申请人">{{ form.applicantName }}</el-descriptions-item>
              <el-descriptions-item label="身份证号">{{ form.idCard }}</el-descriptions-item>
            </template>
            <el-descriptions-item label="联系电话">{{ form.contactPhone }}</el-descriptions-item>
            <el-descriptions-item label="紧急程度">{{ form.urgency }}</el-descriptions-item>
          </el-descriptions>
          
          <h4 style="margin-top: 24px;">申请内容</h4>
          <div class="content-preview">{{ form.content }}</div>
          
          <h4 style="margin-top: 24px;">上传材料 ({{ uploadedFiles.length }} 个文件)</h4>
          <div v-if="uploadedFiles.length > 0" class="files-preview">
            <div v-for="(file, index) in uploadedFiles" :key="index" class="file-preview-item">
              <el-icon><Document /></el-icon>
              <span>{{ file.name }}</span>
            </div>
          </div>
          <div v-else class="no-files">未上传任何材料</div>

          <!-- 办理流程预览 -->
          <h4 style="margin-top: 24px;">办理流程</h4>
          <div class="confirm-flow">
            <div v-for="(s, i) in flowSteps" :key="i" class="confirm-flow-step">
              <span class="confirm-flow-num">{{ i + 1 }}</span>
              <span>{{ s }}</span>
            </div>
          </div>
        </div>
        
        <el-checkbox v-model="agreed" style="margin-top: 24px;">
          我已阅读并同意《政务服务申请承诺书》，保证所填信息真实有效
        </el-checkbox>
      </el-card>
      <div class="step-actions">
        <el-button size="large" @click="step--">上一步</el-button>
        <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting" :disabled="!agreed">
          提交申请
        </el-button>
      </div>
    </div>

    <!-- 人脸识别模拟弹窗 -->
    <el-dialog v-model="faceDialogVisible" title="人脸识别验证" width="460px" :close-on-click-modal="false" destroy-on-close>
      <div class="face-recognition">
        <div class="face-camera" :class="{ scanning: faceScanning }">
          <div class="face-frame">
            <template v-if="faceScanning">
              <div class="face-scan-area">
                <div class="face-scan-line"></div>
                <div class="face-dot tl"></div><div class="face-dot tr"></div>
                <div class="face-dot bl"></div><div class="face-dot br"></div>
              </div>
              <p class="face-scan-text">正在扫描人脸...</p>
            </template>
            <template v-else>
              <div class="face-success-area">
                <el-icon :size="52" color="#67c23a"><SuccessFilled /></el-icon>
                <p class="face-name">{{ generatedName }}</p>
                <p class="face-id">{{ generatedIdCard }}</p>
              </div>
            </template>
          </div>
        </div>
        <p class="face-tip" v-if="!faceScanning">系统将自动填入识别到的身份信息</p>
      </div>
      <template #footer>
        <template v-if="faceScanning">
          <span class="face-waiting">请正对摄像头，保持面部清晰可见...</span>
        </template>
        <template v-else>
          <el-button @click="faceDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmFaceRecognition">确认并使用</el-button>
        </template>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, MapLocation, UploadFilled, Document, InfoFilled, CircleCheck, Warning, Camera, SuccessFilled } from '@element-plus/icons-vue'
import { createWorkorder, getDistricts, getServiceItemDetail } from '@/api'
import { useUserStore } from '@/store/user'
import { regionData } from '@/data/region-data'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const step = ref(0)

const progressPercent = computed(() => Math.round((step.value / 3) * 100))

// ========== 人脸识别模拟 ==========
const faceDialogVisible = ref(false)
const faceScanning = ref(false)
const faceRecognizing = ref(false)
const generatedName = ref('')
const generatedIdCard = ref('')

// ========== 行政区划地址 ==========
const fullAddress = computed(() => {
  const region = form.region
  if (!region || region.length === 0) return ''
  const labels = []
  let nodes = regionData
  for (const val of region) {
    const node = nodes.find(n => n.value === val)
    if (node) {
      labels.push(node.label)
      nodes = node.children || []
    }
  }
  return labels.join('') + (form.address ? ' ' + form.address : '')
})

const surnames = ['赵','钱','孙','李','周','吴','郑','王','冯','陈','褚','卫','蒋','沈','韩','杨','朱','秦','尤','许','何','吕','施','张','孔','曹','严','华','金','魏','陶','姜','戚','谢','邹','喻','柏','水','窦','章','云','苏','潘','葛','奚','范','彭','郎']
const maleNames = ['伟','强','磊','洋','勇','军','杰','涛','明','鹏','飞','刚','华','斌','宇','浩','然','博','文','辉']
const femaleNames = ['芳','敏','静','丽','婷','雪','玲','娜','秀','娟','霞','艳','慧','洁','兰','凤','英','梅','红','云']

function randomIdCard() {
  const areaCodes = ['510104','510105','510106','510107','510108','510112','510113','510114','510115','510116','510117','510121','510129','510131','510181','510182','510184']
  const area = areaCodes[Math.floor(Math.random() * areaCodes.length)]
  const year = 1965 + Math.floor(Math.random() * 40)
  const month = String(Math.floor(Math.random() * 12) + 1).padStart(2,'0')
  const day = String(Math.floor(Math.random() * 28) + 1).padStart(2,'0')
  const seq = String(Math.floor(Math.random() * 999)).padStart(3,'0')
  const prefix = area + year + month + day + seq
  const weights = [7,9,10,5,8,4,2,1,6,3,7,9,10,5,8,4,2]
  const checkCodes = '10X98765432'
  let sum = 0
  for (let i = 0; i < 17; i++) sum += parseInt(prefix[i]) * weights[i]
  return prefix + checkCodes[sum % 11]
}

function randomName() {
  const surname = surnames[Math.floor(Math.random() * surnames.length)]
  const isMale = Math.random() > 0.5
  const names = isMale ? maleNames : femaleNames
  const name1 = names[Math.floor(Math.random() * names.length)]
  const name2 = Math.random() > 0.4 ? names[Math.floor(Math.random() * names.length)] : ''
  return surname + name1 + name2
}

const startFaceRecognition = () => {
  generatedName.value = randomName()
  generatedIdCard.value = randomIdCard()
  faceScanning.value = true
  faceDialogVisible.value = true
  setTimeout(() => { faceScanning.value = false }, 2000)
}

const confirmFaceRecognition = () => {
  form.applicantName = generatedName.value
  form.idCard = generatedIdCard.value
  faceDialogVisible.value = false
  ElMessage.success('人脸识别成功，身份信息已自动填入')
}
const formRef = ref(null)
const uploadRef = ref(null)
const submitting = ref(false)
const agreed = ref(false)

// 事项详情
const serviceItem = ref({})

// 判断是否企业服务
const isEnterprise = computed(() => {
  const ta = serviceItem.value.targetAudience
  return ta === '企业' || ta === '法人'
})

const audienceTagType = computed(() => {
  const ta = serviceItem.value.targetAudience
  if (ta === '企业') return 'danger'
  if (ta === '法人') return 'warning'
  return 'primary'
})

// 所需材料
const requiredMaterials = computed(() => {
  if (!serviceItem.value.requiredMaterials) return []
  try {
    const parsed = typeof serviceItem.value.requiredMaterials === 'string'
      ? JSON.parse(serviceItem.value.requiredMaterials)
      : serviceItem.value.requiredMaterials
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

// 办理流程
const flowSteps = computed(() => {
  if (!serviceItem.value.processingFlow) return []
  try {
    const parsed = typeof serviceItem.value.processingFlow === 'string'
      ? JSON.parse(serviceItem.value.processingFlow)
      : serviceItem.value.processingFlow
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

// 判断材料是否已上传
const isMaterialUploaded = (materialName) => {
  return uploadedFiles.value.some(f => f.name.includes(materialName) || materialName.includes(f.name.replace(/\.[^.]+$/, '')))
}

const form = reactive({
  itemId: route.query.itemId,
  categoryId: route.query.categoryId,
  categoryName: route.query.categoryName,
  targetAudience: '',
  districtId: null,
  districtName: '',
  applicantName: '',
  idCard: '',
  contactPhone: '',
  region: [],
  address: '',
  content: '',
  urgency: '普通',
  // 企业字段
  companyName: '',
  legalPerson: '',
  businessLicense: ''
})

// 动态校验规则
const rules = computed(() => {
  const base = {
    contactPhone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
    ],
    region: [{ required: true, message: '请选择所在地区', trigger: 'change' }],
    address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
    content: [{ required: true, message: '请输入申请内容', trigger: 'blur' }]
  }
  if (isEnterprise.value) {
    return {
      companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
      legalPerson: [{ required: true, message: '请输入法人代表', trigger: 'blur' }],
      businessLicense: [
        { required: true, message: '请输入营业执照号', trigger: 'blur' },
        { pattern: /^[0-9A-Z]{18}$/, message: '统一社会信用代码格式不正确', trigger: 'blur' }
      ],
      applicantName: [{ required: true, message: '请输入经办人姓名', trigger: 'blur' }],
      ...base
    }
  }
  return {
    applicantName: [{ required: true, message: '请输入申请人姓名', trigger: 'blur' }],
    idCard: [
      { required: true, message: '请输入身份证号', trigger: 'blur' },
      { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' }
    ],
    ...base
  }
})

const districts = ref([])
const fileList = ref([])
const uploadedFiles = ref([])

const uploadUrl = '/api/upload/material'
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 加载事项详情
const loadServiceItem = async () => {
  if (!route.query.itemId) return
  try {
    const res = await getServiceItemDetail(route.query.itemId)
    if (res.data) {
      serviceItem.value = res.data
      form.targetAudience = res.data.targetAudience || '个人'
      // 回填分类信息，防止 route.query 丢失导致提交失败
      if (!form.categoryId) form.categoryId = res.data.categoryId
      if (!form.categoryName) form.categoryName = res.data.categoryName
      if (res.data.itemId) form.itemId = res.data.itemId
    }
  } catch (e) {
    console.error('加载事项详情失败:', e)
  }
}

const loadDistricts = async () => {
  try {
    const res = await getDistricts()
    districts.value = res.data || []
  } catch (error) {
    console.error('加载区域列表失败:', error)
  }
}

const onDistrictChange = (id) => {
  const district = districts.value.find(d => d.id === id)
  form.districtName = district?.districtName || ''
}

const nextStep = () => { step.value++ }

const validateStep1 = () => {
  formRef.value.validate((valid) => {
    if (valid) step.value++
  })
}

const beforeUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) ElMessage.error('文件大小不能超过 10MB')
  return isLt10M
}

const onUploadSuccess = (response, file) => {
  if (response.code === 200) {
    const url = typeof response.data === 'string' ? response.data : response.data?.url
    if (url) {
      uploadedFiles.value.push({ name: file.name, url })
      ElMessage.success('上传成功')
    } else {
      ElMessage.error('上传返回数据异常')
      uploadRef.value.clearFiles()
    }
  } else {
    ElMessage.error(response.message || '上传失败')
    uploadRef.value.clearFiles()
  }
}

const onUploadError = () => { ElMessage.error('上传失败') }

const removeFile = (index) => { uploadedFiles.value.splice(index, 1) }

const handleSubmit = async () => {
  if (!agreed.value) {
    ElMessage.warning('请先阅读并同意承诺书')
    return
  }
  submitting.value = true
  try {
    const data = {
      ...form,
      address: fullAddress.value,
      title: serviceItem.value.itemName || '政务服务申请',
      contactName: form.applicantName,
      attachUrls: uploadedFiles.value.map(f => f.url),
      materialsJson: uploadedFiles.value.length > 0 ? JSON.stringify(uploadedFiles.value) : null
    }
    await createWorkorder(data)
    ElMessage.success('申请提交成功')
    router.push('/workorder/my-applications')
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadServiceItem()
  loadDistricts()
})
</script>

<style scoped>
.gov-apply {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}
.gov-apply-header {
  text-align: center;
  margin-bottom: 24px;
}
.gov-apply-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 8px;
}
.gov-apply-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0 0 16px;
}
.selected-item {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 4px;
}

/* 事项信息卡片 */
.item-info-card {
  background: linear-gradient(135deg, #f0f7ff 0%, #e8f4f8 100%);
  border: 1px solid #d0e8f7;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 24px;
}
.info-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 14px;
  line-height: 1.6;
}
.info-row:last-child { margin-bottom: 0; }
.info-label {
  color: #666;
  flex-shrink: 0;
  min-width: 80px;
}
.info-value { color: #333; }
.materials-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

/* 流程预览 */
.flow-preview {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}
.flow-node {
  display: flex;
  align-items: center;
  gap: 4px;
}
.flow-node-num {
  width: 22px;
  height: 22px;
  background: #1a56db;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}
.flow-node-text {
  font-size: 13px;
  color: #333;
}
.flow-arrow {
  color: #999;
  font-size: 14px;
  margin: 0 2px;
}

.progress-wrapper { margin-bottom: 24px; }
.progress-steps { display: flex; align-items: center; margin-bottom: 10px; }
.progress-step { font-size: 13px; color: #c0c4cc; white-space: nowrap; flex-shrink: 0; }
.progress-step.active { color: #1a56db; font-weight: 600; }
.progress-step.done { color: #67c23a; }
.progress-dash { flex: 1; height: 2px; background: #e4e7ed; min-width: 16px; margin: 0 8px; align-self: center; }
.progress-dash.done { background: #67c23a; }
.step-panel { animation: fadeIn 0.3s ease-in; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

/* 人脸识别 */
.face-recognition { text-align: center; }
.face-camera { padding: 40px 20px; background: #1a1a2e; border-radius: 16px; min-height: 260px; display: flex; align-items: center; justify-content: center; }
.face-frame { width: 100%; }
.face-scan-area { position: relative; width: 180px; height: 210px; margin: 0 auto; border: 2px solid rgba(255,255,255,.35); border-radius: 16px; overflow: hidden; }
.face-scan-line { position: absolute; top: 0; left: 0; right: 0; height: 3px; background: linear-gradient(90deg, transparent, #67c23a, transparent); animation: scanDown 1.5s ease-in-out infinite; }
@keyframes scanDown { 0% { top: 0; } 100% { top: 100%; } }
.face-dot { position: absolute; width: 12px; height: 12px; border: 2px solid #67c23a; background: transparent; }
.face-dot.tl { top: -1px; left: -1px; border-right: none; border-bottom: none; border-radius: 4px 0 0 0; }
.face-dot.tr { top: -1px; right: -1px; border-left: none; border-bottom: none; border-radius: 0 4px 0 0; }
.face-dot.bl { bottom: -1px; left: -1px; border-right: none; border-top: none; border-radius: 0 0 0 4px; }
.face-dot.br { bottom: -1px; right: -1px; border-left: none; border-top: none; border-radius: 0 0 4px 0; }
.face-scan-text { color: #ccc; font-size: 14px; margin-top: 16px; }
.face-success-area { padding: 20px 0; }
.face-success-area .el-icon { margin-bottom: 12px; }
.face-name { font-size: 22px; font-weight: 600; color: #fff; margin: 8px 0 4px; }
.face-id { font-size: 15px; color: #a0aec0; letter-spacing: 2px; }
.face-tip { text-align: center; color: #909399; font-size: 13px; margin-top: 12px; }
.face-waiting { color: #a0aec0; font-size: 13px; }
.step-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 24px;
}
.step-card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}
.selected-tags {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  flex-wrap: wrap;
}
.step-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 32px;
}

/* 材料清单 */
.materials-checklist {
  background: #fffbe6;
  border: 1px solid #ffe58f;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 20px;
}
.materials-checklist h4 {
  margin: 0 0 12px;
  font-size: 15px;
  color: #ad6800;
}
.materials-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.material-check-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #614700;
}
.material-check-item .uploaded {
  color: #67c23a;
  text-decoration: line-through;
}

.upload-section { padding: 20px; }
.uploaded-files { margin-top: 24px; }
.uploaded-files h4 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1a1a1a;
}
.file-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  margin-bottom: 8px;
}
.file-name { flex: 1; font-size: 14px; color: #333; }

.confirm-info {
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
}
.confirm-info h4 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1a1a1a;
}
.content-preview {
  padding: 16px;
  background: #fff;
  border-radius: 6px;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  white-space: pre-wrap;
}
.files-preview {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.file-preview-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #fff;
  border-radius: 6px;
  font-size: 14px;
  color: #333;
}
.no-files {
  padding: 20px;
  text-align: center;
  color: #999;
  background: #fff;
  border-radius: 6px;
}

/* 确认页流程 */
.confirm-flow {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.confirm-flow-step {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: #fff;
  border-radius: 6px;
  font-size: 14px;
  color: #333;
}
.confirm-flow-num {
  width: 24px;
  height: 24px;
  background: #1a56db;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.auto-dept-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #f0f9ff;
  border-radius: 6px;
  color: #0369a1;
  font-size: 14px;
}
.auto-dept-info .el-icon { font-size: 16px; }
</style>
