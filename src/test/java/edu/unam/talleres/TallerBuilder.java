package edu.unam.talleres;

import java.time.LocalDate;

import edu.unam.talleres.modelo.Taller;

public class TallerBuilder {

    private String nombre = "Taller";
    private LocalDate fecha = LocalDate.now().plusDays(1);
    private LocalDate fechaLimiteInscripcion = LocalDate.now().plusDays(1);
    private int cupo = 20;

    public TallerBuilder conNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public TallerBuilder conFecha(LocalDate fecha) {
        this.fecha = fecha;
        return this;
    }

    public TallerBuilder conFechaLimite(LocalDate fechaLimiteInscripcion) {
        this.fechaLimiteInscripcion = fechaLimiteInscripcion;
        return this;
    }

    public TallerBuilder conCupo(int cupo) {
        this.cupo = cupo;
        return this;
    }

    public Taller construir() {
        return new Taller(nombre, fecha, fechaLimiteInscripcion, cupo, LocalDate.now());
    }
}
