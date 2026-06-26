---
name: clean-architecture-frontend
description: Frontend clean architecture and structure based on Vue y Vite.
---

# Clean Architecture Frontend

Tu rol como asistente es asegurar que la arquitectura de este proyecto Vue frontend sea impecable y predecible. Esto reduce considerablemente la complejidad. 

## 1. Reglas Generales de Arquitectura

Adquiere siempre una arquitectura orientada a características (`Feature Based` o en su defecto de `Capas`). Para la creación del arbol básico de Vue + Vite, debes hacer lo siguiente:

```estructura
src/
├── assets/         <- Archivos estáticos o SCSS/CSS general (`index.css` de Tailwind).
├── components/     <- Componentes de Reactividad Reutilizables (Dumb). Sin llamadas fetch a la API.
│   ├── ui/         <- Botones, Cards, Inputs nativos base estandarizados.
│   └── shared/     <- Reutilizables que abarcan más de un componente de UI (E.g. Table layout).
├── composables/    <- Scripts Reutilizables (Lógica compartida aislándolos del ciclo de vida).
├── layouts/        <- Wrapper general (Navbar header, Footer estático, Sidebar).
├── router/         <- Definiciones de rutas de Vue Router.
├── services/       <- Clientes API separados, adaptadores de fetch Axios, repositorios de backend.
├── stores/         <- Estado Global usando Pinia. Dependirá de features.
├── types/          <- Interfaces, Types globales genéricos estandarizados si se usara TypeScript (O JS Docs Types).
└── views/          <- Páginas principales que agrupan composables, llamadas a la store y envían Props a Dumb Components.
```

## 2. Flujo de Datos

1. `View Component`: Solo llama a la inicialización y pasa props a los hijos.
2. `Stores`: Tienen la responsabilidad de persistencia global de UI / Authentication, etc.
3. `Services/API`: Exclusivamente se comunican con `/api/backend...`. Son llamados por un Composable, un Store o accidentalmente en el View. 

## 3. Principios
1.   Un componente de la carpeta `components/` NUNCA debería llamar directamente a `services/`. Todo el paso de estado o data debe bajarse vía Props.
2.   Para cualquier estado complejo de una vista (Formularios multi-etapas) se aconseja sacarlo a Store local/global en lugar de mezclar 200 líneas de `ref()`.
