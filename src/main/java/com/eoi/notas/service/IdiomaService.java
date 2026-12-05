package com.eoi.notas.service;

import com.eoi.notas.domain.Idioma;

import java.util.List;

/** Define las operaciones disponibles para gestionar idiomas. */
public interface IdiomaService {

    /** Busca un idioma por su identificador o lanza una excepción si no existe. */
    Idioma obtenerPorId(Long id);

    /** Devuelve todos los idiomas almacenados. */
    List<Idioma> obtenerTodos();

    /** Guarda un idioma nuevo o actualiza el existente. */
    Idioma añadir(Idioma idioma);

    /** Elimina el idioma que tiene el identificador indicado. */
    void borrarPorId(Long id);
}
