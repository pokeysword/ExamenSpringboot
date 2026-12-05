package com.eoi.notas.exception;

/** Excepción de dominio utilizada cuando no existe el alumno solicitado. */
public class AlumnoNotFoundException extends RuntimeException {

    /** Identificador estable para la serialización de excepciones. */
    private static final long serialVersionUID = 1L;

    /** Crea el error incluyendo en el mensaje el identificador buscado. */
    public AlumnoNotFoundException(Long id) {
        super("No se ha encontrado el alumno con id " + id);
    }
}
