4<script setup>
import { ref, onMounted, computed } from 'vue'
import { useFinanceStore } from '../stores/finance'
import { categoryService } from '../services/category.service'
import { Plus, Trash2, Edit2, AlertTriangle, Globe, User } from 'lucide-vue-next'
import CategoryModal from '../components/CategoryModal.vue'

const financeStore = useFinanceStore()

const showModal = ref(false)
const editingCategory = ref(null)
const isDeleting = ref(false)

// Estado para el borrado con movimientos
const showDeleteConfirm = ref(false)
const categoryToDelete = ref(null)
const transactionCount = ref(0)
const reassignToId = ref('')

const openCreateModal = () => {
  editingCategory.value = null
  showModal.value = true
}

const openEditModal = (category) => {
  editingCategory.value = { ...category }
  showModal.value = true
}

const confirmDelete = async (category) => {
  categoryToDelete.value = category
  try {
    const res = await categoryService.countTransactions(category.id)
    transactionCount.value = res.data
    
    if (transactionCount.value > 0) {
      showDeleteConfirm.value = true
    } else {
      if (confirm(`¿Estás seguro de que quieres borrar la categoría "${category.name}"?`)) {
        await executeDelete(category.id)
      }
    }
  } catch (err) {
    console.error('Error checking transactions:', err)
  }
}

const executeDelete = async (id, reassignTo = null) => {
  isDeleting.value = true
  try {
    await financeStore.deleteCategory({ id, reassignToId: reassignTo })
    showDeleteConfirm.value = false
    categoryToDelete.value = null
    reassignToId.value = ''
  } catch (err) {
    alert('Error al borrar la categoría: ' + (err.response?.data?.message || err.message))
  } finally {
    isDeleting.value = false
  }
}

// Filtrar categorías para reasignación (excluir la que se va a borrar)
const otherCategories = computed(() => {
  return financeStore.categories.filter(c => c.id !== categoryToDelete.value?.id)
})

onMounted(() => {
  financeStore.fetchCategories()
})
</script>

