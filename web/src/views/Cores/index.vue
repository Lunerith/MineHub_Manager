<script setup lang="ts">
// 引入依赖
import { h, onMounted, ref } from 'vue'
import type { Core, CoreSave } from '@/types'
import { createCore, deleteCore, getCore, getCores, updateCore } from '@/api'
import { PageLayout } from '@/layouts'
import { useConfirm, useDrawer, useMessage } from '@minehub/ui'
import CoreContent from './components/CoreContent.vue'
import CoreActions from './components/CoreActions.vue'
import CoreUploadDrawer from './components/CoreUploadDrawer.vue'
import CoreDetailsDrawer from './components/CoreDetailsDrawer.vue'
import CoreEditDrawer from './components/CoreEditDrawer.vue'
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
const confirm = useConfirm()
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

// 打开核心信息编辑抽屉
function openEditDrawer(id: string) {
  const editCore = ref<Core | null>(null)
  const editLoading = ref(false)
  const editLoadError = ref('')
  const editSubmitting = ref(false)
  const editSubmitError = ref('')

  // 加载编辑所需的最新核心信息
  async function loadEditCore() {
    if (editLoading.value) return
    editLoading.value = true
    editLoadError.value = ''
    try {
      const response = await getCore(id)
      const data = response.data.data
      if (!data || data.id !== id || typeof data.name !== 'string') throw new Error('核心信息数据格式错误')
      editCore.value = data
    } catch (error: unknown) {
      editLoadError.value = error instanceof Error ? error.message : '加载核心信息失败'
    } finally {
      editLoading.value = false
    }
  }

  void loadEditCore()
  drawer.open({
    width: '600px',
    onSuccess: () => {
      message.success('核心信息保存成功')
      void loadCores()
    },
    content: ({ close, success }) => h(CoreEditDrawer, {
      core: editCore.value,
      loading: editLoading.value,
      loadError: editLoadError.value,
      submitting: editSubmitting.value,
      submitError: editSubmitError.value,
      onClose: close,
      onRetry: () => { void loadEditCore() },
      onSubmit: async (data) => {
        if (editSubmitting.value) return
        editSubmitting.value = true
        editSubmitError.value = ''
        try {
          await updateCore(id, data)
          success()
        } catch (error: unknown) {
          editSubmitError.value = error instanceof Error ? error.message : '保存核心信息失败'
        } finally {
          editSubmitting.value = false
        }
      }
    })
  })
}

// 处理指定核心的右键菜单操作
function handleCoreMenu(key: string, id: string) {
  const core = cores.value.find((item) => item.id === id)
  if (!core) return
  if (key === 'edit') {
    openEditDrawer(id)
  } else if (key === 'details') {
    drawer.open({
      width: '600px',
      content: ({ close }) => h(CoreDetailsDrawer, { id, onClose: close })
    })
  } else if (key === 'delete') {
    confirm.open({
      title: '删除核心',
      content: `确定删除核心「${core.name}」及其核心库文件吗？已创建的实例保留独立的核心文件。`,
      confirmText: '删除',
      danger: true,
      onConfirm: async () => {
        await deleteCore(id)
        message.success('核心删除成功')
        void loadCores()
      }
    })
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

    <CoreContent
      :cores="cores"
      @retry="loadCores"
      :is-loading="isLoading"
      :error-message="errorMessage"
      @menu-select="handleCoreMenu"
    />
  </PageLayout>
</template>
