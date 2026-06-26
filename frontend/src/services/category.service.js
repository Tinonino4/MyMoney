import api from './api'

export const categoryService = {
  getCategories() {
    return api.get('/api/categories')
  },
  createCategory(data) {
    return api.post('/api/categories', data)
  },
  updateCategory(id, data) {
    return api.put(`/api/categories/${id}`, data)
  },
  deleteCategory(id, reassignTo = null) {
    const params = reassignTo ? { reassignTo } : {}
    return api.delete(`/api/categories/${id}`, { params })
  },
  countTransactions(id) {
    return api.get(`/api/categories/${id}/transactions/count`)
  }
}
