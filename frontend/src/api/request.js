import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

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
  if (res.code === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    if (window.__router) {
      window.__router.push('/login')
    }
  }
  ElMessage.error(res.message || '请求失败')
  return Promise.reject(new Error(res.message || '请求失败'))
}, error => {
  if (error.response?.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    if (window.__router) {
      window.__router.push('/login')
    }
  }
  ElMessage.error(error.message || '网络错误')
  return Promise.reject(error)
})

export default request
