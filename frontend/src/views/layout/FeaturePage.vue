<template>
  <div style="background-color: #e9edf1;">
  <!-- Hero Section — 与页面等宽，顶部无间距，无圆角 -->
  <section
    class="h-[276px] md:h-[316px] overflow-hidden relative flex items-end"
    :style="heroStyle"
  >
    <div class="absolute inset-0 bg-black/35"></div>
    <div class="relative z-10 w-full px-10 sm:px-16 lg:px-24 pb-8 md:pb-10" style="max-width: 80rem; margin: 0 auto;">
      <h1 class="text-3xl md:text-6xl font-extrabold tracking-tight text-white mb-2 leading-[1.15]">反诈识别</h1>
      <p class="text-white/90 max-w-xl text-base md:text-lg leading-relaxed">
        粘贴可疑文本或提交 UTF-8 TXT，查看反诈关键词筛查结果。其他格式仅登记材料。
      </p>
    </div>
  </section>

  <div class="pb-20 px-10 sm:px-16 lg:px-24" style="max-width: 80rem; margin: 0 auto;">
    <!-- Recognition Modules Grid 3×2 -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-x-8 gap-y-14 pt-16 stagger-children">
      <section
        v-for="mod in modules"
        :key="mod.modality"
        class="feature-card group flex flex-col"
      >
        <div class="feature-card-content p-5 flex flex-col flex-1">
        <div
          class="rounded-lg bg-primary-fixed flex items-center justify-center text-primary mb-4 group-hover:scale-110 transition-transform"
          :class="isSimpleMode ? 'w-20 h-20' : 'w-10 h-10'"
        >
          <span class="material-symbols-outlined" :class="isSimpleMode ? 'text-5xl' : 'text-xl'">{{ mod.icon }}</span>
        </div>
        <h3 class="font-bold tracking-tight mb-1.5" :class="isSimpleMode ? 'text-xl' : 'text-base'">{{ mod.title }}</h3>
        <p v-if="!isSimpleMode" class="text-on-surface-variant text-xs leading-relaxed mb-4 flex-grow">{{ mod.desc }}</p>
        <div v-else class="flex-grow"></div>

        <!-- 文本模块：textarea + 确认分析按钮 -->
        <template v-if="mod.modality === 'text'">
          <textarea
            v-model="mod.textContent"
            placeholder="请粘贴短信或聊天记录文本..."
            class="feature-textarea mb-3"
          />
          <el-button
            type="primary"
            class="w-full !rounded-2xl !h-auto !py-2 !transition-all !duration-200 hover:!brightness-110 hover:!shadow-lg active:!scale-[0.97]"
            :loading="mod.loading"
            @click="handleAnalyze(mod)"
          >
            {{ mod.loading ? '分析中，请稍后' : '确认分析' }}
          </el-button>
        </template>

        <!-- 文件模块：选择文件 + 确认分析 同行 3:2 -->
        <template v-else>
          <div class="flex items-center gap-1.5 px-3 py-2 bg-surface-container-low rounded-lg mb-3">
            <span class="material-symbols-outlined text-primary text-sm">info</span>
            <span class="text-[10px] font-semibold text-primary uppercase tracking-widest">{{ mod.acceptLabel }}</span>
          </div>
          <div class="flex gap-2 items-stretch">
            <el-popover
              placement="top"
              :width="280"
              trigger="hover"
              :disabled="!mod.files.length"
            >
              <template #reference>
                <label class="flex-[2] py-2 text-sm bg-gradient-to-r from-primary to-primary-container text-white rounded-2xl font-semibold flex items-center justify-center gap-1.5 cursor-pointer select-none transition-all duration-200 hover:brightness-110 hover:shadow-lg active:scale-[0.97]">
                  <span class="material-symbols-outlined text-base leading-none">upload_file</span>
                  选择文件
                  <input
                    type="file"
                    class="hidden"
                    :accept="mod.accept"
                    multiple
                    @change="handleFileSelect($event, mod)"
                  />
                </label>
              </template>
              <div class="text-sm">
                <div class="font-bold mb-2">已选文件 ({{ mod.files.length }})</div>
                <div
                  v-for="(f, idx) in mod.files"
                  :key="idx"
                  class="flex justify-between items-center py-1.5 border-b border-slate-100 last:border-0"
                >
                  <span class="truncate max-w-[200px]">{{ f.name }}</span>
                  <button class="text-red-400 hover:text-red-600 ml-2" @click="removeFile(mod, idx)">×</button>
                </div>
              </div>
            </el-popover>
            <el-button
              type="primary"
              class="flex-[1] !rounded-2xl !h-auto !transition-all !duration-200 hover:!brightness-110 hover:!shadow-lg active:!scale-[0.97] !py-2"
              :loading="mod.loading"
              @click="handleAnalyze(mod)"
            >
              {{ mod.loading ? '分析中…' : '确认分析' }}
            </el-button>
          </div>
        </template>
        </div>
      </section>
    </div>

    <!-- 分析结果弹窗 -->
    <el-dialog
      v-model="resultVisible"
      width="min(92vw, 820px)"
      align-center
      :show-close="false"
      class="result-dialog"
    >
      <template #header>
        <div class="relative flex items-center justify-between px-6 py-6 md:px-8 md:py-7">
          <div class="flex items-center gap-3">
            <div class="w-11 h-11 rounded-2xl bg-[#c81e34]/10 flex items-center justify-center text-[#c81e34] shadow-[0_10px_30px_rgba(200,30,52,0.12)]">
              <span class="material-symbols-outlined text-[22px]">analytics</span>
            </div>
            <div>
              <h2 class="text-2xl font-headline font-extrabold tracking-tight text-on-surface">分析结果</h2>
              <p class="text-xs font-semibold tracking-[0.18em] text-on-surface-variant/70 uppercase mt-1">
                文本风险筛查
              </p>
            </div>
          </div>
          <button
            class="result-close-btn"
            type="button"
            aria-label="关闭分析结果"
            @click="resultVisible = false"
          >
            <span class="material-symbols-outlined text-[20px]">close</span>
          </button>
        </div>
      </template>

      <div v-if="resultData" class="result-modal relative overflow-hidden">
        <div class="result-modal__glow result-modal__glow--primary"></div>
        <div class="result-modal__glow result-modal__glow--danger"></div>
        <div class="result-modal__scanline"></div>

        <div class="relative px-6 py-7 md:px-8 md:py-8">
          <div class="grid grid-cols-1 md:grid-cols-[0.95fr_1.05fr] gap-10 items-center">
            <div class="flex flex-col items-center text-center">
              <div class="relative w-[240px] h-[160px] mb-4">
                <svg viewBox="0 0 240 140" class="w-full h-full overflow-visible">
                  <path
                    d="M 20 120 A 100 100 0 0 1 220 120"
                    fill="none"
                    stroke="rgba(215, 223, 233, 0.92)"
                    stroke-width="18"
                    stroke-linecap="round"
                  />
                  <path
                    d="M 20 120 A 100 100 0 0 1 220 120"
                    fill="none"
                    :stroke="modalAccentColor"
                    stroke-width="18"
                    stroke-linecap="round"
                    :stroke-dasharray="`${gaugeStrokeLength} 999`"
                    class="result-gauge__progress"
                  />
                </svg>
                <div class="absolute inset-0 flex flex-col items-center justify-end pb-1">
                  <div class="flex items-end gap-1 leading-none">
                    <span class="text-[56px] font-black tracking-[-0.04em]" :style="{ color: modalAccentColor }">
                    {{ resultData.riskScore == null ? '—' : riskPercentage }}
                    </span>
                    <span v-if="resultData.riskScore != null" class="text-2xl font-black mb-[6px]" :style="{ color: modalAccentColor }">/ 100</span>
                  </div>
                  <span class="text-[11px] font-bold tracking-[0.26em] text-on-surface-variant/65 uppercase mt-1">
                    文本规则分
                  </span>
                </div>
              </div>

              <div
                class="inline-flex items-center gap-2 px-4 py-2 rounded-full text-sm font-bold text-white shadow-[0_12px_32px_rgba(200,30,52,0.22)]"
                :style="{ background: modalRiskPillBackground }"
              >
                <span class="material-symbols-outlined text-[18px]">{{ modalStatusIcon }}</span>
                {{ modalRiskLabel }}
              </div>
            </div>

            <div class="space-y-6 text-left">
              <div>
                <div class="text-[10px] font-bold uppercase tracking-[0.24em] text-on-surface-variant/60 mb-3">
                  诈骗类型识别
                </div>
                <div class="inline-flex items-center gap-3 px-4 py-3 rounded-2xl bg-[#edf6ff] text-[#0a5ea8] shadow-[inset_0_0_0_1px_rgba(10,94,168,0.14)]">
                  <span class="material-symbols-outlined text-[20px]">{{ fraudTypeIcon }}</span>
                  <span class="font-bold text-sm md:text-base">{{ resultData.fraudType || '待识别类型' }}</span>
                </div>
              </div>

              <div>
                <div class="text-[10px] font-bold uppercase tracking-[0.24em] text-on-surface-variant/60 mb-3">
                  风险特征分析
                </div>
                <div class="flex flex-wrap gap-2.5">
                  <span
                    v-for="feature in modalRiskFeatures"
                    :key="feature"
                    class="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-white/78 text-xs font-semibold text-on-surface-variant shadow-[inset_0_0_0_1px_rgba(148,163,184,0.12)] backdrop-blur-sm"
                  >
                    <span class="w-1.5 h-1.5 rounded-full" :style="{ backgroundColor: modalAccentColor }"></span>
                    {{ feature }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <div class="mt-8 rounded-[24px] bg-white/72 px-5 py-5 md:px-6 md:py-6 shadow-[inset_0_0_0_1px_rgba(148,163,184,0.10)] backdrop-blur-md">
            <h4 class="text-sm font-bold text-on-surface mb-2 flex items-center gap-2">
              <span class="material-symbols-outlined text-[18px] text-primary">info</span>
              风险简介
            </h4>
            <p class="text-sm leading-7 text-on-surface-variant">
              {{ resultData.summary || '当前结果未返回风险摘要，请结合风险评分和类型判断可疑程度。' }}
            </p>
          </div>
        </div>

        <div class="relative px-6 py-5 md:px-8 md:py-6">
          <div class="flex flex-col sm:flex-row gap-4">
            <button
              type="button"
              class="result-action-btn result-action-btn--primary"
              @click="goToCourse"
            >
              <span class="material-symbols-outlined text-[18px]">school</span>
              前往学习课程
            </button>
            <button
              type="button"
              class="result-action-btn result-action-btn--secondary"
              @click="handleViewSuggestions"
            >
              <span class="material-symbols-outlined text-[18px]">psychology</span>
              查看个性化建议
            </button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
  </div><!-- /bg wrapper -->

  <!-- 简约页脚 -->
  <footer class="bg-surface-container-high py-8 px-8">
    <div class="max-w-7xl mx-auto flex flex-col md:flex-row justify-between items-center gap-4">
      <span class="text-on-surface-variant text-sm">© 2026 灵智安防。保留所有权利。</span>
    </div>
  </footer>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import heroBg from '@/assets/2.jpg'
import { useUserStore } from '@/stores/user'
import {
  uploadFileService,
  uploadTextService,
  createTaskService,
  getTaskProgressService,
  getTaskResultService
} from '@/api/analysis'
const router = useRouter()
const userStore = useUserStore()

// 儿童/老年模式：大图标、省略描述
const isSimpleMode = computed(() => userStore.identity === 'child' || userStore.identity === 'elder')

const heroStyle = {
  backgroundImage: `url(${heroBg})`,
  backgroundSize: 'cover',
  backgroundPosition: 'center'
}
const guideRouteMap = {
  1: '/personal-learning/identity',
  2: '/personal-learning/investment',
  3: '/personal-learning/cashback',
  4: '/personal-learning/loan',
  5: '/personal-learning/social',
  6: '/personal-learning/trade',
  7: '/personal-learning/tech'
}

const modules = reactive([
  {
    modality: 'audio',
    icon: 'mic',
    title: '通话录音识别',
    desc: '可登记录音文件。请粘贴转写后的文字进行筛查。',
    accept: '.mp3,.wav,.m4a',
    acceptLabel: '支持 MP3, WAV, M4A 格式',
    files: [],
    loading: false,
    textContent: ''
  },
  {
    modality: 'image',
    icon: 'image',
    title: '聊天截图 / 转账截图识别',
    desc: '可登记截图。请粘贴截图里的可疑文字进行筛查。',
    accept: '.jpg,.png,.webp',
    acceptLabel: '支持 JPG, PNG, WEBP 格式',
    files: [],
    loading: false,
    textContent: ''
  },
  {
    modality: 'text',
    icon: 'sms',
    title: '短信 / 聊天记录识别',
    desc: '粘贴可疑短信或聊天记录，筛查常见诈骗提示词。',
    accept: '',
    acceptLabel: '',
    files: [],
    loading: false,
    textContent: ''
  },
  {
    modality: 'document',
    icon: 'description',
    title: '文档合同识别',
    desc: 'UTF-8 TXT 支持关键词筛查，PDF 和 Word 仅登记材料。',
    accept: '.pdf,.doc,.docx,.txt',
    acceptLabel: '支持 PDF, DOC, DOCX, TXT 格式',
    files: [],
    loading: false,
    textContent: ''
  },
  {
    modality: 'video',
    icon: 'videocam',
    title: '视频内容识别',
    desc: '可登记视频文件。请粘贴转写后的文字进行筛查。',
    accept: '.mp4,.mov',
    acceptLabel: '支持 MP4, MOV 格式',
    files: [],
    loading: false,
    textContent: ''
  },
  {
    modality: 'multimodal',
    icon: 'hub',
    title: '综合智能分析',
    desc: '可混合提交多种文件，系统筛查其中可读取的文本。',
    accept: '.mp3,.wav,.m4a,.jpg,.png,.webp,.pdf,.doc,.docx,.txt,.mp4,.mov',
    acceptLabel: '支持上述文件格式',
    files: [],
    loading: false,
    textContent: ''
  }
])

const resultVisible = ref(false)
const resultData = ref(null)

const riskPercentage = computed(() => {
  const score = Number(resultData.value?.riskScore ?? 0)
  if (Number.isNaN(score)) return 0
  if (score <= 1) return Math.round(score * 100)
  return Math.max(0, Math.min(100, Math.round(score)))
})

const gaugeStrokeLength = computed(() => (314 * riskPercentage.value) / 100)

const modalRiskLabel = computed(() => {
  const level = resultData.value?.riskLevel
  if (level === 'HIGH') return '多项提示词命中'
  if (level === 'MEDIUM') return '提示词命中'
  if (level === 'LOW') return '未命中规则'
  return '未评估'
})

const modalStatusIcon = computed(() => {
  const level = resultData.value?.riskLevel
  if (level === 'HIGH') return 'dangerous'
  if (level === 'MEDIUM') return 'warning'
  if (level === 'LOW') return 'verified_user'
  return 'help'
})

const modalAccentColor = computed(() => {
  const level = resultData.value?.riskLevel
  if (level === 'HIGH') return '#ef4444'
  if (level === 'MEDIUM') return '#f59e0b'
  if (level === 'LOW') return '#10b981'
  return '#0f7ad8'
})

const modalRiskPillBackground = computed(() => {
  const level = resultData.value?.riskLevel
  if (level === 'HIGH') return 'linear-gradient(135deg, #dc2626 0%, #be123c 100%)'
  if (level === 'MEDIUM') return 'linear-gradient(135deg, #f59e0b 0%, #ea580c 100%)'
  if (level === 'LOW') return 'linear-gradient(135deg, #10b981 0%, #059669 100%)'
  return 'linear-gradient(135deg, #0f7ad8 0%, #12b5ea 100%)'
})

const fraudTypeIcon = computed(() => {
  const fraudType = resultData.value?.fraudType || ''
  if (fraudType.includes('客服')) return 'headset_mic'
  if (fraudType.includes('贷款') || fraudType.includes('征信')) return 'account_balance'
  if (fraudType.includes('投资') || fraudType.includes('理财')) return 'trending_up'
  if (fraudType.includes('返利') || fraudType.includes('刷单')) return 'shopping_bag'
  if (fraudType.includes('身份') || fraudType.includes('公检法')) return 'badge'
  if (fraudType.includes('社交') || fraudType.includes('情感')) return 'favorite'
  if (fraudType.includes('交易') || fraudType.includes('消费')) return 'storefront'
  if (fraudType.includes('技术') || fraudType.includes('黑客')) return 'memory'
  return 'psychology'
})

const modalRiskFeatures = computed(() => {
  const fusionEvidence = resultData.value?.fusionEvidence
  if (Array.isArray(fusionEvidence) && fusionEvidence.length) {
    return fusionEvidence.slice(0, 3)
  }

  const keywords = resultData.value?.modalResults?.text?.keywords
  if (Array.isArray(keywords) && keywords.length) {
    return keywords.slice(0, 3).map((keyword) => `${keyword} 关键词命中`)
  }

  const transcript = resultData.value?.modalResults?.audio?.transcript
  const ocrText = resultData.value?.modalResults?.image?.ocrText
  const fallbackFeatures = []

  if (transcript) fallbackFeatures.push('语音话术存在明显诱导')
  if (ocrText) fallbackFeatures.push('图像文本提示账户异常')
  if (resultData.value?.fraudType) fallbackFeatures.push(`${resultData.value.fraudType} 模式匹配`)

  return fallbackFeatures.length ? fallbackFeatures.slice(0, 3) : ['暂无关键词证据']
})

const handleFileSelect = (event, mod) => {
  const newFiles = Array.from(event.target.files)
  event.target.value = ''
  if (mod.files.length + newFiles.length > 10 || newFiles.some(file => !file.size || file.size > 50 * 1024 * 1024)) {
    ElMessage.warning('每次最多 10 个非空文件，单个不超过 50 MB')
    return
  }
  mod.files.push(...newFiles)
}

const removeFile = (mod, idx) => {
  mod.files.splice(idx, 1)
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

const handleAnalyze = async (mod) => {
  // 校验
  if (mod.modality === 'text') {
    if (!mod.textContent.trim()) {
      ElMessage.warning('请输入文本内容')
      return
    }
  } else {
    if (!mod.files.length) {
      ElMessage.warning('请先选择文件')
      return
    }
  }

  mod.loading = true
  try {
    // 步骤 1：上传
    const inputs = []
    if (mod.modality === 'text') {
      const res = await uploadTextService({
        content: mod.textContent,
        title: '文本分析',
        source: 'web'
      })
      inputs.push({ fileId: res.data.fileId, modality: 'text' })
    } else {
      for (const file of mod.files) {
        const formData = new FormData()
        formData.append('file', file)
        formData.append('modality', mod.modality === 'multimodal' ? 'multimodal' : mod.modality)
        formData.append('fileName', file.name)
        formData.append('source', 'web')
        const res = await uploadFileService(formData)
        inputs.push({ fileId: res.data.fileId, modality: res.data.modality })
      }
    }

    // 步骤 2：创建分析任务
    const taskRes = await createTaskService({
      inputs,
      sceneType: 'fraud_detection',
      analysisMode: mod.modality === 'multimodal' ? 'multimodal' : 'single'
    })
    const taskId = taskRes.data.taskId

    // 步骤 3：轮询进度
    let status = taskRes.data.status
    for (let attempt = 0; attempt < 15 && !['SUCCESS', 'FAILED'].includes(status); attempt++) {
      await sleep(2000)
      const progressRes = await getTaskProgressService(taskId)
      status = progressRes.data.status
    }

    if (status !== 'SUCCESS') {
      ElMessage.error(status === 'FAILED' ? '分析失败，请重试' : '分析等待超时，请查看历史记录')
      return
    }

    // 步骤 4：获取结果
    const result = await getTaskResultService(taskId)
    resultData.value = result.data

    resultVisible.value = true
  } catch {
    ElMessage.error('分析请求失败')
  } finally {
    mod.loading = false
  }
}

const goToCourse = () => {
  resultVisible.value = false
  const guideId = resultData.value?.personalGuideId
  const path = guideRouteMap[guideId] || '/personal-learning/identity'
  router.push(path)
}

const handleViewSuggestions = () => {
  resultVisible.value = false
  router.push('/personal-suggestions')
}
</script>

<style lang="scss" scoped>
.feature-card {
  position: relative;
  border-radius: 24px;
  /* 预先建立 stacking context，防止 hover 时 ::before/::after 突然出现闪烁 */
  transform: translateY(0);
  transition: all 0.48s cubic-bezier(0.23, 1, 0.32, 1);
}

.feature-card-content {
  border-radius: 22px;
  background: #ffffff;
  /* 不设 overflow: hidden，允许 ::before/::after 从卡片边缘露出 */
  transition: all 0.48s cubic-bezier(0.23, 1, 0.32, 1);
}

.feature-card::before {
  position: absolute;
  content: "";
  top: -0%;
  left: 50%;
  width: 90%;
  height: 90%;
  transform: translateX(-50%);
  background: #d2d5e5;
  z-index: -1;
  transform-origin: bottom;
  border-radius: inherit;
  transition: all 0.48s cubic-bezier(0.23, 1, 0.32, 1);
}

.feature-card::after {
  position: absolute;
  content: "";
  top: -0%;
  left: 50%;
  width: 80%;
  height: 80%;
  transform: translateX(-50%);
  background: #a9b3d2;
  z-index: -2;
  transform-origin: bottom;
  border-radius: inherit;
  transition: all 0.48s cubic-bezier(0.23, 1, 0.32, 1);
}

.feature-card:hover {
  transform: translateY(-16px);
}

.feature-card:hover::before {
  rotate: -4deg;
  top: 0;
  width: 100%;
  height: 100%;
}

.feature-card:hover::after {
  rotate: 4deg;
  top: 0;
  width: 100%;
  height: 100%;
}

.feature-textarea {
  width: 100%;
  height: 108px;          /* 固定高度，约 4 行 */
  resize: none;           /* 禁止拖动缩放 */
  overflow-y: auto;       /* 内容超出自动滚动条 */
  padding: 10px 12px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--el-text-color-primary, #303133);
  background: var(--el-fill-color-blank, #ffffff);
  border: 1.5px solid var(--el-border-color, #dcdfe6);
  border-radius: 12px;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
  box-sizing: border-box;

  &::placeholder {
    color: var(--el-text-color-placeholder, #a8abb2);
  }

  &:hover {
    border-color: var(--el-border-color-hover, #c0c4cc);
  }

  &:focus {
    border-color: var(--el-color-primary, #409eff);
    box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.15);
  }

  /* 自定义滚动条（仅 WebKit） */
  &::-webkit-scrollbar {
    width: 4px;
  }
  &::-webkit-scrollbar-track {
    background: transparent;
  }
  &::-webkit-scrollbar-thumb {
    background: var(--el-border-color, #dcdfe6);
    border-radius: 2px;
  }
}

.result-modal {
  background: transparent;
}

.result-modal__glow {
  position: absolute;
  width: 220px;
  height: 220px;
  border-radius: 9999px;
  filter: blur(52px);
  pointer-events: none;
}

.result-modal__glow--primary {
  top: -78px;
  right: -56px;
  background: rgba(15, 122, 216, 0.12);
}

.result-modal__glow--danger {
  left: -72px;
  bottom: 76px;
  background: rgba(239, 68, 68, 0.1);
}

.result-modal__scanline {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, transparent 50%, rgba(15, 122, 216, 0.03) 50%);
  background-size: 100% 4px;
  opacity: 0.55;
  pointer-events: none;
}

.result-gauge__progress {
  transition: stroke-dasharray 0.9s ease, stroke 0.3s ease;
}

.result-close-btn {
  width: 38px;
  height: 38px;
  border: 0;
  border-radius: 9999px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: rgba(67, 70, 86, 0.7);
  background: rgba(255, 255, 255, 0.45);
  transition: background-color 0.2s ease, color 0.2s ease, transform 0.2s ease;
}

.result-close-btn:hover {
  color: #191c1d;
  background: rgba(255, 255, 255, 0.72);
}

.result-close-btn:active {
  transform: scale(0.96);
}

.result-action-btn {
  flex: 1;
  min-height: 56px;
  border-radius: 18px;
  border: 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 800;
  transition: transform 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease;
}

.result-action-btn:hover {
  transform: translateY(-1px);
}

.result-action-btn:active {
  transform: scale(0.985);
}

.result-action-btn--primary {
  color: #ffffff;
  background: linear-gradient(135deg, #0f7ad8 0%, #12b5ea 100%);
  box-shadow: 0 18px 40px rgba(18, 181, 234, 0.24);
}

.result-action-btn--secondary {
  color: #0a5ea8;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: inset 0 0 0 1px rgba(10, 94, 168, 0.18);
}

:deep(.result-dialog) {
  border-radius: 30px;
  overflow: hidden;
  background:
    linear-gradient(180deg, rgba(248, 251, 255, 0.96) 0%, rgba(244, 248, 253, 0.95) 100%),
    linear-gradient(135deg, rgba(15, 122, 216, 0.08) 0%, rgba(255, 255, 255, 0) 48%, rgba(239, 68, 68, 0.06) 100%);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.22);
}

:deep(.result-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 0;
}

:deep(.result-dialog .el-dialog__body) {
  padding: 0;
  background: transparent;
}

:deep(.result-dialog .el-dialog__footer) {
  display: none;
}

:deep(.el-overlay-dialog) {
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}
</style>
