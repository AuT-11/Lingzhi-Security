<template>
  <div class="p-6">
    <el-row :gutter="20">
      <!-- 左侧：统计图表 -->
      <el-col :span="8">
        <div class="space-y-5">
          <el-card shadow="hover">
            <template #header><span class="font-bold text-sm">反馈趋势（近30天）</span></template>
            <div ref="trendChartRef" class="h-[200px]"></div>
          </el-card>
          <el-card shadow="hover">
            <template #header><span class="font-bold text-sm">反馈类型分布</span></template>
            <div ref="typeChartRef" class="h-[200px]"></div>
          </el-card>
          <el-card shadow="hover">
            <template #header><span class="font-bold text-sm">处理率</span></template>
            <div ref="rateChartRef" class="h-[200px]"></div>
          </el-card>
        </div>
      </el-col>

      <!-- 右侧：反馈列表 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="font-bold text-lg">反馈列表</span>
            </div>
          </template>

          <el-table :data="feedbackList" stripe v-loading="loading" class="w-full">
            <el-table-column prop="feedbackId" label="ID" width="70" />
            <el-table-column prop="username" label="用户" width="100" />
            <el-table-column prop="type" label="类型" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="typeTagMap[row.type] || 'info'">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag size="small" :type="statusTagMap[row.status]">{{ statusLabelMap[row.status] }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleProcess(row)">处理</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="flex justify-end mt-4">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="total"
              layout="total, sizes, prev, pager, next"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 处理弹窗 -->
    <el-dialog v-model="processDialogVisible" title="处理反馈" width="600px">
      <div class="mb-4">
        <p class="text-sm text-gray-500 mb-1">反馈内容：</p>
        <p class="text-gray-800">{{ currentFeedback.content }}</p>
      </div>
      <!-- 历史回复 -->
      <div v-if="currentFeedback.replies?.length" class="mb-4">
        <p class="text-sm text-gray-500 mb-2">历史回复：</p>
        <div v-for="(reply, i) in currentFeedback.replies" :key="i" class="p-2 mb-2 bg-gray-50 rounded text-sm">
          <span class="text-gray-400">{{ reply.time }}</span>：{{ reply.content }}
        </div>
      </div>
      <el-form :model="processForm" label-width="80px">
        <el-form-item label="回复内容">
          <el-input v-model="processForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
        <el-form-item label="状态变更">
          <el-radio-group v-model="processForm.status">
            <el-radio value="processing">处理中</el-radio>
            <el-radio value="resolved">已完成</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import {
  getAdminFeedbackListService,
  getAdminFeedbackDetailService,
  processAdminFeedbackService,
  getFeedbackTrendService,
  getFeedbackTypeDistributionService,
  getFeedbackProcessRateService
} from '@/api/admin'

const feedbackList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterType = ref('')
const filterStatus = ref('')

const processDialogVisible = ref(false)
const currentFeedback = ref({})
const processForm = reactive({ reply: '', status: 'processing' })

const typeTagMap = { '误报': 'danger', '漏报': 'warning', '建议': '', '投诉': 'danger' }
const statusTagMap = { pending: 'info', processing: 'warning', resolved: 'success' }
const statusLabelMap = { pending: '待处理', processing: '处理中', resolved: '已完成' }

const trendChartRef = ref(null)
const typeChartRef = ref(null)
const rateChartRef = ref(null)
let charts = []

const loadFeedbackList = async () => {
  loading.value = true
  try {
    const res = await getAdminFeedbackListService({
      type: filterType.value, status: filterStatus.value,
      page: currentPage.value, pageSize: pageSize.value
    })
    feedbackList.value = res.data.list
    total.value = res.data.total
  } catch (e) {
    console.error('加载反馈列表失败:', e)
  } finally {
    loading.value = false
  }
}

const handleProcess = async (row) => {
  currentFeedback.value = row
  processForm.reply = ''
  processForm.status = row.status === 'pending' ? 'processing' : 'resolved'
  try {
    const res = await getAdminFeedbackDetailService(row.feedbackId)
    currentFeedback.value = res.data
  } catch (e) {
    console.error(e)
  }
  processDialogVisible.value = true
}

const submitProcess = async () => {
  if (!processForm.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await processAdminFeedbackService(currentFeedback.value.feedbackId, processForm)
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    loadFeedbackList()
  } catch (e) {
    console.error('处理失败:', e)
  }
}

const initCharts = async () => {
  try {
    const [trendRes, typeRes, rateRes] = await Promise.all([
      getFeedbackTrendService(),
      getFeedbackTypeDistributionService(),
      getFeedbackProcessRateService()
    ])

    const trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: trendRes.data.dates, axisLabel: { rotate: 45, fontSize: 9 } },
      yAxis: { type: 'value' },
      series: [{ data: trendRes.data.counts, type: 'line', smooth: true, areaStyle: { opacity: 0.15 } }],
      grid: { left: 40, right: 10, bottom: 50, top: 10 }
    })

    const typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{ type: 'pie', radius: ['35%', '65%'], data: typeRes.data, label: { formatter: '{b}: {d}%', fontSize: 10 } }]
    })

    const rateChart = echarts.init(rateChartRef.value)
    rateChart.setOption({
      series: [{ type: 'gauge', data: [{ value: rateRes.data.rate, name: '处理率' }], title: { fontSize: 12 }, detail: { formatter: '{value}%', fontSize: 14 }, axisLabel: { fontSize: 10 } }]
    })

    charts = [trendChart, typeChart, rateChart]
  } catch (e) {
    console.error('加载图表失败:', e)
  }
}

const handleResize = () => charts.forEach((c) => c?.resize())

onMounted(async () => {
  loadFeedbackList()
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
