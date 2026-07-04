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
        <h1 class="login-title">成都市智慧政务平台</h1>
        <p class="login-subtitle">Chengdu Smart Government Work Order Management System</p>
      </div>
      <div class="login-card">
        <!-- 登录方式 Tab -->
        <div class="login-tabs">
          <span :class="['tab-item', { active: loginMode === 'password' }]" @click="switchMode('password')">
            <el-icon><User /></el-icon> 密码登录
          </span>
          <span :class="['tab-item', { active: loginMode === 'phone' }]" @click="switchMode('phone')">
            <el-icon><Phone /></el-icon> 手机号登录
          </span>
        </div>

        <!-- ============ 密码登录 ============ -->
        <el-form v-show="loginMode === 'password'" ref="pwdFormRef" :model="form" :rules="pwdRules" size="large" @keyup.enter="handlePasswordLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="captcha">
            <el-input v-model="form.captcha" placeholder="请输入验证码" :prefix-icon="Key" style="width:58%">
            </el-input>
            <img :src="captchaImage" class="captcha-img" @click="refreshCaptcha" title="点击刷新验证码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handlePasswordLogin">
              登录
            </el-button>
          </el-form-item>
        </el-form>

        <!-- ============ 手机号登录 ============ -->
        <el-form v-show="loginMode === 'phone'" ref="phoneFormRef" :model="phoneForm" :rules="phoneRules" size="large" @keyup.enter="handlePhoneLogin">
          <el-form-item prop="phone">
            <el-input v-model="phoneForm.phone" placeholder="请输入手机号" :prefix-icon="Phone" maxlength="11" />
          </el-form-item>
          <el-form-item prop="smsCode">
            <el-input v-model="phoneForm.smsCode" placeholder="请输入短信验证码" :prefix-icon="Key" style="width:58%">
            </el-input>
            <el-button
              class="sms-btn"
              :type="smsCountdown > 0 ? 'info' : 'primary'"
              :disabled="smsCountdown > 0"
              :loading="sendingSms"
              @click="handleSendSms"
            >
              {{ smsCountdown > 0 ? smsCountdown + 's 后重发' : '发送验证码' }}
            </el-button>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handlePhoneLogin">
              登录
            </el-button>
          </el-form-item>
        </el-form>

        <!-- ============ 注册 ============ -->
        <el-form v-show="loginMode === 'register'" ref="regFormRef" :model="form" :rules="regRules" size="large" @keyup.enter="handleRegister">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号（必填）" :prefix-icon="Phone" maxlength="11" />
          </el-form-item>
          <el-form-item prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" :prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-btn" @click="handleRegister">
              注册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-tips">
          <template v-if="loginMode !== 'register'">
            <span>没有账号？</span>
            <el-button type="primary" link @click="switchMode('register')">市民注册</el-button>
          </template>
          <template v-else>
            <span>已有账号？</span>
            <el-button type="primary" link @click="switchMode('password')">去登录</el-button>
          </template>
        </div>

        <div class="test-accounts" v-if="loginMode !== 'register'">
          <el-divider><span style="font-size:12px;color:#9ca3af">测试账号（密码登录用）</span></el-divider>
          <div style="font-size:12px;color:#9ca3af;line-height:1.8">
            <p>超级管理员: admin / 123456 / 13800000001</p>
            <p>市级管理员: cityadmin1 / 123456 / 13800000002</p>
            <p>区管理员: da510104 / 123456 / 1391041000</p>
            <p>市民: cdjqsm1 / 123456 / 13500000001</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Phone, Key } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { register, getCaptcha, sendSmsCode } from '@/api/index'
import { LOGIN_EMBLEM } from '@/assets/images'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const loginMode = ref('password') // 'password' | 'phone' | 'register'

// ============ 密码登录 ============
const pwdFormRef = ref(null)
const captchaImage = ref('')
const captchaKey = ref('')
const form = reactive({ username: '', password: '', confirmPassword: '', realName: '', phone: '', captcha: '' })

const pwdRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

// ============ 手机号登录 ============
const phoneFormRef = ref(null)
const phoneForm = reactive({ phone: '', smsCode: '' })
const sendingSms = ref(false)
const smsCountdown = ref(0)
let countdownTimer = null

const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  smsCode: [{ required: true, message: '请输入短信验证码', trigger: 'blur' }]
}

// ============ 注册 ============
const regFormRef = ref(null)
const regRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  phone: [
    { required: true, message: '手机号为必填项', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (rule, value, callback) => { if (value !== form.password) callback(new Error('两次密码不一致')); else callback() }, trigger: 'blur' }
  ]
}

// ============ 切换模式 ============
function switchMode(mode) {
  loginMode.value = mode
  if (mode === 'password') fetchCaptcha()
  if (mode === 'phone') clearCountdown()
}

