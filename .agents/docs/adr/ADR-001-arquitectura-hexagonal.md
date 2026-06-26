# ADR-001: Migración a Arquitectura Hexagonal (Ports & Adapters)

## Estado
Propuesto

## Contexto
El backend de MyMoney actualmente usa una arquitectura en capas tradicional (controller → service → repository), donde las entidades JPA están mezcladas con la lógica de dominio. Esto crea un acoplamiento fuerte con el framework y dificulta el testing y la evolución del modelo.

## Decisión
Migrar a Arquitectura Hexagonal siguiendo el mismo patrón que el proyecto `example/backend`, con tres capas bien diferenciadas: `domain`, `application`, `infrastructure`.

## Consecuencias
- Mayor testabilidad del dominio (sin Spring en los tests unitarios)
- Separación clara entre lógica de negocio e infraestructura
- Mayor coste inicial de migración (~2-3 semanas de trabajo)
