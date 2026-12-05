package edu.unam.talleres.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class InscripcionTest {

    @Test
    void creaInscripcionVigente() {
        LocalDate hoy = LocalDate.now();
        Taller taller = new Taller("Programación", hoy.plusDays(2), hoy.plusDays(1), 20, hoy);

        Inscripcion inscripcion = new Inscripcion(taller, "Ana Pérez", "12345678");

        assertEquals("Ana Pérez", inscripcion.getNombre());
        assertEquals("12345678", inscripcion.getDocumento());
    }

    @Test
    void rechazaDatosObligatorios() {
        LocalDate hoy = LocalDate.now();
        Taller taller = new Taller("Programación", hoy.plusDays(2), hoy.plusDays(1), 20, hoy);

        assertThrows(InscripcionException.class, () -> new Inscripcion(null, "Ana", "12345678"));
        assertThrows(InscripcionException.class, () -> new Inscripcion(taller, " ", "12345678"));
        assertThrows(InscripcionException.class, () -> new Inscripcion(taller, "Ana", " "));
    }

    @Test
    void soloCancelaUnaInscripcionVigente() {
        LocalDate hoy = LocalDate.now();
        Taller taller = new Taller("Programación", hoy.plusDays(2), hoy.plusDays(1), 20, hoy);
        Inscripcion inscripcion = new Inscripcion(taller, "Ana Pérez", "12345678");

        inscripcion.cancelar();

        assertThrows(InscripcionException.class, inscripcion::cancelar);
    }
}
