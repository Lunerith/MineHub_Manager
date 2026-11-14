<script setup lang="ts">
// 引入依赖
import { MContent, MFooter, MHeader, MLayout, MSidebar } from '@minehub/ui'
</script>

<template>
  <MLayout>
    <MSidebar :width="240">1</MSidebar>
    <MLayout>
      <MHeader :height="48">2</MHeader>
      <MContent>
        <RouterView />
      </MContent>
      <MFooter :height="36">3</MFooter>
    </MLayout>
  </MLayout>
</template>
