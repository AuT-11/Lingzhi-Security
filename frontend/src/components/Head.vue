<template>
  <nav class="fixed top-0 w-full z-50 bg-white/80 backdrop-blur-xl shadow-sm border-b border-slate-100 font-[var(--font-body)]">
    <div class="max-w-7xl mx-auto flex justify-between items-center px-8 h-16">
      <!-- 左侧：Logo + 导航链接 -->
      <div class="flex items-center gap-8">
        <img
          src="@/assets/logo.png"
          alt="Logo"
          class="h-11 cursor-pointer object-contain"
          @click="$router.push('/')"
        />
        <!-- 鼠标跟随 + 激活指示栏 -->
        <div
          class="hidden md:flex nav-wrap"
          :class="{ 'is-ready': transitionReady }"
          @mouseleave="hoveredIndex = -1"
        >
          <router-link
            v-for="(tab, i) in tabs"
            :key="tab.path"
            :to="tab.path"
            class="nav-label"
            :class="{ 'is-active': isActive(tab.path) }"
            @mouseenter="hoveredIndex = i"
          >
            <span>{{ tab.label }}</span>
          </router-link>
          <!-- 跟随鼠标的背景滑块 -->
          <div v-show="hoveredIndex >= 0 || activeIndex >= 0" class="nav-slidebar" :style="{ transform: `translateX(${slidePos * 100}%)` }"></div>
          <!-- 激活项的上下指示线 -->
          <div v-show="activeIndex >= 0" class="nav-bar" :style="{ transform: `translateX(${activeIndex * 100}%)` }"></div>
        </div>
      </div>

      <!-- 右侧：身份切换 + 消息通知 + 个人中心头像 -->
      <div class="flex items-center gap-4">
        <!-- 身份切换下拉 -->
        <el-dropdown trigger="click" @command="handleIdentityChange">
          <button class="flex items-center gap-1.5 px-3 py-1.5 rounded-xl hover:bg-slate-50 transition-all text-slate-600 border border-slate-200">
            <span class="material-symbols-outlined text-base">{{ currentIdentityIcon }}</span>
            <span class="text-xs font-semibold hidden sm:inline">{{ currentIdentityLabel }}</span>
            <span class="material-symbols-outlined text-xs">expand_more</span>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                v-for="item in identityOptions"
                :key="item.value"
                :command="item.value"
                :class="{ 'text-primary font-bold': userStore.identity === item.value }"
              >
                <span class="material-symbols-outlined text-base mr-2 align-middle">{{ item.iconName }}</span>
                {{ item.label }}
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <RouterLink
          v-if="adminDemoEnabled"
          class="hidden sm:inline text-xs text-primary"
          to="/admin"
        >后台演示</RouterLink>

        <!-- 个人中心头像 -->
        <div
          class="w-10 h-10 rounded-full bg-surface-container overflow-hidden cursor-pointer border-2 transition-all"
          :class="$route.path.startsWith('/my') ? 'border-primary' : 'border-transparent hover:border-primary'"
          @click="$router.push('/my')"
        >
          <img v-if="userStore.userInfo.avatar" :src="userStore.userInfo.avatar" alt="个人头像" class="w-full h-full object-cover" />
          <div v-else class="w-full h-full flex items-center justify-center text-slate-400 bg-slate-200">
            <span class="material-symbols-outlined">person</span>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { adminDemoEnabled } from '@/utils/adminDemo'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const tabs = [
  { label: '首页', path: '/home' },
  { label: '反诈识别', path: '/feature' },
  { label: '学习中心', path: '/personal-learning' },
  { label: '建议反馈', path: '/personal-suggestions' }
]

const identityOptions = [
  { value: 'child', label: '儿童', iconName: 'child_care' },
  { value: 'youth', label: '中青年', iconName: 'person' },
  { value: 'elder', label: '老年人', iconName: 'elderly' },
]

const currentIdentityIcon = computed(() => {
  return identityOptions.find(i => i.value === userStore.identity)?.iconName ?? 'person'
})

const currentIdentityLabel = computed(() => {
  return identityOptions.find(i => i.value === userStore.identity)?.label ?? '中青年'
})

const handleIdentityChange = (val) => {
  userStore.setIdentity(val)
  router.push('/home')
}

const isActive = (path) => {
  if (path === '/home') return route.path === '/home' || route.path === '/'
  return route.path.startsWith(path)
}

const hoveredIndex = ref(-1)
const activeIndex = computed(() => tabs.findIndex(t => isActive(t.path)))
// 鼠标在某项时跟随鼠标，否则停在激活项
const slidePos = computed(() => hoveredIndex.value >= 0 ? hoveredIndex.value : activeIndex.value)

// 初次渲染不走过渡（防止指示条从 0 滑到正确位置的闪烁），挂载后才启用
const transitionReady = ref(false)
onMounted(() => nextTick(() => { transitionReady.value = true }))
</script>

<style lang="scss" scoped>
.nav-wrap {
  --w-label: 90px;
  --p-y: 6px;
  --round: 8px;
  position: relative;
  display: flex;
  align-items: center;
  height: 64px; /* h-16 */
  padding: var(--p-y) 0;
}

.nav-label {
  position: relative;
  z-index: 2;
  width: var(--w-label);
  min-width: var(--w-label);
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.875rem;
  font-weight: 500;
  color: #64748b;
  text-decoration: none;
  cursor: pointer;
  user-select: none;
  transition: color 0.25s ease;
  -webkit-tap-highlight-color: transparent;

  span {
    overflow: hidden;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 1;
  }

  &.is-active {
    color: var(--el-color-primary, #409eff);
    font-weight: 600;
  }

  &:hover:not(.is-active) {
    color: #1e293b;
  }
}

/* 激活项上下指示线，停在激活位置不跟随鼠标 */
.nav-bar {
  position: absolute;
  left: 0;
  top: 0;
  width: var(--w-label);
  height: 100%;
  z-index: 1;
  pointer-events: none;
  transform-origin: 0 0;
  /* 初始无过渡，挂载后由 .is-ready 开启 */
  transition: none;

  &::before,
  &::after {
    content: '';
    position: absolute;
    height: 3px;
    width: 56%;
    left: 22%;
    background: var(--el-color-primary, #409eff);
    border-radius: 9999px;
  }

  &::before {
    top: 0;
    border-radius: 0 0 9999px 9999px;
  }

  &::after {
    bottom: 0;
    border-radius: 9999px 9999px 0 0;
  }
}

/* 跟随鼠标的背景滑块 */
.nav-slidebar {
  position: absolute;
  left: 0;
  top: var(--p-y);
  width: var(--w-label);
  height: calc(100% - var(--p-y) * 2);
  border-radius: var(--round);
  background: rgba(64, 158, 255, 0.09);
  z-index: 0;
  pointer-events: none;
  transform-origin: 0 0;
  /* 初始无过渡 */
  transition: none;
}

/* 挂载完成后启用丝滑过渡 */
.nav-wrap.is-ready .nav-bar,
.nav-wrap.is-ready .nav-slidebar {
  transition: transform 0.5s cubic-bezier(0.33, 0.83, 0.99, 0.98);
}
</style>
