package edu.unam.talleres.controlador;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import edu.unam.talleres.modelo.TallerException;
import edu.unam.talleres.servicio.TallerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TallerControllerTest {

    @Mock
    private TallerService talleres;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new TallerController(talleres)).build();
    }

    @Test
    void daDeAltaUnTallerValido() throws Exception {
        mockMvc.perform(post("/talleres")
                        .param("nombre", "Programación")
                        .param("fecha", LocalDate.now().plusDays(1).format(
                                java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")))
                        .param("fechaLimite", LocalDate.now().format(
                                java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")))
                        .param("cupo", "20"))
                .andExpect(status().is3xxRedirection());

        verify(talleres).darDeAlta("Programación", LocalDate.now().plusDays(1),
                LocalDate.now(), 20);
    }

    @Test
    void muestraErrorCuandoFaltanDatosSinPerderElFormulario() throws Exception {
        mockMvc.perform(post("/talleres"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("formulario"));
    }

    @Test
    void conservaLosDatosCuandoElCupoEsInvalido() throws Exception {
        doThrow(new TallerException("El cupo debe ser un número entero mayor que cero y menor o igual a cien."))
                .when(talleres).darDeAlta("Robótica", LocalDate.now().plusDays(1),
                        LocalDate.now(), 101);

        mockMvc.perform(post("/talleres")
                        .param("nombre", "Robótica")
                        .param("fecha", LocalDate.now().plusDays(1).format(
                                java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")))
                        .param("fechaLimite", LocalDate.now().format(
                                java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")))
                        .param("cupo", "101"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("formulario"));

        verify(talleres).darDeAlta("Robótica", LocalDate.now().plusDays(1),
                LocalDate.now(), 101);
    }

    @Test
    void cierraInscripcionesDesdeElListado() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/talleres/1/cerrar"))
                .andExpect(status().is3xxRedirection());

        verify(talleres).cerrarInscripciones(1L);
    }
}
