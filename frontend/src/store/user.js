import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo as getUserInfoApi, loginByPhone as loginByPhoneApi } from '@/api/index'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    roles: [],
    permissions: []
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isCitizen: (state) => state.userInfo?.roleCode === 'citizen',
    isStaff: (state) => state.userInfo?.roleCode && state.userInfo.roleCode !== 'citizen',
    username: (state) => state.userInfo?.username || '',
    realName: (state) => state.userInfo?.realName || state.userInfo?.username || '',
    roleCode: (state) => state.userInfo?.roleCode || 'citizen',
    roleName: (state) => state.userInfo?.roleName || '',
    avatar: (state) => state.userInfo?.avatar || '',
    districtId: (state) => state.userInfo?.districtId,
    districtName: (state) => state.userInfo?.districtName || '',
    deptId: (state) => state.userInfo?.deptId,
    deptName: (state) => state.userInfo?.deptName || '',
    phone: (state) => state.userInfo?.phone || '',
    userId: (state) => state.userInfo?.id || state.userInfo?.userId
  },
  actions: {
    async login(username, password, captchaKey, captchaCode) {
      const res = await loginApi({ username, password, captchaKey, captcha: captchaCode })
      const data = res.data
      this.token = data.accessToken
      const info = {
        id: data.userId,
        username: data.username,
        realName: data.realName,
        roleCode: data.roleCode,
        avatar: data.avatar,
        districtId: data.districtId,
        districtName: data.districtName,
        deptId: data.deptId,
        deptName: data.deptName
      }
      this.userInfo = info
      this.roles = [data.roleCode]
      localStorage.setItem('token', data.accessToken)
      localStorage.setItem('userInfo', JSON.stringify(info))
      return res
    },
    async loginByPhone(phone, code) {
      const res = await loginByPhoneApi(phone, code)
      const data = res.data
      this.token = data.accessToken
      const info = {
        id: data.userId,
        username: data.username,
        realName: data.realName,
        roleCode: data.roleCode,
        phone: data.phone,
        avatar: data.avatar,
        districtId: data.districtId,
        districtName: data.districtName,
        deptId: data.deptId,
        deptName: data.deptName
      }
      this.userInfo = info
      this.roles = [data.roleCode]
      localStorage.setItem('token', data.accessToken)
      localStorage.setItem('userInfo', JSON.stringify(info))
      return res
    },
    async getUserInfo() {
      const res = await getUserInfoApi()
      const data = res.data
      this.userInfo = { ...this.userInfo, ...data }
      this.roles = [data.roleCode]
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      return res
    },
    logout() {
      this.token = ''
      this.userInfo = null
      this.roles = []
      this.permissions = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})
