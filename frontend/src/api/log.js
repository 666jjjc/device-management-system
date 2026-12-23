import request from '@/utils/request'

export const operLogPageApi = (params) => request.get('/monitor/log/page', { params })
