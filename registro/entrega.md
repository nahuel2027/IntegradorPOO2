# Registro de entrega

## Implementación

- Paso 1: reorganización por capas y ADR-005.
- Paso 2: red de pruebas unitarias, MockMvc, Playwright y ArchUnit.
- Paso 3: enum de estado, Optional, excepción de concurrencia y ADR-006/ADR-007.
- Paso 4: fecha límite de inscripción, Clock y migración V003.
- Paso 5: cerrar inscripciones y migración V004.

## Verificación

- Comando: `.\mvnw.cmd verify`
- Resultado: `BUILD SUCCESS`
- Pruebas unitarias/MockMvc: 22
- Pruebas IT: 6 (conflicto, UC-001, UC-002, UC-003, UC-004 y UC-005)

## Nota

El repositorio no incluía `ejecutar.sh` ni un mecanismo de exportación de sesión,
por lo que este archivo registra el resultado verificable disponible sin inventar artefactos.
