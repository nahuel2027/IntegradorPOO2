# Talleres

Aplicación web Spring Boot para que el bedel dé de alta talleres, inscriba participantes,
cancele inscripciones, consulte inscriptos y cierre inscripciones.

## Requisitos

- Java 21
- Maven Wrapper incluido

## Ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

## Probar

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

`verify` ejecuta las pruebas unitarias, MockMvc, ArchUnit y Playwright.

## Extensión implementada

Cerrar inscripciones: desde la pantalla de consulta se puede cerrar la recepción de
participantes de un taller mediante el botón correspondiente. Las inscripciones vigentes
existentes se conservan y el taller deja de aparecer como abierto.