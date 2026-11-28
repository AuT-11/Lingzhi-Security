import { requestAdminDemo as request } from '@/utils/adminDemo'

// ---- 用户管理 ----
export const getAdminUserStatsService = (period) =>
  request.get('/admin/users/stats', { params: { period } })

export const getAdminUserListService = (params) =>
  request.get('/admin/users', { params })

export const getAdminUserDetailService = (userId) =>
  request.get(`/admin/users/${userId}`)

export const updateAdminUserService = (userId, data) =>
  request.put(`/admin/users/${userId}`, data)

export const toggleAdminUserStatusService = (userId, status) =>
  request.patch(`/admin/users/${userId}/status`, { status })

export const resetAdminUserPasswordService = (userId) =>
  request.post(`/admin/users/${userId}/reset-password`)

// ---- 数据总览 ----
export const getDashboardStatsService = () =>
  request.get('/admin/dashboard/stats')

export const getAnalysisTrendService = (days = 30) =>
  request.get('/admin/dashboard/analysis-trend', { params: { days } })

export const getActivityDistributionService = () =>
  request.get('/admin/dashboard/activity-distribution')

export const getCourseRankingService = (limit = 10) =>
  request.get('/admin/dashboard/course-ranking', { params: { limit } })

export const getSafetyScoreTrendService = (days = 30) =>
  request.get('/admin/dashboard/safety-score-trend', { params: { days } })

export const getDashboardAnalysisRecordsService = (params) =>
  request.get('/admin/dashboard/analysis-records', { params })

export const getDashboardStudyRecordsService = (params) =>
  request.get('/admin/dashboard/study-records', { params })

// ---- 课程管理 ----
export const getAdminCourseListService = (params) =>
  request.get('/admin/courses', { params })

export const getAdminCourseDetailService = (courseId) =>
  request.get(`/admin/courses/${courseId}`)

export const createAdminCourseService = (data) =>
  request.post('/admin/courses', data)

export const updateAdminCourseService = (courseId, data) =>
  request.put(`/admin/courses/${courseId}`, data)

export const deleteAdminCourseService = (courseId) =>
  request.delete(`/admin/courses/${courseId}`)

export const toggleAdminCourseStatusService = (courseId, status) =>
  request.patch(`/admin/courses/${courseId}/status`, { status })

export const getAdminCourseStatsService = (courseId) =>
  request.get(`/admin/courses/${courseId}/stats`)

// ---- 用户反馈 ----
export const getFeedbackStatsService = (period) =>
  request.get('/admin/feedback/stats', { params: { period } })

export const getAdminFeedbackListService = (params) =>
  request.get('/admin/feedback', { params })

export const getAdminFeedbackDetailService = (feedbackId) =>
  request.get(`/admin/feedback/${feedbackId}`)

export const processAdminFeedbackService = (feedbackId, data) =>
  request.post(`/admin/feedback/${feedbackId}/process`, data)

export const replyFeedbackService = (feedbackId, content) =>
  request.post(`/admin/feedback/${feedbackId}/reply`, { content })

export const updateFeedbackStatusService = (feedbackId, status) =>
  request.patch(`/admin/feedback/${feedbackId}/status`, { status })

export const markFeedbackFaqService = (feedbackId) =>
  request.post(`/admin/feedback/${feedbackId}/faq`)

export const notifyFeedbackUserService = (feedbackId, message) =>
  request.post(`/admin/feedback/${feedbackId}/notify`, { message })

export const getFeedbackTrendService = () =>
  request.get('/admin/feedback/trend')

export const getFeedbackTypeDistributionService = () =>
  request.get('/admin/feedback/type-distribution')

export const getFeedbackProcessRateService = () =>
  request.get('/admin/feedback/process-rate')

// ---- 消息推送 ----
export const getAdminMessageListService = (params) =>
  request.get('/admin/messages', { params })

export const getMessageDetailService = (messageId) =>
  request.get(`/admin/messages/${messageId}`)

export const sendAdminMessageService = (data) =>
  request.post('/admin/messages', data)

export const revokeMessageService = (messageId) =>
  request.patch(`/admin/messages/${messageId}/revoke`)

export const deleteAdminMessageService = (messageId) =>
  request.delete(`/admin/messages/${messageId}`)

export const getMessageTemplatesService = () =>
  request.get('/admin/messages/templates')
