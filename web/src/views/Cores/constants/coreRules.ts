// 引入依赖
import type { MFormRules } from '@minehub/ui'

// 定义核心信息校验规则
export const coreRules: MFormRules = {
  name: [
    { required: true, message: '请输入核心名称' },
    { max: 100, message: '核心名称不能超过 100 个字符' }
  ],
  coreType: { required: true, message: '请选择核心类型' },
  gameVersion: [
    { required: true, message: '请输入游戏版本' },
    { max: 32, message: '游戏版本不能超过 32 个字符' }
  ],
  description: { max: 500, message: '核心备注不能超过 500 个字符' }
}
