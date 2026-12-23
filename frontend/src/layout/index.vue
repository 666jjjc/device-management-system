<template>
  <div class="layout">
    <aside class="sidebar" :class="{ collapsed }">
      <div class="logo" @click="router.push('/dashboard/index')">
        <div class="logo-mark">
          <el-icon><Cpu /></el-icon>
        </div>
        <div v-show="!collapsed" class="logo-text">
          <h1>设备管理系统</h1>
          <span>DEVICE MANAGEMENT</span>
        </div>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="route.path"
          :collapse="collapsed"
          :collapse-transition="false"
          background-color="transparent"
          text-color="#c7d5ef"
          active-text-color="#ffffff"
          class="side-menu"
        >
          <template v-for="menu in menus" :key="menu.id">
            <el-menu-item
              v-if="!menu.children || menu.children.length <= 1"
              :index="firstPath(menu)"
              @click="go(firstPath(menu))"
            >
              <el-icon>
                <component :is="firstIcon(menu)" />
              </el-icon>
              <template #title>{{ firstName(menu) }}</template>
            </el-menu-item>

            <el-sub-menu v-else :index="String(menu.id)">
              <template #title>
                <el-icon><component :is="menu.icon || 'Menu'" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
                @click="go(child.path)"
              >
                <el-icon><component :is="child.icon || 'Document'" /></el-icon>
                <template #title>{{ child.name }}</template>
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-scrollbar>

      <div v-show="!collapsed" class="sidebar-foot">
        <div class="version">v1.0.0 · Spring Boot 4 + Spring AI 2.0</div>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="left">
          <el-button class="collapse-btn" text @click="collapsed = !collapsed">
            <el-icon :size="20"><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard/index' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="parentTitle">{{ parentTitle }}</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="right">
          <el-tooltip content="刷新当前页" placement="bottom">
            <el-button text circle @click="refresh">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="AI 设备助手" placement="bottom">
            <el-button v-if="store.hasPerm('ai:chat:use')" text circle @click="router.push('/ai/chat')">
              <el-icon><MagicStick /></el-icon>
            </el-button>
          </el-tooltip>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-box">
              <el-avatar :size="34" :src="store.avatar || undefined">
                {{ store.nickname.slice(0, 1) }}
              </el-avatar>
              <div class="user-meta">
                <strong>{{ store.nickname }}</strong>
                <span>{{ store.deptName || '设备中心' }}</span>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="ai">
                  <el-icon><MagicStick /></el-icon>AI 设备助手
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const collapsed = ref(false)

const menus = computed(() => store.menus || [])

const firstPath = (menu) => {
  if (menu.children && menu.children.length) return menu.children[0].path
  return menu.path
}
const firstName = (menu) => {
  if (menu.children && menu.children.length) return menu.children[0].name
  return menu.name
}
const firstIcon = (menu) => {
  if (menu.children && menu.children.length) return menu.children[0].icon || menu.icon
  return menu.icon
}

const go = (path) => {
  if (path) router.push(path)
}

const parentTitle = computed(() => {
  for (const menu of menus.value) {
    if (menu.children && menu.children.some((c) => c.path === route.path)) {
      return menu.name
    }
  }
  if (route.path.startsWith('/device/detail')) return '设备资产'
  return ''
})

const refresh = () => {
  window.location.reload()
}

const handleCommand = async (command) => {
  if (command === 'profile') return router.push('/profile')
  if (command === 'ai') return router.push('/ai/chat')
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        type: 'warning',
        confirmButtonText: '退出',
        cancelButtonText: '取消'
      })
      await store.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch (e) {
      // 用户取消
    }
  }
}
</script>

<style scoped lang="scss">
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--bg);
}

.sidebar {
  width: 236px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #0f2a5c 0%, #12356f 45%, #1d4ed8 100%);
  color: #fff;
  transition: width 0.2s ease;
  box-shadow: 4px 0 18px rgba(15, 42, 92, 0.18);

  &.collapsed {
    width: 68px;
  }
}

.logo {
  height: 68px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);

  .logo-mark {
    width: 38px;
    height: 38px;
    flex-shrink: 0;
    border-radius: 10px;
    background: linear-gradient(135deg, #38bdf8, #14b8a6);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    box-shadow: 0 6px 16px rgba(20, 184, 166, 0.35);
  }

  .logo-text {
    h1 {
      margin: 0;
      font-size: 16px;
      letter-spacing: 1px;
      font-weight: 700;
    }

    span {
      font-size: 9px;
      letter-spacing: 1.5px;
      color: rgba(255, 255, 255, 0.55);
    }
  }
}

.menu-scroll {
  flex: 1;
  padding: 10px 8px;
}

.side-menu {
  border-right: none;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 46px;
    line-height: 46px;
    border-radius: 10px;
    margin-bottom: 4px;
    font-size: 14px;
  }

  :deep(.el-menu-item:hover),
  :deep(.el-sub-menu__title:hover) {
    background: rgba(255, 255, 255, 0.09) !important;
  }

  :deep(.el-menu-item.is-active) {
    background: linear-gradient(90deg, rgba(56, 189, 248, 0.28), rgba(20, 184, 166, 0.2)) !important;
    box-shadow: inset 3px 0 0 #38bdf8;
  }

  :deep(.el-sub-menu .el-menu-item) {
    padding-left: 46px !important;
  }

  :deep(.el-sub-menu__icon-arrow) {
    color: rgba(255, 255, 255, 0.55);
  }
}

.sidebar.collapsed .side-menu :deep(.el-sub-menu .el-menu-item) {
  padding-left: 20px !important;
}

.sidebar-foot {
  padding: 14px 18px 18px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.55);
  font-size: 11px;
  line-height: 1.6;
}

.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 64px;
  flex-shrink: 0;
  background: #fff;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 10px rgba(23, 43, 77, 0.04);

  .left,
  .right {
    display: flex;
    align-items: center;
    gap: 10px;
  }
}

.collapse-btn {
  color: #475569;
}

.user-box {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: #f1f5f9;
  }

  .user-meta {
    display: flex;
    flex-direction: column;
    line-height: 1.25;

    strong {
      font-size: 13px;
      color: #1f2937;
    }

    span {
      font-size: 11px;
      color: #94a3b8;
    }
  }
}

.content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.18s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

@media (max-width: 900px) {
  .sidebar {
    width: 68px;
  }

  .sidebar .logo-text,
  .sidebar .sidebar-foot {
    display: none;
  }

  .user-meta {
    display: none;
  }
}
</style>
