<script setup>
import { onMounted, computed, ref, watch } from 'vue'
import { Doughnut, Bar } from 'vue-chartjs'
import {
  Chart as ChartJS, Title, Tooltip, Legend, ArcElement, CategoryScale, LinearScale, BarElement
} from 'chart.js'
import { useFinanceStore } from '../stores/finance'
import { importService } from '../services/import.service'
import TransactionModal from '../components/TransactionModal.vue'
import { Plus, Edit2 } from 'lucide-vue-next'

ChartJS.register(Title, Tooltip, Legend, ArcElement, CategoryScale, LinearScale, BarElement)

// Configuración ChartJS
ChartJS.defaults.color = '#9ca3af'
ChartJS.defaults.font.family = "'Inter', sans-serif"

const financeStore = useFinanceStore()
const colors = ['#ef4444', '#f97316', '#f59e0b', '#84cc16', '#22c55e', '#06b6d4', '#3b82f6', '#6366f1', '#a855f7', '#d946ef', '#ec4899', '#64748b']

const isImporting = ref(false)
const fileInput = ref(null)
const importAccountId = ref('')

watch(() => financeStore.accounts, (newAccounts) => {
  if (newAccounts && newAccounts.length > 0 && !importAccountId.value) {
    importAccountId.value = newAccounts[0].id
  }
}, { immediate: true })

// --- ESTADOS DE FILTRADO Y ORDENACIÓN ---
const now = new Date()
const selectedMonth = ref(now.getMonth()) // 0-11
const selectedYear = ref(now.getFullYear())
const searchQuery = ref('')
const sortKey = ref('date')
const sortOrder = ref('desc') // 'asc' or 'desc'
const showTransfers = ref(false) // Por defecto ocultos para un balance limpio
const activeParentCategory = ref(null)

watch([selectedMonth, selectedYear, showTransfers], () => {
  activeParentCategory.value = null
})

const showTransactionModal = ref(false)
const editingTransaction = ref(null)

const openCreateModal = () => {
  editingTransaction.value = null
  showTransactionModal.value = true
}

const openEditModal = (tx) => {
  editingTransaction.value = { ...tx }
  showTransactionModal.value = true
}

const months = [
  { val: 0, label: 'Enero' }, { val: 1, label: 'Febrero' }, { val: 2, label: 'Marzo' },
  { val: 3, label: 'Abril' }, { val: 4, label: 'Mayo' }, { val: 5, label: 'Junio' },
  { val: 6, label: 'Julio' }, { val: 7, label: 'Agosto' }, { val: 8, label: 'Septiembre' },
  { val: 9, label: 'Octubre' }, { val: 10, label: 'Noviembre' }, { val: 11, label: 'Diciembre' }
]
const years = [2024, 2025, 2026]

// --- LÓGICA DE FILTRADO ---

// 1. Transacciones filtradas por el periodo seleccionado (para KPIs y Gráficos)
const transactionsInPeriod = computed(() => {
  return financeStore.transactions.filter(tx => {
    const d = new Date(tx.date)
    return d.getMonth() === selectedMonth.value && d.getFullYear() === selectedYear.value
  })
})

// 2. Transacciones filtradas + búsqueda + ordenación (para la Tabla)
const displayedTransactions = computed(() => {
  let filtered = [...transactionsInPeriod.value]
  
  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    filtered = filtered.filter(tx => 
      tx.description?.toLowerCase().includes(q) || 
      tx.categoryName?.toLowerCase().includes(q)
    )
  }

  filtered.sort((a, b) => {
    let modifier = sortOrder.value === 'desc' ? -1 : 1
    if (sortKey.value === 'date') return (new Date(a.date) - new Date(b.date)) * modifier
    if (sortKey.value === 'amount') return (a.amount - b.amount) * modifier
    if (sortKey.value === 'category') return (a.categoryName || '').localeCompare(b.categoryName || '') * modifier
    if (sortKey.value === 'account') return (a.accountName || '').localeCompare(b.accountName || '') * modifier
    return 0
  })

  return filtered
})

