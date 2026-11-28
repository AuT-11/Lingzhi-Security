<template>
  <div class="min-h-screen bg-surface-container-lowest flex items-center justify-center p-6 relative overflow-hidden">
    <!-- Background Elements -->
    <div class="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] bg-primary/5 rounded-full blur-3xl"></div>
    <div class="absolute bottom-[-10%] right-[-10%] w-[40%] h-[40%] bg-tertiary/5 rounded-full blur-3xl"></div>

    <div class="w-full max-w-5xl bg-white rounded-[2rem] shadow-2xl overflow-hidden flex flex-col md:flex-row relative z-10 border border-outline-variant/20 md:min-h-[600px]">
      
      <!-- Left Side: Branding / Visual (Unified) -->
      <div class="md:w-1/2 bg-gradient-to-br from-primary to-primary-container p-12 text-white flex flex-col justify-between relative overflow-hidden hidden md:flex">
        <div class="absolute inset-0 opacity-20 mix-blend-overlay" style="background-image: url('data:image/svg+xml,%3Csvg width=\'60\' height=\'60\' viewBox=\'0 0 60 60\' xmlns=\'http://www.w3.org/2000/svg\'%3E%3Cg fill=\'none\' fill-rule=\'evenodd\'%3E%3Cg fill=\'%23ffffff\' fill-opacity=\'1\'%3E%3Cpath d=\'M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z\'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E');"></div>
        <div class="relative z-10">
          <div class="flex items-center gap-2 mb-12">
            <span class="material-symbols-outlined text-3xl">shield_lock</span>
            <span class="text-2xl font-black tracking-tighter">灵智安防</span>
          </div>
          <h2 class="text-4xl font-extrabold tracking-tight leading-tight mb-6">
            守护您的<br/>数字边界。
          </h2>
          <p class="text-white/80 text-lg leading-relaxed max-w-sm">
            体验文本风险筛查，学习常见诈骗套路与防护方法。
          </p>
        </div>
        
      </div>

      <!-- Right Side: Forms Container with Transition -->
      <div class="md:w-1/2 relative overflow-hidden flex flex-col">
        <transition name="fade-slide" mode="out-in">
          <!-- Login Form -->
          <div v-if="isLogin" key="login" class="p-8 md:p-16 flex flex-col w-full md:h-full md:absolute md:inset-0 md:overflow-y-auto">
            <div class="my-auto">
            <div class="md:hidden flex items-center gap-2 mb-8 text-primary">
              <span class="material-symbols-outlined text-2xl">shield_lock</span>
              <span class="text-xl font-black tracking-tighter">灵智安防</span>
            </div>

            <div class="mb-10">
              <h3 class="text-3xl font-extrabold text-on-surface mb-2 tracking-tight">欢迎回来</h3>
              <p class="text-on-surface-variant text-sm">请输入您的凭据以访问控制台。</p>
            </div>

            <form class="space-y-6" @submit.prevent="handleLogin">
              <!-- 使用群体 -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-3">使用群体</label>
                <div class="grid grid-cols-3 gap-3">
                  <div
                    v-for="item in identityOptions"
                    :key="item.value"
                    class="identity-option flex flex-col items-center gap-2 cursor-pointer py-4 px-2 rounded-2xl border-2 transition-all"
                    :class="loginForm.identity === item.value ? 'border-primary bg-primary/5' : 'border-outline-variant/40 hover:border-primary/40'"
                    @click="loginForm.identity = item.value"
                  >
                    <span class="material-symbols-outlined text-4xl" :class="loginForm.identity === item.value ? 'text-primary' : 'text-on-surface-variant'">{{ item.iconName }}</span>
                    <span class="text-xs font-semibold" :class="loginForm.identity === item.value ? 'text-primary' : 'text-on-surface-variant'">{{ item.label }}</span>
                  </div>
                </div>
              </div>

              <!-- Username Input -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-2">用户名</label>
                <div class="relative">
                  <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant">person</span>
                  <input v-model="loginForm.username" type="text" required class="w-full pl-12 pr-4 py-3 bg-surface-container-lowest border border-outline-variant/50 rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary transition-all text-sm" placeholder="请输入用户名"/>
                </div>
              </div>

              <!-- Password Input -->
              <div>
                <div class="flex justify-between items-center mb-2">
                  <label class="block text-sm font-bold text-on-surface">密码</label>
                </div>
                <div class="relative">
                  <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant">lock</span>
                  <input v-model="loginForm.password" :type="showPassword ? 'text' : 'password'" required :class="['w-full pl-12 pr-12 py-3 bg-surface-container-lowest border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary transition-all text-sm', 'border-outline-variant/50']" placeholder="••••••••"/>
                  <button type="button" @click="showPassword = !showPassword" class="absolute right-4 top-1/2 -translate-y-1/2 text-outline-variant hover:text-on-surface transition-colors">
                    <span class="material-symbols-outlined text-sm">{{ showPassword ? 'visibility' : 'visibility_off' }}</span>
                  </button>
                </div>
              </div>

              <!-- Submit Button -->
              <button type="submit" :disabled="loginLoading" class="w-full py-3.5 bg-primary text-white font-bold rounded-xl hover:shadow-lg hover:shadow-primary/20 hover:-translate-y-0.5 active:translate-y-0 transition-all flex items-center justify-center gap-2 disabled:opacity-60">
                <template v-if="loginLoading">
                  <span class="animate-spin material-symbols-outlined text-sm">progress_activity</span>
                  登录中...
                </template>
                <template v-else>
                  登录系统
                  <span class="material-symbols-outlined text-sm">arrow_forward</span>
                </template>
              </button>
            </form>

            <div class="mt-8 text-center">
              <p class="text-sm text-on-surface-variant">
                还没有账号？ 
                <button @click="isLogin = false" type="button" class="font-bold text-primary hover:text-primary-container transition-colors">立即注册</button>
              </p>
            </div>
            </div><!-- /my-auto -->
          </div>

          <!-- Registration Form -->
          <div v-else key="register" class="p-8 md:p-16 flex flex-col w-full md:h-full md:absolute md:inset-0 md:overflow-y-auto">
            <div class="my-auto">
            <div class="md:hidden flex items-center gap-2 mb-8 text-primary">
              <span class="material-symbols-outlined text-2xl">shield_lock</span>
              <span class="text-xl font-black tracking-tighter">灵智安防</span>
            </div>

            <div class="mb-8">
              <h3 class="text-3xl font-extrabold text-on-surface mb-2 tracking-tight">创建账号</h3>
              <p class="text-on-surface-variant text-sm">注册后可保留您的风险分析历史。</p>
            </div>

            <form class="space-y-5" @submit.prevent="handleRegister">
              <!-- 使用群体 -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-3">使用群体</label>
                <div class="grid grid-cols-3 gap-3">
                  <div
                    v-for="item in identityOptions"
                    :key="item.value"
                    class="identity-option flex flex-col items-center gap-2 cursor-pointer py-3 px-2 rounded-2xl border-2 transition-all"
                    :class="registerForm.identity === item.value ? 'border-primary bg-primary/5' : 'border-outline-variant/40 hover:border-primary/40'"
                    @click="registerForm.identity = item.value"
                  >
                    <span class="material-symbols-outlined text-3xl" :class="registerForm.identity === item.value ? 'text-primary' : 'text-on-surface-variant'">{{ item.iconName }}</span>
                    <span class="text-xs font-semibold" :class="registerForm.identity === item.value ? 'text-primary' : 'text-on-surface-variant'">{{ item.label }}</span>
                  </div>
                </div>
              </div>

              <!-- Username Input -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-2">用户名</label>
                <div class="relative">
                  <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant text-sm">person</span>
                  <input v-model="registerForm.username" type="text" required class="w-full pl-10 pr-4 py-2.5 bg-surface-container-lowest border border-outline-variant/50 rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary transition-all text-sm" placeholder="请输入用户名"/>
                </div>
              </div>

              <!-- Nickname Input -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-2">昵称</label>
                <div class="relative">
                  <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant text-sm">badge</span>
                  <input v-model="registerForm.nickname" type="text" required class="w-full pl-10 pr-4 py-2.5 bg-surface-container-lowest border border-outline-variant/50 rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary transition-all text-sm" placeholder="请输入昵称"/>
                </div>
              </div>

              <!-- Phone Input -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-2">手机号</label>
                <div class="relative">
                  <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant text-sm">phone</span>
                  <input v-model="registerForm.phone" type="tel" required class="w-full pl-10 pr-4 py-2.5 bg-surface-container-lowest border border-outline-variant/50 rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary transition-all text-sm" placeholder="请输入手机号"/>
                </div>
              </div>

              <!-- Password Input -->
              <div>
                <label class="block text-sm font-bold text-on-surface mb-2">密码</label>
                <div class="relative">
                  <span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant text-sm">lock</span>
                  <input v-model="registerForm.password" :type="showRegPassword ? 'text' : 'password'" required @input="regPasswordError = validatePassword(registerForm.password)" @blur="regPasswordError = validatePassword(registerForm.password)" :class="['w-full pl-10 pr-10 py-2.5 bg-surface-container-lowest border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-primary transition-all text-sm', regPasswordError ? 'border-red-400' : 'border-outline-variant/50']" placeholder="至少8位，字母+数字"/>
                  <button type="button" @click="showRegPassword = !showRegPassword" class="absolute right-4 top-1/2 -translate-y-1/2 text-outline-variant hover:text-on-surface transition-colors">
                    <span class="material-symbols-outlined text-sm">{{ showRegPassword ? 'visibility' : 'visibility_off' }}</span>
                  </button>
                </div>
                <p v-if="regPasswordError" class="mt-1.5 text-xs text-red-500 flex items-center gap-1">
                  <span class="material-symbols-outlined text-xs">error</span>
                  {{ regPasswordError }}
                </p>
                <p v-else-if="registerForm.password && !regPasswordError" class="mt-1.5 text-xs text-green-600 flex items-center gap-1">
                  <span class="material-symbols-outlined text-xs">check_circle</span>
                  密码格式正确
                </p>
              </div>

              <!-- Submit Button -->
              <button type="submit" :disabled="registerLoading" class="w-full py-3 bg-primary text-white font-bold rounded-xl hover:shadow-lg hover:shadow-primary/20 hover:-translate-y-0.5 active:translate-y-0 transition-all flex items-center justify-center gap-2 mt-2 disabled:opacity-60">
                <template v-if="registerLoading">
                  <span class="animate-spin material-symbols-outlined text-sm">progress_activity</span>
                  注册中...
                </template>
                <template v-else>
                  创建账号
                  <span class="material-symbols-outlined text-sm">person_add</span>
                </template>
              </button>
            </form>

            <div class="mt-6 text-center">
              <p class="text-sm text-on-surface-variant">
                已有账号？ 
                <button @click="isLogin = true" type="button" class="font-bold text-primary hover:text-primary-container transition-colors">返回登录</button>
              </p>
            </div>
            </div><!-- /my-auto -->
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { userLoginService, userRegisterService } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const isLogin = ref(true)
const showPassword = ref(false)
const showRegPassword = ref(false)
const loginLoading = ref(false)
const registerLoading = ref(false)
const regPasswordError = ref('')

