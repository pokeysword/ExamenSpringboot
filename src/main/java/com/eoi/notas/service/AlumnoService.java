package com.eoi.notas.service;

import com.eoi.notas.domain.Alumno;

import java.util.List;

/** Define las operaciones disponibles para gestionar alumnos. */
public interface AlumnoService {

    /** Busca un alumno por su identificador o lanza una excepción si no existe. */
    Alumno obtenerPorId(Long id);

    /** Devuelve todos los alumnos almacenados. */
    List<Alumno> obtenerTodos();

    /** Guarda un alumno nuevo o actualiza el existente. */
    Alumno añadir(Alumno alumno);

    /** Elimina el alumno que tiene el identificador indicado. */
    void borrarPorId(Long id);
}
