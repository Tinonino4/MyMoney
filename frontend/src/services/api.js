import axios from 'axios'

const api = axios.create({
  baseURL: '', // Usamos proxy de Vite: '' significa usar el mismo dominio actual
  headers: {
    'Content-Type': 'application/json'
  }
})

// Interceptor para añadir el token en peticiones protegidas
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default api
