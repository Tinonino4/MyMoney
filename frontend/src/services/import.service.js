import api from './api'

export const importService = {
  importTransactions(accountId, file) {
    const formData = new FormData()
    formData.append('file', file)
    
    return api.post(`/api/import/transactions?accountId=${accountId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
