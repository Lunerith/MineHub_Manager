<template>
  <div class="console-layout">
    <slot/>
  </div>
</template>

<style scoped lang="scss">
.console-layout {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: grid;
  box-sizing: border-box;
  gap: var(--mh-semantic-spacing-default);
  grid-template-rows: auto minmax(0, 1fr) auto;
  padding-inline: var(--mh-semantic-spacing-comfortable);
}
</style>
