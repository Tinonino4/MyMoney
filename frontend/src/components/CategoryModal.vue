<script setup>
import { ref, watch } from 'vue'
import { X, Save, Tag, Layers, Type, Palette, Layout } from 'lucide-vue-next'
import { useFinanceStore } from '../stores/finance'

const props = defineProps({
  show: Boolean,
  category: Object
})

const emit = defineEmits(['close'])

const financeStore = useFinanceStore()
const loading = ref(false)

const form = ref({
  id: null,
  name: '',
  type: 'expense',
  icon: '',
  colorHex: '#3b82f6',
  parentId: null
})

const types = [
  { val: 'expense', label: 'Gasto' },
  { val: 'income', label: 'Ingreso' },
  { val: 'transfer', label: 'Traspaso/Ahorro' }
]

const commonColors = [
  '#ef4444', '#f97316', '#f59e0b', '#84cc16', '#10b981', '#06b6d4', 
  '#3b82f6', '#6366f1', '#8b5cf6', '#d946ef', '#ec4899', '#64748b'
]

const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    type: 'expense',
    icon: '📁',
    colorHex: '#3b82f6',
    parentId: null
  }
}

watch(() => props.show, (val) => {
  if (val) {
    if (props.category) {
      form.value = { ...props.category }
    } else {
      resetForm()
    }
  }
})

const handleSubmit = async () => {
  if (!form.value.name) return alert('El nombre es obligatorio')
  
  loading.value = true
  try {
    // Limpiar el objeto para el API
    const payload = {
      name: form.value.name,
      type: form.value.type.toLowerCase(),
      icon: form.value.icon,
      colorHex: form.value.colorHex,
      parentId: form.value.parentId
    }

    if (form.value.id) {
      await financeStore.updateCategory(form.value.id, payload)
    } else {
      await financeStore.createCategory(payload)
    }
    emit('close')
  } catch (err) {
    console.error(err)
    alert('Error al guardar la categoría: ' + (err.response?.data?.message || err.message))
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <Transition name="modal">
    <div v-if="show" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm">
      <div class="bg-[#1f2937] w-full max-w-md rounded-3xl border border-white/10 shadow-2xl overflow-hidden flex flex-col">
        
        <!-- HEADER -->
        <div class="p-6 flex items-center justify-between border-b border-white/5">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl flex items-center justify-center bg-primary-500/20 text-primary-400">
              <Tag size="20" />
            </div>
            <div>
              <h2 class="text-lg font-bold text-white">{{ category ? 'Editar Categoría' : 'Nueva Categoría' }}</h2>
              <p class="text-xs text-gray-400">Define cómo clasificar tus movimientos</p>
            </div>
          </div>
          <button @click="emit('close')" class="p-2 hover:bg-white/5 rounded-full transition-colors text-gray-400">
            <X size="20" />
          </button>
        </div>

        <!-- FORM -->
        <div class="p-6 space-y-5 overflow-y-auto max-h-[70vh]">
          
          <!-- NAME -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5 uppercase tracking-wider">
              <Type size="12" /> NOMBRE
            </label>
            <input type="text" v-model="form.name" placeholder="Ej. Alimentación, Ocio..." 
                   class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all font-medium">
          </div>

          <!-- TYPE -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5 uppercase tracking-wider">
              <Layout size="12" /> TIPO
            </label>
            <div class="grid grid-cols-3 gap-2">
              <button v-for="t in types" :key="t.val" 
                      @click="form.type = t.val"
                      type="button"
                      :class="[
                        'px-3 py-2 rounded-xl text-[10px] font-bold transition-all border',
                        form.type === t.val ? 'bg-primary-600 border-primary-500 text-white shadow-lg' : 'bg-gray-800 border-gray-700 text-gray-400 hover:border-gray-600'
                      ]">
                {{ t.label }}
              </button>
            </div>
          </div>

          <!-- ICON & COLOR -->
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-1.5">
              <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5 uppercase tracking-wider">
                ICONO (EMOJI)
              </label>
              <input type="text" v-model="form.icon" placeholder="🍔" 
                     class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-center text-2xl outline-none focus:border-primary-500 transition-all">
            </div>
            <div class="space-y-1.5 text-center">
              <label class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2 block">
                VISTA PREVIA
              </label>
              <div class="w-12 h-12 mx-auto rounded-xl flex items-center justify-center text-2xl shadow-lg border border-white/10"
                   :style="{ backgroundColor: form.colorHex + '20', color: form.colorHex }">
                {{ form.icon || '📁' }}
              </div>
            </div>
          </div>

          <!-- COLOR PICKER -->
          <div class="space-y-1.5">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5 uppercase tracking-wider">
              <Palette size="12" /> COLOR
            </label>
            <div class="flex flex-wrap gap-2 justify-between">
              <button v-for="color in commonColors" :key="color" 
                      @click="form.colorHex = color"
                      type="button"
                      class="w-6 h-6 rounded-full border border-white/10 transition-transform active:scale-75 cursor-pointer"
                      :style="{ backgroundColor: color }"
                      :class="{ 'ring-2 ring-white ring-offset-2 ring-offset-gray-900 scale-110': form.colorHex === color }">
              </button>
            </div>
          </div>

          <!-- PARENT (for subcategories) -->
          <div class="space-y-1.5" v-if="!category || !category.subcategories?.length">
            <label class="text-xs font-semibold text-gray-400 flex items-center gap-1.5 uppercase tracking-wider">
              <Layers size="12" /> CATEGORÍA PADRE (OPCIONAL)
            </label>
            <select v-model="form.parentId" 
                    class="w-full bg-gray-800 border border-gray-700 rounded-xl px-4 py-2.5 text-white outline-none focus:border-primary-500 transition-all appearance-none cursor-pointer">
              <option :value="null">Ninguna (Categoría principal)</option>
              <option v-for="c in financeStore.categories.filter(c => !c.parentId && c.id !== form.id)" 
                      :key="c.id" :value="c.id">
                {{ c.icon }} {{ c.name }}
              </option>
            </select>
          </div>

        </div>

        <!-- FOOTER -->
        <div class="p-6 bg-gray-800/50 border-t border-white/5 flex items-center justify-end gap-3">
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
</style>
