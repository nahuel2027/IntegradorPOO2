package edu.unam.talleres.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TallerTest {

    @Test
    void creaTallerConDatosValidos() {
        LocalDate hoy = LocalDate.now();
        LocalDate fecha = hoy.plusDays(2);
        LocalDate limite = hoy.plusDays(1);

        Taller taller = new Taller("Programación", fecha, limite, 20, hoy);

        assertEquals("Programación", taller.getNombre());
        assertThrows(TallerException.class, () -> new Taller(" ", fecha, limite, 20, hoy));
    }

    @Test
    void rechazaNombreFechaYCupoFaltantes() {
        LocalDate hoy = LocalDate.now();
        LocalDate fecha = hoy.plusDays(2);
        LocalDate limite = hoy.plusDays(1);

        assertEquals("El nombre es obligatorio.",
                assertThrows(TallerException.class, () -> new Taller(" ", fecha, limite, 20, hoy)).getMessage());
        assertEquals("La fecha es obligatoria.",
                assertThrows(TallerException.class, () -> new Taller("Programación", null, limite, 20, hoy)).getMessage());
    }

    @Test
    void rechazaFechaNoPosteriorAHoy() {
        assertEquals("La fecha debe ser posterior a la fecha actual.",
                assertThrows(TallerException.class,
                        () -> new Taller("Programación", LocalDate.now(), LocalDate.now(), 20, LocalDate.now())).getMessage());
    }

    @Test
    void rechazaCupoFueraDelRango() {
        LocalDate hoy = LocalDate.now();
        LocalDate fecha = hoy.plusDays(2);
        LocalDate limite = hoy.plusDays(1);

        assertThrows(TallerException.class, () -> new Taller("Programación", fecha, limite, 0, hoy));
        assertThrows(TallerException.class, () -> new Taller("Programación", fecha, limite, 101, hoy));
    }

    @Test
    void tallerCerradoNoAceptaInscripciones() {
        LocalDate hoy = LocalDate.now();
        Taller taller = new Taller("Programación", hoy.plusDays(2),
                hoy.plusDays(1), 20, hoy);

        taller.cerrarInscripciones();

        assertThrows(edu.unam.talleres.modelo.InscripcionException.class,
                () -> taller.inscribir("Ana", "12345678", 0, false, hoy));
    }
}
