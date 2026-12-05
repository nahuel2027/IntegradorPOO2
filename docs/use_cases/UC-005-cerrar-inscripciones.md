# Use Case: Cerrar inscripciones

## Overview

**Use Case ID:** UC-005
**Use Case Name:** Cerrar inscripciones
**Primary Actor:** Bedel
**Goal:** Impedir que un taller siga recibiendo inscripciones
**Trigger:** El bedel decide cerrar la recepción de inscripciones
**Status:** Approved
**Requirements:** [FR-005](../requirements.md)

## Main Success Scenario

1. El bedel abre la pantalla de consulta de talleres.
2. El sistema muestra un botón de cierre junto a cada taller.
3. El bedel confirma el cierre.
4. El sistema marca el taller como cerrado y deja de mostrarlo entre los talleres abiertos.

## Postconditions

- El taller conserva sus inscripciones vigentes.
- Ya no acepta nuevas inscripciones.

## Business Rules

### BR-001: Taller cerrado

Un taller cerrado no acepta nuevas inscripciones.
