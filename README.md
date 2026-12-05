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

## Decisiones de diseño

- **Builder en pruebas:** `TallerBuilder`, ubicado en `src/test/java`, centraliza los
  valores por defecto y la creación de talleres para las pruebas. Así, si cambia el
  constructor de `Taller`, el ajuste queda localizado en el builder en vez de obligar a
  modificar cada prueba. No se usa para crear objetos durante la ejecución de la aplicación.
- **Modelo de dominio rico:** las entidades protegen sus invariantes mediante métodos de
  negocio. Por ejemplo, `Inscripcion.cancelar()` comprueba que la inscripción siga vigente
  antes de cambiar su estado; esta decisión sigue [ADR-002](docs/adr/ADR-002.md).
- **Strategy:** no se incorporó para exportación porque el proyecto no ofrece varios
  formatos de exportación; el enunciado propone ese patrón solo si existen alternativas
  de formato.