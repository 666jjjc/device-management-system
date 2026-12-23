import request from '@/utils/request'

/* ---------------- 设备台账 ---------------- */
export const devicePageApi = (params) => request.get('/device/page', { params })
export const deviceDetailApi = (id) => request.get(`/device/${id}`)
export const deviceRepairsApi = (id) => request.get(`/device/${id}/repairs`)
export const saveDeviceApi = (data) => request.post('/device', data)
export const updateDeviceApi = (data) => request.put('/device', data)
export const deleteDeviceApi = (id) => request.delete(`/device/${id}`)
export const exportDeviceApi = (params) =>
  request.get('/device/export', { params, responseType: 'blob' })

/* ---------------- 设备分类 ---------------- */
export const categoryTreeApi = () => request.get('/device/category/tree')
export const categoryListApi = () => request.get('/device/category/list')
export const saveCategoryApi = (data) => request.post('/device/category', data)
export const updateCategoryApi = (data) => request.put('/device/category', data)
export const deleteCategoryApi = (id) => request.delete(`/device/category/${id}`)

/* ---------------- 维修工单 ---------------- */
export const repairPageApi = (params) => request.get('/device/repair/page', { params })
export const recentRepairApi = (limit = 5) => request.get('/device/repair/recent', { params: { limit } })
export const saveRepairApi = (data) => request.post('/device/repair', data)
export const updateRepairApi = (data) => request.put('/device/repair', data)
export const deleteRepairApi = (id) => request.delete(`/device/repair/${id}`)
