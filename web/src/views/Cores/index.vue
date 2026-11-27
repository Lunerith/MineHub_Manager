<script setup lang="ts">
// 引入依赖
import { h, onMounted, ref } from 'vue'
import type { Core, CoreSave } from '@/types'
import { createCore, getCores } from '@/api'
import { PageLayout } from '@/layouts'
import { useDrawer, useMessage } from '@minehub/ui'
import CoreContent from './components/CoreContent.vue'
import CoreActions from './components/CoreActions.vue'
import CoreUploadDrawer from './components/CoreUploadDrawer.vue'
import { coreActions } from '@/views/Cores/constants/coreActions'

// 定义变量
const cores = ref<Core[]>([])
const isLoading = ref(false)
const errorMessage = ref('')
const isUploading = ref(false)
const uploadProgress = ref<number | null>(null)
const uploadError = ref('')
const drawer = useDrawer()
const message = useMessage()
let refreshAfterLoading = false

// 获取核心列表
async function loadCores() {
  if (isLoading.value) {
    refreshAfterLoading = true
    return
  }
  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await getCores()
    if (!Array.isArray(response.data.data)) {
      errorMessage.value = '核心列表数据格式错误'
      return
    }
    cores.value = response.data.data
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '获取核心列表失败'
  } finally {
    isLoading.value = false
    if (refreshAfterLoading) {
      refreshAfterLoading = false
      void loadCores()
    }
  }
}

// 上传核心并通过抽屉成功回调刷新列表
async function submitCore(data: CoreSave, file: File, success: () => void) {
  if (isUploading.value) return
  isUploading.value = true
  uploadProgress.value = null
  uploadError.value = ''

  try {
    await createCore(data, file, {
      onUploadProgress: ({ loaded, total }) => {
        uploadProgress.value = total ? Math.min(100, Math.round(loaded / total * 100)) : null
      }
    })
    success()
  } catch (error: unknown) {
    uploadError.value = error instanceof Error ? error.message : '上传核心失败'
  } finally {
    isUploading.value = false
    uploadProgress.value = null
  }
}

// 打开核心上传抽屉
function openUploadDrawer() {
  uploadError.value = ''
  uploadProgress.value = null
  drawer.open({
    width: '600px',
    onSuccess: () => {
      message.success('核心上传成功')
      void loadCores()
    },
    content: ({ close, success }) => h(CoreUploadDrawer, {
      submitting: isUploading.value,
      uploadProgress: uploadProgress.value,
      submitError: uploadError.value,
      onClose: close,
      onSubmit: (data, file) => { void submitCore(data, file, success) }
    })
  })
}

// 处理页面操作
function handleAction(key: string) {
  switch (key) {
    case 'refresh':
      void loadCores()
      break
    case 'upload':
      openUploadDrawer()
      break
  }
}

// 页面挂载时加载核心列表
onMounted(loadCores)
</script>

<template>
  <PageLayout>
    <template #actions>
      <CoreActions :actions="coreActions" @select="handleAction" />
    </template>

    <CoreContent :cores="cores" :is-loading="isLoading" :error-message="errorMessage" @retry="loadCores" />
  </PageLayout>
</template>
