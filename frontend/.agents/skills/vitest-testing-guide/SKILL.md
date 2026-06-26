---
name: vitest-testing-guide
description: Guía de Vitest para Frontend Componentizado.
---

# Vitest Testing Guide

Para la prueba unitaria de la lógica cliente en Vue:

## 1. Patrón Estandarizado de Vitest + Vue Test Utils
- Ejecuta todo usando Vitest, que se alinea perfectamente a Vite. Cero confs como Jest en TS.
- Cada componente de `components/**/*` principal que interactúe con usuario DOM debe contar con su `NombreDeComponent.spec.ts` o equivalente.
- Usa `mount()` y `shallowMount()` sabiamente en `describe(...)` limitando las props. No hagas testing a Vue mismo.
- Realiza `expect(wrapper.find('button').text()).toContain(...)`.

## 2. Abstraer Comportamientos Externos
- Burlarse (Mocks) siempre que llames un Servicio API como Axios usando `vi.mock('axios')`.
- No intentes llamar APIs Reales desde Vitest jamás. Usa Spy (SpyOn) o Stubbing en stores.

## 3. Pruebas Críticas
- Foco: Comprueba si "Cuando el input tiene valor 0 o la data es empty, muestra un skeleton loading o alerta Empty Data".
- Asegúrate de cubrir Emit handlers `@click` para que pasen `(payload)` a tu Emisor en Unit test.
