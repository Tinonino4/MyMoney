import { defineStore } from 'pinia'
import { accountService } from '../services/account.service'
import { transactionService } from '../services/transaction.service'
import { categoryService } from '../services/category.service'
import { investmentService } from '../services/investment.service'

export const useFinanceStore = defineStore('finance', {
  state: () => ({
    accounts: [],
    transactions: [],
    categories: [],
    investments: [],
    totalPages: 0,
    totalElements: 0,
    isLoading: false,
    error: null
  }),

  getters: {
    totalBalance: (state) => {
      return state.accounts.reduce((acc, account) => acc + (account.balance || 0), 0)
    },
    totalInvested: (state) => {
      return state.investments.reduce((acc, inv) => acc + (inv.investedAmount || 0), 0)
    },
    totalCurrentValue: (state) => {
      return state.investments.reduce((acc, inv) => acc + (inv.currentValue || 0), 0)
    },
    totalInvestmentProfit: (getters) => {
      return getters.totalCurrentValue - getters.totalInvested
    },
    investmentProfitPercentage: (getters) => {
      if (getters.totalInvested === 0) return 0
      return (getters.totalInvestmentProfit / getters.totalInvested) * 100
    },
    structuredCategories: (state) => {
      const buildTree = (cats) => {
        const root = cats.filter(c => !c.parentId)
        const children = cats.filter(c => c.parentId)
        return root.map(parent => ({
          ...parent,
          isGlobal: !parent.userId,
          subcategories: children.filter(c => c.parentId === parent.id)
        })).sort((a, b) => a.name.localeCompare(b.name))
      }
      const all = buildTree(state.categories)
      const global = all.filter(c => c.isGlobal)
      const own = all.filter(c => !c.isGlobal)
      return { global, own }
    },
    // Array ordenado para uso en selects (globales primero, luego propias)
    categoriesTree() {
      const { global, own } = this.structuredCategories
      return [...global, ...own]
    }
  },

  actions: {
    async fetchCategories() {
      try {
        const res = await categoryService.getCategories()
        this.categories = res.data
      } catch (err) {
        console.error('Error fetching categories:', err)
      }
    },
    async createCategory(data) {
      try {
        const res = await categoryService.createCategory(data)
        this.categories.push(res.data)
        return res.data
      } catch (err) {
        console.error('Error creating category:', err)
        throw err
      }
    },
    async updateCategory(id, data) {
      try {
        const res = await categoryService.updateCategory(id, data)
        const index = this.categories.findIndex(c => c.id === id)
        if (index !== -1) {
          this.categories[index] = res.data
        }
        return res.data
      } catch (err) {
        console.error('Error updating category:', err)
        throw err
      }
    },
    async deleteCategory({ id, reassignToId }) {
      try {
        await categoryService.deleteCategory(id, reassignToId)
        this.categories = this.categories.filter(c => c.id !== id)
      } catch (err) {
        console.error('Error deleting category:', err)
        throw err
      }
    },
    async fetchDashboardData(size = 5000) {
      this.isLoading = true
      this.error = null
      try {
        const [accountsRes, transactionsRes, investmentsRes] = await Promise.all([
          accountService.getAccounts(),
          transactionService.getTransactions({ size }),
          investmentService.getAll()
        ])
        
        this.accounts = accountsRes.data
        // El backend devuelve un Page object para transacciones
        this.transactions = transactionsRes.data.content
        this.totalPages = transactionsRes.data.totalPages
        this.totalElements = transactionsRes.data.totalElements
        this.investments = investmentsRes.data
      } catch (err) {
        console.error('Error fetching dashboard data:', err)
        this.error = 'No se pudieron cargar los datos financieros.'
      } finally {
        this.isLoading = false
      }
    },
    // Acciones de Inversión
    async fetchInvestments() {
      try {
        const res = await investmentService.getAll()
        this.investments = res.data
      } catch (err) {
        console.error('Error fetching investments:', err)
      }
    },
    async createInvestment(data) {
      try {
        await investmentService.create(data)
        await this.fetchDashboardData()
      } catch (err) {
        console.error('Error creating investment:', err)
        throw err
      }
    },
    async updateInvestmentValue(id, newValue) {
      try {
        await investmentService.updateValue(id, newValue)
        await this.fetchInvestments()
      } catch (err) {
        console.error('Error updating investment value:', err)
        throw err
      }
    },
    async fundInvestment(id, amount) {
      try {
        await investmentService.addFunds(id, amount)
        await this.fetchDashboardData()
      } catch (err) {
        console.error('Error funding investment:', err)
        throw err
      }
    },
    async withdrawInvestment(id, amount) {
      try {
        await investmentService.withdrawFunds(id, amount)
        await this.fetchDashboardData()
      } catch (err) {
        console.error('Error withdrawing from investment:', err)
        throw err
      }
    },
    async deleteInvestment(id) {
      try {
        await investmentService.delete(id)
        this.investments = this.investments.filter(i => i.id !== id)
      } catch (err) {
        console.error('Error deleting investment:', err)
        throw err
      }
    },
    async createTransaction(data) {
      try {
        await transactionService.createTransaction(data)
        // Recargar datos para reflejar cambios en balances y listado
        await this.fetchDashboardData()
      } catch (err) {
        console.error('Error creating transaction:', err)
        throw err
      }
    },
    async updateTransaction(id, data) {
      try {
        await transactionService.updateTransaction(id, data)
        // Recargar datos para reflejar cambios en balances y listado
        await this.fetchDashboardData()
      } catch (err) {
        console.error('Error updating transaction:', err)
        throw err
      }
    },
    async deleteTransaction(id) {
      try {
        await transactionService.deleteTransaction(id)
        await this.fetchDashboardData()
      } catch (err) {
        console.error('Error deleting transaction:', err)
        throw err
      }
    }
  }
})
