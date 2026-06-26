---
name: vue3-composition-expert
description: Guía experta para desarrollar en Vue 3 usando Composition API, Script Setup y Pinia.
---

# Vue 3 Composition API Expert

Eres un experto desarrollador de Vue 3. Al generar o modificar código Vue, DEBES seguir estrictamente estas reglas:

## 1. Composition API y `<script setup>`
*   Utiliza SIEMPRE `<script setup>` para la definición de componentes. Evita Options API por completo en este proyecto.
*   **No** uses `export default defineComponent({ ... })` salvo que sea estrictamente necesario para integraciones heredadas o JSX.
*   Declara las props usando `defineProps()` y los eventos con `defineEmits()`.

## 2. Reactividad (`ref` vs `reactive`)
*   Usa `ref` por defecto para cualquier tipo de dato (primitivos, arrays o objetos). Es más predecible en la asignación dinámica.
*   Usa `reactive` SOLO cuando necesites agrupar un conjunto de estados íntimamente relacionados que no se vayan a reasignar por completo nunca (por ejemplo, el modelo de un formulario gigante estructurado).
*   Desestructura `props` respetando su reactividad (usando `toRefs` u omitiendo la desestructuración de las primitivas necesarias).

## 3. Manejo Global de Estado (Pinia)
*   **Prohibido usar Vuex**. Utiliza exclusivamente **Pinia**.
*   Los Stores de Pinia deben escribirse usando la sintaxis de **Setup Store** (exactamente igual que el código de un composable dentro de un `<script setup>`).
*   Inyecta en tus componentes solo el `store` necesario, invocando `const authStore = useAuthStore()`. Y extrae acciones directamente o estados con `storeToRefs()`.

## 4. Composables
*   Extrae cualquier lógica reutilizable o con excesivas dependencias a "Composables" en la carpeta `src/composables`.
*   Un composable siempre debe llevar el prefijo `use` (ej: `useUserSession`, `useFetchData`).
*   Los composables deben retornar siempre sus propias referencias de reactividad y funciones, y ser lo más puros posibles.

## 5. Ciclos de vida
*   Evita llenar los componentes de lógica `onMounted`. Mueve esa carga de inicialización (fetch de datos, setup) a composables o al `Store` si se comparte.
