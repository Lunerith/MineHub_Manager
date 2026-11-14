<script setup lang="ts">
// 引入依赖
import { MContent, MFooter, MHeader, MLayout, MSidebar } from '@minehub/ui'
</script>

<template>
  <MLayout>
    <MSidebar>1</MSidebar>
    <MLayout>
      <MHeader>2</MHeader>
      <MContent>
        <RouterView />
      </MContent>
      <MFooter>3</MFooter>
    </MLayout>
  </MLayout>
</template>