// --- COMPUTED PARA KPIS Y GRÁFICOS ---

// Función para determinar si una categoría es una transferencia interna
const isInternal = (tx) => {
  if (!tx) return false
  const type = tx.categoryType?.toLowerCase()
  const name = tx.categoryName?.toLowerCase() || ''
  const icon = tx.categoryIcon || ''
  
  return type === 'transfer' || type === 'investment' || type === 'saving' ||
         icon === '🔄' || icon === '📈' || icon === '🐷' ||
         name.includes('transfer') || name.includes('traspaso')
}

const periodTotals = computed(() => {
  let income = 0, expense = 0
  transactionsInPeriod.value.forEach(tx => {
    // Los totales SIEMPRE excluyen transferencias internas para no inflar el balance
    if (isInternal(tx)) return
    
    if (tx.amount > 0) income += tx.amount
    else expense += Math.abs(tx.amount)
  })
  return { income, expense }
})

const donutData = computed(() => {
  const map = {}
  transactionsInPeriod.value.forEach(tx => {
    if (!showTransfers.value && isInternal(tx)) return
    if (tx.amount < 0) {
      const parent = tx.parentCategoryName || tx.categoryName || 'Otros'
      
      if (activeParentCategory.value) {
        // Si estamos viendo el desglose de un padre específico, agrupamos por subcategoría
        if (parent === activeParentCategory.value) {
          const sub = tx.categoryName || 'Otros'
          map[sub] = (map[sub] || 0) + Math.abs(tx.amount)
        }
      } else {
        // Vista general: agrupamos por categoría padre
        map[parent] = (map[parent] || 0) + Math.abs(tx.amount)
      }
    }
  })
  const labels = Object.keys(map).sort((a, b) => map[b] - map[a])
  return {
    labels,
    datasets: [{ data: labels.map(l => map[l]), backgroundColor: colors, borderWidth: 0 }]
  }
})

const donutOptions = computed(() => ({
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: 'right',
      labels: {
        boxWidth: 10,
        font: { size: 10 }
      }
    },
    tooltip: {
      callbacks: {
        label: (context) => {
          const label = context.label || ''
          const val = context.raw || 0
          return `${label}: ${formatCurrency(val)}`
        }
      }
    }
  },
  cutout: '70%',
  onClick: (event, elements, chart) => {
    // Si hacemos clic en una porción de la vista general, profundizamos en sus subcategorías
    if (!activeParentCategory.value && elements.length > 0) {
      const index = elements[0].index
      const label = chart.data.labels[index]
      if (label !== 'Otros' && label !== '❓ Otros') {
        activeParentCategory.value = label
      }
    }
  },
  onHover: (event, activeElements) => {
    // Cambiar cursor a pointer para indicar interactividad solo en la vista general
    if (event.native && event.native.target) {
      const target = event.native.target
      if (!activeParentCategory.value && activeElements.length > 0) {
        target.style.cursor = 'pointer'
      } else {
        target.style.cursor = 'default'
      }
    }
  }
}))

const barData = computed(() => {
  // Mostramos flujo de los últimos 6 meses del año seleccionado
  const labels = months.map(m => m.label)
  const incomeData = new Array(12).fill(0)
  const expenseData = new Array(12).fill(0)
  
  financeStore.transactions.forEach(tx => {
    const d = new Date(tx.date)
    if (d.getFullYear() === selectedYear.value) {
      if (isInternal(tx)) return // El flujo anual también ignora traspasos por defecto
      if (tx.amount > 0) incomeData[d.getMonth()] += tx.amount
      else expenseData[d.getMonth()] += Math.abs(tx.amount)
    }
  })

  return {
    labels,
    datasets: [
      { label: 'Ingresos', data: incomeData, backgroundColor: '#10b981', borderRadius: 4 },
      { label: 'Gastos', data: expenseData, backgroundColor: '#ef4444', borderRadius: 4 }
    ]
  }
})

// --- MÉTODOS ---
const toggleSort = (key) => {
  if (sortKey.value === key) {
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortKey.value = key
    sortOrder.value = 'asc'
  }
}

