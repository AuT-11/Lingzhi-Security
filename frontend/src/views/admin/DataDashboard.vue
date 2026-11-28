<template>
  <div class="p-6 space-y-6">
    <!-- 核心指标卡片 -->
    <div class="grid grid-cols-6 gap-4">
      <el-card v-for="item in statItems" :key="item.label" shadow="hover" class="text-center">
        <p class="text-sm text-gray-500 mb-1">{{ item.label }}</p>
        <p class="text-xl font-bold" :class="item.color">{{ item.value }}</p>
      </el-card>
    </div>

    <!-- 图表区域 2×2 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">识别趋势图（近30天）</span></template>
          <div ref="trendChartRef" class="h-[300px]"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">用户活跃度分布</span></template>
          <div ref="activityChartRef" class="h-[300px]"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">课程热度排行 TOP10</span></template>
          <div ref="rankingChartRef" class="h-[300px]"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="font-bold">用户综合安全评分趋势</span></template>
          <div ref="safetyChartRef" class="h-[300px]"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 使用情况明细 -->
    <el-card shadow="hover">
      <el-tabs v-model="detailTab">
        <el-tab-pane label="反诈识别详情" name="analysis">
          <el-table :data="analysisRecords" v-loading="analysisLoading" class="w-full">
            <el-table-column prop="username" label="用户" width="120" />
            <el-table-column prop="type" label="识别类型" width="120" />
            <el-table-column prop="riskLevel" label="风险等级" width="100">
              <template #default="{ row }">
                <el-tag :type="riskTagType(row.riskLevel)" size="small">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="课程学习明细" name="study">
          <el-table :data="studyRecords" v-loading="studyLoading" class="w-full">
            <el-table-column prop="username" label="用户" width="120" />
            <el-table-column prop="courseName" label="课程" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '已完成' ? 'success' : 'warning'" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="duration" label="时长(分钟)" width="100" />
            <el-table-column prop="completedAt" label="完成时间" width="160" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getDashboardStatsService,
  getAnalysisTrendService,
  getActivityDistributionService,
  getCourseRankingService,
  getSafetyScoreTrendService,
  getDashboardAnalysisRecordsService,
  getDashboardStudyRecordsService
} from '@/api/admin'

const statItems = reactive([
  { label: '反诈识别总条数', value: '—', color: 'text-blue-600' },
  { label: '今日识别次数', value: '—', color: 'text-green-600' },
  { label: '课程完成率', value: '—', color: 'text-purple-600' },
  { label: '平均学习时长', value: '—', color: 'text-orange-600' },
  { label: '反馈处理率', value: '—', color: 'text-cyan-600' },
  { label: '用户增长率', value: '—', color: 'text-red-600' }
])

const trendChartRef = ref(null)
const activityChartRef = ref(null)
const rankingChartRef = ref(null)
const safetyChartRef = ref(null)

let trendChart = null
let activityChart = null
let rankingChart = null
let safetyChart = null

const detailTab = ref('analysis')
const analysisRecords = ref([])
const studyRecords = ref([])
const analysisLoading = ref(false)
const studyLoading = ref(false)

const riskTagType = (level) => {
  const map = { HIGH: 'danger', MEDIUM: 'warning', LOW: 'success' }
  return map[level] || 'info'
}

const loadStats = async () => {
  try {
    const res = await getDashboardStatsService()
    const d = res.data
    statItems[0].value = d.totalAnalysis.toLocaleString()
    statItems[1].value = d.todayAnalysis.toLocaleString()
    statItems[2].value = d.courseCompletionRate + '%'
    statItems[3].value = d.avgStudyDuration + ' min'
    statItems[4].value = d.feedbackProcessRate + '%'
    statItems[5].value = '+' + d.userGrowthRate + '%'
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

const initTrendChart = async () => {
  try {
    const res = await getAnalysisTrendService()
    trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: res.data.dates, axisLabel: { rotate: 45, fontSize: 10 } },
      yAxis: { type: 'value' },
      series: [{ data: res.data.counts, type: 'line', smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#409EFF' } }],
      grid: { left: 50, right: 20, bottom: 60, top: 20 }
    })
  } catch (e) {
    console.error('加载识别趋势失败:', e)
  }
}

const initActivityChart = async () => {
  try {
    const res = await getActivityDistributionService()
    activityChart = echarts.init(activityChartRef.value)
    activityChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: ['40%', '70%'],
        data: res.data.map((d) => ({ name: d.type, value: d.duration })),
        label: { formatter: '{b}: {d}%' }
      }]
    })
  } catch (e) {
    console.error('加载活跃度分布失败:', e)
  }
}

const initRankingChart = async () => {
  try {
    const res = await getCourseRankingService()
    const data = res.data.reverse()
    rankingChart = echarts.init(rankingChartRef.value)
    rankingChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.map((d) => d.courseName), axisLabel: { fontSize: 10, width: 100, overflow: 'truncate' } },
      series: [{ type: 'bar', data: data.map((d) => d.learnerCount), itemStyle: { color: '#67C23A', borderRadius: [0, 4, 4, 0] } }],
      grid: { left: 120, right: 30, bottom: 20, top: 10 }
    })
  } catch (e) {
    console.error('加载课程热度失败:', e)
  }
}

const initSafetyChart = async () => {
  try {
    const res = await getSafetyScoreTrendService()
    safetyChart = echarts.init(safetyChartRef.value)
    safetyChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: res.data.dates, axisLabel: { rotate: 45, fontSize: 10 } },
      yAxis: { type: 'value', min: 60, max: 100 },
      series: [{ data: res.data.scores, type: 'line', smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#E6A23C' } }],
      grid: { left: 50, right: 20, bottom: 60, top: 20 }
    })
  } catch (e) {
    console.error('加载安全评分趋势失败:', e)
  }
}

const loadAnalysisRecords = async () => {
  analysisLoading.value = true
  try {
    const res = await getDashboardAnalysisRecordsService({ page: 1, pageSize: 10 })
    analysisRecords.value = res.data.list
  } catch (e) {
    console.error('加载识别记录失败:', e)
  } finally {
    analysisLoading.value = false
  }
}

const loadStudyRecords = async () => {
  studyLoading.value = true
  try {
    const res = await getDashboardStudyRecordsService({ page: 1, pageSize: 10 })
    studyRecords.value = res.data.list
  } catch (e) {
    console.error('加载学习记录失败:', e)
  } finally {
    studyLoading.value = false
  }
}

const handleResize = () => {
  trendChart?.resize()
  activityChart?.resize()
  rankingChart?.resize()
  safetyChart?.resize()
}

onMounted(async () => {
  await loadStats()
  await nextTick()
  initTrendChart()
  initActivityChart()
  initRankingChart()
  initSafetyChart()
  loadAnalysisRecords()
  loadStudyRecords()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  trendChart?.dispose()
  activityChart?.dispose()
  rankingChart?.dispose()
  safetyChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
</style>
