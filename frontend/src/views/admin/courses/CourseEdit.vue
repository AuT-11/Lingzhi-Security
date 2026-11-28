<template>
  <div class="p-6">
    <el-card shadow="hover">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="font-bold text-lg">{{ isEdit ? '编辑课程' : '新建课程' }}</span>
          <el-button @click="handleBack">返回列表</el-button>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="max-w-3xl">
        <!-- 基础信息 -->
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入课程简介" />
        </el-form-item>
        <el-form-item label="适用人群" prop="targetAudience">
          <el-checkbox-group v-model="form.targetAudience">
            <el-checkbox value="老年">老年</el-checkbox>
            <el-checkbox value="小孩">小孩</el-checkbox>
            <el-checkbox value="青年">青年</el-checkbox>
            <el-checkbox value="全部">全部</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="课程封面">
          <el-upload action="#" :auto-upload="false" :limit="1" accept="image/*" list-type="picture-card">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="课程标签">
          <div class="flex flex-wrap items-center gap-2">
            <el-tag v-for="(tag, i) in form.tags" :key="i" closable @close="form.tags.splice(i, 1)">{{ tag }}</el-tag>
            <el-input v-if="tagInputVisible" ref="tagInputRef" v-model="tagInputValue" size="small" class="w-24" @keyup.enter="handleAddTag" @blur="handleAddTag" />
            <el-button v-else size="small" @click="tagInputVisible = true">+ 添加标签</el-button>
          </div>
        </el-form-item>
        <el-form-item label="排序权重">
          <el-input-number v-model="form.sortWeight" :min="1" />
        </el-form-item>

        <el-divider>章节管理</el-divider>

        <!-- 章节列表 -->
        <div v-for="(chapter, ci) in form.chapters" :key="ci" class="mb-6 p-4 bg-gray-50 rounded-lg relative">
          <el-button type="danger" link size="small" class="absolute top-2 right-2" @click="form.chapters.splice(ci, 1)">删除章节</el-button>
          <el-form-item :label="`章节 ${ci + 1} 标题`">
            <el-input v-model="chapter.title" placeholder="请输入章节标题" />
          </el-form-item>
          <el-form-item label="内容类型">
            <el-radio-group v-model="chapter.type">
              <el-radio value="视频">视频</el-radio>
              <el-radio value="图文">图文</el-radio>
              <el-radio value="测验">测验</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="chapter.type === '视频'" label="视频链接">
            <el-input v-model="chapter.content" placeholder="请输入视频URL或上传" />
          </el-form-item>
          <el-form-item v-if="chapter.type === '图文'" label="图文内容">
            <el-input v-model="chapter.content" type="textarea" :rows="4" placeholder="请输入图文内容" />
          </el-form-item>
          <div v-if="chapter.type === '测验'">
            <div v-for="(q, qi) in chapter.questions" :key="qi" class="ml-4 mb-3 p-3 bg-white rounded border">
              <el-form-item :label="`题目 ${qi + 1}`">
                <el-input v-model="q.title" placeholder="请输入题目" />
              </el-form-item>
              <el-form-item label="题目类型">
                <el-radio-group v-model="q.type">
                  <el-radio value="单选">单选</el-radio>
                  <el-radio value="多选">多选</el-radio>
                  <el-radio value="判断">判断</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="选项">
                <div class="space-y-2 w-full">
                  <div v-for="(opt, oi) in q.options" :key="oi" class="flex items-center gap-2">
                    <el-input v-model="q.options[oi]" :placeholder="`选项 ${oi + 1}`" />
                    <el-button type="danger" link @click="q.options.splice(oi, 1)">删除</el-button>
                  </div>
                  <el-button size="small" @click="q.options.push('')">添加选项</el-button>
                </div>
              </el-form-item>
              <el-form-item label="正确答案">
                <el-input-number v-model="q.answer" :min="0" :max="q.options.length - 1" />
                <span class="text-xs text-gray-400 ml-2">（选项索引，从0开始）</span>
              </el-form-item>
            </div>
            <el-button size="small" class="ml-4" @click="addQuestion(chapter)">添加题目</el-button>
          </div>
        </div>
        <el-button @click="addChapter" class="mb-6">添加章节</el-button>

        <el-divider>测验设置</el-divider>

        <el-form-item label="通过分数">
          <el-input-number v-model="form.quizSettings.passScore" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="允许重考">
          <el-switch v-model="form.quizSettings.allowRetake" />
        </el-form-item>
        <el-form-item label="显示答案解析">
          <el-switch v-model="form.quizSettings.showAnalysis" />
        </el-form-item>

        <!-- 底部按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
          <el-button @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getAdminCourseDetailService, createAdminCourseService, updateAdminCourseService } from '@/api/admin'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const isEdit = ref(false)
const tagInputVisible = ref(false)
const tagInputRef = ref(null)
const tagInputValue = ref('')

const form = reactive({
  courseName: '',
  description: '',
  targetAudience: [],
  cover: '',
  tags: [],
  sortWeight: 1,
  chapters: [],
  quizSettings: { passScore: 80, allowRetake: true, showAnalysis: true }
})

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  targetAudience: [{ required: true, message: '请选择适用人群', trigger: 'change', type: 'array', min: 1 }]
}

const addChapter = () => {
  form.chapters.push({ title: '', type: '视频', content: '', questions: [] })
}

const addQuestion = (chapter) => {
  if (!chapter.questions) chapter.questions = []
  chapter.questions.push({ title: '', type: '单选', options: ['', '', '', ''], answer: 0 })
}

const handleAddTag = () => {
  if (tagInputValue.value.trim()) {
    form.tags.push(tagInputValue.value.trim())
  }
  tagInputVisible.value = false
  tagInputValue.value = ''
}

const handleBack = () => {
  router.push('/admin/courses/list')
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    if (isEdit.value) {
      await updateAdminCourseService(route.query.courseId, form)
    } else {
      await createAdminCourseService(form)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '创建成功')
    router.push('/admin/courses/list')
  } catch (e) {
    console.error('保存失败:', e)
  }
}

onMounted(async () => {
  const courseId = route.query.courseId
  if (courseId) {
    isEdit.value = true
    try {
      const res = await getAdminCourseDetailService(courseId)
      Object.assign(form, res.data)
    } catch (e) {
      console.error('加载课程详情失败:', e)
    }
  }
})
</script>

<style lang="scss" scoped>
</style>
