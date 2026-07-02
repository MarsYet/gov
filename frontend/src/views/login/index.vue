<template>
  <div class="login-wrapper">
    <div class="login-bg">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
    </div>
    <div class="login-container">
      <div class="login-header">
        <div class="login-emblem"><img :src="LOGIN_EMBLEM" alt="政务系统标志" class="emblem-img" /></div>
        <h1 class="login-title">成都市智慧政务工单管理系统</h1>
        <p class="login-subtitle">Chengdu Smart Government Work Order Management System</p>
      </div>
      <div class="login-card">
        <h2 class="card-title">{{ isRegister ? '市民注册' : '用户登录' }}</h2>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item v-if="false && !isRegister" prop="captcha">
            <el-input v-model="form.captcha" placeholder="请输入验证码" :prefix-icon="Key" style="width:58%">
            </el-input>
            <img :src="captchaImage" class="captcha-img" @click="refreshCaptcha" title="点击刷新验证码" />
          </el-form-item>
          <el-form-item v-if="isRegister" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item v-if="isRegister" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" :prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item v-if="isRegister" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" :prefix-icon="Phone" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handleSubmit">
              {{ isRegister ? '注册' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>
        <div class="login-tips">
          <span>{{ isRegister ? '已有账号？' : '没有账号？' }}</span>
          <el-button type="primary" link @click="toggleMode">
            {{ isRegister ? '去登录' : '市民注册' }}
          </el-button>
        </div>
        <div class="test-accounts" v-if="!isRegister">
          <el-divider><span style="font-size:12px;color:#9ca3af">测试账号</span></el-divider>
          <div style="font-size:12px;color:#9ca3af;line-height:1.8">
            <p>超级管理员: admin / 123456</p>
            <p>市级管理员: cityadmin1 / 123456</p>
            <p>区管理员: da510104 / 123456</p>
            <p>部门管理员: dm510104_city_management / 123456</p>
            <p>工作人员: st510104_city_management1 / 123456</p>
            <p>市民: cdjqsm1 / 123456</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Phone, Key } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { register, getCaptcha } from '@/api/index'
import { LOGIN_EMBLEM } from '@/assets/images'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const isRegister = ref(false)
const captchaImage = ref('')
const captchaKey = ref('')

const form = reactive({ username: '', password: '', confirmPassword: '', realName: '', phone: '', captcha: '' })

const rules = computed(() => {
  const base = {
    username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
  }
  if (isRegister.value) {
    return {
      ...base,
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        { validator: (rule, value, callback) => { if (value !== form.password) callback(new Error('两次密码不一致')); else callback() }, trigger: 'blur' }
      ],
      realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
      phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
    }
  }
  return { ...base, captcha: [{ required: false, message: '请输入验证码', trigger: 'blur' }] }
})

function toggleMode() {
  isRegister.value = !isRegister.value
  Object.keys(form).forEach(k => form[k] = '')
  formRef.value?.resetFields()
  if (!isRegister.value) fetchCaptcha()
}

async function fetchCaptcha() {
  try {
    const res = await getCaptcha()
    captchaImage.value = res.data.captchaImage
    captchaKey.value = res.data.captchaKey
  } catch (e) { /* ignore */ }
}

function refreshCaptcha() {
  form.captcha = ''
  fetchCaptcha()
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      if (isRegister.value) {
        await register({ username: form.username, password: form.password, realName: form.realName, phone: form.phone })
        ElMessage.success('注册成功，请登录')
        toggleMode()
      } else {
        await userStore.login(form.username, form.password)
        ElMessage.success('登录成功')
        router.push(route.query.redirect || (userStore.isCitizen ? '/portal' : '/dashboard'))
      }
    } catch (err) { /* handled by interceptor */ }
    finally { loading.value = false }
  })
}

onMounted(() => {
  if (!isRegister.value) fetchCaptcha()
})
</script>

<style scoped>
.login-wrapper { width:100%; height:100vh; display:flex; align-items:center; justify-content:center; background:#f0f2f5; position:relative; overflow:hidden; }
.login-bg { position:absolute; inset:0; }
.bg-shape { position:absolute; border-radius:50%; opacity:.06; }
.shape-1 { width:600px; height:600px; background:#1e3a5f; top:-200px; right:-100px; }
.shape-2 { width:400px; height:400px; background:#2563eb; bottom:-100px; left:-100px; }
.shape-3 { width:300px; height:300px; background:#1e3a5f; bottom:50px; right:200px; }
.login-container { position:relative; z-index:1; width:420px; }
.login-header { text-align:center; margin-bottom:24px; }
.login-emblem { width:72px; height:72px; border-radius:16px; display:flex; align-items:center; justify-content:center; margin:0 auto 16px; box-shadow:0 4px 12px rgba(30,58,95,0.3); overflow:hidden; }
.emblem-img { width:100%; height:100%; object-fit:cover; border-radius:16px; }
.login-title { font-size:22px; color:#1e3a5f; margin:0 0 4px; }
.login-subtitle { font-size:12px; color:#9ca3af; margin:0; }
.login-card { background:#fff; border-radius:12px; padding:32px; box-shadow:0 4px 20px rgba(0,0,0,0.08); }
.card-title { text-align:center; font-size:18px; color:#1e3a5f; margin:0 0 24px; }
.login-btn { width:100%; }
.login-tips { text-align:center; margin-top:16px; font-size:13px; color:#6b7280; }
.captcha-img { width:38%; height:40px; margin-left:4%; border-radius:4px; cursor:pointer; border:1px solid #dcdfe6; vertical-align:top; }
.test-accounts { margin-top:8px; }
</style>
