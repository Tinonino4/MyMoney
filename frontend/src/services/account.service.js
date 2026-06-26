import api from './api'

export const accountService = {
  getAccounts() {
    return api.get('/api/accounts')
  },
  getAccount(id) {
    return api.get(`/api/accounts/${id}`)
  },
  createAccount(data) {
    return api.post('/api/accounts', data)
  },
  deactivateAccount(id) {
    return api.delete(`/api/accounts/${id}`)
  }
}
