// 引入依赖
import { computed, inject, toValue } from 'vue'
import type { MaybeRefOrGetter } from 'vue'
import { formItemKey } from '../../components/MForm/context'
import type { MFormTrigger } from '../../components/MForm/types'

// 定义表单控件状态类型
type FormControlStatus = 'error' | undefined

// 管理表单控件共享的禁用, 错误和校验状态
export function useFormItemControl(options: {
  disabled: MaybeRefOrGetter<boolean>
  status: MaybeRefOrGetter<FormControlStatus>
}) {
  const formItem = inject(formItemKey, null)
  const isError = computed(() => toValue(options.status) === 'error' || !!formItem?.error.value)
  const isDisabled = computed(() => toValue(options.disabled) || (formItem?.disabled.value ?? false))

  return {
    isError,
    isDisabled,
    invalidate: () => formItem?.invalidate(),
    notify: (trigger: MFormTrigger) => formItem?.notify(trigger)
  }
}
