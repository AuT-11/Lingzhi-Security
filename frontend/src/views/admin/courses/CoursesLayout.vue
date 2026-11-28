<template>
  <div class="flex h-full">
    <!-- 左侧边栏 -->
    <div class="w-[200px] bg-white border-r border-gray-100 p-4">
      <el-menu :default-active="activeMenu" router>
        <el-menu-item index="/admin/courses/list">
          <el-icon><List /></el-icon>
          <span>课程列表</span>
        </el-menu-item>
        <el-menu-item index="/admin/courses/edit">
          <el-icon><EditPen /></el-icon>
          <span>课程编辑</span>
        </el-menu-item>
      </el-menu>
    </div>
    <!-- 右侧内容区 -->
    <div class="flex-1 overflow-auto">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { List, EditPen } from '@element-plus/icons-vue'

const route = useRoute()

const activeMenu = computed(() => {
  if (route.path.includes('/detail/')) return '/admin/courses/list'
  return route.path
})
</script>

<style lang="scss" scoped>
</style>
