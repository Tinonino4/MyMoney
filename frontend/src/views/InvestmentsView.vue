<script setup>
import { onMounted, ref, computed } from 'vue'
import { useFinanceStore } from '../stores/finance'
import { Plus, TrendingUp, Wallet, ArrowUpRight, ArrowDownRight, Edit2, Trash2, DollarSign } from 'lucide-vue-next'
import InvestmentModal from '../components/InvestmentModal.vue'

const financeStore = useFinanceStore()
const showModal = ref(false)
const selectedInvestment = ref(null)
const modalMode = ref('create') // 'create', 'updateValue', 'addFunds', 'withdrawFunds'

const openCreateModal = () => {
  selectedInvestment.value = null
  modalMode.value = 'create'
  showModal.value = true
}

const openUpdateValueModal = (inv) => {
  selectedInvestment.value = inv
  modalMode.value = 'updateValue'
  showModal.value = true
}

const openAddFundsModal = (inv) => {
  selectedInvestment.value = inv
  modalMode.value = 'addFunds'
  showModal.value = true
}

const openWithdrawFundsModal = (inv) => {
  selectedInvestment.value = inv
  modalMode.value = 'withdrawFunds'
  showModal.value = true
}

const deleteInvestment = async (inv) => {
  if (confirm(`¿Estás seguro de que deseas eliminar la inversión "${inv.name}"?`)) {
    try {
      await financeStore.deleteInvestment(inv.id)
    } catch (err) {
      alert('Error al eliminar la inversión')
    }
  }
}

const formatCurrency = (val) => new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' }).format(val || 0)
const formatPercent = (val) => (val || 0).toFixed(2) + '%'

const getProfit = (inv) => inv.currentValue - inv.investedAmount
const getProfitPercent = (inv) => {
  if (!inv.investedAmount || inv.investedAmount === 0) return 0
  return (getProfit(inv) / inv.investedAmount) * 100
}

const getTypeIcon = (type) => {
  switch (type?.toUpperCase()) {
    case 'CRYPTO': return '🪙'
    case 'ROBOADVISOR': return '🤖'
    case 'INDEX_FUND': return '📈'
    case 'STOCK': return '🏢'
    default: return '💰'
  }
}

onMounted(() => {
  financeStore.fetchInvestments()
})
</script>

