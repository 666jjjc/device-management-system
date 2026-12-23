import { useUserStore } from '@/store/user'

/**
 * 按钮级权限指令：v-perm="'device:list:add'"
 * 无权限时直接移除按钮节点
 */
export default {
  mounted(el, binding) {
    if (!binding.value) {
      return
    }
    const store = useUserStore()
    if (!store.hasPerm(binding.value)) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
