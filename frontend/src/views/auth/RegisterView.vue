<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../../stores/auth'

const email = ref('')
const password = ref('')
const authStore = useAuthStore()

const handleRegister = async () => {
  await authStore.register(email.value, password.value)
}
</script>

<template>
  <div>
    <form class="space-y-6 animate-in fade-in" @submit.prevent="handleRegister">
      
      <!-- Mensaje Error -->
      <div v-if="authStore.error" class="p-3 rounded-md bg-red-100 text-red-900 dark:bg-red-900/40 dark:text-red-400 text-sm">
        {{ authStore.error }}
      </div>

      <div>
        <label for="email" class="block text-sm font-medium text-gray-700 dark:text-gray-300">
          Dirección de email
        </label>
        <div class="mt-1">
          <input
            id="email"
            v-model="email"
            name="email"
            type="email"
            autocomplete="email"
            required
            class="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-700 rounded-md shadow-sm placeholder-gray-400 dark:bg-gray-800 dark:text-white focus:outline-none focus:ring-primary-500 focus:border-primary-500 sm:text-sm"
          />
        </div>
      </div>

      <div>
        <label for="password" class="block text-sm font-medium text-gray-700 dark:text-gray-300">
          Contraseña
        </label>
        <div class="mt-1">
          <input
            id="password"
            v-model="password"
            name="password"
            type="password"
            autocomplete="new-password"
            required
            class="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-700 rounded-md shadow-sm placeholder-gray-400 dark:bg-gray-800 dark:text-white focus:outline-none focus:ring-primary-500 focus:border-primary-500 sm:text-sm"
          />
        </div>
      </div>

      <div>
        <button
          type="submit"
          :disabled="authStore.isLoading"
          class="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-secondary-500 hover:bg-secondary-600 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-secondary-500 dark:focus:ring-offset-dark-bg transition-colors"
          :class="{'opacity-75 cursor-not-allowed': authStore.isLoading}"
        >
          <span v-if="authStore.isLoading">Creando cuenta...</span>
          <span v-else>Crear cuenta</span>
        </button>
      </div>

      <div class="mt-6 text-center text-sm">
        <span class="text-gray-600 dark:text-gray-400">¿Ya tienes cuenta?</span>
        <router-link to="/login" class="font-medium text-primary-500 hover:text-primary-600 ml-1">
          Inicia sesión
        </router-link>
      </div>
    </form>
  </div>
</template>
