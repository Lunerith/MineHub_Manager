<script setup lang="ts">
// 引入依赖
import { PageLayout } from '@/layouts'
import { h, onMounted, ref } from 'vue'
import { useDrawer, useMessage } from '@minehub/ui'
import { createJavaEnvironment, getJavaEnvironments } from '@/api'
import type { JavaEnvironment, JavaEnvironmentSave } from '@/types'
import { javaEnvironmentActions } from './constants/javaEnvironmentActions'
import JavaEnvironmentContent from './components/JavaEnvironmentContent.vue'
import JavaEnvironmentActions from './components/JavaEnvironmentActions.vue'
import JavaEnvironmentConfigDrawer from './components/JavaEnvironmentConfigDrawer.vue'

// 定义变量
const drawer = useDrawer()
const message = useMessage()
const isLoading = ref(false)
const errorMessage = ref('')
const javaEnvironments = ref<JavaEnvironment[]>([])
const isSubmitting = ref(false)
const submitError = ref('')
let refreshAfterLoading = false

// 获取 Java 环境列表
async function loadJavaEnvironments() {
  if (isLoading.value) {
    refreshAfterLoading = true
    return
  }
  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await getJavaEnvironments()
    if (!Array.isArray(response.data.data)) {
      errorMessage.value = 'Java 环境列表数据格式错误'
      return
    }
    javaEnvironments.value = response.data.data
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '获取 Java 环境列表失败'
  } finally {
    isLoading.value = false
    if (refreshAfterLoading) {
      refreshAfterLoading = false
      void loadJavaEnvironments()
    }
  }
}

// 创建 Java 环境并在成功后刷新列表
async function submitJavaEnvironment(data: JavaEnvironmentSave, success: () => void) {
  if (isSubmitting.value) return
  isSubmitting.value = true
  submitError.value = ''

  try {
    await createJavaEnvironment(data)
    success()
  } catch (error: unknown) {
    submitError.value = error instanceof Error ? error.message : '保存 Java 环境失败'
  } finally {
    isSubmitting.value = false
  }
}

// 打开 Java 环境配置抽屉
function openConfigDrawer() {
  submitError.value = ''
  drawer.open({
    width: '600px',
    onSuccess: () => {
      message.success('Java 环境保存成功')
      void loadJavaEnvironments()
    },
    content: ({ close, success }) => h(JavaEnvironmentConfigDrawer, {
      submitting: isSubmitting.value,
      submitError: submitError.value,
      onClose: close,
      onSubmit: (data) => { void submitJavaEnvironment(data, success) }
    })
  })
}

// 处理页面操作
function handleAction(key: string) {
  switch (key) {
    case 'refresh':
      void loadJavaEnvironments()
      break
    case 'configure':
      openConfigDrawer()
      break
  }
}

// 页面挂载时加载 Java 环境列表
onMounted(loadJavaEnvironments)
</script>

<template>
  <PageLayout>
    <template #actions>
      <JavaEnvironmentActions
        @select="handleAction"
        :actions="javaEnvironmentActions"
      />
    </template>

    <JavaEnvironmentContent
      :is-loading="isLoading"
      :error-message="errorMessage"
      @retry="loadJavaEnvironments"
      :java-environments="javaEnvironments"
    />
  </PageLayout>
</template>
