package com.eoi.notas.service;

import com.eoi.notas.domain.Nota;

import java.util.List;

/** Define las operaciones disponibles para gestionar notas y medias de alumnos. */
public interface NotaService {

    /** Busca una nota por su identificador o indica que no existe. */
    Nota obtenerPorId(Long id);

    /** Devuelve todas las notas almacenadas. */
    List<Nota> obtenerTodos();

    /** Persiste una nota y devuelve la entidad guardada. */
    Nota añadir(Nota nota);

    /** Elimina la nota que tiene el identificador indicado. */
    void borrarPorId(Long id);

    /** Crea y guarda una nota en el idioma asignado al alumno. */
    Nota añadirParaAlumno(Long alumnoId, double puntuacion);

    /** Calcula la media aritmética de todas las notas del alumno indicado. */
    double obtenerNotaMediaAlumno(Long alumnoId);
}
