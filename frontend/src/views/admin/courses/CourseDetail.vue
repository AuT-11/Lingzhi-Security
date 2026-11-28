<template>
  <div class="p-6 space-y-6">
    <!-- 基本信息 -->
    <el-card shadow="hover">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="font-bold text-lg">课程详情</span>
          <el-button @click="handleBack">返回列表</el-button>
        </div>
      </template>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <p class="text-sm text-gray-500">课程名称</p>
          <p class="text-base font-medium">{{ courseData.courseName }}</p>
        </div>
        <div>
          <p class="text-sm text-gray-500">课程类型</p>
          <p><el-tag size="small">{{ courseData.courseType }}</el-tag></p>
        </div>
        <div>
          <p class="text-sm text-gray-500">适用人群</p>
          <p><el-tag v-for="t in courseData.targetAudience" :key="t" size="small" class="mr-1">{{ t }}</el-tag></p>
        </div>
        <div>
          <p class="text-sm text-gray-500">课程时长</p>
          <p>{{ courseData.duration }} 分钟</p>
        </div>
        <div class="col-span-2">
          <p class="text-sm text-gray-500">课程简介</p>
          <p class="text-gray-700">{{ courseData.description }}</p>
        </div>
        <div class="col-span-2">
          <p class="text-sm text-gray-500">标签</p>
          <p><el-tag v-for="tag in courseData.tags" :key="tag" size="small" type="info" class="mr-1">{{ tag }}</el-tag></p>
        </div>
      </div>
    </el-card>

    <!-- 章节内容 -->
    <el-card shadow="hover">
      <template #header><span class="font-bold">章节内容</span></template>
      <el-collapse>
        <el-collapse-item v-for="(ch, i) in courseData.chapters || []" :key="i" :title="`第${i + 1}章：${ch.title}`" :name="i">
          <p class="text-sm text-gray-500 mb-1">类型：{{ ch.type }}</p>
          <p v-if="ch.type !== '测验'" class="text-gray-700">{{ ch.content }}</p>
          <div v-else>
            <div v-for="(q, qi) in ch.questions" :key="qi" class="mb-2 p-2 bg-gray-50 rounded">
              <p class="font-medium">{{ qi + 1 }}. {{ q.title }}</p>
              <ul class="ml-4 text-sm text-gray-600">
                <li v-for="(opt, oi) in q.options" :key="oi" :class="{ 'text-green-600 font-bold': oi === q.answer }">
                  {{ String.fromCharCode(65 + oi) }}. {{ opt }} {{ oi === q.answer ? '✓' : '' }}
                </li>
              </ul>
            </div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <!-- 统计图表 2×2 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">学习人数</span></template>
          <div ref="learnerGaugeRef" class="h-[250px]"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">完成情况</span></template>
          <div ref="completionPieRef" class="h-[250px]"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">平均学习时长</span></template>
          <div ref="durationGaugeRef" class="h-[250px]"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">收藏情况</span></template>
          <div ref="favoritePieRef" class="h-[250px]"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { getAdminCourseDetailService, getAdminCourseStatsService } from '@/api/admin'

const router = useRouter()
const route = useRoute()

const courseData = ref({})
const statsData = ref({})

const learnerGaugeRef = ref(null)
const completionPieRef = ref(null)
const durationGaugeRef = ref(null)
const favoritePieRef = ref(null)
let charts = []

const handleBack = () => {
  router.push('/admin/courses/list')
}

const initCharts = () => {
  const s = statsData.value

  const learnerGauge = echarts.init(learnerGaugeRef.value)
  learnerGauge.setOption({
    series: [{ type: 'gauge', max: 1000, data: [{ value: s.learnerCount || 0, name: '学习人数' }], title: { fontSize: 12 }, detail: { formatter: '{value}', fontSize: 14 }, axisLabel: { fontSize: 10 } }]
  })

  const completionPie = echarts.init(completionPieRef.value)
  completionPie.setOption({
    tooltip: { trigger: 'item' },
    series: [{ type: 'pie', radius: ['40%', '70%'], data: [
      { value: s.completedCount || 0, name: '已完成', itemStyle: { color: '#67C23A' } },
      { value: (s.totalEnrolled || 0) - (s.completedCount || 0), name: '未完成', itemStyle: { color: '#E6A23C' } }
    ]}]
  })

  const durationGauge = echarts.init(durationGaugeRef.value)
  durationGauge.setOption({
    series: [{ type: 'gauge', max: 60, data: [{ value: s.avgDuration || 0, name: '分钟' }], title: { fontSize: 12 }, detail: { formatter: '{value} min', fontSize: 14 }, axisLabel: { fontSize: 10 } }]
  })

  const favoritePie = echarts.init(favoritePieRef.value)
  favoritePie.setOption({
    tooltip: { trigger: 'item' },
    series: [{ type: 'pie', radius: ['40%', '70%'], data: [
      { value: s.favoriteCount || 0, name: '已收藏', itemStyle: { color: '#409EFF' } },
      { value: (s.totalEnrolled || 0) - (s.favoriteCount || 0), name: '未收藏', itemStyle: { color: '#C0C4CC' } }
    ]}]
  })

  charts = [learnerGauge, completionPie, durationGauge, favoritePie]
}

const handleResize = () => charts.forEach((c) => c?.resize())

onMounted(async () => {
  const courseId = route.params.courseId
  try {
    const [detailRes, statsRes] = await Promise.all([
      getAdminCourseDetailService(courseId),
      getAdminCourseStatsService(courseId)
    ])
    courseData.value = detailRes.data
    statsData.value = statsRes.data
  } catch (e) {
    console.error('加载课程数据失败:', e)
  }
  await nextTick()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  charts.forEach((c) => c?.dispose())
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
</style>