<template>
  <div class="space-y-6 pb-12">
    <!-- HEADER & BUTTONS -->
    <div class="flex flex-col md:flex-row gap-4 items-center justify-between">
      <div>
        <h2 class="text-2xl font-bold text-white">Mis Inversiones</h2>
        <p class="text-gray-400 text-sm">Gestiona tus carteras, fondos y criptoactivos.</p>
      </div>
      
      <button @click="openCreateModal" 
              class="flex items-center gap-2 px-6 py-3 bg-primary-600 hover:bg-primary-700 text-white rounded-xl font-bold transition-all shadow-lg active:scale-95">
        <Plus size="20" />
        <span>Nueva Inversión</span>
      </button>
    </div>

    <!-- SUMMARY CARDS -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="glass p-6 rounded-2xl border border-white/10 shadow-lg">
        <div class="flex items-center gap-3 text-gray-400 mb-2">
          <Wallet size="18" />
          <h3 class="text-xs font-semibold uppercase tracking-wider">Capital Invertido</h3>
        </div>
        <p class="text-3xl font-bold text-white">{{ formatCurrency(financeStore.totalInvested) }}</p>
      </div>
      
      <div class="glass p-6 rounded-2xl border border-white/10 shadow-lg">
        <div class="flex items-center gap-3 text-gray-400 mb-2">
          <TrendingUp size="18" />
          <h3 class="text-xs font-semibold uppercase tracking-wider">Valor Actual</h3>
        </div>
        <p class="text-3xl font-bold text-white">{{ formatCurrency(financeStore.totalCurrentValue) }}</p>
      </div>

      <div class="glass p-6 rounded-2xl border border-white/10 shadow-lg" :class="financeStore.totalInvestmentProfit >= 0 ? 'border-l-4 border-l-emerald-500' : 'border-l-4 border-l-rose-500'">
        <div class="flex items-center gap-3 text-gray-400 mb-2">
          <DollarSign size="18" />
          <h3 class="text-xs font-semibold uppercase tracking-wider">Rentabilidad Total</h3>
        </div>
        <div class="flex items-baseline gap-3">
          <p class="text-3xl font-bold" :class="financeStore.totalInvestmentProfit >= 0 ? 'text-emerald-400' : 'text-rose-400'">
            {{ financeStore.totalInvestmentProfit >= 0 ? '+' : '' }}{{ formatCurrency(financeStore.totalInvestmentProfit) }}
          </p>
          <span class="text-lg font-semibold" :class="financeStore.totalInvestmentProfit >= 0 ? 'text-emerald-500/80' : 'text-rose-500/80'">
            ({{ formatPercent(financeStore.investmentProfitPercentage) }})
          </span>
        </div>
      </div>
    </div>

    <!-- LIST OF INVESTMENTS -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div v-for="inv in financeStore.investments" :key="inv.id" 
           class="glass p-6 rounded-2xl border border-white/10 shadow-xl hover:border-white/20 transition-all group">
        
        <div class="flex justify-between items-start mb-6">
          <div class="flex items-center gap-4">
            <div class="w-12 h-12 flex items-center justify-center bg-white/5 rounded-xl text-2xl">
              {{ getTypeIcon(inv.type) }}
            </div>
            <div>
              <h3 class="text-lg font-bold text-white">{{ inv.name }}</h3>
              <p class="text-xs text-gray-400 uppercase tracking-tighter">{{ inv.platform }} • {{ inv.type }}</p>
            </div>
          </div>
          
          <div class="flex gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
            <button @click="deleteInvestment(inv)" class="p-2 hover:bg-rose-500/20 text-gray-400 hover:text-rose-400 rounded-lg transition-colors">
              <Trash2 size="18" />
            </button>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-4 mb-6">
          <div class="space-y-1">
            <p class="text-[10px] text-gray-500 uppercase font-bold tracking-widest">Invertido</p>
            <p class="text-lg font-semibold text-gray-200">{{ formatCurrency(inv.investedAmount) }}</p>
          </div>
          <div class="space-y-1 text-right">
            <p class="text-[10px] text-gray-500 uppercase font-bold tracking-widest">Valor Actual</p>
            <p class="text-lg font-bold text-white">{{ formatCurrency(inv.currentValue) }}</p>
          </div>
        </div>

        <div class="flex items-center justify-between p-3 bg-white/5 rounded-xl border border-white/5 mb-6">
          <span class="text-xs font-medium text-gray-400">Ganancia/Pérdida</span>
          <div class="flex items-center gap-2 font-bold" :class="getProfit(inv) >= 0 ? 'text-emerald-400' : 'text-rose-400'">
            <ArrowUpRight v-if="getProfit(inv) >= 0" size="16" />
            <ArrowDownRight v-else size="16" />
            <span>{{ formatCurrency(getProfit(inv)) }}</span>
            <span class="text-xs opacity-80">({{ formatPercent(getProfitPercent(inv)) }})</span>
          </div>
        </div>

        <!-- ACTIONS -->
        <div class="grid grid-cols-3 gap-2">
          <button @click="openUpdateValueModal(inv)" class="flex flex-col items-center gap-1 p-2 rounded-lg bg-white/5 hover:bg-white/10 text-gray-300 transition-colors border border-white/5">
            <Edit2 size="16" />
            <span class="text-[10px] font-bold uppercase">Valor</span>
          </button>
          <button @click="openAddFundsModal(inv)" class="flex flex-col items-center gap-1 p-2 rounded-lg bg-emerald-500/10 hover:bg-emerald-500/20 text-emerald-400 transition-colors border border-emerald-500/10">
            <Plus size="16" />
            <span class="text-[10px] font-bold uppercase">Aportar</span>
          </button>
          <button @click="openWithdrawFundsModal(inv)" class="flex flex-col items-center gap-1 p-2 rounded-lg bg-rose-500/10 hover:bg-rose-500/20 text-rose-400 transition-colors border border-rose-500/10">
            <ArrowDownRight size="16" />
            <span class="text-[10px] font-bold uppercase">Retirar</span>
          </button>
        </div>
      </div>
      
      <div v-if="financeStore.investments.length === 0" 
           class="lg:col-span-2 py-20 text-center glass rounded-2xl border border-white/5 border-dashed">
        <p class="text-gray-500 italic">No tienes inversiones registradas. ¡Empieza añadiendo una!</p>
      </div>
    </div>

    <!-- MODAL -->
    <InvestmentModal 
      :show="showModal" 
      :investment="selectedInvestment" 
      :mode="modalMode"
      @close="showModal = false" 
    />

  </div>
</template>

<style scoped>
.glass {
  background: rgba(17, 24, 39, 0.7);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}
</style>
