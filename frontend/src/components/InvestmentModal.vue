<script setup>
import { ref, watch } from 'vue'
import { useFinanceStore } from '../stores/finance'
import { X } from 'lucide-vue-next'

const props = defineProps({
  show: Boolean,
  investment: Object,
  mode: {
    type: String,
    default: 'create' // 'create', 'updateValue', 'addFunds', 'withdrawFunds'
  }
})

const emit = defineEmits(['close'])
const financeStore = useFinanceStore()

const isLoading = ref(false)
const form = ref({
  name: '',
  platform: '',
  type: 'ROBOADVISOR',
  initialAmount: 0,
  newValue: 0,
  amount: 0,
  currency: 'EUR'
})

watch(() => props.show, (isShown) => {
  if (isShown) {
    if (props.investment) {
      form.value.name = props.investment.name
      form.value.platform = props.investment.platform
      form.value.type = props.investment.type
      form.value.newValue = props.investment.currentValue
      form.value.amount = 0
    } else {
      form.value = {
        name: '',
        platform: '',
        type: 'ROBOADVISOR',
        initialAmount: 0,
        newValue: 0,
        amount: 0,
        currency: 'EUR'
      }
    }
  }
})

const handleSubmit = async () => {
  isLoading.value = true
  try {
    if (props.mode === 'create') {
      await financeStore.createInvestment({
        name: form.value.name,
        platform: form.value.platform,
        type: form.value.type,
        initialAmount: form.value.initialAmount,
        currency: form.value.currency
      })
    } else if (props.mode === 'updateValue') {
      await financeStore.updateInvestmentValue(props.investment.id, form.value.newValue)
    } else if (props.mode === 'addFunds') {
      await financeStore.fundInvestment(props.investment.id, form.value.amount)
    } else if (props.mode === 'withdrawFunds') {
      await financeStore.withdrawInvestment(props.investment.id, form.value.amount)
    }
    emit('close')
  } catch (err) {
    alert('Error al procesar la solicitud: ' + (err.response?.data?.message || err.message))
  } finally {
    isLoading.value = false
  }
}
</script>

<template>
  <div v-if="show" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm">
    <div class="glass w-full max-w-md rounded-3xl border border-white/10 shadow-2xl overflow-hidden animate-in fade-in zoom-in duration-200">
      
      <div class="p-6 border-b border-white/5 flex justify-between items-center">
        <h3 class="text-xl font-bold text-white">
          <span v-if="mode === 'create'">Nueva Inversión</span>
          <span v-else-if="mode === 'updateValue'">Actualizar Valor Actual</span>
          <span v-else-if="mode === 'addFunds'">Aportar Capital</span>
          <span v-else-if="mode === 'withdrawFunds'">Retirar Capital</span>
        </h3>
        <button @click="emit('close')" class="p-2 hover:bg-white/5 rounded-full text-gray-400 transition-colors">
          <X size="20" />
        </button>
      </div>

      <form @submit.prevent="handleSubmit" class="p-6 space-y-4">
        
        <!-- CREATE MODE FIELDS -->
        <template v-if="mode === 'create'">
          <div class="space-y-2">
            <label class="text-xs font-bold text-gray-400 uppercase tracking-widest">Nombre</label>
            <input v-model="form.name" type="text" required placeholder="Ej: Cartera Indexa"
                   class="w-full bg-gray-800/50 border border-gray-700 rounded-xl px-4 py-3 text-white outline-none focus:border-primary-500 transition-all">
          </div>
          <div class="space-y-2">
            <label class="text-xs font-bold text-gray-400 uppercase tracking-widest">Plataforma</label>
            <input v-model="form.platform" type="text" required placeholder="Ej: Indexa Capital"
                   class="w-full bg-gray-800/50 border border-gray-700 rounded-xl px-4 py-3 text-white outline-none focus:border-primary-500 transition-all">
          </div>
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-2">
              <label class="text-xs font-bold text-gray-400 uppercase tracking-widest">Tipo</label>
              <select v-model="form.type" class="w-full bg-gray-800/50 border border-gray-700 rounded-xl px-4 py-3 text-white outline-none focus:border-primary-500 transition-all">
                <option value="ROBOADVISOR">Roboadvisor</option>
                <option value="CRYPTO">Cripto</option>
                <option value="INDEX_FUND">Fondo Indexado</option>
                <option value="STOCK">Acciones</option>
              </select>
            </div>
            <div class="space-y-2">
              <label class="text-xs font-bold text-gray-400 uppercase tracking-widest">Inversión Inicial</label>
              <input v-model="form.initialAmount" type="number" step="0.01" required
                     class="w-full bg-gray-800/50 border border-gray-700 rounded-xl px-4 py-3 text-white outline-none focus:border-primary-500 transition-all">
            </div>
          </div>
        </template>

        <!-- UPDATE VALUE MODE -->
        <template v-else-if="mode === 'updateValue'">
          <div class="space-y-2">
            <p class="text-sm text-gray-400">Introduce el valor total actual de <strong>{{ investment?.name }}</strong> según marca la plataforma.</p>
            <label class="text-xs font-bold text-gray-400 uppercase tracking-widest">Nuevo Valor Total</label>
            <div class="relative">
              <input v-model="form.newValue" type="number" step="0.01" required
                     class="w-full bg-gray-800/50 border border-gray-700 rounded-xl pl-4 pr-12 py-4 text-2xl font-bold text-white outline-none focus:border-primary-500 transition-all text-center">
              <span class="absolute right-4 top-5 text-gray-500 font-bold">€</span>
            </div>
          </div>
        </template>

        <!-- ADD / WITHDRAW FUNDS -->
        <template v-else>
          <div class="space-y-2">
            <p class="text-sm text-gray-400">
              <span v-if="mode === 'addFunds'">¿Cuánto capital extra has aportado a <strong>{{ investment?.name }}</strong>?</span>
              <span v-else>¿Cuánto capital vas a retirar de <strong>{{ investment?.name }}</strong>?</span>
            </p>
            <label class="text-xs font-bold text-gray-400 uppercase tracking-widest">Importe</label>
            <div class="relative">
              <input v-model="form.amount" type="number" step="0.01" required
                     class="w-full bg-gray-800/50 border border-gray-700 rounded-xl pl-4 pr-12 py-4 text-2xl font-bold text-white outline-none focus:border-primary-500 transition-all text-center">
              <span class="absolute right-4 top-5 text-gray-500 font-bold">€</span>
            </div>
            <p v-if="mode === 'withdrawFunds'" class="text-[10px] text-rose-400 mt-2 italic text-center">
              Nota: El capital invertido se reducirá de forma proporcional.
            </p>
          </div>
        </template>

        <div class="pt-4">
          <button type="submit" 
                  :disabled="isLoading"
                  class="w-full py-4 bg-primary-600 hover:bg-primary-700 disabled:bg-gray-700 text-white rounded-2xl font-bold transition-all shadow-xl active:scale-95 text-lg">
            <span v-if="isLoading">PROCESANDO...</span>
            <span v-else>Confirmar</span>
          </button>
        </div>

      </form>
    </div>
  </div>
</template>

<style scoped>
.glass {
  background: rgba(17, 24, 39, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}
</style>
