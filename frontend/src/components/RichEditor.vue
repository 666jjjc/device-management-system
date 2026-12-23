<template>
  <div class="editor-wrap">
    <Toolbar class="editor-toolbar" :editor="editorRef" :default-config="toolbarConfig" mode="default" />
    <Editor
      class="editor-body"
      :default-config="editorConfig"
      :model-value="modelValue"
      mode="default"
      @on-created="handleCreated"
      @on-change="handleChange"
    />
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { onBeforeUnmount, shallowRef } from 'vue'
import { uploadImage } from '@/utils/common'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const editorRef = shallowRef(null)

const toolbarConfig = {
  excludeKeys: ['group-video', 'fullScreen']
}

const editorConfig = {
  placeholder: '请输入设备详情，例如设备配置、使用说明、维护要求等（支持图文排版）',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file, insertFn) {
        const url = await uploadImage(file, 'device')
        if (url) insertFn(url, file.name, url)
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

const handleChange = (editor) => {
  emit('update:modelValue', editor.getHtml())
}

onBeforeUnmount(() => {
  if (editorRef.value) editorRef.value.destroy()
})
</script>

<style scoped>
.editor-wrap {
  border: 1px solid #dcdfe6;
  border-radius: 10px;
  overflow: hidden;
}

.editor-toolbar {
  border-bottom: 1px solid #eef2f7;
}

.editor-body {
  height: 320px;
  overflow-y: hidden;
}
</style>