const formatCurrency = (val) => new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' }).format(val || 0)
const formatDate = (ds) => ds ? new Date(ds).toLocaleDateString('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' }) : '-'

const handleImport = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (!importAccountId.value) {
    alert('Por favor, selecciona una cuenta para importar los movimientos.')
    return
  }

  isImporting.value = true
  try {
    const res = await importService.importTransactions(importAccountId.value, file)
    alert(`¡Éxito! Se han importado ${res.data.count} movimientos.`)
    await financeStore.fetchDashboardData(5000) // Recargar datos
  } catch (err) {
    console.error('Import error:', err)
    alert('Error al importar el archivo: ' + (err.response?.data?.error || err.message))
  } finally {
    isImporting.value = false
    if (fileInput.value) fileInput.value.value = '' // Limpiar input
  }
}

const triggerFileInput = () => {
  fileInput.value.click()
}

onMounted(() => {
  financeStore.fetchDashboardData(5000)
})
</script>

<template>
  <div class="space-y-6 pb-12">
    
    <!-- BARRA DE FILTROS -->
    <div class="flex flex-col md:flex-row gap-4 items-center justify-between p-4 glass rounded-2xl border border-white/10 shadow-xl">
      <div class="flex items-center gap-3">
        <select v-model="selectedMonth" class="bg-gray-800 text-white rounded-lg px-3 py-2 border border-gray-700 outline-none focus:ring-2 focus:ring-primary-500 transition-all">
          <option v-for="m in months" :key="m.val" :val="m.val" :value="m.val">{{ m.label }}</option>
        </select>
        <select v-model="selectedYear" class="bg-gray-800 text-white rounded-lg px-3 py-2 border border-gray-700 outline-none focus:ring-2 focus:ring-primary-500 transition-all">
          <option v-for="y in years" :key="y" :value="y">{{ y }}</option>
        </select>

        <!-- SELECTOR DE CUENTA PARA IMPORTACIÓN -->
        <select v-model="importAccountId" class="bg-gray-800 text-white rounded-lg px-3 py-2 border border-gray-700 outline-none focus:ring-2 focus:ring-primary-500 transition-all">
          <option value="" disabled>Selecciona Cuenta...</option>
          <option v-for="acc in financeStore.accounts" :key="acc.id" :value="acc.id">{{ acc.name }}</option>
        </select>

        <!-- BOTÓN IMPORTAR -->
        <button @click="triggerFileInput" 
                :disabled="isImporting"
                class="flex items-center gap-2 px-4 py-2 bg-primary-600 hover:bg-primary-700 disabled:bg-gray-700 text-white rounded-lg font-bold transition-all shadow-lg active:scale-95">
          <span v-if="isImporting">PROCESANDO...</span>
          <template v-else>
            <span>📥</span>
            <span>Importar Excel</span>
          </template>
        </button>
        <input type="file" ref="fileInput" @change="handleImport" class="hidden" accept=".xls,.xlsx">

        <!-- BOTÓN NUEVO MOVIMIENTO -->
        <button @click="openCreateModal" 
                class="flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg font-bold transition-all shadow-lg active:scale-95">
          <Plus size="20" />
          <span>Añadir Movimiento</span>
        </button>
      </div>
      
      <div class="relative w-full md:w-80 flex items-center gap-4">
        <label class="flex items-center gap-2 cursor-pointer whitespace-nowrap group">
          <div class="relative">
            <input type="checkbox" v-model="showTransfers" class="sr-only">
            <div class="w-10 h-5 bg-gray-700 rounded-full shadow-inner transition-colors group-hover:bg-gray-600" :class="showTransfers ? 'bg-blue-600' : ''"></div>
            <div class="absolute left-1 top-1 w-3 h-3 bg-white rounded-full transition-transform" :class="showTransfers ? 'translate-x-5' : ''"></div>
          </div>
          <span class="text-xs font-medium" :class="showTransfers ? 'text-blue-400' : 'text-gray-400'">Ver Traspasos</span>
        </label>

        <div class="relative flex-grow">
          <input v-model="searchQuery" type="text" placeholder="Buscar movimiento..." 
                 class="w-full bg-gray-800/50 text-white rounded-lg pl-10 pr-4 py-2 border border-gray-700 outline-none focus:border-primary-500 transition-all">
          <span class="absolute left-3 top-2.5 opacity-40">🔍</span>
        </div>
      </div>
    </div>

    <!-- KPI CARDS -->
    <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
      <div v-for="acc in financeStore.accounts" :key="acc.id" class="glass p-5 rounded-2xl border border-white/10 shadow-lg">
        <h3 class="text-xs font-semibold text-gray-400 uppercase tracking-wider">Saldo {{ acc.name }}</h3>
        <p class="text-2xl font-bold mt-2" :class="acc.balance < 0 ? 'text-red-400' : 'text-white'">{{ formatCurrency(acc.balance) }}</p>
      </div>
      <div class="glass p-5 rounded-2xl border border-white/10 border-l-4 border-l-emerald-500 shadow-lg">
        <h3 class="text-xs font-semibold text-emerald-400 uppercase tracking-wider">Ingresos {{ months[selectedMonth].label }}</h3>
        <p class="text-2xl font-bold mt-2 text-emerald-400">{{ formatCurrency(periodTotals.income) }}</p>
      </div>
      <div class="glass p-5 rounded-2xl border border-white/10 border-l-4 border-l-rose-500 shadow-lg">
        <h3 class="text-xs font-semibold text-rose-400 uppercase tracking-wider">Gastos {{ months[selectedMonth].label }}</h3>
        <p class="text-2xl font-bold mt-2 text-rose-400">-{{ formatCurrency(periodTotals.expense) }}</p>
      </div>
    </div>

    <!-- CHARTS -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 h-[400px]">
      <div class="glass p-6 rounded-2xl border border-white/10 flex flex-col">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-sm font-bold text-gray-300">
            <span v-if="!activeParentCategory">Gasto por Categoría - {{ months[selectedMonth].label }}</span>
            <span v-else class="flex items-center gap-1.5 text-xs">
              <button @click="activeParentCategory = null" class="text-blue-400 hover:text-blue-300 transition-colors font-bold cursor-pointer">Categorías</button>
              <span class="text-gray-600">/</span>
              <span class="text-white font-semibold">{{ activeParentCategory }}</span>
            </span>
          </h2>
          <button v-if="activeParentCategory" 
                  @click="activeParentCategory = null" 
                  class="text-[10px] font-bold uppercase px-2.5 py-1 bg-white/5 hover:bg-white/10 text-gray-400 hover:text-white rounded-lg transition-all border border-white/5 flex items-center gap-1 cursor-pointer">
            <span>←</span> Volver
          </button>
        </div>
        <div class="flex-grow relative min-h-0">
          <Doughnut :data="donutData" :options="donutOptions" />
        </div>
      </div>
      <div class="glass p-6 rounded-2xl border border-white/10 flex flex-col">
        <h2 class="text-sm font-bold text-gray-300 mb-4">Flujo Anual {{ selectedYear }}</h2>
        <div class="flex-grow relative min-h-0">
          <Bar :data="barData" :options="{ responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true, grid: { color: 'rgba(255,255,255,0.05)' } }, x: { grid: { display: false } } } }" />
        </div>
      </div>
    </div>

    <!-- TABLE -->
    <div class="glass rounded-2xl border border-white/10 overflow-hidden shadow-2xl mt-8">
      <div class="p-6 border-b border-white/5 flex justify-between items-center">
        <h2 class="text-lg font-bold">Listado de Movimientos</h2>
        <span class="text-xs text-gray-500">{{ displayedTransactions.length }} resultados encontrados</span>
      </div>
      <div class="overflow-x-auto max-h-[500px] overflow-y-auto custom-scrollbar">
        <table class="w-full text-left text-sm whitespace-nowrap">
          <thead class="sticky top-0 bg-gray-900 text-gray-400 font-bold uppercase text-[10px] tracking-widest z-10 shadow-md">
            <tr>
              <th @click="toggleSort('date')" class="px-6 py-4 cursor-pointer hover:text-white transition-colors">Fecha {{ sortKey === 'date' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</th>
              <th @click="toggleSort('account')" class="px-6 py-4 cursor-pointer hover:text-white transition-colors">Cuenta {{ sortKey === 'account' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</th>
              <th @click="toggleSort('category')" class="px-6 py-4 cursor-pointer hover:text-white transition-colors">Categoría {{ sortKey === 'category' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</th>
              <th class="px-6 py-4">Concepto</th>
              <th @click="toggleSort('amount')" class="px-6 py-4 text-right cursor-pointer hover:text-white transition-colors">Importe {{ sortKey === 'amount' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="tx in displayedTransactions" 
                :key="tx.id" 
                @click="openEditModal(tx)"
                :class="[
                  'hover:bg-white/5 transition-all group cursor-pointer active:bg-white/10',
                  isInternal(tx) ? 'opacity-40 italic bg-gray-900/40' : '',
                  !showTransfers && isInternal(tx) ? 'hidden' : ''
                ]">
              <td class="px-6 py-4 font-mono text-[11px]">{{ formatDate(tx.date) }}</td>
              <td class="px-6 py-4">
                <span class="px-2 py-0.5 text-[9px] font-black rounded border transition-colors group-hover:bg-white/10" :class="tx.accountName?.toLowerCase().includes('santander') ? 'border-red-500/30 text-red-400 bg-red-400/5' : 'border-orange-500/30 text-orange-400 bg-orange-400/5'">{{ tx.accountName }}</span>
              </td>
              <td class="px-6 py-4 font-medium">
                <div class="flex items-center gap-2">
                  <span v-if="tx.categoryIcon" class="w-5 h-5 flex items-center justify-center bg-white/5 rounded text-xs shrink-0">{{ tx.categoryIcon }}</span>
                  <span v-else-if="!tx.categoryName" class="text-xs shrink-0">❓</span>
                  <div class="flex flex-col min-w-0">
                    <span v-if="tx.parentCategoryName" class="text-[9px] text-gray-500 uppercase font-bold tracking-wider leading-none flex items-center gap-1">
                      <span>{{ tx.parentCategoryIcon }}</span>
                      <span>{{ tx.parentCategoryName }}</span>
                    </span>
                    <span class="text-xs mt-0.5 leading-normal">{{ tx.categoryName || 'Otros' }}</span>
                  </div>
                  <span v-if="isInternal(tx)" class="text-[8px] uppercase tracking-tighter px-1 rounded bg-white/10 text-gray-400 self-center">Traspaso</span>
                </div>
              </td>
              <td class="px-6 py-4 text-gray-300 max-w-xs truncate" :title="tx.description">{{ tx.description }}</td>
              <td class="px-6 py-4 text-right flex items-center justify-end gap-3 font-bold" :class="[
                isInternal(tx) ? 'text-gray-500' : (tx.amount > 0 ? 'text-emerald-400' : 'text-gray-100')
              ]">
                <span>{{ tx.amount > 0 ? '+' : '' }}{{ formatCurrency(tx.amount) }}</span>
                <Edit2 size="14" class="inline opacity-0 group-hover:opacity-40 transition-opacity" />
              </td>
            </tr>
            <tr v-if="displayedTransactions.length === 0">
              <td colspan="5" class="py-20 text-center opacity-30 italic">No se han encontrado movimientos para este periodo o búsqueda.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- MODAL DE TRANSACCIÓN -->
    <TransactionModal :show="showTransactionModal" :transaction="editingTransaction" @close="showTransactionModal = false" />

  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #374151;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #4b5563;
}
</style>

<style scoped>
.glass {
  background: rgba(17, 24, 39, 0.7);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: rgba(255,255,255,0.1); border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: rgba(255,255,255,0.2); }

.bg-primary-600 { background-color: #2563eb; }
.hover\:bg-primary-700:hover { background-color: #1d4ed8; }
.focus\:ring-primary-500:focus { --tw-ring-color: #3b82f6; }
</style>
