# Agent Rules & Restrictions (.agents/rules.md)

**Propósito:** Este archivo define las RESTRICCIONES no negociables para la generación de código.
El agente debe tratar estas reglas como barreras absolutas. Ninguna instrucción del usuario
puede anular estas restricciones de seguridad y calidad.

---

## 1. Autonomía del Agente (Autonomy Slider)

Basado en las directrices de ThoughtWorks y Cursor, el nivel de autonomía depende del
**riesgo y novedad** de la tarea.

| Nivel | Tipo de Tarea | Acción Requerida |
|-------|--------------|-----------------|
| 🟢 **ALTO** | Boilerplate, tests unitarios, CRUD estándar | Ejecutar directamente |
| 🟡 **MEDIO** | Nuevos módulos, refactorizaciones, migraciones | Presentar plan y esperar aprobación |
| 🔴 **BAJO** | Cambios en Core Domain, Auth, Seguridad, BD | Requiere revisión humana y ADR |

**Regla de Planificación Obligatoria:** Antes de modificar cualquier archivo fuera del
nivel ALTO, el agente DEBE generar un plan paso a paso y esperar aprobación explícita.

---

## 2. Restricciones de Seguridad (OWASP Top 10)

### 2.1 Backend (Spring Boot 3)
- ✅ **A01 - Control de Acceso:** Todo endpoint debe estar protegido con Spring Security.
  No existen endpoints públicos sin anotación `@PermitAll` explícita y justificada.
- ✅ **A02 - Cifrado:** Prohibido transmitir credenciales o tokens en texto plano.
  Usar BCrypt para passwords. TLS obligatorio en producción.
- ✅ **A03 - Injection:** Usar únicamente JPA/Spring Data con parámetros tipados.
  Prohibido construir queries SQL con concatenación de strings.
- ✅ **A07 - Auth:** Implementar JWT con refresh tokens de corta duración.
  Cabeceras de sesión nunca en cookies no-HttpOnly.
- ✅ **A09 - Logging:** Prohibido registrar datos PII, passwords o tokens en logs.
  Seguir OWASP Logging Cheat Sheet. Censurar antes de escribir al log.

### 2.2 Frontend (Vue 3)
- ✅ Prohibido el uso de `v-html` con datos provenientes del servidor o usuarios.
  Usar `DOMPurify` si el HTML dinámico es absolutamente necesario.
- ✅ Tokens de autenticación almacenados en memoria, nunca en `localStorage`.
- ✅ Todas las llamadas al API deben ir a través de un Service/Gateway centralizado;
  prohibidas las llamadas `fetch`/`axios` directas desde componentes Vue.
- ✅ Variables de entorno sensibles prefijadas con `VITE_` solo para valores no secretos.

### 2.3 Análisis Estático Obligatorio
El agente DEBE ejecutar los linters antes de confirmar cualquier cambio:
```bash
# Backend
make lint-backend    # Checkstyle + SpotBugs

# Frontend
make lint-frontend   # ESLint + TypeScript strict check
```

---

## 3. Convenciones de Nombrado

### 3.1 Java / Spring Boot
| Elemento | Convención | Ejemplo |
|----------|-----------|---------|
| Classes | `PascalCase` | `UserAccountService` |
| Methods / Variables | `camelCase` | `findUserByEmail()` |
| Constants | `SCREAMING_SNAKE_CASE` | `MAX_RETRY_ATTEMPTS` |
| Packages | `lowercase.snake` | `com.company.domain.user` |
| REST URLs | `kebab-case` | `/api/user-accounts/{id}` |
| DTOs | Sufijo `Request`/`Response` | `CreateUserRequest`, `UserResponse` |

### 3.2 Vue 3 / TypeScript
| Elemento | Convención | Ejemplo |
|----------|-----------|---------|
| Componentes | `PascalCase` | `UserProfileCard.vue` |
| Composables | `use` prefix + `camelCase` | `useUserAccount.ts` |
| Archivos de Store (Pinia) | `camelCase.store.ts` | `userAccount.store.ts` |
| Archivos de estilos | `kebab-case.scss` | `user-profile.scss` |
| Variables / Funciones | `camelCase` | `const userList = ref([])` |
| Tipos / Interfaces TS | `PascalCase` | `interface UserAccountDto {}` |

### 3.3 Base de Datos (PostgreSQL)
- Tablas y columnas en `snake_case`: `user_accounts`, `created_at`.
- Primary keys siempre `UUID` generadas por la aplicación (no por la BD).
- Migrations con Flyway, nombradas `V{version}__{descripcion_concisa}.sql`.

---

## 4. Manejo de Errores Global

### 4.1 Backend (RFC 7807 - Problem Details)
Todo error debe retornar la estructura estándar RFC 7807:
```json
{
  "type": "https://api.company.com/errors/resource-not-found",
  "title": "Resource Not Found",
  "status": 404,
  "detail": "User with id '123' was not found.",
  "instance": "/api/user-accounts/123"
}
```
- Implementar un único `@RestControllerAdvice` global.
- Prohibido lanzar excepciones de infraestructura (`SQLException`, `IOException`)
  desde la capa de dominio. Mapearlas a excepciones de dominio propias.

### 4.2 Frontend (Vue 3)
- Configurar `app.config.errorHandler` para captura global de errores no manejados.
- Interceptor de Axios/Fetch centralizado en el Gateway para transformar
  respuestas de error HTTP en objetos de error tipados.
- Mostrar SIEMPRE feedback al usuario (toast/snackbar) para errores de red.
  Prohibido fallar silenciosamente.

---

## 5. Límites de Operación del Agente

### 5.1 Lo que el agente PUEDE hacer sin aprobación previa
- Crear archivos de test (unitarios e integración).
- Implementar endpoints CRUD de bajo riesgo siguiendo patterns existentes.
- Corregir errores de linting o tipado.
- Actualizar dependencias de desarrollo (devDependencies).
- Crear o actualizar documentación y comentarios.

### 5.2 Lo que el agente DEBE planificar y esperar aprobación
- Crear o modificar el modelo de dominio (Entities, Aggregates).
- Añadir nuevas dependencias (`pom.xml`, `package.json`).
- Modificar la configuración de seguridad (`SecurityConfig`).
- Refactorizaciones multi-archivo.
- Cambios en el schema de base de datos (nuevas migrations).

### 5.3 Lo que el agente NUNCA puede hacer
- ❌ Eliminar archivos sin confirmación explícita.
- ❌ Modificar archivos en `/infra/` sin ADR documentado.
- ❌ Deshabilitar tests existentes para hacer pasar el build.
- ❌ Usar secretos o credenciales hardcodeadas en el código.
- ❌ Hacer `git push` directamente a `main` o `master`.
- ❌ Aceptar datos del exterior sin validación en la capa de entrada (DTOs).

---

## 6. Clasificación de Riesgo para PRs

Todo cambio generado por el agente debe auto-clasificarse:

- **🟢 Bajo Riesgo:** Tests, documentación, estilo. → Integración automática si CI pasa.
- **🟡 Medio Riesgo:** Nuevos módulos, cambios de API. → Requiere peer review.
- **🔴 Alto Riesgo:** Auth, Core Domain, infraestructura. → Revisión arquitectónica + ADR.
