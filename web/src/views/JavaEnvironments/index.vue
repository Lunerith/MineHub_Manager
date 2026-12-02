<script setup lang="ts">
// 引入依赖
import { PageLayout } from '@/layouts'
import { h, onMounted, ref } from 'vue'
import { useConfirm, useDrawer, useMessage } from '@minehub/ui'
import type { JavaEnvironment, JavaEnvironmentSave, JavaEnvironmentTestResult } from '@/types'
import { javaEnvironmentActions } from './constants/javaEnvironmentActions'
import JavaEnvironmentContent from './components/JavaEnvironmentContent.vue'
import JavaEnvironmentActions from './components/JavaEnvironmentActions.vue'
import JavaEnvironmentConfigDrawer from './components/JavaEnvironmentConfigDrawer.vue'
import JavaEnvironmentDetailsDrawer from './components/JavaEnvironmentDetailsDrawer.vue'
import { createJavaEnvironment, deleteJavaEnvironment, getJavaEnvironments, testJavaEnvironment, updateJavaEnvironment } from '@/api'

let refreshAfterLoading = false

// 定义变量
const drawer = useDrawer()
const submitError = ref('')
const confirm = useConfirm()
const message = useMessage()
const isLoading = ref(false)
const errorMessage = ref('')
const isSubmitting = ref(false)
const javaEnvironments = ref<JavaEnvironment[]>([])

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

// 保存 Java 环境并在成功后刷新列表
async function submitJavaEnvironment(data: JavaEnvironmentSave, success: () => void, id?: string) {
  if (isSubmitting.value) return
  isSubmitting.value = true
  submitError.value = ''

  try {
    if (id) await updateJavaEnvironment(id, data)
    else await createJavaEnvironment(data)
    success()
  } catch (error: unknown) {
    submitError.value = error instanceof Error ? error.message : '保存 Java 环境失败'
  } finally {
    isSubmitting.value = false
  }
}

// 打开 Java 环境配置抽屉
function openConfigDrawer(environment?: JavaEnvironment) {
  submitError.value = ''
  const isTesting = ref(false)
  const testError = ref('')
  const testResult = ref<JavaEnvironmentTestResult | null>(null)
  let testSequence = 0

  // 清除测试状态并忽略旧请求
  function clearTest() {
    testSequence++
    isTesting.value = false
    testError.value = ''
    testResult.value = null
  }

  // 测试当前填写的 Java 可执行文件路径
  async function testPath(executablePath: string) {
    const sequence = ++testSequence
    isTesting.value = true
    testError.value = ''
    testResult.value = null
    try {
      const response = await testJavaEnvironment({ executablePath })
      const result = response.data.data
      if (!result || typeof result.available !== 'boolean') throw new Error('Java 环境测试结果格式错误')
      if (sequence === testSequence) testResult.value = result
    } catch (error: unknown) {
      if (sequence === testSequence) testError.value = error instanceof Error ? error.message : '测试 Java 环境失败'
    } finally {
      if (sequence === testSequence) isTesting.value = false
    }
  }

  drawer.open({
    width: '600px',
    onClose: clearTest,
    onSuccess: () => {
      message.success(environment ? 'Java 环境更新成功' : 'Java 环境保存成功')
      void loadJavaEnvironments()
    },
    content: ({ close, success }) => h(JavaEnvironmentConfigDrawer, {
      environment,
      submitting: isSubmitting.value,
      submitError: submitError.value,
      testing: isTesting.value,
      testError: testError.value,
      testResult: testResult.value,
      onClose: close,
      onPathChange: clearTest,
      onTest: (path) => { void testPath(path) },
      onSubmit: (data) => { void submitJavaEnvironment(data, success, environment?.id) }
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

// 处理指定 Java 环境的右键菜单操作
function handleEnvironmentMenu(key: string, id: string) {
  const environment = javaEnvironments.value.find((item) => item.id === id)
  if (!environment) return
  switch (key) {
    case 'details':
      drawer.open({
        width: '600px',
        content: ({ close }) => h(JavaEnvironmentDetailsDrawer, { id, onClose: close })
      })
      break
    case 'edit':
      openConfigDrawer(environment)
      break
    case 'delete':
      confirm.open({
        title: '删除 Java 版本',
        content: `确定删除 Java 版本「${environment.javaVersion}」的环境记录吗？`,
        confirmText: '删除',
        danger: true,
        onConfirm: async () => {
          try {
            await deleteJavaEnvironment(id)
            message.success('Java 环境删除成功')
            void loadJavaEnvironments()
          } catch (error: unknown) {
            message.error(error instanceof Error ? error.message : '删除 Java 环境失败')
          }
        }
      })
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
      @menu-select="handleEnvironmentMenu"
      :java-environments="javaEnvironments"
    />
  </PageLayout>
</template>
