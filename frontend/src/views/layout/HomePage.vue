<template>
  <div>
    <!-- ===== 儿童首页 ===== -->
    <div v-if="userStore.identity === 'child'" class="kids-home">
      <div class="kids-bg" :style="{ backgroundImage: `url(${kidBg})` }"></div>
      <!-- 左下角：反诈识别按钮，下方超出 10px -->
      <img
        :src="featureBtn"
        alt="反诈识别"
        class="kids-btn kids-btn--left"
        @click="router.push('/feature')"
      />
      <!-- 右上角：学习中心按钮，上方超出 10px -->
      <img
        :src="learningBtn"
        alt="学习中心"
        class="kids-btn kids-btn--right"
        @click="router.push('/personal-learning')"
      />
    </div>

    <!-- ===== 默认首页（中青年/老年） ===== -->
    <div v-else>
    <!-- Carousel Section -->
    <section class="relative h-[921px] overflow-hidden bg-surface-container-low">
      <div class="flex h-full w-full overflow-x-auto snap-x snap-mandatory hide-scrollbar">
        <div class="min-w-full h-full snap-start relative">
          <div class="absolute inset-0 bg-gradient-to-r from-background via-background/40 to-transparent z-10"></div>
          <video class="absolute inset-0 w-full h-full object-cover" autoplay muted loop playsinline :poster="homePoster">
            <source :src="homeVideo" type="video/mp4"/>
          </video>
          <div class="relative z-20 h-full flex flex-col justify-center px-8 md:px-24 max-w-4xl">
            <span class="inline-block px-3 py-1 rounded-full bg-primary/10 text-primary text-xs font-bold tracking-widest mb-6 w-max">反诈学习与风险筛查</span>
            <h1 class="text-6xl md:text-8xl font-extrabold tracking-tighter text-on-surface mb-8 leading-[0.9]">自主防御<br/><span class="text-transparent bg-clip-text bg-gradient-to-r from-primary to-primary-container">Sentinel.</span></h1>
            <p class="text-xl text-on-surface-variant max-w-xl mb-12 font-medium">学习常见诈骗情景，筛查文本中的可疑提示词，并查看历次分析与防护建议。</p>
            <div class="flex gap-4">
              <button class="px-8 py-4 bg-gradient-to-r from-primary to-primary-container text-white rounded font-bold hover:shadow-xl transition-all active:scale-95" @click="router.push('/personal-learning')">反诈学习</button>
              <button class="px-8 py-4 bg-surface-container-highest text-on-surface rounded font-bold hover:bg-surface-dim transition-all active:scale-95" @click="router.push('/feature')">开始筛查</button>
            </div>
          </div>
        </div>
      </div>
      <div class="absolute bottom-12 left-24 z-20 flex gap-2">
        <div class="w-12 h-1 bg-primary rounded-full"></div>
        <div class="w-4 h-1 bg-outline-variant rounded-full opacity-50"></div>
        <div class="w-4 h-1 bg-outline-variant rounded-full opacity-50"></div>
      </div>
    </section>

    <!-- Product Introduction Section -->
    <section class="py-32 px-8 bg-surface-container-lowest overflow-hidden">
      <div class="max-w-7xl mx-auto grid grid-cols-1 md:grid-cols-2 gap-24 items-center">
        <div class="order-2 md:order-1">
          <div class="aspect-square rounded-3xl overflow-hidden relative group">
            <img class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-700" :src="screeningImage" alt="不同类型的材料"/>
            <div class="absolute inset-0 bg-primary/10 mix-blend-overlay"></div>
          </div>
        </div>
        <div class="order-1 md:order-2 space-y-8">
          <span class="text-sm font-bold text-primary tracking-widest uppercase">使用方式</span>
          <h2 class="text-5xl font-extrabold tracking-tighter text-on-surface leading-tight">文本风险筛查</h2>
          <p class="text-lg text-on-surface-variant leading-relaxed">粘贴短信、聊天记录或提交 UTF-8 TXT，查看命中的提示词及核验建议。</p>
          <ul class="space-y-4 pt-4">
            <li class="flex items-center gap-3 text-on-surface font-semibold">
              <span class="material-symbols-outlined text-primary">analytics</span>
              查看命中词语
            </li>
            <li class="flex items-center gap-3 text-on-surface font-semibold">
              <span class="material-symbols-outlined text-primary">fingerprint</span>
              查看规则分
            </li>
            <li class="flex items-center gap-3 text-on-surface font-semibold">
              <span class="material-symbols-outlined text-primary">hub</span>
              查看历史与报告
            </li>
          </ul>
        </div>
      </div>
    </section>

    <footer class="bg-surface-container-low px-8 py-10">
      <div class="max-w-7xl mx-auto flex flex-wrap items-center gap-6 text-sm text-on-surface-variant">
        <span class="font-bold text-on-surface">灵智安防</span>
        <RouterLink to="/personal-suggestions" class="hover:text-primary">风险建议</RouterLink>
        <RouterLink v-if="adminDemoEnabled" to="/admin" class="hover:text-primary">管理后台演示</RouterLink>
      </div>
    </footer>
  </div><!-- end v-else -->
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import homeVideo from '@/assets/home.mp4'
import homePoster from '@/assets/1.jpg'
import screeningImage from '@/assets/output.jpg'
import { adminDemoEnabled } from '@/utils/adminDemo'
import kidBg from '@/assets/kids_home/kid_background.png'
import featureBtn from '@/assets/kids_home/feature_button.png'
import learningBtn from '@/assets/kids_home/learning_button.png'

const router = useRouter()
const userStore = useUserStore()
</script>

<style lang="scss" scoped>
.parallax-bg {
  background-attachment: fixed;
  background-size: cover;
  background-position: center;
}

/* ── 儿童首页 ── */
.kids-home {
  position: relative;
  width: 100%;
  height: calc(100vh - 64px);
  overflow: hidden;
}

.kids-bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  z-index: 0;
}

/* 两个按钮通用 */
.kids-btn {
  position: absolute;
  height: 40vh;
  width: auto;
  cursor: pointer;
  z-index: 1;
  opacity: 1;
  transform: translateY(0);
  transition: opacity 0.25s ease, transform 0.25s ease;

  &:hover {
    opacity: 0.9;
    transform: translateY(-10px);
  }
}

/* 左下角：左侧无间距，底部超出 10px */
.kids-btn--left {
  left: 0;
  bottom: -10px;
}

/* 右上角：右侧无间距，顶部超出 10px */
.kids-btn--right {
  right: 0;
  top: -10px;
}
</style>
