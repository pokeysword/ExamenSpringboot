package com.eoi.notas.controller;

import com.eoi.notas.exception.AlumnoNotFoundException;
import com.eoi.notas.service.NotaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/** Controlador MVC que muestra la nota media de un alumno. */
@Controller
public class AprobadoController {

    /** Servicio que calcula la media de las notas del alumno. */
    private final NotaService notaService;

    /** Recibe por inyección el servicio de notas. */
    public AprobadoController(NotaService notaService) {
        this.notaService = notaService;
    }

    /** Resuelve la media del alumno y devuelve una respuesta HTTP no encontrado si falta. */
    @GetMapping("/aprobado/{id}")
    public String obtenerNotaMedia(@PathVariable Long id, Model model) {
        try {
            // Introduce los valores que la plantilla Thymeleaf presentará al usuario.
            double media = notaService.obtenerNotaMediaAlumno(id);
            model.addAttribute("alumnoId", id);
            model.addAttribute("notaMedia", media);
            return "aprobado";
        } catch (AlumnoNotFoundException exception) {
            // Traduce la excepción de dominio a un estado HTTP 404.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }
    }
}
