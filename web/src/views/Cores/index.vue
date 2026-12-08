<script setup lang="ts">
// 引入依赖
import { PageLayout } from '@/layouts'
import { h, onMounted, ref } from 'vue'
import type { Core, CoreSave } from '@/types'
import { useRefreshQueue } from '@/composables'
import CoreContent from './components/CoreContent.vue'
import CoreActions from './components/CoreActions.vue'
import CoreEditDrawer from './components/CoreEditDrawer.vue'
import { useConfirm, useDrawer, useMessage } from '@minehub/ui'
import CoreUploadDrawer from './components/CoreUploadDrawer.vue'
import { coreActions } from '@/views/Cores/constants/coreActions'
import CoreDetailsDrawer from './components/CoreDetailsDrawer.vue'
import { createCore, deleteCore, downloadCore, getCores, updateCore } from '@/api'

// 定义变量
const drawer = useDrawer()
const uploadError = ref('')
const message = useMessage()
const confirm = useConfirm()
const errorMessage = ref('')
const cores = ref<Core[]>([])
const isUploading = ref(false)
const uploadProgress = ref<number | null>(null)
const { isLoading, refresh: loadCores } = useRefreshQueue(fetchCores)

// 获取核心列表数据
async function fetchCores() {
  errorMessage.value = ''

  try {
    const response = await getCores()
    cores.value = response.data.data
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '获取核心列表失败'
  }
}

// 上传核心并通过抽屉成功回调刷新列表
async function submitCore(data: CoreSave, file: File, success: () => void) {
  if (isUploading.value) return
  isUploading.value = true
  uploadProgress.value = null
  uploadError.value = ''

  try {
    const response = await createCore(data, file, {
      onUploadProgress: ({ loaded, total }) => {
        uploadProgress.value = total ? Math.min(100, Math.round(loaded / total * 100)) : null
      }
    })
    if (!response.data.data) {
      uploadError.value = '上传核心失败'
      return
    }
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
function openEditDrawer(core: Core) {
  const editSubmitting = ref(false)
  const editSubmitError = ref('')

  drawer.open({
    width: '600px',
    onSuccess: () => {
      message.success('核心信息保存成功')
      void loadCores()
    },
    content: ({ close, success }) => h(CoreEditDrawer, {
      core,
      submitting: editSubmitting.value,
      submitError: editSubmitError.value,
      onClose: close,
      onSubmit: async (data) => {
        if (editSubmitting.value) return
        editSubmitting.value = true
        editSubmitError.value = ''
        try {
          const response = await updateCore(core.id, data)
          if (!response.data.data) {
            editSubmitError.value = '保存核心信息失败'
            return
          }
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
    openEditDrawer(core)
  } else if (key === 'details') {
    drawer.open({
      width: '600px',
      content: ({ close }) => h(CoreDetailsDrawer, { core, onClose: close })
    })
  } else if (key === 'download') {
    void downloadCoreFile(core)
  } else if (key === 'delete') {
    confirm.open({
      title: '删除核心',
      content: `确定删除核心「${core.coreName}」及其核心库文件吗？已创建的实例保留独立的核心文件。`,
      confirmText: '删除',
      danger: true,
      onConfirm: async () => {
        const response = await deleteCore(id)
        if (!response.data.data) throw new Error('删除核心失败')
        message.success('核心删除成功')
        void loadCores()
      }
    })
  }
}

// 下载指定核心文件
async function downloadCoreFile(core: Core) {
  try {
    const response = await downloadCore(core.id)
    const url = URL.createObjectURL(response.data)
    const link = document.createElement('a')
    link.href = url
    link.download = core.corePath.split(/[\\/]/).pop() || 'core.jar'
    link.click()
    URL.revokeObjectURL(url)
  } catch (error: unknown) {
    message.error(error instanceof Error ? error.message : '下载核心失败')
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
