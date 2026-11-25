<template>
  <div class="image-upload">
    <el-upload
      class="avatar-uploader"
      action="/api/file/upload"
      :headers="uploadHeaders"
      :show-file-list="false"
      :on-success="handleSuccess"
      :before-upload="beforeUpload"
      accept="image/*"
    >
      <img v-if="imageUrl" :src="imageUrl" class="upload-preview" />
      <div v-else class="upload-placeholder">
        <el-icon class="upload-icon"><Plus /></el-icon>
        <span class="upload-text">点击上传</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

// 上传请求头（携带token）
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + (getToken() || '')
}))

// 图片预览地址
const imageUrl = computed(() => {
  if (!props.modelValue) return ''
  if (props.modelValue.startsWith('http')) return props.modelValue
  return '/uploads/' + props.modelValue
})

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB！')
    return false
  }
  return true
}

// 上传成功回调
const handleSuccess = (res) => {
  if (res.code === 200) {
    emit('update:modelValue', res.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}
</script>

<style scoped>
.avatar-uploader {
  display: inline-block;
}
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.2s;
  width: 120px;
  height: 120px;
}
.avatar-uploader :deep(.el-upload:hover) {
  border-color: #2d8cf0;
}
.upload-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  display: block;
}
.upload-placeholder {
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
}
.upload-icon {
  font-size: 28px;
  margin-bottom: 6px;
}
.upload-text {
  font-size: 12px;
}
</style>
