import request from '@/utils/request'

export const overviewApi = () => request.get('/dashboard/overview')
export const statusChartApi = () => request.get('/dashboard/status-chart')
export const categoryChartApi = () => request.get('/dashboard/category-chart')
export const locationChartApi = () => request.get('/dashboard/location-chart')
export const collegeChartApi = () => request.get('/dashboard/college-chart')
export const classChartApi = () => request.get('/dashboard/class-chart')
export const repairTrendApi = () => request.get('/dashboard/repair-trend')
export const repairStatusApi = () => request.get('/dashboard/repair-status')
