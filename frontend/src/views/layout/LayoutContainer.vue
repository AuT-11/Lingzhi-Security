<template>
  <div class="min-h-screen bg-background">
    <Head />
    <main class="pt-16">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import Head from '@/components/Head.vue'
</script>

<style lang="scss" scoped>
main {
  min-height: calc(100vh - 64px);
}
</style>

<style lang="scss">
/* ── 一级页面过渡 ── */
.page-enter-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}
.page-leave-active {
  transition: opacity 0.14s ease;
}
.page-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.page-leave-to {
  opacity: 0;
}

/* ── 二级 Tab 过渡（如学习中心子 Tab）── */
.tab-enter-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.tab-leave-active {
  transition: opacity 0.1s ease;
}
.tab-enter-from {
  opacity: 0;
  transform: translateY(6px);
}
.tab-leave-to {
  opacity: 0;
}

/* ── 渐进式子元素入场动画 ── */
@keyframes fadeUpIn {
  from { opacity: 0; transform: translateY(20px); }
  to   { opacity: 1; transform: translateY(0); }
}

.stagger-children > * {
  animation: fadeUpIn 0.42s cubic-bezier(0.2, 0.8, 0.4, 1) both;
}
.stagger-children > *:nth-child(1)  { animation-delay: 0ms; }
.stagger-children > *:nth-child(2)  { animation-delay: 110ms; }
.stagger-children > *:nth-child(3)  { animation-delay: 220ms; }
.stagger-children > *:nth-child(4)  { animation-delay: 330ms; }
.stagger-children > *:nth-child(5)  { animation-delay: 440ms; }
.stagger-children > *:nth-child(6)  { animation-delay: 550ms; }
.stagger-children > *:nth-child(7)  { animation-delay: 660ms; }
.stagger-children > *:nth-child(8)  { animation-delay: 770ms; }
.stagger-children > *:nth-child(9)  { animation-delay: 880ms; }
.stagger-children > *:nth-child(10) { animation-delay: 990ms; }
.stagger-children > *:nth-child(11) { animation-delay: 1100ms; }
.stagger-children > *:nth-child(12) { animation-delay: 1210ms; }
</style>