// ============ 验证码 ============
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

// ============ 发送短信验证码 ============
async function handleSendSms() {
  if (!phoneForm.phone || !/^1[3-9]\d{9}$/.test(phoneForm.phone)) {
    ElMessage.warning('请先输入正确的手机号')
    return
  }
  sendingSms.value = true
  try {
    const res = await sendSmsCode(phoneForm.phone)
    // 模拟环境：后端返回验证码，显示给用户
    ElMessage.success('验证码已发送（模拟：' + res.data + '）')
    startCountdown()
  } catch (e) {
    // handled by interceptor
  } finally {
    sendingSms.value = false
  }
}

function startCountdown() {
  smsCountdown.value = 60
  clearCountdown()
  countdownTimer = setInterval(() => {
    smsCountdown.value--
    if (smsCountdown.value <= 0) clearCountdown()
  }, 1000)
}

function clearCountdown() {
  if (countdownTimer) { clearInterval(countdownTimer); countdownTimer = null }
  smsCountdown.value = 0
}

// ============ 密码登录 ============
async function handlePasswordLogin() {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.login(form.username, form.password, captchaKey.value, form.captcha)
      ElMessage.success('登录成功')
      router.push(route.query.redirect || (userStore.isCitizen ? '/portal' : '/dashboard'))
    } catch (err) { /* handled by interceptor */ }
    finally { loading.value = false }
  })
}

// ============ 手机号登录 ============
async function handlePhoneLogin() {
  if (!phoneFormRef.value) return
  await phoneFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.loginByPhone(phoneForm.phone, phoneForm.smsCode)
      ElMessage.success('登录成功')
      router.push(route.query.redirect || (userStore.isCitizen ? '/portal' : '/dashboard'))
    } catch (err) { /* handled by interceptor */ }
    finally { loading.value = false }
  })
}

// ============ 注册 ============
async function handleRegister() {
  if (!regFormRef.value) return
  await regFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register({ username: form.username, password: form.password, realName: form.realName, phone: form.phone })
      ElMessage.success('注册成功，请登录')
      form.username = ''
      form.password = ''
      form.confirmPassword = ''
      form.realName = ''
      form.phone = ''
      switchMode('password')
    } catch (err) { /* handled by interceptor */ }
    finally { loading.value = false }
  })
}

onMounted(() => fetchCaptcha())
onUnmounted(() => clearCountdown())
</script>

<style scoped>
.login-wrapper { width:100%; height:100vh; display:flex; align-items:center; justify-content:center; position:relative; overflow:hidden; }
.login-bg { position:absolute; inset:0; background:url('/images/login-bg.png') center center / cover no-repeat; }
.login-bg::after { content:''; position:absolute; inset:0; background:rgba(0,0,0,0.15); }
.bg-shape { display:none; }
.login-container { position:relative; z-index:1; width:440px; }
.login-header { text-align:center; margin-bottom:24px; }
.login-emblem { width:72px; height:72px; border-radius:16px; display:flex; align-items:center; justify-content:center; margin:0 auto 16px; box-shadow:0 4px 20px rgba(0,0,0,0.4); overflow:hidden; border:2px solid rgba(255,255,255,0.9); background:#fff; }
.emblem-img { width:100%; height:100%; object-fit:cover; border-radius:16px; }
.login-title { font-size:22px; color:#fff; margin:0 0 4px; text-shadow:0 2px 8px rgba(0,0,0,0.3); }
.login-subtitle { font-size:12px; color:rgba(255,255,255,0.85); margin:0; text-shadow:0 1px 4px rgba(0,0,0,0.3); }
.login-card { background:#fff; border-radius:12px; padding:32px; box-shadow:0 4px 20px rgba(0,0,0,0.08); }

.login-tabs { display:flex; margin-bottom:24px; border-bottom:2px solid #f3f4f6; }
.tab-item { flex:1; text-align:center; padding:10px 0; font-size:15px; color:#9ca3af; cursor:pointer; border-bottom:2px solid transparent; margin-bottom:-2px; transition:all 0.2s; display:flex; align-items:center; justify-content:center; gap:6px; }
.tab-item:hover { color:#1e3a5f; }
.tab-item.active { color:#1e3a5f; font-weight:600; border-bottom-color:#1e3a5f; }

.login-btn { width:100%; }
.login-tips { text-align:center; margin-top:16px; font-size:13px; color:#6b7280; }

.captcha-img { width:38%; height:40px; margin-left:4%; border-radius:4px; cursor:pointer; border:1px solid #dcdfe6; vertical-align:top; }
.sms-btn { width:38%; margin-left:4%; height:40px; font-size:13px; }

.test-accounts { margin-top:8px; }
</style>
