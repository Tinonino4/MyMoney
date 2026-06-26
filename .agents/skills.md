# Agent Skills & Technical Standards (.agents/skills.md)

**Propósito:** Este archivo define las directrices técnicas obligatorias para la generación
de código, refactorización y arquitectura. El agente debe tratar este documento como su
fuente de verdad para estándares de ingeniería.

---

## 1. Estándares Senior para Backend

**Stack:** Java 21, Spring Boot 3.x, PostgreSQL.  
**Patrones:** Arquitectura Hexagonal (Ports & Adapters), Domain-Driven Design (DDD).

### 1.1 Arquitectura Hexagonal (Pureza del Core)
- El `domain/` package debe ser **agnóstico a frameworks**. Prohibido usar anotaciones
  de Spring (`@Service`, `@Repository`, `@Component`) dentro del dominio.
- Toda comunicación externa ocurre mediante `Ports` (interfaces Java puras) definidas
  en `domain/port/` e implementadas en `infrastructure/`.
- La flecha de dependencias siempre apunta hacia el dominio.

```java
// ✅ CORRECTO: Puerto definido en el dominio
package com.company.domain.port.out;
public interface UserRepository {
    Optional<User> findById(UserId id);
    User save(User user);
}

// ✅ CORRECTO: Adaptador en infraestructura implementa el puerto
package com.company.infrastructure.persistence;
@Repository
public class JpaUserRepository implements UserRepository { ... }

// ❌ PROHIBIDO: Importar JPA dentro del dominio
package com.company.domain.model;
import jakarta.persistence.Entity; // PROHIBIDO
```

### 1.2 Domain-Driven Design (DDD)
- **Aggregates:** Única unidad de consistencia. Las operaciones pasan por el Aggregate Root.
- **Value Objects:** Inmutables, igualdad por valor. Usar `record` en Java 21.
- **Entities:** Igualdad por identidad (`UserId`). Estado mutable controlado.
- Evitar el **Anemic Domain Model**: el comportamiento reside en las entidades, no en servicios.

```java
// ✅ Value Object con Java Record
public record UserId(UUID value) {
    public UserId { Objects.requireNonNull(value); }
    public static UserId generate() { return new UserId(UUID.randomUUID()); }
}

// ✅ Entity con comportamiento de dominio
public class User {
    private UserId id;
    private Email email;
    private UserStatus status;

    public void activate() {
        if (this.status == UserStatus.INACTIVE)
            throw new DomainException("Cannot activate an already inactive user.");
        this.status = UserStatus.ACTIVE;
    }
}
```

### 1.3 Java 21 Features
- **Virtual Threads:** Usar para operaciones de I/O bloqueantes (DB, HTTP externo).
  Configurar en Spring Boot: `spring.threads.virtual.enabled=true`.
- **Sealed Classes + Pattern Matching:** Para modelado de dominio exhaustivo y type-safe.
- **Records:** Para DTOs, Commands, Value Objects. Inmutabilidad por defecto.
- **StructuredConcurrency:** Para coordinar múltiples Virtual Threads con ciclo de vida acotado.

```java
// ✅ Sealed classes para resultados de dominio (evita Optional hell)
public sealed interface UserResult permits UserResult.Found, UserResult.NotFound {
    record Found(User user) implements UserResult {}
    record NotFound(UserId id) implements UserResult {}
}

// ✅ Pattern matching para procesarlo
switch (result) {
    case UserResult.Found(var user) -> response.ok(mapper.toDto(user));
    case UserResult.NotFound(var id) -> response.notFound(id.value());
}
```

### 1.4 Spring Boot 3.x Standards
- **REST:** Controllers en `infrastructure/web/`. Retornar siempre `ResponseEntity<T>`.
  Usar `RFC 7807 Problem Details` para errores (`ProblemDetail`).
- **Validation:** `@Valid` en Controllers con `@RequestBody`. Validaciones de negocio en Dominio.
- **Configuration:** Propiedades tipadas con `@ConfigurationProperties(prefix = "app")`.
- **Observability:** Métricas con Micrometer, trazas con Spring Boot Actuator + tracing.

```java
// ✅ Controller como Driving Adapter
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final CreateUserUseCase createUserUseCase; // Port, never the implementation

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        var userId = createUserUseCase.execute(new CreateUserCommand(request.email()));
        return ResponseEntity.created(URI.create("/api/users/" + userId.value())).build();
    }
}
```

---

## 2. Estándares Senior para Frontend Web

**Stack:** Vue 3 (Composition API), Vite, TypeScript (strict), Pinia.  
**Patrones:** Clean Frontend Architecture.

### 2.1 Estructura de Componentes
```
frontend/src/
├── assets/               # Recursos estáticos
├── components/           # Átomos y Moléculas reutilizables
│   ├── ui/               # Componentes de UI puros (sin lógica de negocio)
│   └── feature/          # Componentes de dominio específico
├── composables/          # Lógica reactiva reutilizable (use*.ts)
├── pages/                # Componentes de ruta (orquestadores)
├── router/               # Vue Router
├── services/             # Gateways de API (Axios instances)
├── stores/               # Pinia stores (*.store.ts)
└── types/                # Interfaces y tipos TypeScript
```

