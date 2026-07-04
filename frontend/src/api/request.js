import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 避免重复跳转登录页
let isRedirectingToLogin = false

function clearAuthAndRedirect() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  if (isRedirectingToLogin) return
  isRedirectingToLogin = true
  // 动态导入 router，避免循环依赖
  import('@/router/index.js').then(mod => {
    const router = mod.default
    router.push('/login').finally(() => { isRedirectingToLogin = false })
  })
}

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(response => {
  const res = response.data
  if (res.code === 200) {
    return res
  }
  if (res.code === 401 || res.code === 403) {
    clearAuthAndRedirect()
    return Promise.reject(new Error('登录已过期，请重新登录'))
  }
  ElMessage.error(res.message || '请求失败')
  return Promise.reject(new Error(res.message || '请求失败'))
}, error => {
  const status = error.response?.status
  if (status === 401 || status === 403) {
    clearAuthAndRedirect()
    return Promise.reject(error)
  }
  // 避免页面初始加载时大量弹窗
  if (status !== 0 && status !== undefined) {
    ElMessage.error(error.message || '网络错误')
  }
  return Promise.reject(error)
})

export default request
