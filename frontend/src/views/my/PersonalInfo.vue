<template>
  <div class="bg-surface-container-lowest rounded-2xl shadow-sm border border-outline-variant/10 overflow-hidden">
    <!-- Profile Header -->
    <div class="h-32 bg-gradient-to-r from-primary to-primary-container relative"></div>

    <div class="px-8 pb-8 relative">
      <!-- Avatar Upload -->
      <div class="flex flex-col md:flex-row gap-6 items-start md:items-end -mt-12 mb-8">
        <div
          class="w-24 h-24 rounded-full border-4 border-surface-container-lowest bg-surface-container overflow-hidden relative group cursor-pointer"
          @click="$refs.avatarInput.click()"
        >
          <img
            v-if="formData.avatar"
            :src="formData.avatar"
            alt="头像"
            class="w-full h-full object-cover"
          />
          <div v-else class="w-full h-full flex items-center justify-center text-slate-400 bg-slate-200">
            <span class="material-symbols-outlined text-4xl">person</span>
          </div>
          <div class="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
            <span class="material-symbols-outlined text-white">photo_camera</span>
          </div>
        </div>
        <input
          ref="avatarInput"
          type="file"
          accept="image/*"
          class="hidden"
          @change="handleAvatarChange"
        />
      </div>

      <!-- Info Form -->
      <form class="space-y-6 max-w-2xl" @submit.prevent="handleSave">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <label class="block text-xs font-bold text-on-surface-variant uppercase tracking-wider mb-2">昵称</label>
            <input
              v-model="formData.nickname"
              type="text"
              placeholder="请输入昵称"
              class="w-full px-4 py-2.5 bg-surface-container-low border border-outline-variant/30 rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 text-sm text-on-surface font-medium"
            />
          </div>
          <div>
            <label class="block text-xs font-bold text-on-surface-variant uppercase tracking-wider mb-2">手机号码</label>
            <input
              v-model="formData.phone"
              type="tel"
              placeholder="请输入手机号"
              class="w-full px-4 py-2.5 bg-surface-container-low border border-outline-variant/30 rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 text-sm text-on-surface font-medium"
            />
          </div>
          <div>
            <label class="block text-xs font-bold text-on-surface-variant uppercase tracking-wider mb-2">注册时间</label>
            <input
              :value="formData.createdAt"
              type="text"
              disabled
              class="w-full px-4 py-2.5 bg-surface-container-low border border-outline-variant/30 rounded-xl text-sm text-on-surface-variant font-medium cursor-not-allowed"
            />
          </div>
        </div>

        <div class="pt-6 border-t border-outline-variant/20 flex justify-end gap-4">
          <button type="button" class="px-6 py-2.5 text-on-surface-variant font-bold hover:bg-surface-container rounded-xl transition-colors">取消</button>
          <button
            type="submit"
            class="px-6 py-2.5 bg-primary text-white font-bold rounded-xl hover:shadow-md transition-all active:scale-95 disabled:opacity-50"
            :disabled="saving"
          >
            {{ saving ? '保存中...' : '保存修改' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserProfileService, updateUserProfileService } from '@/api/user'
import { useUserStore } from '@/stores/user'

const avatarInput = ref()
const userStore = useUserStore()
const saving = ref(false)
const processingAvatar = ref(false)

const formData = reactive({
  nickname: '',
  phone: '',
  avatar: '',
  createdAt: ''
})

onMounted(async () => {
  try {
    const res = await getUserProfileService()
    Object.assign(formData, res.data)
  } catch {
    ElMessage.error('获取个人信息失败')
  }
})

const handleAvatarChange = async (e) => {
  const file = e.target.files?.[0]
  e.target.value = ''
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 5 * 1024 * 1024) {
    ElMessage.warning('请选择 5 MB 以内的 JPG、PNG 或 WebP 图片')
    return
  }
  processingAvatar.value = true
  try {
    const image = await createImageBitmap(file)
    const side = Math.min(image.width, image.height)
    const canvas = document.createElement('canvas')
    canvas.width = canvas.height = 96
    const context = canvas.getContext('2d')
    context.fillStyle = '#ffffff'
    context.fillRect(0, 0, 96, 96)
    context.drawImage(image, (image.width - side) / 2, (image.height - side) / 2, side, side, 0, 0, 96, 96)
    image.close()
    const encoded = canvas.toDataURL('image/jpeg', 0.70)
    if (encoded.length > 8192) throw new Error('Avatar exceeds storage size')
    formData.avatar = encoded
  } catch {
    ElMessage.warning('无法读取这张图片，请尝试其他图片')
  } finally {
    processingAvatar.value = false
  }
}

const handleSave = async () => {
  if (processingAvatar.value || saving.value) return
  if (!formData.nickname.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  if (!/^\d{11}$/.test(formData.phone.trim())) {
    ElMessage.warning('请输入 11 位手机号')
    return
  }
  saving.value = true
  try {
    await updateUserProfileService({
      nickname: formData.nickname.trim(),
      phone: formData.phone.trim(),
      avatar: formData.avatar
    })
    userStore.setUserInfo({ ...userStore.userInfo, nickname: formData.nickname.trim(), avatar: formData.avatar })
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<style lang="scss" scoped>
</style>
