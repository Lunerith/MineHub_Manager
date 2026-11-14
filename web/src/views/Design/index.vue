<script setup lang="ts">
// 引入依赖
import { MCard } from '@minehub/ui'
import { onMounted, ref } from 'vue'
import PageLayout from '@/layouts/modules/PageLayout.vue'

// 定义核心色板清单与阶梯
const PALETTES = [
  { name: 'neutral', label: '中性灰' },
  { name: 'brown', label: '品牌棕' },
  { name: 'red', label: '错误红' },
  { name: 'orange', label: '警告橙' },
  { name: 'green', label: '成功绿' },
  { name: 'blue', label: '信息蓝' }
] as const

const STEPS = ['50', '100', '200', '300', '400', '500', '600', '700', '800', '900', '950'] as const

// 定义语义色分组
const SEMANTIC_GROUPS = [
  {
    label: '背景与表面',
    items: [
      { key: 'background-page', label: '页面底色' },
      { key: 'surface-default', label: '默认表面' },
      { key: 'surface-muted', label: '次级表面' },
      { key: 'border-default', label: '默认边框' },
      { key: 'border-strong', label: '强调边框' },
      { key: 'focus', label: '焦点环' }
    ]
  },
  {
    label: '文字与图标',
    items: [
      { key: 'text-primary', label: '主文字' },
      { key: 'text-secondary', label: '次文字' },
      { key: 'text-placeholder', label: '占位符' },
      { key: 'icon-primary', label: '主图标' },
      { key: 'icon-secondary', label: '次图标' },
      { key: 'icon-disabled', label: '禁用图标' }
    ]
  },
  {
    label: '品牌',
    items: [
      { key: 'brand-wash', label: '淡底' },
      { key: 'brand-subtle', label: '选中底' },
      { key: 'brand-default', label: '主色' },
      { key: 'brand-hover', label: '悬停' },
      { key: 'brand-active', label: '按压' },
      { key: 'brand-foreground', label: '前景' }
    ]
  }
] as const

// 定义 CSS 变量分组（变量名省略 --mh-semantic-color- 前缀）
const VARIABLE_GROUPS = [
  {
    label: '动作 · 主按钮',
    vars: [
      'action-primary-background-default',
      'action-primary-background-hover',
      'action-primary-background-active',
      'action-primary-text-default',
      'action-primary-border-default'
    ]
  },
  {
    label: '动作 · 状态按钮',
    vars: [
      'action-error-background-default',
      'action-error-background-hover',
      'action-error-background-active',
      'action-success-background-default',
      'action-info-background-default',
      'action-warning-background-default'
    ]
  },
  {
    label: '反馈条',
    vars: [
      'feedback-error-background',
      'feedback-error-text',
      'feedback-error-icon',
      'feedback-error-border',
      'feedback-success-background',
      'feedback-success-text',
      'feedback-warning-background',
      'feedback-warning-text',
      'feedback-info-background',
      'feedback-info-text'
    ]
  }
] as const

// 色值信息结构
interface SwatchInfo {
  hex: string
  text: string
}

// 读取根元素上生成的 CSS 变量
function readVariable(name: string): string {
  return getComputedStyle(document.documentElement).getPropertyValue(name).trim()
}

// 计算相对亮度, 用于在色块内自适应前景色
function luminanceOf(hex: string): number {
  const value = parseInt(hex.replace('#', ''), 16)
  const channel = (shift: number) => {
    const c = ((value >> shift) & 255) / 255
    return c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4
  }
  return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
}

// 依据色块亮度选择深色或浅色前景
function readableOn(hex: string): string {
  return luminanceOf(hex) > 0.179 ? '#1F1F1F' : '#FFFFFF'
}

const paletteSwatches = ref<Record<string, SwatchInfo[]>>({})
const semanticSwatches = ref<Record<string, SwatchInfo>>({})
const variableValues = ref<Record<string, string>>({})

onMounted(() => {
  const palettes: Record<string, SwatchInfo[]> = {}
  for (const palette of PALETTES) {
    palettes[palette.name] = STEPS.map((step) => {
      const hex = readVariable(`--mh-core-color-${palette.name}-${step}`)
      return { hex, text: readableOn(hex) }
    })
  }
  paletteSwatches.value = palettes

  const semantics: Record<string, SwatchInfo> = {}
  for (const group of SEMANTIC_GROUPS) {
    for (const item of group.items) {
      const hex = readVariable(`--mh-semantic-color-${item.key}`)
      semantics[item.key] = { hex, text: readableOn(hex) }
    }
  }
  semanticSwatches.value = semantics

  const variables: Record<string, string> = {}
  for (const group of VARIABLE_GROUPS) {
    for (const name of group.vars) {
      variables[name] = readVariable(`--mh-semantic-color-${name}`)
    }
  }
  variableValues.value = variables
})
</script>

