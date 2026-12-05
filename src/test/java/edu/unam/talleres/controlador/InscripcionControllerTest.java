package edu.unam.talleres.controlador;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import edu.unam.talleres.dto.FormularioInscripcion;
import edu.unam.talleres.dto.TallerOpcion;
import edu.unam.talleres.servicio.InscripcionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InscripcionControllerTest {

    private InscripcionService inscripciones;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        inscripciones = mock(InscripcionService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new InscripcionController(inscripciones)).build();
    }

    @Test
    void inscribeConDatosValidos() throws Exception {
        org.mockito.Mockito.when(inscripciones.talleresAbiertos())
                .thenReturn(List.of(new TallerOpcion(1L, "Programación")));

        mockMvc.perform(post("/inscripciones")
                        .param("tallerId", "1")
                        .param("nombre", "Ana Pérez")
                        .param("documento", "12345678"))
                .andExpect(status().is3xxRedirection());

        verify(inscripciones).inscribir(1L, "Ana Pérez", "12345678");
    }

    @Test
    void muestraErrorSinPerderDatos() throws Exception {
        org.mockito.Mockito.doThrow(new edu.unam.talleres.modelo.InscripcionException(
                        "El taller ya no tiene lugar."))
                .when(inscripciones).inscribir(1L, "Ana Pérez", "12345678");
        org.mockito.Mockito.when(inscripciones.talleresAbiertos())
                .thenReturn(List.of(new TallerOpcion(1L, "Programación")));

        mockMvc.perform(post("/inscripciones")
                        .param("tallerId", "1")
                        .param("nombre", "Ana Pérez")
                        .param("documento", "12345678"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("formulario"));
    }
}
