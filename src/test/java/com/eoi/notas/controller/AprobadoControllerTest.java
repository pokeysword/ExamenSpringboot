package com.eoi.notas.controller;

import com.eoi.notas.exception.AlumnoNotFoundException;
import com.eoi.notas.service.NotaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.hamcrest.Matchers.containsString;

/** Pruebas web que verifican la consulta de la media de un alumno. */
@WebMvcTest(AprobadoController.class)
class AprobadoControllerTest {

    /** Cliente HTTP simulado para ejecutar peticiones contra el controlador. */
    @Autowired
    private MockMvc mockMvc;

    /** Servicio de notas simulado para aislar las pruebas de la capa web. */
    @MockitoBean
    private NotaService notaService;

    /** Verifica que una petición válida muestra el identificador y la media calculada. */
    @Test
    void devuelveLaVistaConLaMediaYElIdDelAlumno() throws Exception {
        when(notaService.obtenerNotaMediaAlumno(7L)).thenReturn(8.5);

        mockMvc.perform(get("/aprobado/7"))
                .andExpect(status().isOk())
                .andExpect(view().name("aprobado"))
                .andExpect(model().attribute("alumnoId", 7L))
                .andExpect(model().attribute("notaMedia", 8.5))
                .andExpect(content().string(containsString("7")))
                .andExpect(content().string(containsString("8.5")));
    }

    /** Verifica que un alumno inexistente produce una respuesta HTTP 404. */
    @Test
    void devuelveNoEncontradoSiElAlumnoNoExiste() throws Exception {
        when(notaService.obtenerNotaMediaAlumno(7L)).thenThrow(new AlumnoNotFoundException(7L));

        mockMvc.perform(get("/aprobado/7"))
                .andExpect(status().isNotFound());
    }
}
