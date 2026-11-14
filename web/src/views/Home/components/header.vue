<template>
  <div class="home-header">
    <div class="home-header__left"></div>
    <div class="home-header__right"></div>
  </div>
</template>

<style scoped lang="scss">
.home-header {
  width: 100%;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--mh-semantic-spacing-default);
}

.home-header__left,
.home-header__right {
  min-width: 0;
  display: flex;
  align-items: center;
}

.home-header__left {
  flex: 1;
}

.home-header__right {
  flex-shrink: 0;
}
</style>
