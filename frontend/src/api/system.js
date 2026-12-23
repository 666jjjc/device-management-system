import request from '@/utils/request'

/* ---------------- 组织架构 ---------------- */
export const deptTreeApi = () => request.get('/system/dept/tree')
export const deptListApi = () => request.get('/system/dept/list')
export const deptByTypeApi = (type) => request.get(`/system/dept/type/${type}`)
export const saveDeptApi = (data) => request.post('/system/dept', data)
export const updateDeptApi = (data) => request.put('/system/dept', data)
export const deleteDeptApi = (id) => request.delete(`/system/dept/${id}`)

/* ---------------- 用户 ---------------- */
export const userPageApi = (params) => request.get('/system/user/page', { params })
export const userDetailApi = (id) => request.get(`/system/user/${id}`)
export const saveUserApi = (data) => request.post('/system/user', data)
export const updateUserApi = (data) => request.put('/system/user', data)
export const deleteUserApi = (id) => request.delete(`/system/user/${id}`)
export const resetPasswordApi = (id, password) => request.put(`/system/user/reset/${id}`, { password })
export const updateProfileApi = (data) => request.put('/system/user/profile', data)
export const changePasswordApi = (data) => request.put('/system/user/password', data)

/* ---------------- 角色 ---------------- */
export const rolePageApi = (params) => request.get('/system/role/page', { params })
export const roleOptionsApi = () => request.get('/system/role/options')
export const rolePermsApi = (id) => request.get(`/system/role/${id}/permissions`)
export const saveRoleApi = (data) => request.post('/system/role', data)
export const updateRoleApi = (data) => request.put('/system/role', data)
export const deleteRoleApi = (id) => request.delete(`/system/role/${id}`)

/* ---------------- 菜单权限 ---------------- */
export const menuTreeApi = () => request.get('/system/menu/tree')
export const menuListApi = () => request.get('/system/menu/list')
export const getRoutesApi = () => request.get('/system/menu/routes')
export const saveMenuApi = (data) => request.post('/system/menu', data)
export const updateMenuApi = (data) => request.put('/system/menu', data)
export const deleteMenuApi = (id) => request.delete(`/system/menu/${id}`)
