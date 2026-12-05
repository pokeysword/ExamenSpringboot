package com.eoi.notas.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba el formulario y el guardado real de notas con Spring, JPA y H2. */
@SpringBootTest
@AutoConfigureMockMvc
class NotaFormularioIntegrationTest {

    /** Cliente HTTP integrado con el contexto real de Spring para probar las rutas MVC. */
    @Autowired
    private MockMvc mockMvc;

    /** Comprueba que se muestran datos iniciales y que una nota nueva actualiza la media. */
    @Test
    void muestraAlumnosGuardaNotaYActualizaLaMedia() throws Exception {
        // Comprueba que la página principal y el formulario se renderizan con los datos iniciales.
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Registrar una nota")));
        mockMvc.perform(get("/notas/nueva"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ana López")));

        // Envía una puntuación válida para Ana y comprueba la redirección a su media.
        mockMvc.perform(post("/notas/nueva")
                        .param("alumnoId", "1")
                        .param("puntuacion", "6.5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/aprobado/1"));

        // Comprueba que la media incluye las dos notas iniciales y la nueva puntuación.
        mockMvc.perform(get("/aprobado/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("7.833333333333333")));
    }
}
