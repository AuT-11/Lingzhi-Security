<template>
  <!-- Hero Section — 与页面等宽，顶部无间距，无圆角 -->
  <section
    class="mb-8 h-[276px] md:h-[316px] overflow-hidden relative flex items-end"
    :style="heroStyle"
  >
    <div class="absolute inset-0 bg-black/35"></div>
    <div class="relative z-10 w-full px-10 sm:px-16 lg:px-24 pb-8 md:pb-10" style="max-width: 80rem; margin: 0 auto;">
      <h1 class="text-3xl md:text-6xl font-extrabold tracking-tight text-white mb-2 leading-[1.15]">建议反馈</h1>
      <p class="text-white/90 max-w-xl text-base md:text-lg leading-relaxed">
        基于您的分析历史，灵智安防为您生成的专属安全评估与防护建议。
      </p>
    </div>
  </section>

  <div class="pb-20 px-10 sm:px-16 lg:px-24 max-w-7xl mx-auto">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <!-- Left Column: Score -->
      <div class="lg:col-span-1 space-y-8">
        <!-- Overall Score -->
        <div class="bg-gradient-to-br from-primary to-primary-container rounded-3xl p-8 text-white relative overflow-hidden shadow-lg shadow-primary/20">
          <div class="absolute top-0 right-0 w-32 h-32 bg-white/10 rounded-full blur-2xl -mr-10 -mt-10"></div>
          <h3 class="text-sm font-bold uppercase tracking-widest opacity-80 mb-6">文本规则平均风险分</h3>
          <div class="flex items-end gap-2 mb-2">
            <span class="text-7xl font-black leading-none tracking-tighter">{{ reportData.riskScore ?? '--' }}</span>
            <span class="text-xl font-bold opacity-80 mb-1">/ 100</span>
          </div>
          <!-- 安全状态 Tag -->
          <div class="inline-flex items-center gap-1.5 px-3 py-1 bg-white/20 rounded-full text-sm font-bold backdrop-blur-sm mt-4">
            <span class="material-symbols-outlined text-[16px]">{{ safetyStatus.icon }}</span>
            {{ safetyStatus.label }}
          </div>
          <p class="text-sm opacity-80 mt-4 leading-relaxed">
            已记录 {{ reportData.analysisCount }} 次筛查。分数按已评估文本的规则分计算。
          </p>
        </div>

      </div>

      <!-- Right Column: Advice + PDF Card -->
      <div class="lg:col-span-2 space-y-8">
        <!-- 专属防护建议 -->
        <div class="bg-surface-container-lowest rounded-3xl p-8 border border-outline-variant/20 shadow-sm">
          <h3 class="font-bold text-xl text-on-surface mb-6 flex items-center gap-2">
            <span class="material-symbols-outlined text-tertiary">lightbulb</span>
            专属防护建议
          </h3>
          <div class="prose prose-slate max-w-none text-on-surface leading-relaxed whitespace-pre-wrap">{{ reportData.personalAdvice || '暂无建议数据' }}</div>
        </div>

        <!-- 个性化建议报告卡片（替代原PDF按钮） -->
        <div class="bg-surface-container-lowest rounded-3xl p-8 border border-outline-variant/20 shadow-sm">
          <div class="flex items-start gap-5">
            <div class="w-12 h-12 rounded-full bg-primary/10 flex items-center justify-center text-primary shrink-0">
              <span class="material-symbols-outlined text-[24px]">picture_as_pdf</span>
            </div>
            <div class="flex-1">
              <h3 class="font-bold text-xl text-on-surface mb-2">个性化建议报告</h3>
              <p class="text-sm text-on-surface-variant leading-relaxed mb-4">查看基于您风险分析生成的专属 PDF 报告</p>
              <button
                class="text-sm font-bold text-primary hover:text-primary-container transition-colors flex items-center gap-1"
                :disabled="pdfLoading"
                @click="handleShowPDF"
              >
                {{ pdfLoading ? '生成中...' : '查看个性化建议 PDF' }}
                <span class="material-symbols-outlined text-[16px]">arrow_forward</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- PDF 预览弹窗 -->
    <el-dialog v-model="pdfDialogVisible" title="PDF 报告预览" @closed="clearPreview" width="80%" top="5vh" align-center>
      <iframe v-if="pdfUrl" title="PDF 报告" :src="pdfUrl" class="w-full h-[70vh] border-0 rounded" />
      <template #footer>
        <el-button @click="pdfDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleDownloadPDF">下载 PDF</el-button>
      </template>
    </el-dialog>
  </div>

  <!-- 简约页脚 -->
  <footer class="bg-surface-container-high py-8 px-8">
    <div class="max-w-7xl mx-auto flex flex-col md:flex-row justify-between items-center gap-4">
      <span class="text-on-surface-variant text-sm">© 2026 灵智安防。保留所有权利。</span>
    </div>
  </footer>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import heroBg from '@/assets/3.jpg'
import { useUserStore } from '@/stores/user'
import { getUserReportService, generateReportService, downloadReportService } from '@/api/report'

const userStore = useUserStore()

const heroStyle = {
  backgroundImage: `url(${heroBg})`,
  backgroundSize: 'cover',
  backgroundPosition: 'center'
}

const reportData = reactive({
  riskScore: null,
  analysisCount: 0,
  personalAdvice: ''
})

const safetyStatus = computed(() => {
  const score = reportData.riskScore
  if (score == null) return { label: '暂无数据', icon: 'help' }
  if (score >= 70) return { label: '多条提示词命中', icon: 'gpp_bad' }
  if (score >= 40) return { label: '含可疑提示词', icon: 'warning' }
  return { label: '规则分较低', icon: 'shield' }
})

const pdfLoading = ref(false)
const pdfDialogVisible = ref(false)
const pdfUrl = ref('')
const currentReportId = ref('')
let disposed = false

const clearPreview = () => {
  if (pdfUrl.value) URL.revokeObjectURL(pdfUrl.value)
  pdfUrl.value = ''
}

onBeforeUnmount(() => {
  disposed = true
  clearPreview()
})

onMounted(async () => {
  try {
    const userId = userStore.userInfo?.id
    if (!userId) return
    const res = await getUserReportService(userId)
    Object.assign(reportData, res.data)
  } catch {
    ElMessage.error('获取报告数据失败')
  }
})

const handleShowPDF = async () => {
  pdfLoading.value = true
  try {
    const res = await generateReportService({ taskId: 'latest' })
    currentReportId.value = res.data.reportId
    const blob = await downloadReportService(currentReportId.value)
    if (disposed) return
    clearPreview()
    pdfUrl.value = URL.createObjectURL(blob)
    pdfDialogVisible.value = true
  } catch {
    ElMessage.error('生成 PDF 失败')
  } finally {
    pdfLoading.value = false
  }
}

const handleDownloadPDF = async () => {
  try {
    const blob = await downloadReportService(currentReportId.value)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `report-${currentReportId.value}.pdf`
    a.click()
    window.URL.revokeObjectURL(url)
  } catch {
    ElMessage.error('下载失败')
  }
}
</script>

<style lang="scss" scoped>
</style>
