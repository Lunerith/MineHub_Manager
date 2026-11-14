<script setup lang="ts">
// 引入依赖
import { onMounted, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { Moon, Sun } from 'lucide'
import { MButton } from '@minehub/ui'
import { useAppStore } from '@/stores'
import { useThemeTransition } from '@/composables'

// 定义主题切换
const appStore = useAppStore()
const { theme } = storeToRefs(appStore)
const { toggleTheme } = useThemeTransition({ theme })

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
      { key: 'surface-muted', label: '次级表面' }
    ]
  },
  {
    label: '边框与文字',
    items: [
      { key: 'border-default', label: '默认边框' },
      { key: 'border-strong', label: '强调边框' },
      { key: 'text-primary', label: '主文字' },
      { key: 'text-secondary', label: '次文字' },
      { key: 'text-placeholder', label: '占位符' }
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

// 定义按钮类型与反馈类型
const BUTTON_ROWS = [
  { type: 'primary', label: 'primary' },
  { type: 'error', label: 'error' },
  { type: 'success', label: 'success' },
  { type: 'info', label: 'info' },
  { type: 'warning', label: 'warning' },
  { type: 'text', label: 'text' }
] as const
const FEEDBACKS = ['error', 'success', 'info', 'warning'] as const

// 色值信息结构
interface SwatchInfo {
  hex: string
  text: string
}

// 读取根元素上生成的 CSS 变量, 解析为实际色值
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
})
</script>

<template>
  <div class="design-preview">
    <header class="design-head">
      <div>
        <h1 class="design-title">Design Token 预览</h1>
        <p class="design-sub">核心色板 · 语义色 · 按钮状态 · 反馈条，跟随当前主题实时渲染</p>
      </div>
      <MButton type="text" :icon="theme === 'dark' ? Sun : Moon" @click="toggleTheme">
        {{ theme === 'dark' ? '浅色主题' : '深色主题' }}
      </MButton>
    </header>

    <section class="design-card">
      <h2 class="section-title">核心色板</h2>
      <div v-for="palette in PALETTES" :key="palette.name" class="palette-row">
        <span class="palette-label">{{ palette.label }}</span>
        <div class="palette-swatches">
          <div v-for="(swatch, index) in paletteSwatches[palette.name]" :key="STEPS[index]" class="swatch" :style="{ backgroundColor: swatch.hex }">
            <span class="swatch-step" :style="{ color: swatch.text }">{{ STEPS[index] }}</span>
            <span class="swatch-hex" :style="{ color: swatch.text }">{{ swatch.hex }}</span>
          </div>
        </div>
      </div>
    </section>

    <section class="design-card">
      <h2 class="section-title">语义色</h2>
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
    </section>

    <section class="design-card">
      <h2 class="section-title">按钮</h2>
      <div class="button-grid">
        <div v-for="row in BUTTON_ROWS" :key="row.type" class="button-row">
          <span class="button-type">{{ row.label }}</span>
          <div class="button-group">
            <MButton :type="row.type">默认</MButton>
            <MButton :type="row.type" disabled>禁用</MButton>
            <MButton :type="row.type" loading>加载中</MButton>
          </div>
        </div>
      </div>
      <div class="button-row button-row--size">
        <span class="button-type">尺寸</span>
        <div class="button-group">
          <MButton size="small">小</MButton>
          <MButton size="medium">中</MButton>
          <MButton size="large">大</MButton>
          <MButton circle :icon="Moon" />
        </div>
      </div>
    </section>

    <section class="design-card">
      <h2 class="section-title">反馈条</h2>
      <div class="feedback-list">
        <div v-for="type in FEEDBACKS" :key="type" class="feedback" :style="{
          backgroundColor: `var(--mh-semantic-color-feedback-${type}-background)`,
          borderColor: `var(--mh-semantic-color-feedback-${type}-border)`,
          color: `var(--mh-semantic-color-feedback-${type}-text)`
        }">
          <span class="feedback-type">feedback.{{ type }}</span>
          <span>这是一个示例反馈信息</span>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.design-preview {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-comfortable);
  max-width: 1080px;
}

.design-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--mh-semantic-spacing-default);
  padding: var(--mh-semantic-spacing-relaxed) 0;
}

.design-title {
  font-size: var(--mh-semantic-font-size-title);
  font-weight: var(--mh-semantic-font-weight-semibold);
  line-height: var(--mh-semantic-line-height-heading);
  color: var(--mh-semantic-color-text-primary);
}

.design-sub {
  margin-top: var(--mh-semantic-spacing-compact);
  font-size: var(--mh-semantic-font-size-caption);
  color: var(--mh-semantic-color-text-secondary);
}

.design-card {
  box-sizing: border-box;
  padding: var(--mh-semantic-spacing-comfortable) var(--mh-semantic-spacing-wide);
  border-radius: var(--mh-semantic-radius-default);
  background-color: var(--mh-semantic-color-surface-default);
  border: 1px solid var(--mh-semantic-color-border-default);
}

.section-title {
  margin-bottom: var(--mh-semantic-spacing-comfortable);
  font-size: var(--mh-semantic-font-size-large);
  font-weight: var(--mh-semantic-font-weight-medium);
  line-height: var(--mh-semantic-line-height-heading);
  color: var(--mh-semantic-color-text-primary);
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
.semantic-group {
  margin-bottom: var(--mh-semantic-spacing-comfortable);

  &:last-child {
    margin-bottom: 0;
  }
}

.group-title {
  margin-bottom: var(--mh-semantic-spacing-default);
  font-size: var(--mh-semantic-font-size-caption);
  font-weight: var(--mh-semantic-font-weight-medium);
  color: var(--mh-semantic-color-text-secondary);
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

// 按钮
.button-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(360px, 1fr));
  gap: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-wide);
  margin-bottom: var(--mh-semantic-spacing-relaxed);
}

.button-row {
  display: flex;
  align-items: center;
  gap: var(--mh-semantic-spacing-default);
}

.button-row--size {
  padding-top: var(--mh-semantic-spacing-relaxed);
  border-top: 1px solid var(--mh-semantic-color-border-default);
}

.button-type {
  flex: none;
  width: 64px;
  font-size: var(--mh-semantic-font-size-caption);
  font-family: var(--mh-semantic-font-family-mono, monospace);
  color: var(--mh-semantic-color-text-secondary);
}

.button-group {
  display: flex;
  align-items: center;
  gap: var(--mh-semantic-spacing-default);
  flex-wrap: wrap;
}

// 反馈条
.feedback-list {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-default);
}

.feedback {
  display: flex;
  align-items: baseline;
  gap: var(--mh-semantic-spacing-default);
  padding: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-comfortable);
  border: 1px solid;
  border-radius: var(--mh-semantic-radius-default);
  font-size: var(--mh-semantic-font-size-body);
}

.feedback-type {
  font-size: var(--mh-semantic-font-size-caption);
  font-family: var(--mh-semantic-font-family-mono, monospace);
  opacity: 0.8;
}
</style>
