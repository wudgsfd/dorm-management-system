import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    roleCode: localStorage.getItem('roleCode') || ''
  }),
  actions: {
    setLogin({ token, user }) {
      this.token = token
      this.user = user
      this.roleCode = user?.roleCode || ''
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
      localStorage.setItem('roleCode', this.roleCode)
    },
    setRole(roleCode) {
      this.roleCode = roleCode
      localStorage.setItem('roleCode', roleCode)
    },
    logout() {
      this.token = ''
      this.user = null
      this.roleCode = ''
      localStorage.clear()
    }
  }
})
