import request from '@/utils/request'

export const loginApi = (data) => request.post('/auth/login', data)
export const getInfoApi = () => request.get('/auth/info')
export const logoutApi = () => request.post('/auth/logout')
