<template>
  <div class="image-upload">
    <el-upload
      class="uploader"
      :show-file-list="false"
      :http-request="handleUpload"
      accept="image/*"
    >
      <div class="preview" :class="{ 'is-avatar': avatar }" :style="{ width: size, height: size }">
        <img v-if="modelValue" :src="modelValue" alt="预览" />
        <div v-else class="placeholder">
          <el-icon><Plus /></el-icon>
          <span v-if="!avatar">上传图片</span>
        </div>
      </div>
    </el-upload>
    <div v-if="modelValue" class="actions">
      <el-button link type="primary" @click="previewVisible = true">预览</el-button>
      <el-button link type="danger" @click="remove">移除</el-button>
    </div>
    <div class="tip">{{ tip }}</div>

    <el-dialog v-model="previewVisible" title="图片预览" width="720px">
      <img class="preview-full" :src="modelValue" alt="预览" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage as doUpload } from '@/utils/common'

const props = defineProps({
  modelValue: { type: String, default: '' },
  avatar: { type: Boolean, default: false },
  size: { type: String, default: '120px' },
  tip: { type: String, default: '支持 jpg/png/webp，单张不超过 10MB，保存至 MinIO' },
  module: { type: String, default: 'device' }
})
const emit = defineEmits(['update:modelValue'])

const previewVisible = ref(false)

const handleUpload = async (options) => {
  try {
    const url = await doUpload(options.file, props.module)
    if (url) {
      emit('update:modelValue', url)
      ElMessage.success('上传成功')
    }
  } catch (e) {
    ElMessage.error('上传失败：' + (e.message || '请检查 MinIO 服务'))
  }
}

const remove = () => emit('update:modelValue', '')
</script>

<style scoped>
.image-upload {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}

.preview {
  border: 1px dashed #cbd5e1;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #f8fafc;
  cursor: pointer;
  transition: border-color 0.2s;

  &:hover {
    border-color: #2563eb;
  }

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.preview.is-avatar {
  border-radius: 50%;
}

.placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: #94a3b8;
  font-size: 12px;

  .el-icon {
    font-size: 22px;
  }
}

.actions {
  display: flex;
  gap: 4px;
}

.tip {
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.5;
}

.preview-full {
  width: 100%;
  border-radius: 10px;
}
</style>
