import request from '@/utils/request'

// 上传文件
export const uploadFileService = (formData) =>
  request.post('/analysis/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })

// 上传文本
export const uploadTextService = (data) => request.post('/analysis/upload-text', data)

// 创建分析任务
export const createTaskService = (data) => request.post('/analysis/tasks', data)

// 查询任务进度
export const getTaskProgressService = (taskId) => request.get(`/analysis/tasks/${taskId}/progress`)

// 获取任务结果
export const getTaskResultService = (taskId) => request.get(`/analysis/tasks/${taskId}/result`)

// 获取当前用户的筛查历史
export const getAnalysisHistoryService = () => request.get('/analysis/history')
