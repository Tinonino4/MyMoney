---
name: tailwind-design-system
description: Rules and guidelines for creating robust, maintainable UIs with Tailwind CSS in Vue.
---

# Tailwind Design System

Siempre que escribas HTML (en `<template>` de Vue) y definas clases de Tailwind CSS, debes adherirte a las siguientes normas para garantizar la máxima estandarización y evitar archivos spaghetti de utilidades interminables.

## 1. Patrones de Clases
- Agrupa visualmente tus clases CSS de Taildwind. Una propuesta sólida en Vue es:
  `layout/display -> posicionamiento -> spacing (margin/padding) -> typography -> colors -> effects -> interaction (hover/focus/active) -> responsiveness`.
  Por ejemplo: `class="flex items-center justify-between p-4 bg-white text-gray-800 shadow-sm hover:bg-gray-50 md:flex-row flex-col"`.

## 2. Personalización Específica (Configuración)
- Las configuraciones de Colores Primarios (`primary`, `secondary`, `accent`), Fuentes bases (`Inter`, `Roboto`, `Open Sans`), bordes redondeados globales y tamaños (padding base) DEBEN extraerse de la configuración nativa editando `tailwind.config.js` explícitamente y **no usar el valor absoluto** directo (`w-[124px]`).
- Crea las familias de color de tal forma que puedas llamar a `text-primary-600` o `bg-secondary-50`.

## 3. Directriz Anti-Replicación (DRY en Tailwind)
- Abusar de `@apply` está desaconsejado en archivos CSS modernos debido al aumento de peso y rotura de pseudo-selectores (`hover:`, `focus:`).
- ENCAMBIO, aplica la reutilización a través de **componentes de Vue Dumb**: Define `<ButtonPrimary>`, `<CardContainer>`, `<FormInput>`, `<Badge>` en Vue, en los que dentro pongas las decenas de utilitarios Tailwind.

## 4. UI Consistente Visual (Efecto "Wow factor")
- Tu diseño DEBE parecer *Premium*.
- Inclina tus generadores a usar Glassmorphism moderno (`backdrop-blur-md bg-white/30 backdrop-saturate-150`).
- Agrega transiciones sutiles (`transition-all duration-300 ease-in-out hover:scale-105 hover:shadow-lg`) al interactuar con cualquier elemento clickable.
- Usa Sombras múltiples, DarkMode predeterminado vía clases si se precisa, Text gradients sutiles en Headers importantes.
