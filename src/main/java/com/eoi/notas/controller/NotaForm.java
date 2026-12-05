package com.eoi.notas.controller;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Objeto de formulario con los datos que el navegador envía al registrar una nota.
 */
@Data
@NoArgsConstructor
public class NotaForm {

    /** Identificador del alumno seleccionado en la lista del formulario. */
    @NotNull(message = "Selecciona un alumno.")
    private Long alumnoId;

    /** Puntuación introducida por el usuario, dentro del rango de 0 a 10. */
    @NotNull(message = "Introduce una puntuación.")
    @DecimalMin(value = "0.0", message = "La puntuación debe estar entre 0 y 10.")
    @DecimalMax(value = "10.0", message = "La puntuación debe estar entre 0 y 10.")
    private Double puntuacion;
}
