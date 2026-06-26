# Roadmap de Desarrollo - MyMoney

## Hito 1: Core Foundation & Multi-Tenant Authentication [Completado]
- [x] Configuración inicial multimodular (Maven, Spring Boot 4.0.5, Java 25).
- [x] Base de datos PostgreSQL con Flyway Migrations (`V1__Initial_Schema.sql`, `V2__Update_User_Security_Fields.sql`).
- [x] Autenticación JWT y roles en Spring Security (`ROLE_USER`, `ROLE_ADMIN`).
- [x] Interfaz de Login y Registro responsiva en Vue 3 y Tailwind CSS v4.

## Hito 2: Gestión de Cuentas y Transacciones [Completado]
- [x] CRUD de cuentas bancarias (Checking, Savings, Investment) con balances en tiempo real.
- [x] CRUD de transacciones con soporte para paginación y filtros de fecha.
- [x] Búsqueda de transacciones con índice GIN de texto completo en PostgreSQL (`to_tsvector` en español).
- [x] Modal interactivo de transacción en el frontend para crear y editar.

## Hito 3: Taxonomía de Categorías y Reclasificación [Completado]
- [x] Estructura de categorías jerárquicas (Categorías Padre e Hijas/Subcategorías).
- [x] Refactorización de la taxonomía en 5 pilares (`👦 Nico`, `👤 Personal Tino`, `🏡 Conjunto`, `💰 Ingresos`, `🔄 Traspasos`) vía `V5__Refactor_Categories_Taxonomy.sql`.
- [x] CRUD de categorías personalizado (Mis Categorías vs Categorías del Sistema).
- [x] Borrado seguro de categorías con reasignación obligatoria de movimientos en caso de conflicto.

## Hito 4: Importación Masiva e Idempotencia [Completado]
- [x] Servicio de parseo de archivos Excel (`.xls`) para los bancos Santander e ING usando Apache POI.
- [x] Mecanismo de deduplicación mediante hashing SHA-256 (`original_hash`) para evitar duplicados en importaciones repetidas.
- [x] Selector de cuenta e interfaz de arrastrar/cargar archivos Excel en el Dashboard de Vue.

## Hito 5: Dashboard Visual y Analíticas [Completado]
- [x] Integración de Chart.js y Vue-Chartjs en el Dashboard.
- [x] Gráfico circular (Doughnut) de gastos agrupados por categoría padre o subcategoría.
- [x] Gráfico de barras (Bar) de flujo de caja anual (Ingresos vs Gastos por mes).
- [x] KPIs mensuales (Balance total, ingresos del periodo, gastos del periodo) excluyendo transferencias internas.
- [x] Filtro de visualización opcional de transferencias internas ("Ver Traspasos") con baja opacidad y estilo en cursiva.

## Hito 6: Gestión de Inversiones y Activos [Completado]
- [x] Tabla y esquema de base de datos para inversiones (`investments` en `V4__Add_Investment_Schema.sql`).
- [x] CRUD completo de inversiones en el backend y endpoints correspondientes (Crypto, Robo-advisor, Index Fund, Stock, etc.).
- [x] Métricas globales de inversión: Capital Invertido, Valor Actual y Rentabilidad (tanto en € como en %).
- [x] Operaciones de aportación de fondos (Add Funds), retirada de fondos (Withdraw Funds) y actualización del valor liquidativo (Update Value).
- [x] Interfaz de usuario dedicada "Mis Inversiones" con tarjetas informativas y modales.

## Hito 7: Informes Avanzados y Exportación [Pendiente / En Proceso]
- [ ] Integrar un servicio de exportación HTML/PDF interactivo basado en la lógica del script Python `generar_informe.py` en el backend.
- [ ] Generación automática de resúmenes de rendimiento mensual descargables.
- [ ] Establecimiento de presupuestos mensuales máximos por categoría y alertas de desviación visuales.
