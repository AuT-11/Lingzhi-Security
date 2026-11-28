<template>
  <div class="bg-surface-container-lowest rounded-2xl shadow-sm border border-outline-variant/10 p-8">
    <header class="mb-10">
      <h1 class="text-2xl font-extrabold tracking-tight text-on-surface mb-2">监护人管理</h1>
      <p class="text-slate-500 text-sm">Guardian Binding &amp; Management</p>
    </header>

    <!-- Bento Grid Layout -->
    <div class="grid grid-cols-12 gap-6">

      <!-- 左侧蓝色卡片 -->
      <div class="col-span-12 lg:col-span-7 bg-primary rounded-2xl p-8 text-white relative overflow-hidden shadow-xl shadow-primary/20">
        <div class="relative z-10 max-w-md">
          <h2 class="text-2xl font-bold mb-4">开启实时守护</h2>
          <p class="text-blue-100 leading-relaxed mb-6">
            绑定监护人后，系统检测到的所有疑似诈骗电话、短信及异常转账行为将实时同步至监护人手机端，为您的安全加码。
          </p>
          <div class="flex gap-4">
            <div class="bg-white/20 backdrop-blur-md rounded-lg p-3 flex items-center gap-2">
              <span class="material-symbols-outlined text-sm">bolt</span>
              <span class="text-xs font-bold uppercase tracking-wider">实时同步</span>
            </div>
            <div class="bg-white/20 backdrop-blur-md rounded-lg p-3 flex items-center gap-2">
              <span class="material-symbols-outlined text-sm">shield</span>
              <span class="text-xs font-bold uppercase tracking-wider">双重验证</span>
            </div>
          </div>
        </div>
        <!-- 抽象 SVG 装饰 -->
        <div class="absolute right-0 top-0 h-full w-1/3 opacity-20 pointer-events-none">
          <svg class="h-full w-full" viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg">
            <path d="M44.7,-76.4C58.3,-69.2,70.1,-58.5,78.5,-45.5C86.9,-32.5,91.9,-16.2,90.4,-0.9C88.8,14.5,80.7,28.9,71.2,40.8C61.7,52.7,50.8,62,38.4,69.5C26,77,13,82.7,-1,84.4C-15,86.1,-29.9,83.8,-43.3,77.1C-56.7,70.4,-68.5,59.3,-76.3,46.1C-84.1,32.9,-87.8,17.5,-86.3,2.6C-84.8,-12.3,-78.1,-26.6,-69.1,-38.7C-60.1,-50.8,-48.8,-60.7,-36.2,-68.6C-23.7,-76.5,-9.8,-82.4,3.1,-87.8C16.1,-93.2,31.2,-83.6,44.7,-76.4Z" fill="#FFFFFF" transform="translate(100 100)" />
          </svg>
        </div>
      </div>

      <!-- 右侧绑定表单卡片 -->
      <div class="col-span-12 lg:col-span-5 bg-surface-container-lowest rounded-2xl p-8 border border-outline-variant/15 shadow-sm">
        <h3 class="text-xl font-bold mb-6 flex items-center gap-2">
          <span class="material-symbols-outlined text-primary">person_add</span>
          添加新监护人
        </h3>
        <form class="space-y-6" @submit.prevent="handleBind">
          <div>
            <label class="block text-xs font-bold text-slate-400 uppercase tracking-widest mb-2">手机号 / 用户ID</label>
            <input v-model="form.guardianPhone" class="w-full bg-surface-container-highest border-none rounded-lg p-4 text-sm focus:ring-2 focus:ring-primary focus:bg-white transition-all outline-none" placeholder="输入11位手机号" type="text" />
          </div>
          <div>
            <label class="block text-xs font-bold text-slate-400 uppercase tracking-widest mb-2">验证码</label>
            <div class="flex gap-2">
              <input class="flex-1 bg-surface-container-highest border-none rounded-lg p-4 text-sm focus:ring-2 focus:ring-primary focus:bg-white transition-all outline-none" placeholder="6位验证码" type="text" />
              <button class="px-4 text-sm font-bold text-primary hover:bg-primary-container/10 rounded-lg transition-colors" type="button">获取</button>
            </div>
          </div>
          <button type="submit" :disabled="binding" class="w-full py-4 bg-gradient-to-r from-primary to-primary-container text-white font-bold rounded-lg shadow-lg shadow-primary/10 hover:opacity-90 transition-opacity active:scale-95 duration-150">
            {{ binding ? '绑定中...' : '立即绑定' }}
          </button>
        </form>
      </div>

      <!-- 已绑定列表 -->
      <div class="col-span-12 mt-4">
        <div class="flex justify-between items-end mb-6">
          <div>
            <h3 class="text-2xl font-extrabold tracking-tight">已绑定列表</h3>
            <p class="text-sm text-slate-500">已成功连接的家庭守护成员</p>
          </div>
          <div v-if="guardianList.length" class="text-xs font-bold text-slate-400 bg-surface-container-high px-3 py-1 rounded-full uppercase tracking-widest">
            {{ guardianList.length }} Active Guardians
          </div>
        </div>

        <div v-if="guardianList.length" class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div v-for="g in guardianList" :key="g.guardianId" class="group bg-surface-container-lowest p-6 rounded-2xl border border-outline-variant/15 flex items-center justify-between hover:bg-white hover:shadow-xl hover:shadow-slate-200/50 transition-all duration-300">
            <div class="flex items-center gap-4">
              <div class="relative">
                <div
                  class="w-16 h-16 rounded-2xl flex items-center justify-center shadow-inner"
                  :class="relationshipStyle(g.relationship).bg"
                >
                  <span
                    class="material-symbols-outlined text-2xl"
                    :class="relationshipStyle(g.relationship).text"
                    style="font-variation-settings: 'FILL' 1;"
                  >{{ relationshipStyle(g.relationship).icon }}</span>
                </div>
                <div class="absolute -bottom-1 -right-1 w-5 h-5 bg-green-500 border-4 border-white rounded-full"></div>
              </div>
              <div>
                <h4 class="font-bold text-lg">{{ g.guardianName }}</h4>
                <p class="text-slate-500 font-medium text-sm">{{ g.guardianPhone }}</p>
                <div class="mt-1 flex gap-2">
                  <span class="text-[10px] font-bold bg-blue-50 text-blue-600 px-2 py-0.5 rounded uppercase">{{ g.relationship || '监护人' }}</span>
                </div>
              </div>
            </div>
            <button class="p-3 text-slate-400 hover:text-error hover:bg-error-container/20 rounded-xl transition-all" @click="handleUnbind(g)">
              <span class="material-symbols-outlined">person_remove</span>
            </button>
          </div>
        </div>

        <div v-else class="text-center py-12 text-on-surface-variant text-sm">暂无已绑定监护人</div>
      </div>

      <!-- 底部安全建议横幅 -->
      <div class="col-span-12 mt-8">
        <div class="bg-surface-container-low rounded-3xl p-8 border border-dashed border-outline-variant/30 flex flex-col md:flex-row items-center gap-8">
          <div class="w-24 h-24 bg-white rounded-full flex items-center justify-center shadow-sm">
            <span class="material-symbols-outlined text-4xl text-primary" style="font-variation-settings: 'FILL' 1;">security</span>
          </div>
          <div class="flex-1">
            <h4 class="text-xl font-bold mb-2">安全建议</h4>
            <p class="text-slate-500 max-w-2xl text-sm leading-relaxed">
              为了您的账户安全，建议至少绑定一名直系亲属作为主要监护人。同时，请确保您的紧急联系电话处于畅通状态。如有任何疑问，请点击右下角帮助中心获取专业支持。
            </p>
          </div>
          <a class="px-6 py-3 bg-white border border-outline-variant/20 rounded-full text-sm font-bold text-primary hover:bg-primary hover:text-white transition-all shadow-sm cursor-pointer">
            查看详细说明
          </a>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGuardianInfoService, bindGuardianService, unbindGuardianService } from '@/api/user'

