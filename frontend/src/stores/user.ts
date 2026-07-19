import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getCurrentUser } from '@/api/user'
import type { UserVO } from '@/types'

export const useUserStore = defineStore('user', () => {
  const user = ref<UserVO | null>(null)
  const token = ref(localStorage.getItem('token') || '')

  const isLoggedIn = () => !!token.value
  const isAdmin = computed(() => user.value?.role === 1)

  const login = async (username: string, password: string) => {
    const res = await loginApi({ username, password })
    token.value = res.data.token
    user.value = res.data
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify({ nickname: res.data.nickname, role: res.data.role }))
  }

  const register = async (username: string, password: string, nickname: string) => {
    const res = await registerApi({ username, password, nickname })
    token.value = res.data.token
    user.value = res.data
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify({ nickname: res.data.nickname, role: res.data.role }))
  }

  const fetchCurrentUser = async () => {
    if (!token.value) return
    const res = await getCurrentUser()
    user.value = res.data
    localStorage.setItem('user', JSON.stringify({ nickname: res.data.nickname, role: res.data.role }))
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { user, token, isLoggedIn, isAdmin, login, register, fetchCurrentUser, logout }
})
