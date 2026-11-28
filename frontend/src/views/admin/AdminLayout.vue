<template>
  <div class="flex h-screen bg-gray-50">
    <!-- 左侧导航栏 -->
    <div class="w-[220px] bg-white border-r border-gray-200 flex flex-col shadow-sm">
      <!-- Logo 区域 -->
      <div class="h-16 flex items-center gap-3 px-5 border-b border-gray-100">
        <div class="w-8 h-8 bg-primary rounded-lg flex items-center justify-center">
          <el-icon :size="18" color="#fff"><Monitor /></el-icon>
        </div>
        <span class="text-base font-bold text-gray-800 tracking-tight">管理后台演示</span>
      </div>

      <!-- 导航菜单 -->
      <el-menu
        :default-active="activeMenu"
        router
        class="flex-1 border-none"
      >
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据总览</span>
        </el-menu-item>
        <el-menu-item index="/admin/courses">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/feedback">
          <el-icon><ChatDotRound /></el-icon>
          <span>用户反馈</span>
        </el-menu-item>
        <el-menu-item index="/admin/messages">
          <el-icon><Bell /></el-icon>
          <span>消息推送</span>
        </el-menu-item>
      </el-menu>

      <!-- 底部用户信息 -->
      <div class="p-4 border-t border-gray-100">
        <div class="flex items-center gap-3 mb-3">
          <el-avatar :size="36" class="bg-primary/10 text-primary">
            {{ userStore.userInfo?.nickname?.charAt(0) || '管' }}
          </el-avatar>
          <span class="text-sm font-medium text-gray-700 truncate">{{ userStore.userInfo?.nickname || '管理员' }}</span>
        </div>
        <el-button type="danger" plain size="small" class="w-full" @click="handleLogout">
          退出登录
        </el-button>
      </div>
    </div>

    <!-- 右侧内容区 -->
    <div class="flex-1 overflow-auto">
      <div class="px-6 py-3 text-sm bg-amber-50 text-amber-900">
        此页面使用预设样例。表单操作仅用于界面演示。
        <RouterLink to="/home" class="ml-4 font-bold underline">返回用户端</RouterLink>
      </div>
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { User, DataLine, Reading, ChatDotRound, Bell, Monitor } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/admin/courses')) return '/admin/courses'
  return path
})

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
:deep(.el-menu-item) {
  height: 48px;
  line-height: 48px;
  margin: 2px 8px;
  border-radius: 8px;

  &.is-active {
    background-color: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
    font-weight: 600;
  }
}
</style>
