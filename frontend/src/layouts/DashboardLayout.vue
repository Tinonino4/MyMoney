<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()

// Inicializar true para Dark Mode por defecto
const isDarkMode = ref(true)
document.documentElement.classList.add('dark')

const toggleDark = () => {
  isDarkMode.value = !isDarkMode.value
  if(isDarkMode.value) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
}

const logout = () => {
  authStore.logout()
}
</script>

<template>
  <div class="min-h-screen bg-gray-50 dark:bg-dark-bg text-gray-800 dark:text-gray-200 transition-colors duration-200 pt-8 pb-16">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      
      <!-- Header -->
      <header class="flex justify-between items-center mb-8">
        <div class="flex items-center gap-12">
          <div>
            <router-link to="/" class="block">
              <h1 class="text-3xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-primary-500 to-secondary-500">MyMoney</h1>
              <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Análisis de Movimientos</p>
            </router-link>
          </div>
          
          <nav class="hidden md:flex items-center gap-6">
            <router-link to="/" class="text-sm font-semibold transition-colors hover:text-primary-500" active-class="text-primary-500 border-b-2 border-primary-500 pb-1">Dashboard</router-link>
            <router-link to="/categories" class="text-sm font-semibold transition-colors hover:text-primary-500" active-class="text-primary-500 border-b-2 border-primary-500 pb-1">Categorías</router-link>
            <router-link to="/investments" class="text-sm font-semibold transition-colors hover:text-primary-500" active-class="text-primary-500 border-b-2 border-primary-500 pb-1">Inversión</router-link>
          </nav>
        </div>
        
        <div class="flex items-center gap-4">
          <button @click="logout" class="text-sm font-medium hover:text-red-500 dark:hover:text-red-400 transition-colors">
            Cerrar sesión
          </button>
          
          <button @click="toggleDark" class="w-10 h-10 flex items-center justify-center rounded-full bg-gray-200 dark:bg-gray-700 hover:bg-gray-300 dark:hover:bg-gray-600 transition-colors text-xl">
            <span v-if="!isDarkMode">🌙</span>
            <span v-else>☀️</span>
          </button>
        </div>
      </header>

      <router-view />

    </div>
  </div>
</template>
