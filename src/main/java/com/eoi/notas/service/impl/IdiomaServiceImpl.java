package com.eoi.notas.service.impl;

import com.eoi.notas.domain.Idioma;
import com.eoi.notas.repository.IdiomaRepository;
import com.eoi.notas.service.IdiomaService;
import org.springframework.stereotype.Service;

import java.util.List;

/** Agrupa las operaciones de negocio de la entidad Idioma. */
@Service
public class IdiomaServiceImpl implements IdiomaService {

    /** Repositorio utilizado para consultar y modificar idiomas. */
    private final IdiomaRepository idiomaRepository;

    /** Recibe por inyección el repositorio de idiomas. */
    public IdiomaServiceImpl(IdiomaRepository idiomaRepository) {
        this.idiomaRepository = idiomaRepository;
    }

    /** Busca un idioma por su identificador o lanza una excepción si no existe. */
    @Override
    public Idioma obtenerPorId(Long id) {
        return idiomaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el idioma con id " + id));
    }

    /** Devuelve todos los idiomas almacenados. */
    @Override
    public List<Idioma> obtenerTodos() {
        return idiomaRepository.findAll();
    }

    /** Guarda un idioma nuevo o actualiza el existente. */
    @Override
    public Idioma añadir(Idioma idioma) {
        return idiomaRepository.save(idioma);
    }

    /** Elimina el idioma que tiene el identificador indicado. */
    @Override
    public void borrarPorId(Long id) {
        idiomaRepository.deleteById(id);
    }
}
