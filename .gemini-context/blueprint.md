# Blueprint: MyMoney

## Stack Tecnológico Mandatorio
- **Backend**: Java 25, Spring Boot 4.0.5, Spring Security, Flyway, Hibernate / JPA, PostgreSQL (local/producción).
  - **Soporte Loom / Virtual Threads**: Habilitado nativamente en `application.yml` para alta concurrencia en cargas masivas de datos.
  - **Lombok**: Permitido y utilizado para reducir boilerplate en entidades, DTOs y constructores (`@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor`).
  - **Apache POI**: Versión 5.3.0, utilizado para el parseo de ficheros bancarios de exportación de Santander e ING.
- **Frontend**: Vue 3 (Composition API con `<script setup>`), Vite 8.x, Pinia 3.x, Tailwind CSS v4 (integración mediante `@tailwindcss/vite` y configuración CSS-first), Axios.
  - **Gráficos**: Chart.js 4.x y Vue-chartjs 5.x para la visualización de analíticas financieras.
  - **Iconos**: Lucide Vue Next.
- **Observability**: Spring Boot Actuator, Prometheus (Micrometer registry), OpenTelemetry (OTLP para tracing hacia `http://localhost:4318/v1/traces`), AOP/AspectJ para `@Observed` y `@Timed`.
- **Herramientas de Test**: Testcontainers (PostgreSQL para pruebas de integración), JUnit 5, Spring Security Test.

## Reglas de Arquitectura (Backend - Arquitectura Hexagonal Pragmática)
- **Estructura de Paquetes**: Basada en Clean Architecture / Puertos y Adaptadores:
  - `com.mymoney.domain.model`: Modelos de negocio puros (User, Account, Category, Transaction, Investment, Role) con encapsulamiento. Por pragmatismo y agilidad, los modelos de dominio están anotados con directivas JPA (`@Entity`, `@Table`), pero la lógica de negocio y validación reside en ellos.
  - `com.mymoney.domain.port.in`: Interfaces que definen los casos de uso de la aplicación (ej. `ManageTransactionUseCase`, `ImportTransactionsUseCase`).
  - `com.mymoney.domain.port.out`: Puertos de salida que definen las interfaces de repositorios y servicios de infraestructura (ej. `TransactionRepository`, `ExcelParser`).
  - `com.mymoney.domain.service`: Servicios de aplicación que implementan la lógica del caso de uso coordinando entidades y puertos de salida.
  - `com.mymoney.infrastructure`: Adaptadores concretos que acoplan la aplicación a frameworks externos:
    - `web.controller` y `web.dto`: Controladores REST y sus objetos de transferencia de datos.
    - `persistence`: Repositorios JPA de Spring Data y adaptadores de persistencia que implementan los puertos de salida.
    - `security`: Filtros JWT, configuraciones de seguridad e inyección del contexto del usuario.
    - `config`: Configuraciones generales de Spring Boot.

## Reglas del Frontend (Vue 3 + Tailwind CSS v4)
- **Reactividad**: Comportamiento reactivo estructurado mediante Composition API y bloques `<script setup>`.
- **Estructura Limpia**: Componentes modulares y reutilizables en `src/components` (ej. `TransactionModal.vue`, `CategoryModal.vue`, `InvestmentModal.vue`) y vistas de página en `src/views`.
- **Manejo de Estado**: Centralizado con Pinia en `src/stores`:
    - `auth.js`: Gestión del ciclo de vida del JWT, login, registro y persistencia local del token.
    - `finance.js`: Almacenamiento y sincronización de cuentas, categorías, transacciones e inversiones con llamadas centralizadas a los servicios del backend.
- **Enrutamiento**: Manejo de rutas con `vue-router`, implementando Guards de navegación para restringir el acceso a rutas protegidas (`meta: { requiresAuth: true }`) y redirigir a usuarios autenticados fuera de las pantallas de acceso (`meta: { guestOnly: true }`).

## Modelo de Datos y Aislamiento Multi-tenant
- **Multi-Tenant estricto**: Cada recurso en la base de datos pertenece a un `user_id`. En el backend, las APIs inyectan el ID del usuario directamente desde el contexto JWT autenticado (`JwtUserPrincipal`), nunca desde parámetros de URL editables, previniendo fallos de autorización IDOR.
- **Esquema Clave de Base de Datos**:
  - `users`: Gestiona el usuario autenticado con campos de seguridad de Spring Security (`enabled`, `account_non_expired`, `role`).
  - `accounts`: Cuentas financieras con balances dinámicos vinculadas a un usuario (ej. Cuentas checking/ahorro/inversión).
  - `categories`: Taxonomía jerárquica con soporte de clave foránea autoreferenciada (`parent_id`). Las categorías globales tienen `user_id = NULL`.
  - `transactions`: Movimientos financieros. Cada transacción pertenece a un usuario, una cuenta y una categoría.
    - Contiene un campo `original_hash` único para evitar la inserción de movimientos duplicados al re-importar extractos bancarios.
    - Cuenta con un índice GIN sobre un vector de búsqueda de texto en español (`textsearchable_index_col`) para búsquedas full-text de movimientos de forma ultrarrápida.
  - `investments`: Carteras de inversión activas. Registra el capital invertido (`invested_amount`) y el valor de mercado actual (`current_value`) para calcular la rentabilidad real.

## Lógicas Especiales de Negocio
- **Deduplicación de Importaciones**: Las transacciones importadas de archivos Excel se hashean (SHA-256) en base a su fecha, importe y descripción. Si el hash resultante ya existe en la columna `original_hash`, el sistema ignora la transacción de forma segura.
- **Borrado Seguro de Categorías**: Para borrar una categoría que tiene movimientos asociados, el backend exige que se proporcione una categoría de destino en el parámetro `reassignTo` de la petición. De este modo, los movimientos asociados se reclasifican automáticamente en lote antes de eliminar físicamente la categoría, previniendo inconsistencias o movimientos huérfanos.
