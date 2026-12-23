import axios from 'axios'
import { ElMessage } from 'element-plus'

const TOKEN_KEY = 'dms_token'

const service = axios.create({
  baseURL: '/api',
  timeout: 60000
})

service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(TOKEN_KEY)
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response.data
    }
    const res = response.data
    if (res.code !== 200) {
      if (res.code === 401) {
        localStorage.removeItem(TOKEN_KEY)
        ElMessage.warning(res.msg || '登录已失效，请重新登录')
        if (!window.location.pathname.startsWith('/login')) {
          window.location.href = '/login'
        }
      } else {
        ElMessage.error(res.msg || '请求失败')
      }
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res.data
  },
  (error) => {
    const status = error.response ? error.response.status : 0
    let msg = error.message
    if (status === 401) {
      localStorage.removeItem(TOKEN_KEY)
      msg = '登录已失效，请重新登录'
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = '/login'
      }
    } else if (status === 403) {
      msg = '没有操作权限'
    } else if (status === 404) {
      msg = '接口不存在'
    } else if (error.code === 'ECONNABORTED') {
      msg = '请求超时，请稍后重试'
    } else if (!error.response) {
      msg = '无法连接后端服务，请确认 8080 端口已启动'
    }
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export { TOKEN_KEY }
export default service
