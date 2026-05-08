import { defineStore } from 'pinia'
import { login as apiLogin } from '../services/userService.js'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('bus_token') || null,
    userId: null,
    email: null,
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
  },

  actions: {
    async login(email, password) {
      const data = await apiLogin(email, password)
      this.token = data.token
      localStorage.setItem('bus_token', data.token)
      const payload = JSON.parse(atob(data.token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
      this.email = payload.sub
      this.userId = payload.userId
    },

    logout() {
      this.token = null
      this.userId = null
      this.email = null
      localStorage.removeItem('bus_token')
    },

    rehydrate() {
      const token = localStorage.getItem('bus_token')
      if (token) {
        this.token = token
        try {
          const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
          this.email = payload.sub
          this.userId = payload.userId
        } catch {
          this.logout()
        }
      }
    },
  },
})
