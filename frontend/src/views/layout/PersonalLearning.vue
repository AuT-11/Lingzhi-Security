<template>
  <!-- Hero Section — 与页面等宽，顶部无间距，无圆角 -->
  <section
    class="mb-8 h-[276px] md:h-[316px] overflow-hidden relative flex items-end"
    :style="heroStyle"
  >
    <div class="absolute inset-0 bg-black/35"></div>
    <div class="relative z-10 w-full px-10 sm:px-16 lg:px-24 pb-8 md:pb-10" style="max-width: 80rem; margin: 0 auto;">
      <h1 class="text-3xl md:text-6xl font-extrabold tracking-tight text-white mb-2 leading-[1.15]">个性化学习</h1>
      <p class="text-white/90 max-w-xl text-base md:text-lg leading-relaxed">
        精选的安全情报模块，根据您的风险分析结果为您推荐针对性学习内容。
      </p>
    </div>
  </section>

  <div class="pb-20 px-10 sm:px-16 lg:px-24 max-w-7xl mx-auto">
    <!-- 7 分类 Tab -->
    <nav class="flex flex-wrap gap-2 mb-8 border-b border-slate-200 pb-4">
      <router-link
        v-for="tab in tabs"
        :key="tab.path"
        :to="tab.path"
        class="px-4 py-2 rounded-full text-sm font-medium transition-colors"
        :class="$route.path === tab.path
          ? 'bg-primary text-white shadow-md shadow-primary/20'
          : 'bg-surface-container-low text-on-surface-variant hover:bg-surface-container-highest'"
      >
        {{ tab.label }}
      </router-link>
    </nav>

    <!-- 子路由内容：带 Tab 级别过渡，key 变化时平滑切换 -->
    <router-view v-slot="{ Component }">
      <Transition name="tab" mode="out-in">
        <component :is="Component" :key="$route.path" />
      </Transition>
    </router-view>
  </div>

  <!-- 简约页脚 -->
  <footer class="bg-surface-container-high py-8 px-8">
    <div class="max-w-7xl mx-auto flex flex-col md:flex-row justify-between items-center gap-4">
      <span class="text-on-surface-variant text-sm">© 2026 灵智安防。保留所有权利。</span>
    </div>
  </footer>
</template>

<script setup>
import heroBg from '@/assets/1.jpg'

const tabs = [
  { label: '冒充身份类', path: '/personal-learning/identity' },
  { label: '投资理财类', path: '/personal-learning/investment' },
  { label: '刷单返利类', path: '/personal-learning/cashback' },
  { label: '贷款征信类', path: '/personal-learning/loan' },
  { label: '情感社交类', path: '/personal-learning/social' },
  { label: '交易消费类', path: '/personal-learning/trade' },
  { label: '技术入侵类', path: '/personal-learning/tech' }
]

const heroStyle = {
  backgroundImage: `url(${heroBg})`,
  backgroundSize: 'cover',
  backgroundPosition: 'center'
}
</script>

<style lang="scss" scoped>
</style>
