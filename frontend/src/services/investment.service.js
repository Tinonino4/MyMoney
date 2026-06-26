import api from './api'

export const investmentService = {
  getAll() {
    return api.get('/investments')
  },
  getById(id) {
    return api.get(`/investments/${id}`)
  },
  create(data) {
    return api.post('/investments', data)
  },
  updateValue(id, newValue) {
    return api.patch(`/investments/${id}/value`, { newValue })
  },
  addFunds(id, amount) {
    return api.post(`/investments/${id}/fund`, { amount })
  },
  withdrawFunds(id, amount) {
    return api.post(`/investments/${id}/withdraw`, { amount })
  },
  delete(id) {
    return api.delete(`/investments/${id}`)
  }
}
