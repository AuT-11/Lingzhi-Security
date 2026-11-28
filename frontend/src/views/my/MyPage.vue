<template>
  <div class="min-h-screen bg-surface-container-low">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col md:flex-row gap-8">

      <!-- Side Navigation -->
      <aside class="w-full md:w-64 shrink-0">
        <div class="bg-surface-container-lowest rounded-2xl p-4 shadow-sm border border-outline-variant/10 sticky top-28">
          <!-- 头像 + 昵称 -->
          <div class="flex items-center gap-3 px-4 py-4 mb-2">
            <div class="w-12 h-12 rounded-full bg-slate-200 flex items-center justify-center overflow-hidden">
              <span class="material-symbols-outlined text-3xl text-slate-400">person</span>
            </div>
            <div>
              <div class="font-bold text-on-surface text-sm">{{ userStore.userInfo?.nickname || '用户' }}</div>
              <div class="text-xs text-on-surface-variant">{{ userStore.userInfo?.username || '' }}</div>
            </div>
          </div>

          <nav class="space-y-1">
            <router-link
              v-for="item in menuItems"
              :key="item.path"
              :to="item.path"
              class="flex items-center gap-3 px-4 py-3 rounded-xl transition-colors"
              :class="$route.path === item.path ? 'bg-primary/10 text-primary font-bold' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'"
            >
              <span class="material-symbols-outlined" :style="$route.path === item.path ? `font-variation-settings: 'FILL' 1` : ''">{{ item.icon }}</span>
              {{ item.label }}
            </router-link>
          </nav>

          <div class="mt-8 pt-4 border-t border-outline-variant/20">
            <button class="w-full flex items-center gap-3 px-4 py-3 rounded-xl text-error hover:bg-error/10 transition-colors font-medium" @click="handleLogout">
              <span class="material-symbols-outlined">logout</span>
              退出登录
            </button>
          </div>
        </div>
      </aside>

      <!-- Main Content Area -->
      <main class="flex-1 min-w-0">
        <router-view v-slot="{ Component }">
          <Transition name="fade" mode="out-in">
            <component :is="Component" />
          </Transition>
        </router-view>
      </main>

    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const menuItems = [
  { label: '个人信息', icon: 'person', path: '/my/personal-info' },
  { label: '监护人绑定', icon: 'family_restroom', path: '/my/guardian-binding' },
  { label: '历史记录', icon: 'history', path: '/my/history-list' },
  { label: '收藏课程', icon: 'bookmarks', path: '/my/course-collection' }
]

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
