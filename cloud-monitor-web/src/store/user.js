import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const menus = ref([])

  async function login(username, password) {
    const res = await request.post('/auth/login', { username, password })
    token.value = res.data.token
    userInfo.value = { id: res.data.userId, username: res.data.username, nickname: res.data.nickname }
    menus.value = res.data.menus || []
    localStorage.setItem('token', token.value)
    return res
  }

  async function fetchInfo() {
    const res = await request.get('/auth/info')
    token.value = res.data.token
    userInfo.value = { id: res.data.userId, username: res.data.username, nickname: res.data.nickname }
    menus.value = res.data.menus || []
    localStorage.setItem('token', token.value)
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    menus.value = []
    localStorage.removeItem('token')
  }

  return { token, userInfo, menus, login, fetchInfo, logout }
})
