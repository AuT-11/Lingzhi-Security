import request from '@/utils/request'

// 获取用户报告数据
export const getUserReportService = (userId) => request.get(`/home/report/${userId}`)

// 生成 PDF 报告
export const generateReportService = (data) => request.post('/report/generate', data)

// 下载 PDF 报告
export const downloadReportService = (reportId) =>
  request.get(`/report/${reportId}/download`, { responseType: 'blob' })
