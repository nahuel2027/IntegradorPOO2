package edu.unam.talleres.modelo;

import java.time.LocalDate;

import edu.unam.talleres.modelo.Inscripcion;
import edu.unam.talleres.modelo.InscripcionException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Version;

@Entity
public class Taller {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "taller_seq")
    @SequenceGenerator(name = "taller_seq", sequenceName = "taller_seq", allocationSize = 1)
    private Long id;

    @Column(length = 100, nullable = false)
    private String nombre;

    private LocalDate fecha;

    @Column(nullable = false)
    private LocalDate fechaLimiteInscripcion;

    private int cupo;

    @Column(nullable = false)
    private boolean inscripcionesCerradas;

    @Version
    private long version;

    protected Taller() {
    }

    // UC-001 BR-003: el taller nace abierto; no existe otro estado.
    public Taller(String nombre, LocalDate fecha, LocalDate fechaLimiteInscripcion, int cupo, LocalDate hoy) {
        // UC-001 BR-001: el nombre, la fecha y el cupo son obligatorios.
        if (nombre == null || nombre.isBlank()) {
            throw new TallerException("El nombre es obligatorio.");
        }
        if (fecha == null) {
            throw new TallerException("La fecha es obligatoria.");
        }
        if (fechaLimiteInscripcion == null) {
            throw new TallerException("La fecha límite de inscripción es obligatoria.");
        }
        if (!fecha.isAfter(hoy)) {
            throw new TallerException("La fecha debe ser posterior a la fecha actual.");
        }
        if (!hoy.isBefore(fechaLimiteInscripcion)
                || fechaLimiteInscripcion.isAfter(fecha)) {
            throw new TallerException(
                    "La fecha límite debe ser posterior a hoy y no posterior a la fecha del taller.");
        }
        // UC-001 BR-002: el cupo es un entero mayor que cero y menor o igual a cien.
        if (cupo < 1 || cupo > 100) {
            throw new TallerException("El cupo debe ser un número entero mayor que cero y menor o igual a cien.");
        }
        this.nombre = nombre.strip();
        this.fecha = fecha;
        this.fechaLimiteInscripcion = fechaLimiteInscripcion;
        this.cupo = cupo;
        this.inscripcionesCerradas = false;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean inscripcionAbierta(LocalDate hoy) {
        return !inscripcionesCerradas && !hoy.isAfter(fechaLimiteInscripcion);
    }

    public void cerrarInscripciones() {
        this.inscripcionesCerradas = true;
    }

    public Inscripcion inscribir(String nombre, String documento, long vigentes,
            boolean duplicado, LocalDate hoy) {
        if (inscripcionesCerradas) {
            throw new InscripcionException("Las inscripciones del taller están cerradas.");
        }
        // UC-002 BR-005: solo se inscribe hasta la fecha límite inclusive.
        if (!inscripcionAbierta(hoy)) {
            throw new InscripcionException("El plazo de inscripción venció.");
        }
        // UC-002 BR-002: no se inscribe si las inscripciones vigentes ya cubren el cupo.
        if (vigentes >= this.cupo) {
            throw new InscripcionException("El taller ya no tiene lugar.");
        }
        // UC-002 BR-003: la misma persona no queda dos veces vigente en el mismo taller.
        if (duplicado) {
            throw new InscripcionException("La persona ya está inscripta en el taller.");
        }
        return new Inscripcion(this, nombre, documento);
    }
}