<template>
  <PageLayout>
    <div class="design-page">
      <MCard title="核心色板" class="design-card">
        <div v-for="palette in PALETTES" :key="palette.name" class="palette-row">
          <span class="palette-label">{{ palette.label }}</span>
          <div class="palette-swatches">
            <div v-for="(swatch, index) in paletteSwatches[palette.name]" :key="STEPS[index]" class="swatch" :style="{ backgroundColor: swatch.hex }">
              <span class="swatch-step" :style="{ color: swatch.text }">{{ STEPS[index] }}</span>
              <span class="swatch-hex" :style="{ color: swatch.text }">{{ swatch.hex }}</span>
            </div>
          </div>
        </div>
      </MCard>

      <MCard title="语义色" class="design-card">
        <div class="semantic-groups">
          <div v-for="group in SEMANTIC_GROUPS" :key="group.label" class="semantic-group">
            <h3 class="group-title">{{ group.label }}</h3>
            <div class="semantic-grid">
              <div v-for="item in group.items" :key="item.key" class="semantic-item">
                <span class="semantic-chip" :style="{ backgroundColor: semanticSwatches[item.key]?.hex }" />
                <span class="semantic-label">{{ item.label }}</span>
                <span class="semantic-hex">{{ semanticSwatches[item.key]?.hex }}</span>
              </div>
            </div>
          </div>
        </div>
      </MCard>

      <MCard title="CSS 变量" class="design-card">
        <div class="variable-groups">
          <div v-for="group in VARIABLE_GROUPS" :key="group.label" class="variable-group">
            <h3 class="group-title">{{ group.label }}</h3>
            <div class="variable-grid">
              <div v-for="name in group.vars" :key="name" class="variable-row">
                <span class="variable-chip" :style="{ backgroundColor: variableValues[name] }" />
                <code class="variable-name">--mh-semantic-color-{{ name }}</code>
                <code class="variable-value">{{ variableValues[name] }}</code>
              </div>
            </div>
          </div>
        </div>
      </MCard>
    </div>
  </PageLayout>
</template>

<style scoped lang="scss">
.design-page {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-comfortable);
}

.design-card {
  // 离屏区块跳过渲染, 降低长页面滚动重绘开销
  content-visibility: auto;
  contain-intrinsic-size: auto 560px;
}

.group-title {
  margin-bottom: var(--mh-semantic-spacing-default);
  font-size: var(--mh-semantic-font-size-caption);
  font-weight: var(--mh-semantic-font-weight-medium);
  color: var(--mh-semantic-color-text-secondary);
}

// 核心色板
.palette-row {
  display: flex;
  align-items: stretch;
  gap: var(--mh-semantic-spacing-default);
  padding: var(--mh-semantic-spacing-relaxed) 0;

  &:first-of-type {
    padding-top: 0;
  }
}

.palette-label {
  flex: none;
  width: 56px;
  padding-top: var(--mh-semantic-spacing-compact);
  font-size: var(--mh-semantic-font-size-caption);
  color: var(--mh-semantic-color-text-secondary);
}

.palette-swatches {
  display: flex;
  gap: var(--mh-semantic-spacing-snug);
  flex: 1;
  min-width: 0;
  overflow-x: auto;
  padding-bottom: var(--mh-semantic-spacing-compact);
}

.swatch {
  flex: 1 0 62px;
  min-width: 62px;
  height: 56px;
  box-sizing: border-box;
  padding: var(--mh-semantic-spacing-snug) var(--mh-semantic-spacing-default);
  border-radius: var(--mh-semantic-radius-default);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: flex-start;
}

.swatch-step {
  font-size: var(--mh-semantic-font-size-caption);
  font-weight: var(--mh-semantic-font-weight-medium);
}

.swatch-hex {
  font-size: var(--mh-semantic-font-size-caption);
  font-family: var(--mh-semantic-font-family-mono, monospace);
  white-space: nowrap;
}

// 语义色
.semantic-groups {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-comfortable);
}

.semantic-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: var(--mh-semantic-spacing-comfortable) var(--mh-semantic-spacing-default);
}

.semantic-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: var(--mh-semantic-spacing-compact);
}

.semantic-chip {
  width: 100%;
  height: 40px;
  box-sizing: border-box;
  border-radius: var(--mh-semantic-radius-default);
  border: 1px solid var(--mh-semantic-color-border-default);
}

.semantic-label {
  font-size: var(--mh-semantic-font-size-caption);
  color: var(--mh-semantic-color-text-primary);
}

.semantic-hex {
  font-size: var(--mh-semantic-font-size-caption);
  font-family: var(--mh-semantic-font-family-mono, monospace);
  color: var(--mh-semantic-color-text-placeholder);
}

// CSS 变量
.variable-groups {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-comfortable);
}

.variable-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: var(--mh-semantic-spacing-compact) var(--mh-semantic-spacing-wide);
}

.variable-row {
  display: flex;
  align-items: center;
  gap: var(--mh-semantic-spacing-default);
  min-width: 0;
}

.variable-chip {
  flex: none;
  width: 16px;
  height: 16px;
  box-sizing: border-box;
  border-radius: var(--mh-semantic-radius-none);
  border: 1px solid var(--mh-semantic-color-border-default);
}

.variable-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-family: var(--mh-semantic-font-family-mono, monospace);
  font-size: var(--mh-semantic-font-size-caption);
  color: var(--mh-semantic-color-text-secondary);
}

.variable-value {
  flex: none;
  font-family: var(--mh-semantic-font-family-mono, monospace);
  font-size: var(--mh-semantic-font-size-caption);
  color: var(--mh-semantic-color-text-primary);
}
</style>
