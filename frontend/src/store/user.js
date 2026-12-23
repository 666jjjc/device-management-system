import { defineStore } from 'pinia'
import { loginApi, getInfoApi, logoutApi } from '@/api/auth'
import { getRoutesApi } from '@/api/system'
import { TOKEN_KEY } from '@/utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    info: {},
    perms: [],
    menus: [],
    loaded: false
  }),

  getters: {
    nickname: (state) => state.info.nickname || state.info.username || '未登录',
    avatar: (state) => state.info.avatar || '',
    deptName: (state) => state.info.deptName || ''
  },

  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.info = data
      this.perms = data.perms || []
      localStorage.setItem(TOKEN_KEY, data.token)
      return data
    },

    async fetchInfo() {
      const data = await getInfoApi()
      this.info = data
      this.perms = data.perms || []
      this.menus = await getRoutesApi()
      this.loaded = true
      return data
    },

    hasPerm(perm) {
      if (!perm) return true
      const perms = this.perms || []
      if (perms.includes('*:*:*') || perms.includes('*')) return true
      if (perms.includes(perm)) return true
      return perms.some((p) => p.endsWith(':*') && perm.startsWith(p.slice(0, -1)))
    },

    /** 菜单中是否存在该路由，用于访问控制 */
    hasMenuPath(path) {
      const walk = (nodes) => {
        for (const node of nodes || []) {
          if (node.path === path) return true
          if (node.children && node.children.length && walk(node.children)) return true
        }
        return false
      }
      return walk(this.menus)
    },

    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 忽略注销接口异常
      }
      this.token = ''
      this.info = {}
      this.perms = []
      this.menus = []
      this.loaded = false
      localStorage.removeItem(TOKEN_KEY)
    }
  }
})
