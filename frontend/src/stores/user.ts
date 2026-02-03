import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

interface UserInfo {
  userId: number
  username: string
  nickname: string
  avatar: string
  role: string
}

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<UserInfo | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  function setUserInfo(info: UserInfo) {
    userInfo.value = info
  }

  function setToken(t: string) {
    token.value = t
    localStorage.setItem('token', t)
  }

  function login(info: UserInfo, t: string) {
    setUserInfo(info)
    setToken(t)
    localStorage.setItem('user', JSON.stringify(info))
  }

  function logout() {
    userInfo.value = null
    token.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  function initFromStorage() {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      userInfo.value = JSON.parse(storedUser)
    }
  }

  return {
    userInfo,
    token,
    isLoggedIn,
    isAdmin,
    setUserInfo,
    setToken,
    login,
    logout,
    initFromStorage
  }
})
