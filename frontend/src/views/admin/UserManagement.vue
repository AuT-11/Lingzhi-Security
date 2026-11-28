<template>
  <div class="p-6 space-y-5">
    <!-- 顶部统计卡片 -->
    <div class="grid grid-cols-4 gap-4">
      <el-card v-for="item in statsCards" :key="item.label" shadow="hover" :body-style="{ padding: '20px' }" :class="item.cardClass">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm mb-1" :class="item.subColor">{{ item.label }}</p>
            <p class="text-2xl font-bold" :class="item.numColor">{{ item.value }}</p>
          </div>
          <div class="w-11 h-11 rounded-lg flex items-center justify-center" :class="item.bgClass">
            <el-icon :size="22" :class="item.iconClass"><component :is="item.icon" /></el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 用户列表 -->
    <el-card shadow="hover">
          <!-- 顶部栏 -->
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-lg font-bold text-gray-800">用户列表</h3>
            <el-input
              v-model="searchKeyword"
              placeholder="按用户名/手机号搜索"
              :prefix-icon="Search"
              clearable
              class="w-64"
              @input="handleSearch"
            />
          </div>

          <!-- 表格 -->
          <el-table :data="userList" stripe class="w-full" v-loading="tableLoading">
            <el-table-column prop="username" label="用户名" min-width="100">
              <template #default="{ row }">
                <el-link type="primary" @click="showUserDetail(row)">{{ row.username }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="userType" label="用户类型" width="100"
              :filters="[{ text: '老年', value: '老年' }, { text: '小孩', value: '小孩' }, { text: '青年', value: '青年' }]"
              :filter-method="filterUserType"
            >
              <template #default="{ row }">
                <el-tag :type="userTypeTag(row.userType)" size="small">{{ row.userType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="注册时间" width="160" sortable />
            <el-table-column prop="lastLoginAt" label="上次登录" width="160" sortable />
            <el-table-column prop="guardianPhone" label="绑定监护人" width="130">
              <template #default="{ row }">
                <span v-if="['老年', '小孩'].includes(row.userType)">{{ row.guardianPhone || '—' }}</span>
                <span v-else>—</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="账号状态" width="90"
              :filters="[{ text: '正常', value: 'active' }, { text: '禁用', value: 'disabled' }]"
              :filter-method="filterStatus"
            >
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'danger'" size="small">
                  {{ row.status === 'active' ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="showUserDetail(row)">详情</el-button>
                <el-button type="warning" link size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button :type="row.status === 'active' ? 'danger' : 'success'" link size="small" @click="handleToggleStatus(row)">
                  {{ row.status === 'active' ? '禁用' : '启用' }}
                </el-button>
                <el-button type="info" link size="small" @click="handleResetPassword(row)">重置密码</el-button>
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

    <!-- 用户详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户详情" width="700px" destroy-on-close>
      <el-tabs v-model="detailTab">
        <el-tab-pane label="基本信息" name="basic">
          <div class="flex items-center gap-4 py-4">
            <el-avatar :size="64" class="bg-primary/10 text-primary text-xl">
              {{ detailData.nickname?.charAt(0) || '?' }}
            </el-avatar>
            <div>
              <p class="text-lg font-bold">{{ detailData.nickname }}</p>
              <p class="text-sm text-gray-500">手机号：{{ detailData.phone }}</p>
              <p class="text-sm text-gray-500">用户类型：{{ detailData.userType }}</p>
              <p class="text-sm text-gray-500">注册时间：{{ detailData.createdAt }}</p>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="反诈识别记录" name="analysis">
          <div class="grid grid-cols-4 gap-4 py-4">
            <div class="text-center p-4 bg-gray-50 rounded-lg">
              <p class="text-2xl font-bold text-primary">{{ detailData.analysisRecords?.totalCount || 0 }}</p>
              <p class="text-xs text-gray-500 mt-1">总次数</p>
            </div>
            <div class="text-center p-4 bg-red-50 rounded-lg">
              <p class="text-2xl font-bold text-red-500">{{ detailData.analysisRecords?.highRisk || 0 }}</p>
              <p class="text-xs text-gray-500 mt-1">高风险</p>
            </div>
            <div class="text-center p-4 bg-orange-50 rounded-lg">
              <p class="text-2xl font-bold text-orange-500">{{ detailData.analysisRecords?.mediumRisk || 0 }}</p>
              <p class="text-xs text-gray-500 mt-1">中风险</p>
            </div>
            <div class="text-center p-4 bg-green-50 rounded-lg">
              <p class="text-2xl font-bold text-green-500">{{ detailData.analysisRecords?.lowRisk || 0 }}</p>
              <p class="text-xs text-gray-500 mt-1">低风险</p>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="反馈记录" name="feedback">
          <el-table :data="detailData.feedbackRecords || []" class="w-full">
            <el-table-column prop="type" label="类型" width="80" />
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="status" label="状态" width="80" />
            <el-table-column prop="createdAt" label="时间" width="160" />
          </el-table>
          <el-empty v-if="!detailData.feedbackRecords?.length" description="暂无反馈记录" />
        </el-tab-pane>
        <el-tab-pane label="操作日志" name="logs">
          <el-table :data="detailData.operationLogs || []" class="w-full">
            <el-table-column prop="action" label="操作" />
            <el-table-column prop="operator" label="操作人" width="100" />
            <el-table-column prop="createdAt" label="时间" width="160" />
          </el-table>
          <el-empty v-if="!detailData.operationLogs?.length" description="暂无记录" />
        </el-tab-pane>
        <el-tab-pane v-if="['老年', '小孩'].includes(detailData.userType)" label="监护人管理" name="guardian">
          <div v-if="detailData.guardian" class="py-4">
            <p>监护人姓名：{{ detailData.guardian.guardianName }}</p>
            <p>手机号：{{ detailData.guardian.guardianPhone }}</p>
            <p>关系：{{ detailData.guardian.relationship }}</p>
          </div>
          <el-empty v-else description="未绑定监护人" />
        </el-tab-pane>
        <el-tab-pane label="学习记录" name="learning">
          <el-table :data="detailData.learningRecords || []" class="w-full">
            <el-table-column prop="courseName" label="课程名称" />
            <el-table-column prop="completedAt" label="完成时间" width="160" />
            <el-table-column prop="wrongCount" label="错题数" width="80" />
          </el-table>
          <el-empty v-if="!detailData.learningRecords?.length" description="暂无学习记录" />
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 编辑用户弹窗 -->
    <el-dialog v-model="editVisible" title="编辑用户" width="500px" destroy-on-close>
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="用户类型">
          <el-select v-model="editForm.userType">
            <el-option label="老年" value="老年" />
            <el-option label="小孩" value="小孩" />
            <el-option label="青年" value="青年" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, User, UserFilled, Bell, TrendCharts } from '@element-plus/icons-vue'
import {
  getAdminUserStatsService,
  getAdminUserListService,
  getAdminUserDetailService,
  updateAdminUserService,
  toggleAdminUserStatusService,
  resetAdminUserPasswordService
} from '@/api/admin'

const searchKeyword = ref('')
const userList = ref([])
const tableLoading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const statsCards = reactive([
  { label: '总用户数', value: '—', icon: User, cardClass: 'stat-card-blue', bgClass: 'bg-blue-100/60', iconClass: 'text-blue-500', numColor: 'text-blue-700', subColor: 'text-blue-400' },
  { label: '活跃用户', value: '—', icon: UserFilled, cardClass: 'stat-card-green', bgClass: 'bg-emerald-100/60', iconClass: 'text-emerald-500', numColor: 'text-emerald-700', subColor: 'text-emerald-400' },
  { label: '新增用户', value: '—', icon: TrendCharts, cardClass: 'stat-card-purple', bgClass: 'bg-violet-100/60', iconClass: 'text-violet-500', numColor: 'text-violet-700', subColor: 'text-violet-400' },
  { label: '未读消息数', value: '—', icon: Bell, cardClass: 'stat-card-amber', bgClass: 'bg-amber-100/60', iconClass: 'text-amber-500', numColor: 'text-amber-700', subColor: 'text-amber-400' }
])

const detailVisible = ref(false)
const detailTab = ref('basic')
const detailData = ref({})

const editVisible = ref(false)
const editForm = reactive({ userId: null, nickname: '', phone: '', userType: '' })

const userTypeTag = (type) => {
  const map = { '老年': '', '小孩': 'success', '青年': 'warning' }
  return map[type] || 'info'
}

const filterUserType = (value, row) => row.userType === value
const filterStatus = (value, row) => row.status === value

const loadStats = async () => {
  try {
    const res = await getAdminUserStatsService('7d')
    statsCards[0].value = res.data.totalUsers.toLocaleString()
    statsCards[1].value = res.data.activeUsers.toLocaleString()
    statsCards[2].value = res.data.newUsers.toLocaleString()
    statsCards[3].value = res.data.unreadMessages.toLocaleString()
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

const loadUserList = async () => {
  tableLoading.value = true
  try {
    const res = await getAdminUserListService({
      keyword: searchKeyword.value,
      page: currentPage.value,
      pageSize: pageSize.value
    })
    userList.value = res.data.list
    total.value = res.data.total
  } catch (e) {
    console.error('加载用户列表失败:', e)
  } finally {
    tableLoading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadUserList()
}

const showUserDetail = async (row) => {
  try {
    const res = await getAdminUserDetailService(row.userId)
    detailData.value = res.data
    detailTab.value = 'basic'
    detailVisible.value = true
  } catch (e) {
    console.error('加载用户详情失败:', e)
  }
}

const handleEdit = (row) => {
  editForm.userId = row.userId
  editForm.nickname = row.nickname
  editForm.phone = row.phone
  editForm.userType = row.userType
  editVisible.value = true
}

const handleEditSubmit = async () => {
  try {
    await updateAdminUserService(editForm.userId, {
      nickname: editForm.nickname,
      phone: editForm.phone,
      userType: editForm.userType
    })
    ElMessage.success('修改成功')
    editVisible.value = false
    loadUserList()
  } catch (e) {
    console.error('编辑用户失败:', e)
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 'active' ? 'disabled' : 'active'
  const action = newStatus === 'disabled' ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定${action}用户 ${row.nickname}？`, '提示', { type: 'warning' })
  try {
    await toggleAdminUserStatusService(row.userId, newStatus)
    ElMessage.success(`${action}成功`)
    loadUserList()
  } catch (e) {
    console.error('操作失败:', e)
  }
}

const handleResetPassword = async (row) => {
  await ElMessageBox.confirm(`确定重置用户 ${row.nickname} 的密码？`, '提示', { type: 'warning' })
  try {
    const res = await resetAdminUserPasswordService(row.userId)
    ElMessage.success(`密码已重置为：${res.data.newPassword}`)
  } catch (e) {
    console.error('重置密码失败:', e)
  }
}

onMounted(() => {
  loadStats()
  loadUserList()
})
</script>

<style lang="scss" scoped>
.stat-card-blue {
  border-left: 3px solid #93b5e6;
}
.stat-card-green {
  border-left: 3px solid #7ec9a8;
}
.stat-card-purple {
  border-left: 3px solid #b0a0d4;
}
.stat-card-amber {
  border-left: 3px solid #e0c07a;
}
</style>
