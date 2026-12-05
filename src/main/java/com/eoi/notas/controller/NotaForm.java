package com.eoi.notas.controller;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Objeto de formulario con los datos que el navegador envía al registrar una nota.
 */
@Getter
@Setter
@NoArgsConstructor
public class NotaForm {

    /** Identificador del alumno seleccionado en la lista del formulario. */
    private Long alumnoId;

    /** Puntuación introducida por el usuario, dentro del rango de 0 a 10. */
    private Double puntuacion;
}
