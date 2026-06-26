<script setup>
import { ref, onMounted } from 'vue'

const isDarkMode = ref(true)

// Nos aseguramos que inicie en dark mode
onMounted(() => {
    document.documentElement.classList.add('dark')
})
</script>

<template>
  <div class="min-h-screen bg-gray-50 dark:bg-dark-bg text-gray-800 dark:text-gray-200 transition-colors duration-200 flex flex-col justify-center py-12 sm:px-6 lg:px-8">
    <div class="sm:mx-auto sm:w-full sm:max-w-md text-center">
      <h1 class="text-4xl font-extrabold bg-clip-text text-transparent bg-gradient-to-r from-primary-500 to-secondary-500 py-2">
        MyMoney
      </h1>
      <h2 class="mt-2 text-xl font-medium text-gray-500 dark:text-gray-400">
        Bienvenido a tu panel de control
      </h2>
    </div>

    <div class="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
      <!-- Tarjeta Auth sólida dark-card -->
      <div class="bg-white dark:bg-dark-card py-8 px-4 shadow-xl border border-gray-100 dark:border-gray-800 sm:rounded-2xl sm:px-10 duration-300">
        <router-view />
      </div>
    </div>
  </div>
</template>
