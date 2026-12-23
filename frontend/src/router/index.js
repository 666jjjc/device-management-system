import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const Layout = () => import('@/layout/index.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard/index',
    children: [
      {
        path: '/dashboard/index',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据看板', perm: 'dashboard:view' }
      },
      {
        path: '/device/list',
        name: 'DeviceList',
        component: () => import('@/views/device/list/index.vue'),
        meta: { title: '设备台账', perm: 'device:list:query' }
      },
      {
        path: '/device/detail/:id',
        name: 'DeviceDetail',
        component: () => import('@/views/device/detail/index.vue'),
        meta: { title: '设备详情', perm: 'device:list:detail' }
      },
      {
        path: '/device/category',
        name: 'DeviceCategory',
        component: () => import('@/views/device/category/index.vue'),
        meta: { title: '设备分类', perm: 'device:category:query' }
      },
      {
        path: '/device/repair',
        name: 'DeviceRepair',
        component: () => import('@/views/device/repair/index.vue'),
        meta: { title: '维修工单', perm: 'device:repair:query' }
      },
      {
        path: '/system/dept',
        name: 'SystemDept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '组织架构', perm: 'system:dept:query' }
      },
      {
        path: '/system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', perm: 'system:user:query' }
      },
      {
        path: '/system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', perm: 'system:role:query' }
      },
      {
        path: '/system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单权限', perm: 'system:menu:query' }
      },
      {
        path: '/ai/chat',
        name: 'AiChat',
        component: () => import('@/views/ai/chat/index.vue'),
        meta: { title: 'AI 设备助手', perm: 'ai:chat:use' }
      },
      {
        path: '/monitor/log',
        name: 'MonitorLog',
        component: () => import('@/views/monitor/log/index.vue'),
        meta: { title: '操作日志', perm: 'monitor:log:query' }
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/404.vue'),
    meta: { title: '页面不存在' }
  },
  { path: '/:pathMatch(.*)*', redirect: '/404' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to, from, next) => {
  const store = useUserStore()

  if (to.path === '/login') {
    if (store.token) {
      return next('/dashboard/index')
    }
    return next()
  }

  if (!store.token) {
    return next('/login')
  }

  if (!store.loaded) {
    try {
      await store.fetchInfo()
    } catch (e) {
      await store.logout()
      return next('/login')
    }
  }

  if (to.meta && to.meta.perm && !store.hasPerm(to.meta.perm)) {
    ElMessage.warning('您没有访问该页面的权限')
    return next('/dashboard/index')
  }

  next()
})

export default router