// 身份选项
const identityOptions = [
  { value: 'child', label: '儿童', iconName: 'child_care' },
  { value: 'youth', label: '中青年', iconName: 'person' },
  { value: 'elder', label: '老年人', iconName: 'elderly' },
]

// 密码格式校验：至少8位，且同时包含字母和数字
const validatePassword = (password) => {
  if (!password) return ''
  if (password.length < 8) return '密码长度不能少于 8 位'
  if (!/[a-zA-Z]/.test(password)) return '密码必须包含至少一个字母'
  if (!/[0-9]/.test(password)) return '密码必须包含至少一个数字'
  return ''
}

const loginForm = reactive({
  username: '',
  password: '',
  identity: 'youth',
})

const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  identity: 'youth',
})

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) return
  loginLoading.value = true
  try {
    const res = await userLoginService({ username: loginForm.username.trim(), password: loginForm.password })
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.userInfo)
    userStore.setIdentity(loginForm.identity)
    router.push('/home')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loginLoading.value = false
  }
}

const handleRegister = async () => {
  if (!registerForm.username || !registerForm.password || !registerForm.nickname || !registerForm.phone) return
  regPasswordError.value = validatePassword(registerForm.password)
  if (regPasswordError.value) return
  registerLoading.value = true
  try {
    const { username, password, nickname, phone, identity } = registerForm
    if (!/^[0-9]{11}$/.test(phone.trim())) {
      ElMessage.warning('请输入 11 位手机号')
      return
    }
    await userRegisterService({ username: username.trim(), password, nickname: nickname.trim(), phone: phone.trim() })
    Object.assign(loginForm, { username: username.trim(), identity, password: '' })
    registerForm.password = ''
    ElMessage.success('注册成功，请登录')
    isLogin.value = true
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    registerLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
/* Transition styles for fade-slide */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.identity-option {
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}
</style>
