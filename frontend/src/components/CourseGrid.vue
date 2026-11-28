<template>
  <div>
    <!-- ===== 列表模式（老年 / 儿童）===== -->
    <div v-if="isSimpleMode" class="flex flex-col gap-4 stagger-children">
      <div
        v-for="(course, index) in courses"
        :key="course.id"
        v-show="index < 6 || showAll"
        class="group flex items-center gap-5 bg-surface-container-lowest rounded-2xl overflow-hidden cursor-pointer transition-all duration-300 hover:shadow-lg hover:-translate-y-1 pr-5"
      >
        <!-- 封面 -->
        <div class="relative shrink-0 w-36 h-24 overflow-hidden bg-slate-200">
          <img :src="course.cover" :alt="course.title" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" />
          <button
            class="absolute top-2 right-2 h-8 w-8 bg-white/90 backdrop-blur rounded-full flex items-center justify-center text-slate-400 hover:text-red-500 transition-colors shadow-sm"
            :aria-label="isBookmarked(course) ? '取消收藏' : '收藏课程'"
            @click.stop="learningStore.toggleBookmark(course, route.name)"
          >
            <span
              class="material-symbols-outlined text-base"
              :style="isBookmarked(course) ? `font-variation-settings: 'FILL' 1; color: #ef4444` : ''"
            >favorite</span>
          </button>
        </div>
        <!-- 文字 -->
        <div class="flex-1 py-3 min-w-0">
          <h3 class="text-2xl font-extrabold text-on-surface tracking-tight mb-1 leading-snug">
            <button type="button" class="text-left hover:text-primary" @click="openCourse(course)">{{ course.title }}</button>
          </h3>
          <p class="text-sm text-on-surface-variant line-clamp-2 mb-2 leading-relaxed">{{ course.desc }}</p>
          <div class="flex flex-wrap gap-1.5">
            <span v-for="tag in course.tags" :key="tag" class="text-xs font-semibold text-primary bg-primary/10 px-2.5 py-0.5 rounded-full">{{ tag }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 网格模式（默认）===== -->
    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 stagger-children">
      <div
        v-for="(course, index) in courses"
        :key="course.id"
        v-show="index < 6 || showAll"
        class="group bg-surface-container-lowest rounded-xl overflow-hidden transform transition-all duration-300 hover:shadow-xl hover:-translate-y-2 cursor-pointer"
      >
        <div class="aspect-video bg-slate-200 relative overflow-hidden">
          <img :src="course.cover" :alt="course.title" class="w-full h-full object-cover" />
          <button
            class="absolute top-3 right-3 h-9 w-9 bg-white/90 backdrop-blur rounded-full flex items-center justify-center text-slate-400 hover:text-red-500 transition-colors shadow-sm"
            :aria-label="isBookmarked(course) ? '取消收藏' : '收藏课程'"
            @click.stop="learningStore.toggleBookmark(course, route.name)"
          >
            <span
              class="material-symbols-outlined text-lg"
              :style="isBookmarked(course) ? `font-variation-settings: 'FILL' 1; color: #ef4444` : ''"
            >favorite</span>
          </button>
        </div>
        <div class="p-5">
          <h3 class="font-bold text-on-surface mb-2 tracking-tight">
            <button type="button" class="text-left hover:text-primary" @click="openCourse(course)">{{ course.title }}</button>
          </h3>
          <p class="text-sm text-on-surface-variant line-clamp-2 mb-3">{{ course.desc }}</p>
          <div class="flex flex-wrap gap-1.5">
            <span v-for="tag in course.tags" :key="tag" class="text-xs font-medium text-primary bg-primary/10 px-2 py-0.5 rounded-full">{{ tag }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="courses.length > 6" class="mt-8 text-center">
      <button
        class="px-6 py-2.5 text-sm font-bold text-on-surface-variant hover:text-primary border border-outline-variant/30 rounded-xl transition-colors"
        @click="showAll = !showAll"
      >{{ showAll ? '收起' : '查看更多课程' }}</button>
    </div>
    <el-dialog v-model="dialogVisible" :title="activeCourse?.title" width="min(92vw, 640px)">
      <template v-if="activeCourse">
        <img :src="activeCourse.cover" :alt="activeCourse.title" class="w-full max-h-72 object-contain" />
        <p class="mt-4 leading-relaxed">{{ activeCourse.desc }}</p>
        <p class="mt-3 leading-relaxed">{{ categoryTips[route.name] }}</p>
      </template>
      <template #footer>
        <el-button v-if="activeCourse" type="primary" @click="completeCourse">标为已读</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useLearningStore } from '@/stores/learning'

const props = defineProps({
  courses: {
    type: Array,
    required: true
  }
})

const userStore = useUserStore()
const learningStore = useLearningStore()
const route = useRoute()
const router = useRouter()
const isSimpleMode = computed(() => userStore.identity === 'child' || userStore.identity === 'elder')

const showAll = ref(false)
const activeCourse = computed(() => props.courses.find(course => String(course.id) === route.query.course))
const dialogVisible = ref(false)
watch(activeCourse, course => { dialogVisible.value = Boolean(course) }, { immediate: true })
watch(dialogVisible, visible => {
  if (!visible && activeCourse.value) {
    const { course, ...query } = route.query
    router.replace({ query })
  }
})

const isBookmarked = course => learningStore.isBookmarked(course, route.name)
const openCourse = course => router.replace({ query: { ...route.query, course: String(course.id) } })
const completeCourse = () => {
  learningStore.markComplete(activeCourse.value, route.name)
  dialogVisible.value = false
}

const categoryTips = {
  'learning-identity': '用自己查到的官方电话或原有联系方式核验对方身份。转账、缴费和提供验证码前，先结束当前通话。',
  'learning-investment': '通过官方渠道核验机构资质和产品信息。对保证收益、要求向个人账户入金的宣传保持警惕。',
  'learning-cashback': '遇到刷单、补单、解冻或垫付要求，停止继续付款，保留聊天和付款记录。',
  'learning-loan': '从机构官方渠道核验贷款条件。对放款前收费、刷流水和代办征信修复保持警惕。',
  'learning-social': '收到熟人紧急借钱时，用原有号码直接联系本人。涉及大额付款时，请可信联系人一起核实。',
  'learning-trade': '通过平台内订单页核验退款和付款信息，避免根据陌生人发送的二维码或链接付款。',
  'learning-tech': '拒绝陌生人的远程控制和屏幕共享请求。核实应用来源后再安装软件，并保护验证码。'
}
</script>

<style lang="scss" scoped>
</style>
