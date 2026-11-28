import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref('')
    const userInfo = ref({})
    // 用户身份：youth（中青年）| child（儿童）| elder（老年）
    const identity = ref('youth')

    const setToken = (val) => {
      token.value = val
    }

    const setUserInfo = (val) => {
      userInfo.value = val
    }

    const setIdentity = (val) => {
      identity.value = val
    }

    const logout = () => {
      token.value = ''
      userInfo.value = {}
      identity.value = 'youth'
    }

    return { token, userInfo, identity, setToken, setUserInfo, setIdentity, logout }
  },
  { persist: { storage: sessionStorage, pick: ['token', 'userInfo', 'identity'] } }
)
