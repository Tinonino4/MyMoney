import api from './api'

export const transactionService = {
  getTransactions(params = {}) {
    return api.get('/api/transactions', { params })
  },
  getTransaction(id) {
    return api.get(`/api/transactions/${id}`)
  },
  createTransaction(data) {
    return api.post('/api/transactions', data)
  },
  updateTransaction(id, data) {
    return api.put(`/api/transactions/${id}`, data)
  },
  deleteTransaction(id) {
    return api.delete(`/api/transactions/${id}`)
  }
}
