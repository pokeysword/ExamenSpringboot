package com.eoi.notas.controller;

import com.eoi.notas.domain.Nota;
import com.eoi.notas.exception.AlumnoNotFoundException;
import com.eoi.notas.service.AlumnoService;
import com.eoi.notas.service.NotaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controlador MVC que muestra el formulario para registrar notas de alumnos.
 */
@Controller
public class NotaController {

    /** Servicio que obtiene los alumnos que aparecen en la lista de selección. */
    private final AlumnoService alumnoService;

    /** Servicio que valida las relaciones y guarda la nota enviada. */
    private final NotaService notaService;

    /**
     * Recibe los servicios necesarios para listar alumnos y guardar notas.
     */
    public NotaController(AlumnoService alumnoService, NotaService notaService) {
        this.alumnoService = alumnoService;
        this.notaService = notaService;
    }

    /**
     * Prepara el formulario vacío y la lista de alumnos para la vista.
     */
    @GetMapping("/notas/nueva")
    public String mostrarFormulario(Model model) {
        model.addAttribute("notaForm", new NotaForm());
        cargarAlumnos(model);
        return "nota-formulario";
    }

    /**
     * Muestra enlaces de navegación hacia el formulario y los datos de ejemplo.
     */
    @GetMapping("/")
    public String mostrarInicio() {
        return "inicio";
    }

    /**
     * Valida la nota, la guarda para el alumno seleccionado y muestra su media.
     */
    @PostMapping("/notas/nueva")
    public String guardarNota(
            @ModelAttribute("notaForm") NotaForm notaForm,
            BindingResult bindingResult,
            Model model) {
        validarFormulario(notaForm, bindingResult);

        if (bindingResult.hasErrors()) {
            cargarAlumnos(model);
            return "nota-formulario";
        }

        try {
            Nota nota = notaService.añadirParaAlumno(
                    notaForm.getAlumnoId(),
                    notaForm.getPuntuacion()
            );
            return "redirect:/aprobado/" + nota.getAlumno().getId();
        } catch (AlumnoNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        } catch (IllegalStateException exception) {
            bindingResult.reject("nota.alumno.sinIdioma", exception.getMessage());
            cargarAlumnos(model);
            return "nota-formulario";
        }
    }

    /**
     * Añade al modelo los alumnos que pueden seleccionarse en el formulario.
     */
    private void cargarAlumnos(Model model) {
        model.addAttribute("alumnos", alumnoService.obtenerTodos());
    }

    /**
     * Comprueba que se haya elegido un alumno y que la puntuación esté entre 0 y 10.
     */
    private void validarFormulario(NotaForm notaForm, BindingResult bindingResult) {
        if (!bindingResult.hasFieldErrors("alumnoId") && notaForm.getAlumnoId() == null) {
            bindingResult.rejectValue("alumnoId", "alumno.required", "Selecciona un alumno.");
        }

        if (!bindingResult.hasFieldErrors("puntuacion")) {
            if (notaForm.getPuntuacion() == null) {
                bindingResult.rejectValue("puntuacion", "puntuacion.required", "Introduce una puntuación.");
            } else if (notaForm.getPuntuacion() < 0 || notaForm.getPuntuacion() > 10) {
                bindingResult.rejectValue(
                        "puntuacion",
                        "puntuacion.range",
                        "La puntuación debe estar entre 0 y 10."
                );
            }
        }
    }
}
