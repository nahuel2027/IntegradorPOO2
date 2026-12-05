package edu.unam.talleres.controlador;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import edu.unam.talleres.servicio.CancelacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CancelacionControllerTest {

    private CancelacionService cancelaciones;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        cancelaciones = mock(CancelacionService.class);
        org.mockito.Mockito.when(cancelaciones.vigentes()).thenReturn(List.of());
        mockMvc = MockMvcBuilders.standaloneSetup(new CancelacionController(cancelaciones)).build();
    }

    @Test
    void cancelaUnaInscripcionValida() throws Exception {
        mockMvc.perform(post("/inscripciones/cancelar").param("inscripcionId", "1"))
                .andExpect(status().is3xxRedirection());
        verify(cancelaciones).cancelar(1L);
    }

    @Test
    void muestraErrorSinPerderLaSeleccion() throws Exception {
        org.mockito.Mockito.doThrow(new edu.unam.talleres.modelo.InscripcionException(
                        "La inscripción ya no está vigente."))
                .when(cancelaciones).cancelar(1L);

        mockMvc.perform(post("/inscripciones/cancelar").param("inscripcionId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("formulario"));
    }
}
