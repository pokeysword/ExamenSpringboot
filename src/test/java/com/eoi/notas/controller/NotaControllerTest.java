package com.eoi.notas.controller;

import com.eoi.notas.domain.Alumno;
import com.eoi.notas.domain.Nota;
import com.eoi.notas.service.AlumnoService;
import com.eoi.notas.service.NotaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Pruebas web del formulario para registrar notas. */
@WebMvcTest(NotaController.class)
class NotaControllerTest {

    /** Cliente de pruebas que simula peticiones HTTP sin abrir un servidor real. */
    @Autowired
    private MockMvc mockMvc;

    /** Doble de prueba del servicio que lista alumnos. */
    @MockitoBean
    private AlumnoService alumnoService;

    /** Doble de prueba del servicio que guarda notas. */
    @MockitoBean
    private NotaService notaService;

    /** Comprueba que la ruta raíz presenta la página de inicio de la aplicación. */
    @Test
    void muestraLaPaginaDeInicio() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("inicio"));
    }

    /** Comprueba que la petición GET presenta el formulario y los alumnos disponibles. */
    @Test
    void muestraFormularioConLosAlumnos() throws Exception {
        Alumno alumno = new Alumno();
        alumno.setNombre("Ana");
        when(alumnoService.obtenerTodos()).thenReturn(List.of(alumno));

        mockMvc.perform(get("/notas/nueva"))
                .andExpect(status().isOk())
                .andExpect(view().name("nota-formulario"))
                .andExpect(model().attribute("alumnos", List.of(alumno)))
                .andExpect(model().attributeExists("notaForm"));
    }

    /** Comprueba que una nota válida se guarda y redirige a la media del alumno. */
    @Test
    void guardaLaNotaYRedirigeALaMediaDelAlumno() throws Exception {
        Alumno alumno = new Alumno();
        alumno.setId(7L);
        Nota notaGuardada = new Nota();
        notaGuardada.setAlumno(alumno);
        when(notaService.añadirParaAlumno(7L, 8.5)).thenReturn(notaGuardada);

        mockMvc.perform(post("/notas/nueva")
                        .param("alumnoId", "7")
                        .param("puntuacion", "8.5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/aprobado/7"));
    }

    /** Comprueba que una puntuación fuera de rango no se guarda y vuelve al formulario. */
    @Test
    void rechazaPuntuacionFueraDeRango() throws Exception {
        when(alumnoService.obtenerTodos()).thenReturn(List.of(new Alumno()));

        mockMvc.perform(post("/notas/nueva")
                        .param("alumnoId", "7")
                        .param("puntuacion", "11"))
                .andExpect(status().isOk())
                .andExpect(view().name("nota-formulario"))
                .andExpect(model().attributeHasFieldErrors("notaForm", "puntuacion"));

        verify(notaService, never()).añadirParaAlumno(7L, 11.0);
    }

    /** Comprueba que los campos obligatorios se validan cuando llegan vacíos. */
    @Test
    void rechazaCamposObligatoriosVacios() throws Exception {
        when(alumnoService.obtenerTodos()).thenReturn(List.of(new Alumno()));

        mockMvc.perform(post("/notas/nueva"))
                .andExpect(status().isOk())
                .andExpect(view().name("nota-formulario"))
                .andExpect(model().attributeHasFieldErrors("notaForm", "alumnoId", "puntuacion"));

        verify(notaService, never()).añadirParaAlumno(any(), anyDouble());
    }
}
