<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { useRouter } from 'vue-router'

const email = ref('')
const password = ref('')
const authStore = useAuthStore()

const handleLogin = async () => {
  await authStore.login(email.value, password.value)
}
</script>

<template>
  <div>
    <form class="space-y-6 animate-in fade-in" @submit.prevent="handleLogin">
      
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
            autocomplete="current-password"
            required
            class="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-700 rounded-md shadow-sm placeholder-gray-400 dark:bg-gray-800 dark:text-white focus:outline-none focus:ring-primary-500 focus:border-primary-500 sm:text-sm"
          />
        </div>
      </div>

      <div class="flex items-center justify-between">
        <div class="flex items-center">
          <input
            id="remember-me"
            name="remember-me"
            type="checkbox"
            class="h-4 w-4 text-primary-500 focus:ring-primary-500 border-gray-300 dark:border-gray-700 dark:bg-gray-800 rounded"
          />
          <label for="remember-me" class="ml-2 block text-sm text-gray-900 dark:text-gray-300">
            Recordarme
          </label>
        </div>

        <div class="text-sm">
          <a href="#" class="font-medium text-primary-500 hover:text-primary-600 dark:hover:text-primary-400">
            ¿Olvidaste la clave?
          </a>
        </div>
      </div>

      <div>
        <button
          type="submit"
          :disabled="authStore.isLoading"
          class="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-primary-500 hover:bg-primary-600 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary-500 dark:focus:ring-offset-dark-bg transition-colors"
          :class="{'opacity-75 cursor-not-allowed': authStore.isLoading}"
        >
          <span v-if="authStore.isLoading">Iniciando sesión...</span>
          <span v-else>Iniciar sesión</span>
        </button>
      </div>

      <div class="mt-6 text-center text-sm">
        <span class="text-gray-600 dark:text-gray-400">¿No tienes cuenta?</span>
        <router-link to="/register" class="font-medium text-secondary-500 hover:text-secondary-600 ml-1">
          Regístrate ahora
        </router-link>
      </div>
    </form>
  </div>
</template>
