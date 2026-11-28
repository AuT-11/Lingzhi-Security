<template>
  <div class="p-6">
    <el-card shadow="hover">
      <!-- 顶部栏 -->
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-lg font-bold text-gray-800">课程列表</h3>
        <div class="flex items-center gap-3">
          <el-input v-model="searchKeyword" placeholder="搜索课程名称" :prefix-icon="Search" clearable class="w-52" @input="handleSearch" />
          <el-button type="primary" @click="handleCreateCourse">新建课程</el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table :data="courseList" stripe v-loading="loading" class="w-full">
        <el-table-column prop="courseId" label="课程ID" width="80" />
        <el-table-column label="课程封面" width="90">
          <template #default="{ row }">
            <div class="w-[60px] h-[40px] bg-gray-200 rounded flex items-center justify-center text-xs text-gray-400">
              <el-image v-if="row.cover" :src="row.cover" fit="cover" class="w-full h-full rounded" />
              <span v-else>封面</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="courseName" label="课程名称" min-width="160" />
        <el-table-column label="适用人群" width="160"
          :filters="[{ text: '老年', value: '老年' }, { text: '小孩', value: '小孩' }, { text: '青年', value: '青年' }, { text: '全部', value: '全部' }]"
          :filter-method="(value, row) => row.targetAudience.includes(value)"
        >
          <template #default="{ row }">
            <el-tag v-for="t in row.targetAudience" :key="t" size="small" class="mr-1 mb-1">{{ t }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="courseType" label="课程类型" width="100"
          :filters="[{ text: '视频', value: '视频' }, { text: '图文', value: '图文' }, { text: '互动测验', value: '互动测验' }]"
          :filter-method="(value, row) => row.courseType === value"
        >
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="80" sortable>
          <template #default="{ row }">{{ row.duration }} 分钟</template>
        </el-table-column>
        <el-table-column prop="learnerCount" label="学习人数" width="100" sortable />
        <el-table-column prop="status" label="状态" width="80"
          :filters="[{ text: '上架', value: 'published' }, { text: '下架', value: 'unpublished' }]"
          :filter-method="(value, row) => row.status === value"
        >
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'info'" size="small">
              {{ row.status === 'published' ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">详情</el-button>
            <el-button type="warning" link size="small" @click="handleEditCourse(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getAdminCourseListService, deleteAdminCourseService } from '@/api/admin'

const router = useRouter()
const searchKeyword = ref('')
const courseList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadCourseList = async () => {
  loading.value = true
  try {
    const res = await getAdminCourseListService({ keyword: searchKeyword.value, page: currentPage.value, pageSize: pageSize.value })
    courseList.value = res.data.list
    total.value = res.data.total
  } catch (e) {
    console.error('加载课程列表失败:', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadCourseList()
}

const handleCreateCourse = () => {
  router.push('/admin/courses/edit')
}

const handleEditCourse = (row) => {
  router.push({ path: '/admin/courses/edit', query: { courseId: row.courseId } })
}

const handleDetail = (row) => {
  router.push(`/admin/courses/detail/${row.courseId}`)
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除课程「${row.courseName}」？`, '提示', { type: 'warning' })
  try {
    await deleteAdminCourseService(row.courseId)
    ElMessage.success('删除成功')
    loadCourseList()
  } catch (e) {
    console.error('删除失败:', e)
  }
}

onMounted(() => {
  loadCourseList()
})
</script>

<style lang="scss" scoped>
</style>
