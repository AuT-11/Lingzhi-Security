import request from '@/utils/request'

// 登录
export const userLoginService = (data) => request.post('/auth/login', data)

// 注册
export const userRegisterService = (data) => request.post('/auth/register', data)

// 获取个人信息
export const getUserProfileService = () => request.get('/user/profile')

// 更新个人信息
export const updateUserProfileService = (data) => request.put('/user/profile', data)

// 获取监护人信息
export const getGuardianInfoService = () => request.get('/guardian/info')

// 绑定监护人
export const bindGuardianService = (data) => request.post('/guardian/bind', data)

// 解绑监护人
export const unbindGuardianService = (guardianId) => request.delete(`/guardian/unbind/${guardianId}`)
