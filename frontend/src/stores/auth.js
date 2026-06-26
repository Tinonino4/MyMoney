import { defineStore } from 'pinia'
import { authService } from '../services/auth.service'
import router from '../router'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('user')) || null,
    token: localStorage.getItem('token') || null,
    error: null,
    isLoading: false
  }),

  getters: {
    isAuthenticated: (state) => !!state.token
  },

  actions: {
    async login(email, password) {
      this.isLoading = true
      this.error = null
      try {
        const response = await authService.login(email, password)
        const data = response.data
        
        // Guardar token y user (AuthResponse envia accessToken, email, baseCurrency)
        this.token = data.accessToken
        this.user = { email: data.email, baseCurrency: data.baseCurrency }
        localStorage.setItem('token', this.token)
        localStorage.setItem('user', JSON.stringify(this.user))
        
        // Redirigir al home
        router.push('/')
      } catch (err) {
        this.error = err.response?.data?.message || 'Error al iniciar sesión. Comprueba tus credenciales.'
      } finally {
        this.isLoading = false
      }
    },

    async register(email, password) {
      this.isLoading = true
      this.error = null
      try {
        const response = await authService.register(email, password)
        const data = response.data
        
        // Guardar token y user
        this.token = data.accessToken
        this.user = { email: data.email, baseCurrency: data.baseCurrency }
        localStorage.setItem('token', this.token)
        localStorage.setItem('user', JSON.stringify(this.user))
        
        router.push('/')
      } catch (err) {
        this.error = err.response?.data?.message || 'Error al crear la cuenta. Inténtalo de nuevo.'
      } finally {
        this.isLoading = false
      }
    },

    logout() {
      this.user = null
      this.token = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }
  }
})
