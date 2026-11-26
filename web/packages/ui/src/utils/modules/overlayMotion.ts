// 引入依赖
import { prefersReducedMotion } from './motion'

// 根据浮层动效变量获取时长和缓动
export function getOverlayTiming(element: HTMLElement, component: 'modal' | 'drawer', entering: boolean) {
  const style = getComputedStyle(element)
  const prefix = `--mh-components-${component}-motion`
  const durationToken = style.getPropertyValue(`${prefix}-duration-${entering ? 'default' : 'exit'}`).trim()
  const easing = style.getPropertyValue(`${prefix}-easing-${entering ? 'enter' : 'exit'}`).trim() || 'ease'
  const durationValue = durationToken.match(/^(\d+(?:\.\d+)?)(ms|s)$/)
  const fallbackDuration = entering ? 300 : 180
  const duration = durationValue
    ? Number(durationValue[1]) * (durationValue[2] === 's' ? 1000 : 1)
    : fallbackDuration

  return {
    duration: prefersReducedMotion() ? 0 : duration,
    easing,
    fill: 'both' as const
  }
}

// 固定当前动画状态后取消动画
export function stopOverlayAnimation(animation: Animation | undefined) {
  if (!animation) return
  if (animation.playState !== 'idle') animation.commitStyles()
  animation.cancel()
}
