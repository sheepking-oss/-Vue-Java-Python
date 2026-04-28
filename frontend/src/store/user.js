import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(null)
  const permissions = ref([])

  const isLoggedIn = computed(() => !!token.value)
  const roleName = computed(() => {
    if (!user.value) return ''
    const roleMap = {
      1: '管理员',
      2: '教师',
      3: '学生',
      4: '家长',
      5: '审核员'
    }
    return roleMap[user.value.role] || ''
  })

  const isAdmin = computed(() => user.value?.role === 1)
  const isTeacher = computed(() => user.value?.role === 2)
  const isStudent = computed(() => user.value?.role === 3)
  const isParent = computed(() => user.value?.role === 4)
  const isAuditor = computed(() => user.value?.role === 5)

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUser(userData) {
    user.value = userData
  }

  async function loginAction(username, password) {
    const res = await login({ username, password })
    if (res.code === 200) {
      setToken(res.data.token)
      setUser(res.data.user)
      return true
    }
    throw new Error(res.message || '登录失败')
  }

  async function fetchUserInfo() {
    if (!token.value) return
    try {
      const res = await getUserInfo()
      if (res.code === 200) {
        setUser(res.data)
      }
    } catch (e) {
      console.error('获取用户信息失败', e)
    }
  }

  function logout() {
    token.value = ''
    user.value = null
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token,
    user,
    permissions,
    isLoggedIn,
    roleName,
    isAdmin,
    isTeacher,
    isStudent,
    isParent,
    isAuditor,
    setToken,
    setUser,
    loginAction,
    fetchUserInfo,
    logout
  }
})
