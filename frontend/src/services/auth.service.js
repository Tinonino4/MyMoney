import api from './api'

export const authService = {
  login(email, password) {
    return api.post('/api/auth/login', { email, password })
  },
  register(email, password, baseCurrency = 'EUR', timezone = 'Europe/Madrid') {
    return api.post('/api/auth/register', { 
      email, 
      password, 
      baseCurrency, 
      timezone 
    })
  }
}
