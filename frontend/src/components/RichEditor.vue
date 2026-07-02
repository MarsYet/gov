<template>
  <div class="rich-editor" :class="{ 'border-error': showError }">
    <Toolbar
      :editor="editorRef"
      :defaultConfig="toolbarConfig"
      :mode="mode"
      style="border-bottom: 1px solid #e8ecf1;"
    />
    <Editor
      v-model="valueHtml"
      :defaultConfig="editorConfig"
      :mode="mode"
      :style="{ height: height, overflowY: 'hidden' }"
      @onCreated="handleCreated"
      @onChange="handleChange"
    />
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { onBeforeUnmount, ref, shallowRef, watch } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { uploadCmsImage } from '@/api/index'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: String, default: '' },
  height: { type: String, default: '500px' },
  mode: { type: String, default: 'default' },
  showError: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'change'])

const editorRef = shallowRef()
const valueHtml = ref(props.modelValue || '')

// 同步外部 value 变化（避免内部编辑触发循环）
watch(() => props.modelValue, (val) => {
  if (val !== valueHtml.value) {
    valueHtml.value = val || ''
  }
})

const toolbarConfig = {
  excludeKeys: [
    // 默认隐藏视频上传（需自定义）
    'group-video'
  ]
}

const editorConfig = {
  placeholder: '请输入正文内容...',
  MENU_CONF: {
    uploadImage: {
      // 自定义上传
      async customUpload(file, insertFn) {
        try {
          if (file.size > 10 * 1024 * 1024) {
            ElMessage.warning('图片大小不能超过10MB')
            return
          }
          const res = await uploadCmsImage(file)
          if (res.code === 200 && res.data?.url) {
            insertFn(res.data.url, file.name || '图片', res.data.url)
          } else {
            ElMessage.error('图片上传失败')
          }
        } catch (e) {
          ElMessage.error('图片上传失败：' + (e.message || ''))
        }
      }
    },
    uploadVideo: {
      // 视频也走 OSS（复用 uploadImage 接口）
      async customUpload(file, insertFn) {
        try {
          if (file.size > 100 * 1024 * 1024) {
            ElMessage.warning('视频大小不能超过100MB')
            return
          }
          const res = await uploadCmsImage(file)
          if (res.code === 200 && res.data?.url) {
            insertFn(res.data.url, file.name || '视频')
          } else {
            ElMessage.error('视频上传失败')
          }
        } catch (e) {
          ElMessage.error('视频上传失败：' + (e.message || ''))
        }
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

const handleChange = (editor) => {
  const html = editor.getHtml()
  emit('update:modelValue', html)
  emit('change', html)
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) editor.destroy()
})
</script>

<style scoped>
.rich-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  z-index: 100;
}
.rich-editor.border-error {
  border-color: #ef4444;
}
:deep(.w-e-toolbar) {
  background: #fafafa;
}
:deep(.w-e-text-container) {
  background: #fff;
}
:deep(.w-e-text-placeholder) {
  font-style: normal;
  color: #c0c4cc;
  top: 10px;
  left: 10px;
}
</style>