const binding = ref(false)
const guardianList = ref([])

const relationshipStyle = (relationship) => {
  const map = {
    '母亲': { icon: 'face_3',     bg: 'bg-pink-100',   text: 'text-pink-500' },
    '父亲': { icon: 'face_6',     bg: 'bg-blue-100',   text: 'text-blue-500' },
    '配偶': { icon: 'favorite',   bg: 'bg-red-100',    text: 'text-red-400'  },
    '子女': { icon: 'child_care', bg: 'bg-amber-100',  text: 'text-amber-500'},
  }
  return map[relationship] ?? { icon: 'person', bg: 'bg-primary-container', text: 'text-primary' }
}

const form = reactive({
  guardianPhone: ''
})

const loadGuardianInfo = async () => {
  try {
    const res = await getGuardianInfoService()
    const data = res.data
    if (Array.isArray(data)) {
      guardianList.value = data
    } else if (data && data.guardianName) {
      guardianList.value = [data]
    }
  } catch {
    // 未绑定时 API 可能返回 404，不处理
  }
}

onMounted(loadGuardianInfo)

const handleBind = async () => {
  if (!form.guardianPhone) {
    ElMessage.warning('请输入手机号')
    return
  }
  binding.value = true
  try {
    await bindGuardianService({ guardianPhone: form.guardianPhone })
    ElMessage.success('绑定成功')
    form.guardianPhone = ''
    await loadGuardianInfo()
  } catch {
    ElMessage.error('绑定失败')
  } finally {
    binding.value = false
  }
}

const handleUnbind = async (guardian) => {
  await ElMessageBox.confirm('确定要解绑该监护人吗？', '提示', { type: 'warning' })
  try {
    await unbindGuardianService(guardian.guardianId)
    guardianList.value = guardianList.value.filter(g => g.guardianId !== guardian.guardianId)
    ElMessage.success('已解绑')
  } catch {
    ElMessage.error('解绑失败')
  }
}
</script>

<style lang="scss" scoped>
</style>
