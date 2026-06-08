import { defineStore } from 'pinia'
import { login as apiLogin } from '../services/userService.js'
import { setAuthToken, clearAuthToken } from '../services/apiClient.js'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('bus_token') || null,
    userId: null,
    email: null,
    role: null,
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN',
  },

  actions: {
    async login(email, password) {
      const data = await apiLogin(email, password)
      this.token = data.token
      setAuthToken(data.token)
      const payload = JSON.parse(atob(data.token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
      this.email = payload.sub
      this.userId = payload.userId
      this.role = payload.role || null
    },

    logout() {
      this.token = null
      this.userId = null
      this.email = null
      this.role = null
      clearAuthToken()
    },

    rehydrate() {
      const token = localStorage.getItem('bus_token')
      if (token) {
        this.token = token
        try {
          const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
          this.email = payload.sub
          this.userId = payload.userId
          this.role = payload.role || null
        } catch {
          this.logout()
        }
      }
    },
  },
})
