<script setup lang="ts">
// 引入依赖
import { PageLayout } from '@/layouts'
import { h, onMounted, ref } from 'vue'
import { useRefreshQueue } from '@/composables'
import { javaActions } from './constants/javaActions'
import JavaContent from './components/JavaContent.vue'
import JavaActions from './components/JavaActions.vue'
import type { Java, JavaSave, JavaTestResult } from '@/types'
import { useConfirm, useDrawer, useMessage } from '@minehub/ui'
import JavaConfigDrawer from './components/JavaConfigDrawer.vue'
import JavaDetailsDrawer from './components/JavaDetailsDrawer.vue'
import { createJava, deleteJava, getJavaList, testJava, updateJava } from '@/api'

// 定义变量
const drawer = useDrawer()
const submitError = ref('')
const confirm = useConfirm()
const message = useMessage()
const errorMessage = ref('')
const isSubmitting = ref(false)
const javaList = ref<Java[]>([])
const { isLoading, refresh: loadJava } = useRefreshQueue(fetchJava)

// 获取 Java 环境列表数据
async function fetchJava() {
  errorMessage.value = ''

  try {
    const response = await getJavaList()
    javaList.value = response.data.data
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '获取 Java 环境列表失败'
  }
}

// 保存 Java 环境并在成功后刷新列表
async function saveJava(data: JavaSave, success: () => void, id?: string) {
  if (isSubmitting.value) return
  isSubmitting.value = true
  submitError.value = ''

  try {
    if (id) await updateJava(id, data)
    else await createJava(data)
    success()
  } catch (error: unknown) {
    submitError.value = error instanceof Error ? error.message : '保存 Java 环境失败'
  } finally {
    isSubmitting.value = false
  }
}

// 打开 Java 环境配置抽屉
function openConfigDrawer(environment?: Java) {
  submitError.value = ''
  const isTesting = ref(false)
  const testError = ref('')
  const testResult = ref<JavaTestResult | null>(null)
  let testId = 0

  // 清除测试状态并忽略旧请求
  function clearTest() {
    testId++
    isTesting.value = false
    testError.value = ''
    testResult.value = null
  }

  // 测试当前填写的 Java 可执行文件路径
  async function testPath(executablePath: string) {
    const id = ++testId
    isTesting.value = true
    testError.value = ''
    testResult.value = null
    try {
      const response = await testJava({ executablePath })
      const result = response.data.data
      if (id === testId) testResult.value = result
    } catch (error: unknown) {
      if (id === testId) testError.value = error instanceof Error ? error.message : '测试 Java 环境失败'
    } finally {
      if (id === testId) isTesting.value = false
    }
  }

  drawer.open({
    width: '600px',
    onClose: clearTest,
    onSuccess: () => {
      message.success(environment ? 'Java 环境更新成功' : 'Java 环境保存成功')
      void loadJava()
    },
    content: ({ close, success }) => h(JavaConfigDrawer, {
      environment,
      submitting: isSubmitting.value,
      submitError: submitError.value,
      testing: isTesting.value,
      testError: testError.value,
      testResult: testResult.value,
      onClose: close,
      onPathChange: clearTest,
      onTest: (path) => { void testPath(path) },
      onSubmit: (data) => { void saveJava(data, success, environment?.id) }
    })
  })
}

// 处理页面操作
function handleAction(key: string) {
  switch (key) {
    case 'refresh':
      void loadJava()
      break
    case 'configure':
      openConfigDrawer()
      break
  }
}

// 处理指定 Java 环境的右键菜单操作
function handleEnvironmentMenu(key: string, id: string) {
  const environment = javaList.value.find((item) => item.id === id)
  if (!environment) return
  switch (key) {
    case 'details':
      drawer.open({
        width: '600px',
        content: ({ close }) => h(JavaDetailsDrawer, { java: environment, onClose: close })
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
          await deleteJava(id)
          message.success('Java 环境删除成功')
          void loadJava()
        }
      })
      break
  }
}

// 页面挂载时加载 Java 环境列表
onMounted(loadJava)
</script>

<template>
  <PageLayout>
    <template #actions>
      <JavaActions
        @select="handleAction"
        :actions="javaActions"
      />
    </template>

    <JavaContent
      :is-loading="isLoading"
      :error-message="errorMessage"
      @retry="loadJava"
      @menu-select="handleEnvironmentMenu"
      :java-list="javaList"
    />
  </PageLayout>
</template>
