package edu.unam.talleres.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "inscripcion_seq")
    @SequenceGenerator(name = "inscripcion_seq", sequenceName = "inscripcion_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @Column(length = 100, nullable = false)
    private String nombre;

    @Column(length = 9, nullable = false)
    private String documento;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private EstadoInscripcion estado;

    protected Inscripcion() {
    }

    public Inscripcion(Taller taller, String nombre, String documento) {
        
        if (taller == null) {
            throw new InscripcionException("El taller es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new InscripcionException("El nombre es obligatorio.");
        }
        if (documento == null || documento.isBlank()) {
            throw new InscripcionException("El documento es obligatorio.");
        }
        this.taller = taller;
        this.nombre = nombre.strip();
        this.documento = documento.strip();
        
        this.estado = EstadoInscripcion.VIGENTE;
    }

    public Long getId() {
        return id;
    }

    public Taller getTaller() {
        return taller;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public void cancelar() {
        
        if (EstadoInscripcion.VIGENTE != this.estado) {
            throw new InscripcionException("La inscripción ya no está vigente.");
        }
      
        this.estado = EstadoInscripcion.CANCELADA;
    }
}
