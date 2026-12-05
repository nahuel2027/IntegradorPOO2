package edu.unam.talleres.controlador;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import edu.unam.talleres.dto.InscriptoOpcion;
import edu.unam.talleres.dto.TallerOpcion;
import edu.unam.talleres.servicio.ConsultaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ConsultaControllerTest {

    private ConsultaService consultas;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        consultas = mock(ConsultaService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ConsultaController(consultas)).build();
    }

    @Test
    void muestraLosInscriptosVigentes() throws Exception {
        when(consultas.talleres()).thenReturn(List.of(new TallerOpcion(1L, "Programación")));
        when(consultas.consulta(1L)).thenReturn(Optional.of(
                new ConsultaService.ConsultaResultado(
                        "Programación", List.of(new InscriptoOpcion("Ana Pérez", "12345678")))));

        mockMvc.perform(get("/talleres").param("tallerId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("formulario"));
    }

    @Test
    void muestraInformacionCuandoNoHayTallerSeleccionado() throws Exception {
        when(consultas.talleres()).thenReturn(List.of());

        mockMvc.perform(get("/talleres"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("formulario"));
    }
}
