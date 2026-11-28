<template>
  <section class="bg-surface-container-lowest rounded-2xl border border-outline-variant/10 p-8">
    <h2 class="text-2xl font-extrabold mb-2">收藏课程</h2>
    <p class="text-sm text-on-surface-variant mb-6">收藏保存在当前浏览器。</p>
    <p v-if="!learningStore.bookmarks.length" class="text-on-surface-variant">
      暂无收藏。<RouterLink to="/personal-learning" class="text-primary underline">浏览反诈课程</RouterLink>
    </p>
    <ul v-else class="divide-y divide-outline-variant/20">
      <li v-for="item in learningStore.bookmarks" :key="`${item.route}:${item.id}`" class="flex items-center justify-between gap-4 py-4">
        <RouterLink :to="{ name: item.route, query: { course: String(item.id) } }" class="font-bold text-primary hover:underline">
          {{ item.title }}
        </RouterLink>
        <button type="button" class="text-sm text-on-surface-variant hover:text-error shrink-0" @click="learningStore.toggleBookmark(item, item.route)">
          取消收藏
        </button>
      </li>
    </ul>
  </section>
</template>

<script setup>
import { useLearningStore } from '@/stores/learning'

const learningStore = useLearningStore()
</script>
