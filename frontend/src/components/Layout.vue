<script setup lang="ts">
import HeaderNav from './Header.vue'
import FooterBar from './Footer.vue'
</script>

<template>
  <div class="layout">
    <HeaderNav />
    <main class="main-content">
      <slot />
    </main>
    <FooterBar />
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-page);
}
.main-content {
  flex: 1;
  width: 100%;
  max-width: 1440px;
  margin: 0 auto;
  padding: 24px;
}
</style>
