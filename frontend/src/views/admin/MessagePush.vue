<template>
  <div class="p-6">
    <el-card shadow="hover">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="font-bold text-lg">消息推送</span>
          <el-button type="primary" @click="handleCreate">新建推送</el-button>
        </div>
      </template>

      <el-table :data="messageList" stripe v-loading="loading" class="w-full">
        <el-table-column prop="messageId" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="targetScope" label="推送范围" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ scopeLabelMap[row.targetScope] || row.targetScope }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发送方式" width="140">
          <template #default="{ row }">
            <el-tag v-for="m in row.methods" :key="m" size="small" class="mr-1" type="info">{{ m }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'sent' ? 'success' : row.status === 'scheduled' ? 'warning' : 'info'" size="small">
              {{ msgStatusLabel[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sendTime" label="发送时间" width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === 'draft'" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 新建/查看弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isView ? '消息详情' : '新建推送'" width="650px">
      <el-form :model="msgForm" :rules="msgRules" ref="msgFormRef" label-width="90px" :disabled="isView">
        <el-form-item label="消息标题" prop="title">
          <el-input v-model="msgForm.title" placeholder="请输入消息标题" />
        </el-form-item>
        <el-form-item label="消息内容" prop="content">
          <el-input v-model="msgForm.content" type="textarea" :rows="5" placeholder="请输入消息内容" />
        </el-form-item>
        <el-form-item label="推送范围" prop="targetScope">
          <el-radio-group v-model="msgForm.targetScope">
            <el-radio value="all">全部用户</el-radio>
            <el-radio value="elderly">老年用户</el-radio>
            <el-radio value="youth">青年用户</el-radio>
            <el-radio value="child">少年用户</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="发送方式" prop="methods">
          <el-checkbox-group v-model="msgForm.methods">
            <el-checkbox value="站内信">站内信</el-checkbox>
            <el-checkbox value="短信">短信</el-checkbox>
            <el-checkbox value="邮件">邮件</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="定时发送">
          <el-switch v-model="msgForm.isScheduled" />
        </el-form-item>
        <el-form-item v-if="msgForm.isScheduled" label="发送时间">
          <el-date-picker v-model="msgForm.scheduledTime" type="datetime" placeholder="选择发送时间" />
        </el-form-item>
        <el-form-item label="使用模板">
          <el-select v-model="msgForm.templateId" placeholder="选择模板（可选）" clearable class="w-full" @change="handleTemplateChange">
            <el-option v-for="t in templateList" :key="t.templateId" :label="t.name" :value="t.templateId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer v-if="!isView">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminMessageListService,
  sendAdminMessageService,
  deleteAdminMessageService,
  getMessageTemplatesService
} from '@/api/admin'

const messageList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const templateList = ref([])

const dialogVisible = ref(false)
const isView = ref(false)
const msgFormRef = ref(null)

const scopeLabelMap = { all: '全部用户', elderly: '老年用户', youth: '青年用户', child: '少年用户' }
const msgStatusLabel = { sent: '已发送', scheduled: '待发送', draft: '草稿' }

const msgForm = reactive({
  title: '', content: '', targetScope: 'all',
  methods: ['站内信'], isScheduled: false, scheduledTime: '',
  templateId: ''
})

const msgRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  targetScope: [{ required: true, message: '请选择推送范围', trigger: 'change' }],
  methods: [{ required: true, message: '请选择发送方式', trigger: 'change', type: 'array', min: 1 }]
}

const loadMessageList = async () => {
  loading.value = true
  try {
    const res = await getAdminMessageListService({ page: currentPage.value, pageSize: pageSize.value })
    messageList.value = res.data.list
    total.value = res.data.total
  } catch (e) {
    console.error('加载消息列表失败:', e)
  } finally {
    loading.value = false
  }
}

const loadTemplates = async () => {
  try {
    const res = await getMessageTemplatesService()
    templateList.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const handleCreate = () => {
  isView.value = false
  Object.assign(msgForm, { title: '', content: '', targetScope: 'all', methods: ['站内信'], isScheduled: false, scheduledTime: '', templateId: '' })
  dialogVisible.value = true
}

const handleView = (row) => {
  isView.value = true
  Object.assign(msgForm, row)
  dialogVisible.value = true
}

const handleTemplateChange = (templateId) => {
  const tpl = templateList.value.find((t) => t.templateId === templateId)
  if (tpl) {
    msgForm.title = tpl.title
    msgForm.content = tpl.content
  }
}

const handleSubmit = async () => {
  const valid = await msgFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await sendAdminMessageService(msgForm)
    ElMessage.success('发送成功')
    dialogVisible.value = false
    loadMessageList()
  } catch (e) {
    console.error('发送失败:', e)
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该消息？', '提示', { type: 'warning' })
  try {
    await deleteAdminMessageService(row.messageId)
    ElMessage.success('删除成功')
    loadMessageList()
  } catch (e) {
    console.error('删除失败:', e)
  }
}

onMounted(() => {
  loadMessageList()
  loadTemplates()
})
</script>

<style lang="scss" scoped>
</style>
