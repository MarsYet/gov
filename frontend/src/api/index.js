import request from './request'

// ==================== 认证 ====================
export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', data)
}

// ==================== 手机号登录 ====================
export function sendSmsCode(phone) {
  return request.post('/auth/send-sms-code', { phone })
}

export function loginByPhone(phone, code) {
  return request.post('/auth/login-by-phone', { phone, code })
}

export function logout() {
  return request.post('/auth/logout')
}

export function getUserInfo() {
  return request.get('/auth/userinfo')
}

export function getCaptcha() {
  return request.get('/auth/captcha')
}

// ==================== 个人中心 ====================
export function getProfile() {
  return request.get('/profile')
}

export function updateProfile(data) {
  return request.put('/profile', data)
}

export function changePassword(data) {
  return request.put('/profile/password', data)
}

// ==================== 文件上传 ====================
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadWorkorderFile(file) {
  return uploadImage(file)
}

export function uploadFiles(files) {
  const formData = new FormData()
  files.forEach(f => formData.append('files', f))
  return request.post('/upload/images', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ==================== 仪表板 ====================
export function getDashboard() {
  return request.get('/dashboard')
}

export function getStatistics(params) {
  return request.get('/dashboard/statistics', { params })
}

// ==================== 工单 ====================
export function getWorkorderList(params) {
  return request.get('/workorder/list', { params })
}

export function getWorkorderDetail(id) {
  return request.get(`/workorder/detail/${id}`)
}

export function getWorkorderLogs(id) {
  return request.get(`/workorder/logs/${id}`)
}

export function createWorkorder(data) {
  return request.post('/workorder/create', data)
}

// 分配工单: { orderId, assigneeId }
export function assignWorkorder(data) {
  return request.put('/workorder/assign', data)
}

// 办理工单: { orderId, content, attachUrls, complete, result, resultAttach }
export function processWorkorder(data) {
  return request.post('/workorder/process', data)
}

// 办结工单: { orderId, result, resultAttach }
export function completeWorkorder(data) {
  return request.put('/workorder/complete', data)
}

// 评价工单: { orderId, rating, ratingComment }
export function rateWorkorder(data) {
  return request.put('/workorder/rate', data)
}

// 添加备注
export function addRemark(data) {
  return request.put('/workorder/remark', data)
}

// 退回工单: id, { reason }
export function returnWorkorder(id, data) {
  return request.put(`/workorder/return/${id}`, data || {})
}

export function getMyWorkorders(params) {
  return request.get('/workorder/my', { params })
}

// ==================== 政务服务事项办理 ====================
export function getMyApplications(params) {
  return request.get('/workorder/my-applications', { params })
}

export function getProcessSteps(id) {
  return request.get(`/workorder/${id}/steps`)
}

export function acceptOrder(id) {
  return request.post(`/workorder/${id}/accept`)
}

export function rejectOrder(id, reason) {
  return request.post(`/workorder/${id}/reject`, null, { params: { reason } })
}

export function approveOrder(id, data) {
  return request.post(`/workorder/${id}/approve`, data)
}

export function getCategories() {
  return request.get('/system/category/list')
}

export function getDistricts() {
  return request.get('/system/district/list')
}

export function getDepts(params) {
  return request.get('/system/dept/list', { params })
}

// ==================== 部门 ====================
export function getDeptList(params) {
  return request.get('/system/dept/list', { params })
}

export function createDept(data) {
  return request.post('/system/dept', data)
}

export function updateDept(data) {
  return request.put('/system/dept', data)
}

export function deleteDept(id) {
  return request.delete(`/system/dept/${id}`)
}

// ==================== 区管理 ====================
export function getDistrictList(params) {
  return request.get('/system/district/list', { params })
}

export function getAllDistricts() {
  return request.get('/system/district/all')
}

export function createDistrict(data) {
  return request.post('/system/district', data)
}

export function updateDistrict(data) {
  return request.put('/system/district', data)
}

export function toggleDistrictStatus(id) {
  return request.put(`/system/district/${id}/toggle-status`)
}

// ==================== 用户 ====================
export function getUserList(params) {
  return request.get('/system/user/list', { params })
}

export function createUser(data) {
  return request.post('/system/user', data)
}

export function updateUser(data) {
  return request.put('/system/user', data)
}

export function resetPassword(id, password) {
  return request.put(`/system/user/reset-password/${id}`, { password })
}

export function toggleUserStatus(id) {
  return request.put(`/system/user/toggle-status/${id}`)
}

export function getStaffByDept(deptId) {
  return request.get(`/system/user/dept-staff/${deptId}`)
}

// ==================== 分类 ====================
export function getCategoryList() {
  return request.get('/system/category/list')
}

// ==================== 公告 ====================
export function getNoticeList(params) {
  return request.get('/system/notice/list', { params })
}

export function createNotice(data) {
  return request.post('/system/notice', data)
}

export function updateNotice(data) {
  return request.put('/system/notice', data)
}

export function deleteNotice(id) {
  return request.delete(`/system/notice/${id}`)
}

export function publishNotice(id) {
  return request.put(`/system/notice/${id}/publish`)
}

// ==================== 消息通知 ====================
export function getNotifications(params) {
  return request.get('/notification/list', { params })
}

export function getUnreadCount() {
  return request.get('/notification/unread-count')
}

export function getUnreadStats() {
  return request.get('/notification/unread-stats')
}

export function markRead(id) {
  return request.put(`/notification/read/${id}`)
}

export function markReadBatch(ids) {
  return request.put('/notification/read-batch', { ids })
}

export function markAllRead() {
  return request.put('/notification/read-all')
}

export function deleteNotification(id) {
  return request.delete(`/notification/${id}`)
}

export function deleteNotificationBatch(ids) {
  return request.delete('/notification/batch', { data: { ids } })
}

// ==================== 系统配置 ====================
export function getSystemConfig() {
  return request.get('/system/config/list')
}

export function updateSystemConfig(data) {
  return request.put('/system/config', data)
}

export function getConfigList() {
  return request.get('/system/config/list')
}

export function updateConfig(data) {
  return request.put('/system/config', data)
}

// ==================== 角色管理 ====================
export function getRoleList() {
  return request.get('/system/role/list')
}

export function updateRole(data) {
  return request.put('/system/role', data)
}

// ==================== 操作日志 ====================
export function getOperationLogs(params) {
  return request.get('/system/operation-log', { params })
}

// ==================== 政务服务事项 ====================
export function getServiceItemList(params) {
  return request.get('/service-item/list', { params })
}

export function getServiceItems(params) {
  return request.get('/service-item/list', { params })
}

export function getServiceItemsByCategory(categoryId) {
  return request.get(`/service-item/listByCategory/${categoryId}`)
}

export function getServiceItemDetail(id) {
  return request.get(`/service-item/${id}`)
}

// 按服务类型查询事项
export function getServiceItemsByType(params) {
  return request.get('/service-item/list', { params })
}

// ==================== 证件管理 ====================
export function getMyCertificates() {
  return request.get('/certificate/my')
}

export function getCertificateDetail(id) {
  return request.get(`/certificate/${id}`)
}

// ==================== 用户邮寄地址 ====================
export function getUserAddresses() {
  return request.get('/user/address/list')
}

export function saveUserAddress(data) {
  return request.post('/user/address/save', data)
}

export function updateUserAddress(data) {
  return request.put('/user/address/update', data)
}

export function deleteUserAddress(id) {
  return request.delete(`/user/address/delete/${id}`)
}

export function setDefaultAddress(id) {
  return request.put(`/user/address/default/${id}`)
}

// ==================== 用户收藏事项 ====================
export function getUserFavorites() {
  return request.get('/user/favorite/list')
}

export function checkFavorite(itemId) {
  return request.get(`/user/favorite/check/${itemId}`)
}

export function toggleFavorite(itemId) {
  return request.post(`/user/favorite/toggle/${itemId}`)
}

export function getFavoriteCount() {
  return request.get('/user/favorite/count')
}

// ==================== 部门统计 ====================
export function getDeptSummary(deptId) {
  return request.get('/statistics/dept/summary', { params: { deptId } })
}

export function getStatisticsDeptList() {
  return request.get('/statistics/dept/list')
}

export function getDeptStatusDistribution(deptId) {
  return request.get('/statistics/dept/status', { params: { deptId } })
}

export function getDeptRatingDistribution(deptId) {
  return request.get('/statistics/dept/rating', { params: { deptId } })
}

export function getDeptMonthlyTrend(deptId) {
  return request.get('/statistics/dept/monthly', { params: { deptId } })
}

export function getDeptWorkorderList(params) {
  return request.get('/statistics/dept/orders', { params })
}

// ==================== 区域统计 ====================
export function getDistrictSummary(districtId) {
  return request.get('/statistics/district/summary', { params: { districtId } })
}

export function getStatisticsDistrictList() {
  return request.get('/statistics/district/list')
}

export function getDistrictStatusDistribution(districtId) {
  return request.get('/statistics/district/status', { params: { districtId } })
}

export function getDistrictRatingDistribution(districtId) {
  return request.get('/statistics/district/rating', { params: { districtId } })
}

export function getDistrictMonthlyTrend(districtId) {
  return request.get('/statistics/district/monthly', { params: { districtId } })
}

export function getDistrictWorkorderList(params) {
  return request.get('/statistics/district/orders', { params })
}

// ==================== 投诉/建议/举报/反映 ====================
export function submitComplaint(data) {
  return request.post('/complaint/submit', data)
}

export function getMyComplaints(params) {
  return request.get('/complaint/my', { params })
}

export function getComplaintList(params) {
  return request.get('/complaint/list', { params })
}

export function getComplaintDetail(id) {
  return request.get(`/complaint/detail/${id}`)
}

export function getComplaintLogs(id) {
  return request.get(`/complaint/logs/${id}`)
}

export function acceptComplaint(id) {
  return request.post(`/complaint/${id}/accept`)
}

export function assignComplaint(id, data) {
  return request.post(`/complaint/${id}/assign`, data)
}

export function completeComplaint(id, data) {
  return request.post(`/complaint/${id}/complete`, data)
}

export function rejectComplaint(id, data) {
  return request.post(`/complaint/${id}/reject`, data)
}

export function rateComplaint(id, data) {
  return request.post(`/complaint/${id}/rate`, data)
}

// ==================== 政务公开（前台公开） ====================
export function getCmsColumns() {
  return request.get('/cms/columns')
}

export function getCmsArticles(params) {
  return request.get('/cms/articles', { params })
}

export function getCmsHomeArticles(limit = 8) {
  return request.get('/cms/articles/home', { params: { limit } })
}

export function getCmsTopArticles(limit = 5) {
  return request.get('/cms/articles/top', { params: { limit } })
}

export function getCmsHotArticles(limit = 10) {
  return request.get('/cms/articles/hot', { params: { limit } })
}

export function getCmsRecommendArticles(limit = 10) {
  return request.get('/cms/articles/recommend', { params: { limit } })
}

export function getCmsCarouselArticles() {
  return request.get('/cms/articles/carousel')
}

export function getCmsArticleDetail(id) {
  return request.get(`/cms/article/${id}`)
}

export function incAttachmentDownload(id) {
  return request.put(`/cms/attachment/${id}/download`)
}

// ==================== 政务公开（后台管理） ====================
export function getCmsAdminColumns() {
  return request.get('/cms/admin/columns')
}

export function createCmsColumn(data) {
  return request.post('/cms/admin/column', data)
}

export function updateCmsColumn(data) {
  return request.put('/cms/admin/column', data)
}

export function deleteCmsColumn(id) {
  return request.delete(`/cms/admin/column/${id}`)
}

export function sortCmsColumns(ids) {
  return request.put('/cms/admin/column/sort', ids)
}

export function getCmsAdminArticles(params) {
  return request.get('/cms/admin/articles', { params })
}

export function getCmsAdminArticleDetail(id) {
  return request.get(`/cms/admin/article/${id}`)
}

export function createCmsArticle(data) {
  return request.post('/cms/admin/article', data)
}

export function updateCmsArticle(data) {
  return request.put('/cms/admin/article', data)
}

export function deleteCmsArticle(id) {
  return request.delete(`/cms/admin/article/${id}`)
}

export function toggleCmsArticleTop(id) {
  return request.put(`/cms/admin/article/${id}/top`)
}

export function toggleCmsArticleRecommend(id) {
  return request.put(`/cms/admin/article/${id}/recommend`)
}

export function toggleCmsArticleHomeShow(id) {
  return request.put(`/cms/admin/article/${id}/home-show`)
}

export function toggleCmsArticleCarousel(id) {
  return request.put(`/cms/admin/article/${id}/carousel`)
}

export function toggleCmsArticleHot(id) {
  return request.put(`/cms/admin/article/${id}/hot`)
}

export function updateCmsArticlePriority(id, priority) {
  return request.put(`/cms/admin/article/${id}/priority`, { priority })
}

export function auditCmsArticle(id, data) {
  return request.put(`/cms/admin/article/${id}/audit`, data)
}

// 上传富文本内容图片/视频（重用通用图片上传接口，folder=article）
export function uploadCmsImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    params: { folder: 'article' }
  })
}

