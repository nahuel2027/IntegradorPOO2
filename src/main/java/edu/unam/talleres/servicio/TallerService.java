package edu.unam.talleres.servicio;

import java.time.LocalDate;
import java.time.Clock;

import edu.unam.talleres.modelo.Taller;
import edu.unam.talleres.modelo.TallerException;
import edu.unam.talleres.repositorio.TallerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TallerService {

    private final TallerRepository talleres;
    private final Clock clock;

    public TallerService(TallerRepository talleres, Clock clock) {
        this.talleres = talleres;
        this.clock = clock;
    }

    @Transactional
    public void darDeAlta(String nombre, LocalDate fecha, LocalDate fechaLimiteInscripcion, int cupo) {
        talleres.save(new Taller(nombre, fecha, fechaLimiteInscripcion, cupo,
                LocalDate.now(clock)));
    }

    @Transactional
    public void cerrarInscripciones(Long tallerId) {
        Taller taller = talleres.findById(tallerId)
                .orElseThrow(() -> new TallerException("El taller elegido no es válido."));
        taller.cerrarInscripciones();
        talleres.save(taller);
    }
}
