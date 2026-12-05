package com.eoi.notas.service.impl;

import com.eoi.notas.domain.Alumno;
import com.eoi.notas.repository.AlumnoRepository;
import com.eoi.notas.service.AlumnoService;
import org.springframework.stereotype.Service;

import java.util.List;

/** Agrupa las operaciones de negocio de la entidad Alumno. */
@Service
public class AlumnoServiceImpl implements AlumnoService {

    /** Repositorio utilizado para consultar y modificar alumnos. */
    private final AlumnoRepository alumnoRepository;

    /** Recibe por inyección el repositorio de alumnos. */
    public AlumnoServiceImpl(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    /** Busca un alumno por su identificador o lanza una excepción si no existe. */
    @Override
    public Alumno obtenerPorId(Long id) {
        return alumnoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el alumno con id " + id));
    }

    /** Devuelve todos los alumnos almacenados. */
    @Override
    public List<Alumno> obtenerTodos() {
        return alumnoRepository.findAll();
    }

    /** Guarda un alumno nuevo o actualiza el existente. */
    @Override
    public Alumno añadir(Alumno alumno) {
        return alumnoRepository.save(alumno);
    }

    /** Elimina el alumno que tiene el identificador indicado. */
    @Override
    public void borrarPorId(Long id) {
        alumnoRepository.deleteById(id);
    }
}
