<template>
  <section class="bg-surface-container-lowest rounded-2xl shadow-sm border border-outline-variant/10 p-8">
    <div class="flex flex-col md:flex-row justify-between items-start gap-4 mb-6">
      <h2 class="text-2xl font-extrabold">历史记录</h2>
      <div class="flex flex-wrap gap-1 bg-surface-container-low p-1 rounded-lg">
        <button v-for="tab in filterTabs" :key="tab" type="button"
          class="px-3 py-1.5 text-sm font-bold rounded-md"
          :class="activeTab === tab ? 'bg-white shadow-sm' : 'text-on-surface-variant'"
          :aria-pressed="activeTab === tab"
          @click="activeTab = tab"
        >{{ tab }}</button>
      </div>
    </div>

    <p v-if="loading && activeTab !== '学习进度'" class="text-sm">正在加载检测记录…</p>
    <p v-if="loadFailed && activeTab !== '学习进度'" class="text-sm text-error">检测历史读取失败。</p>
    <p v-if="!entries.length && !loading && !loadFailed" class="text-on-surface-variant">暂无记录。</p>

    <ul v-if="entries.length" class="divide-y divide-outline-variant/20">
      <li v-for="item in entries" :key="item.key" class="py-4">
        <RouterLink v-if="item.course" :to="{ name: item.course.route, query: { course: String(item.course.id) } }" class="font-bold text-primary hover:underline">
          {{ item.title }}
        </RouterLink>
        <details v-else>
          <summary class="cursor-pointer font-bold">{{ item.title }}</summary>
          <p class="mt-2 text-sm leading-relaxed text-on-surface-variant">{{ item.summary }}</p>
        </details>
        <p class="mt-1 text-xs text-on-surface-variant">{{ item.label }} · {{ item.displayDate }}</p>
      </li>
    </ul>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAnalysisHistoryService } from '@/api/analysis'
import { useLearningStore } from '@/stores/learning'

const learningStore = useLearningStore()
const filterTabs = ['全部', '检测记录', '学习进度']
const activeTab = ref('全部')
const tasks = ref([])
const loading = ref(true)
const loadFailed = ref(false)
const riskLabels = { HIGH: '较多关键词命中', MEDIUM: '关键词命中', LOW: '未命中规则', UNKNOWN: '未评估' }

const entries = computed(() => {
  const result = []
  if (activeTab.value !== '学习进度') {
    result.push(...tasks.value.map(task => ({
      key: task.taskId,
      title: task.fraudType || '风险筛查',
      label: task.analysisMethod === 'legacy_demo' ? '旧版演示结果' : riskLabels[task.riskLevel] || '检测记录',
      summary: task.summary,
      displayDate: task.createdAt,
      timestamp: Date.parse(task.createdAt?.replace(' ', 'T')) || 0
    })))
  }
  if (activeTab.value !== '检测记录') {
    result.push(...learningStore.completed.map(course => ({
      key: `${course.route}:${course.id}`,
      title: course.title,
      label: '已读课程',
      displayDate: new Date(course.completedAt).toLocaleString('zh-CN'),
      timestamp: Date.parse(course.completedAt),
      course
    })))
  }
  return result.sort((a, b) => b.timestamp - a.timestamp)
})

onMounted(async () => {
  try {
    const response = await getAnalysisHistoryService()
    tasks.value = response.data
  } catch {
    loadFailed.value = true
  } finally {
    loading.value = false
  }
})
</script>
