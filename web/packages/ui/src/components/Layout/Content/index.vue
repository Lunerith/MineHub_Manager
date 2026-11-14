<script setup lang="ts">
// 定义组件名称
defineOptions({
  name: 'MContent'
})
</script>

<template>
  <main class="m-layout-content">
    <slot />
  </main>
</template>

<style scoped lang="scss">
.m-layout-content {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  overflow: auto;
  grid-area: content;
  flex-direction: column;
}
</style>