<template>
  <div class="space-y-6 pb-12">
    <div class="flex justify-between items-center">
      <div>
        <h2 class="text-2xl font-bold">Gestión de Categorías</h2>
        <p class="text-sm text-gray-500 dark:text-gray-400">Organiza tus ingresos y gastos</p>
      </div>
      <button @click="openCreateModal" 
              class="flex items-center gap-2 px-4 py-2 bg-primary-600 hover:bg-primary-700 text-white rounded-xl font-bold transition-all shadow-lg active:scale-95">
        <Plus size="20" />
        <span>Nueva Categoría</span>
      </button>
    </div>

    <!-- SECCIÓN: Categorías propias -->
    <div v-if="financeStore.structuredCategories.own.length">
      <div class="flex items-center gap-3 mb-4">
        <div class="w-7 h-7 rounded-lg bg-primary-500/20 flex items-center justify-center text-primary-400">
          <User size="14" />
        </div>
        <h3 class="font-bold text-base text-white">Mis Categorías</h3>
        <span class="text-xs text-gray-500 bg-white/5 px-2 py-0.5 rounded-full border border-white/5">
          {{ financeStore.structuredCategories.own.length }}
        </span>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        <div v-for="category in financeStore.structuredCategories.own" :key="category.id"
             class="glass p-5 rounded-2xl border border-primary-500/20 shadow-lg group">
          <div class="flex justify-between items-start">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center text-xl"
                   :style="{ backgroundColor: category.colorHex + '20', color: category.colorHex }">
                {{ category.icon || '📁' }}
              </div>
              <div>
                <h3 class="font-bold text-base">{{ category.name }}</h3>
                <span class="text-[10px] uppercase tracking-widest px-1.5 py-0.5 rounded bg-white/5 text-gray-400 border border-white/5">
                  {{ category.type }}
                </span>
              </div>
            </div>
            <div class="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
              <button @click="openEditModal(category)" class="p-2 hover:bg-white/10 rounded-lg text-gray-400 hover:text-white transition-colors" title="Editar">
                <Edit2 size="15" />
              </button>
              <button @click="confirmDelete(category)" class="p-2 hover:bg-red-500/20 rounded-lg text-gray-400 hover:text-red-400 transition-colors" title="Eliminar">
                <Trash2 size="15" />
              </button>
            </div>
          </div>
          <!-- Subcategorías -->
          <div v-if="category.subcategories?.length" class="mt-4 space-y-1.5">
            <div v-for="sub in category.subcategories" :key="sub.id"
                 class="flex items-center justify-between p-2 pl-3 rounded-xl hover:bg-white/5 transition-colors group/sub">
              <div class="flex items-center gap-2">
                <span class="text-sm">{{ sub.icon }}</span>
                <span class="text-sm font-medium text-gray-300">{{ sub.name }}</span>
              </div>
              <div class="flex gap-1 opacity-0 group-hover/sub:opacity-100 transition-opacity">
                <button @click="openEditModal(sub)" class="p-1.5 hover:bg-white/10 rounded-md text-gray-500 hover:text-white transition-colors">
                  <Edit2 size="12" />
                </button>
                <button v-if="sub.userId" @click="confirmDelete(sub)" class="p-1.5 hover:bg-red-500/20 rounded-md text-gray-500 hover:text-red-400 transition-colors">
                  <Trash2 size="12" />
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- SECCIÓN: Categorías del sistema -->
    <div v-if="financeStore.structuredCategories.global.length">
      <div class="flex items-center gap-3 mb-4">
        <div class="w-7 h-7 rounded-lg bg-gray-500/20 flex items-center justify-center text-gray-400">
          <Globe size="14" />
        </div>
        <h3 class="font-bold text-base text-gray-300">Categorías del Sistema</h3>
        <span class="text-xs text-gray-500 bg-white/5 px-2 py-0.5 rounded-full border border-white/5">
          {{ financeStore.structuredCategories.global.length }}
        </span>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        <div v-for="category in financeStore.structuredCategories.global" :key="category.id"
             class="glass p-5 rounded-2xl border border-white/5 shadow-lg group">
          <div class="flex justify-between items-start">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center text-xl"
                   :style="{ backgroundColor: (category.colorHex || '#6b7280') + '20', color: category.colorHex || '#6b7280' }">
                {{ category.icon || '📁' }}
              </div>
              <div>
                <div class="flex items-center gap-2">
                  <h3 class="font-bold text-base">{{ category.name }}</h3>
                  <span class="text-[9px] uppercase tracking-widest px-1.5 py-0.5 rounded-full bg-gray-700 text-gray-400 border border-gray-600">Sistema</span>
                </div>
                <span class="text-[10px] uppercase tracking-widest px-1.5 py-0.5 rounded bg-white/5 text-gray-400 border border-white/5">
                  {{ category.type }}
                </span>
              </div>
            </div>
            <div class="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
              <button @click="openEditModal(category)" class="p-2 hover:bg-white/10 rounded-lg text-gray-400 hover:text-white transition-colors" title="Editar">
                <Edit2 size="15" />
              </button>
            </div>
          </div>
          <!-- Subcategorías -->
          <div v-if="category.subcategories?.length" class="mt-4 space-y-1.5">
            <div v-for="sub in category.subcategories" :key="sub.id"
                 class="flex items-center justify-between p-2 pl-3 rounded-xl hover:bg-white/5 transition-colors group/sub">
              <div class="flex items-center gap-2">
                <span class="text-sm">{{ sub.icon }}</span>
                <span class="text-sm font-medium text-gray-400">{{ sub.name }}</span>
              </div>
              <div class="flex gap-1 opacity-0 group-hover/sub:opacity-100 transition-opacity">
                <button @click="openEditModal(sub)" class="p-1.5 hover:bg-white/10 rounded-md text-gray-500 hover:text-white transition-colors" title="Editar">
                  <Edit2 size="12" />
                </button>
              </div>
            </div>
          </div>
          <div v-else class="mt-3 text-xs text-gray-700 italic">Sin subcategorías</div>
        </div>
      </div>
    </div>

    <!-- Modal Reasignación/Confirmación Borrado -->
    <div v-if="showDeleteConfirm" class="fixed inset-0 z-50 flex items-center justify-center p-4">
      <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="showDeleteConfirm = false"></div>
      <div class="glass max-w-md w-full p-8 rounded-3xl border border-white/10 shadow-2xl relative animate-in fade-in zoom-in duration-200">
        <div class="flex flex-col items-center text-center">
          <div class="w-16 h-16 bg-amber-500/20 text-amber-500 rounded-full flex items-center justify-center mb-4">
            <AlertTriangle size="32" />
          </div>
          <h3 class="text-xl font-bold mb-2">Categoría en uso</h3>
          <p class="text-gray-400 text-sm mb-6">
            La categoría <strong>{{ categoryToDelete?.name }}</strong> tiene <strong>{{ transactionCount }}</strong> movimientos asociados. 
            Para borrarla, primero debes reasignar estos movimientos a otra categoría.
          </p>
          
          <div class="w-full space-y-4">
            <div class="text-left">
              <label class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">Reasignar movimientos a:</label>
              <select v-model="reassignToId" 
                      class="w-full bg-gray-900 border border-white/10 rounded-xl px-4 py-3 outline-none focus:ring-2 focus:ring-primary-500 transition-all">
                <option value="" disabled>Selecciona una categoría...</option>
                <option v-for="c in otherCategories" :key="c.id" :value="c.id">
                  {{ c.icon }} {{ c.name }}
                </option>
              </select>
            </div>

            <div class="grid grid-cols-2 gap-4 pt-4">
              <button @click="showDeleteConfirm = false" 
                      class="px-6 py-3 bg-white/5 hover:bg-white/10 rounded-xl font-bold transition-all">
                Cancelar
              </button>
              <button @click="executeDelete(categoryToDelete.id, reassignToId)" 
                      :disabled="!reassignToId || isDeleting"
                      class="px-6 py-3 bg-red-600 hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed text-white rounded-xl font-bold transition-all shadow-lg shadow-red-600/20">
                {{ isDeleting ? 'Procesando...' : 'Reasignar y Borrar' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal de Creación/Edición -->
    <CategoryModal :show="showModal" :category="editingCategory" @close="showModal = false" />
  </div>
</template>

<style scoped>
.glass {
  background: rgba(17, 24, 39, 0.7);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}
.bg-primary-600 { background-color: #2563eb; }
.hover\:bg-primary-700:hover { background-color: #1d4ed8; }
</style>