### 2.2 Vue 3 Composition API
- Uso mandatorio de `<script setup lang="ts">` en todos los componentes.
- Lógica reutilizable extraída a `composables/` con prefijo `use`.
- Los componentes deben ser "dumb" siempre que sea posible: reciben props, emiten eventos.

```vue
<!-- ✅ CORRECTO: Composition API con script setup -->
<script setup lang="ts">
import { useUserAccount } from '@/composables/useUserAccount'

const { users, isLoading, fetchUsers } = useUserAccount()
onMounted(fetchUsers)
</script>

<!-- ❌ PROHIBIDO: Options API para nuevos componentes -->
<script>
export default { data() { return {} } }
</script>
```

### 2.3 Pinia Stores
- Stores modulares, una por dominio funcional.
- Nombres: `use{Domain}Store` pattern.
- Nunca llamar directamente `fetch`/`axios` desde una store. Delegar a `services/`.

```typescript
// ✅ stores/user.store.ts
export const useUserStore = defineStore('user', () => {
    const users = ref<UserDto[]>([])
    const isLoading = ref(false)

    async function fetchAll() {
        isLoading.value = true
        try {
            users.value = await userService.getAll()
        } finally {
            isLoading.value = false
        }
    }

    return { users, isLoading, fetchAll }
})
```

### 2.4 TypeScript Strict Mode
- `tsconfig.json` con `strict: true`, `noImplicitAny: true`, `strictNullChecks: true`.
- Prohibido usar `any`. Usar `unknown` con type guards cuando el tipo es indeterminado.
- Todas las interfaces de DTO deben reflejar exactamente la respuesta del API Backend.

---

## 3. Protocolos de Testing (TDD)

**El agente NO puede marcar una tarea como completada sin tests en verde.**

### 3.1 Flujo TDD Obligatorio
```
1. Escribir test que falla (Red) 🔴
2. Ejecutar: make test → confirmar que falla
3. Implementar el código mínimo para pasar (Green) 🟢
4. Ejecutar: make test → confirmar que pasa
5. Refactorizar sin romper tests (Refactor) 🔵
6. Ejecutar: make test → confirmar estado verde
```

### 3.2 Backend (JUnit 5 + Testcontainers)
```java
// ✅ Test de dominio puro - SIN Spring
class UserTest {
    @Test
    void should_activate_user_when_pending() {
        // Arrange
        var user = User.createPending(UserId.generate(), new Email("test@test.com"));
        // Act
        user.activate();
        // Assert
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}

// ✅ Test de integración CON Testcontainers
@SpringBootTest
@Testcontainers
class UserRepositoryIT {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
    }

    @Test
    void should_persist_and_retrieve_user() { ... }
}
```

### 3.3 Frontend (Vitest + Testing Library)
```typescript
// ✅ Test de composable - puro y rápido
import { useUserAccount } from '@/composables/useUserAccount'

describe('useUserAccount', () => {
    it('should fetch users on mount', async () => {
        const { users, fetchUsers } = useUserAccount()
        await fetchUsers()
        expect(users.value).toHaveLength(3)
    })
})
```

### 3.4 Architecture Decision Records (ADRs)
Para cada decisión técnica relevante, el agente debe crear o actualizar un ADR en `/docs/adr/`.

Formato: `ADR-{NNN}-{descripcion-kebab-case}.md`  
Template: usar `/docs/adr/ADR-001-arquitectura-hexagonal.md` como referencia.

---

## 4. Directrices de Diseño 'Agent-First'

### 4.1 Modularidad Estricta
- **Archivos < 400 líneas.** Si un archivo supera este límite, es necesario refactorizar.
- **Single Responsibility:** Una clase, un composable, una razón para cambiar.
- Los agentes manejan mejor el contexto cuando la responsabilidad es única y bien delimitada.

### 4.2 Spec-Driven Development (SDD)
1. Definir la interfaz (Puerto/Contrato) primero.
2. Escribir el test de comportamiento.
3. Implementar el código.
El código es un subproducto de la especificación.

### 4.3 Feedback Observable
- Mensajes de error descriptivos y estructurados (máquina y humano legibles).
- Un error de TypeScript o Checkstyle es el mejor prompt correctivo para el agente.
- Usar `make lint` como primer paso antes de cualquier análisis de bug.

### 4.4 Contexto Dinámico por Dominio
Al iniciar una tarea, el agente debe leer en orden:
1. `.agents/agent.md` → Identidad y comportamiento.
2. `.agents/rules.md` → Restricciones.
3. `.agents/skills.md` → Estándares técnicos (este archivo).
4. `ADR` relevante en `/docs/adr/`.
5. Solo entonces: los archivos de código del módulo a modificar.
