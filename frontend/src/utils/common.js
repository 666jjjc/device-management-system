import { uploadFileApi } from '@/api/file'
import { ElMessage } from 'element-plus'

/** 渲染详情富文本前做一次 XSS 清洗 */
export const sanitizeHtml = (html) => {
  if (!html) return ''
  const allowed = ['p', 'br', 'div', 'span', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'ul', 'ol', 'li',
    'strong', 'b', 'em', 'i', 'u', 's', 'blockquote', 'pre', 'code', 'table', 'thead', 'tbody',
    'tr', 'td', 'th', 'img', 'a', 'hr']
  const doc = new DOMParser().parseFromString(html, 'text/html')
  const walk = (node) => {
    const children = Array.from(node.children)
    children.forEach((el) => {
      if (!allowed.includes(el.tagName.toLowerCase())) {
        el.replaceWith(...Array.from(el.childNodes))
        return
      }
      Array.from(el.attributes).forEach((attr) => {
        const name = attr.name.toLowerCase()
        if (name.startsWith('on') || (name === 'href' && attr.value.trim().startsWith('javascript:'))) {
          el.removeAttribute(attr.name)
        }
      })
      walk(el)
    })
  }
  walk(doc.body)
  return doc.body.innerHTML
}

/** 通用图片上传（MinIO） */
export const uploadImage = async (file, module = 'device') => {
  if (!file) return ''
  if (!/image\/(jpeg|png|gif|webp|bmp)/.test(file.type)) {
    ElMessage.warning('只能上传 jpg/png/gif/webp 格式的图片')
    return ''
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 10MB')
    return ''
  }
  const res = await uploadFileApi(file, module)
  return res.url
}

export const formatDateTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}
