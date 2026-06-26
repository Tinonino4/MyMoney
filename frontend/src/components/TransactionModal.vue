<script setup>
import { ref, watch, onMounted } from 'vue'
import { X, Save, Trash2, Calendar, CreditCard, Tag, FileText, Euro } from 'lucide-vue-next'
import { useFinanceStore } from '../stores/finance'

const props = defineProps({
  show: Boolean,
  transaction: Object
})

const emit = defineEmits(['close'])

const financeStore = useFinanceStore()
const loading = ref(false)

const form = ref({
  id: null,
  date: '',
  amount: 0,
  accountId: '',
  categoryId: '',
  description: '',
  notes: '',
  currency: 'EUR'
})

const resetForm = () => {
  const now = new Date()
  const tzOffset = now.getTimezoneOffset() * 60000
  const localISOTime = (new Date(now - tzOffset)).toISOString().slice(0, 16)
  
  form.value = {
    id: null,
    date: localISOTime,
    amount: 0,
    accountId: financeStore.accounts[0]?.id || '',
    categoryId: '',
    description: '',
    notes: '',
    currency: 'EUR'
  }
}

watch(() => props.show, (isShowing) => {
  if (isShowing) {
    if (props.transaction) {
      // Editar
      form.value = { 
        ...props.transaction,
        // Backend devuelve ISO string, HTML datetime-local necesita yyyy-MM-ddThh:mm
        date: props.transaction.date ? props.transaction.date.slice(0, 16) : ''
      }
    } else {
      // Crear
      resetForm()
    }
    // Asegurar que las categorías estén cargadas
    if (financeStore.categories.length === 0) {
      financeStore.fetchCategories()
    }
  }
})

const handleSubmit = async () => {
  if (!form.value.accountId) return alert('Selecciona una cuenta')
  if (!form.value.amount) return alert('Introduce un importe')
  
  loading.value = true
  try {
    const payload = { ...form.value }
    if (payload.categoryId === '') payload.categoryId = null
    
    if (form.value.id) {
      await financeStore.updateTransaction(form.value.id, payload)
    } else {
      await financeStore.createTransaction(payload)
    }
    emit('close')
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const handleDelete = async () => {
  if (!confirm('¿Seguro que quieres borrar este movimiento?')) return
  loading.value = true
  try {
    await financeStore.deleteTransaction(form.value.id)
    emit('close')
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <Transition name="modal">
    <div v-if="show" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm">
      <div class="bg-[#1f2937] w-full max-w-lg rounded-3xl border border-white/10 shadow-2xl overflow-hidden flex flex-col">
        
        <!-- HEADER -->
        <div class="p-6 flex items-center justify-between border-b border-white/5">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl flex items-center justify-center" 
                 :class="transaction ? 'bg-blue-500/20 text-blue-400' : 'bg-emerald-500/20 text-emerald-400'">
              <component :is="transaction ? FileText : Save" size="20" />
            </div>
            <div>
              <h2 class="text-lg font-bold text-white">{{ transaction ? 'Editar Movimiento' : 'Nuevo Movimiento' }}</h2>
              <p class="text-xs text-gray-400">{{ transaction ? 'Actualiza los detalles del registro' : 'Añade un movimiento manual' }}</p>
            </div>
          </div>
          <button @click="emit('close')" class="p-2 hover:bg-white/5 rounded-full transition-colors text-gray-400">
            <X size="20" />
          </button>
        </div>

        <!-- FORM -->
        <div class="p-6 space-y-5 overflow-y-auto max-h-[70vh]">
          
          <!-- DATE & AMOUNT -->
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-1.5">
              <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5">
                <Calendar size="12" /> FECHA Y HORA
              </label>
              <input type="datetime-local" v-model="form.date" 
                     class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all font-medium">
            </div>
            <div class="space-y-1.5">
              <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5">
                <Euro size="12" /> IMPORTE
              </label>
              <div class="relative">
                <input type="number" step="0.01" v-model="form.amount" 
                       class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all font-bold"
                       :class="form.amount > 0 ? 'text-emerald-400' : form.amount < 0 ? 'text-rose-400' : 'text-white'">
              </div>
            </div>
          </div>

          <!-- ACCOUNT -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5">
              <CreditCard size="12" /> CUENTA
            </label>
            <select v-model="form.accountId" 
                    class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all appearance-none cursor-pointer">
              <option v-for="acc in financeStore.accounts" :key="acc.id" :value="acc.id">
                {{ acc.name }} ({{ acc.balance.toFixed(2) }}€)
              </option>
            </select>
          </div>

          <!-- CATEGORY -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5">
              <Tag size="12" /> CATEGORÍA
            </label>
            <select v-model="form.categoryId" 
                    class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all appearance-none cursor-pointer scrollbar-hide">
              <option value="">❓ Sin Categoría</option>
              <template v-for="parent in financeStore.categoriesTree" :key="parent.id">
                <!-- PADRE -->
                <option :value="parent.id" class="bg-gray-900 font-bold py-2">
                  {{ parent.icon }} {{ parent.name.toUpperCase() }}
                </option>
                <!-- HIJOS -->
                <option v-for="sub in parent.subcategories" :key="sub.id" :value="sub.id" class="pl-4 py-1">
                  &nbsp;&nbsp;&nbsp;{{ sub.icon || '—' }} {{ sub.name }}
                </option>
              </template>
            </select>
          </div>

          <!-- DESCRIPTION -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5">
              <FileText size="12" /> CONCEPTO / DESCRIPCIÓN
            </label>
            <input type="text" v-model="form.description" placeholder="Ej. Compra Mercadona"
                   class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all">
          </div>

          <!-- NOTES -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5">
              <FileText size="12" /> NOTAS (OPCIONAL)
            </label>
            <textarea v-model="form.notes" rows="2" placeholder="Detalles adicionales..."
                      class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all resize-none"></textarea>
          </div>

        </div>

        <!-- FOOTER -->
        <div class="p-6 bg-gray-800/50 border-t border-white/5 flex items-center justify-between gap-4">
          <button v-if="transaction" @click="handleDelete" :disabled="loading"
                  class="flex items-center gap-2 px-4 py-2.5 text-rose-400 hover:bg-rose-500/10 rounded-xl transition-all disabled:opacity-50">
            <Trash2 size="18" />
            <span class="font-semibold">Borrar</span>
          </button>
          <div v-else></div>

          <div class="flex items-center gap-3">
            <button @click="emit('close')" class="px-6 py-2.5 text-gray-400 hover:text-white transition-colors font-semibold">
              Cancelar
            </button>
            <button @click="handleSubmit" :disabled="loading"
                    class="px-8 py-2.5 bg-primary-600 hover:bg-primary-700 text-white rounded-xl font-bold transition-all shadow-lg shadow-primary-900/20 active:scale-95 disabled:bg-gray-700">
              {{ loading ? 'GUARDANDO...' : 'GUARDAR' }}
            </button>
          </div>
        </div>

      </div>
    </div>
  </Transition>
</template>

<style scoped>
.modal-enter-active, .modal-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.modal-enter-from, .modal-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

/* Custom scrollbar */
::-webkit-scrollbar {
  width: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: #374151;
  border-radius: 10px;
}
::-webkit-scrollbar-thumb:hover {
  background: #4b5563;
}
</style>
