package com.eoi.notas.service.impl;

import com.eoi.notas.domain.Nota;
import com.eoi.notas.exception.AlumnoNotFoundException;
import com.eoi.notas.repository.AlumnoRepository;
import com.eoi.notas.repository.NotaRepository;
import com.eoi.notas.service.NotaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Contiene las operaciones de negocio relacionadas con las notas.
 */
@Service
public class NotaServiceImpl implements NotaService {

    /** Repositorio utilizado para guardar y consultar notas. */
    private final NotaRepository notaRepository;

    /** Repositorio utilizado para comprobar y recuperar alumnos. */
    private final AlumnoRepository alumnoRepository;

    /** Inyecta los repositorios que necesita el servicio. */
    public NotaServiceImpl(NotaRepository notaRepository, AlumnoRepository alumnoRepository) {
        this.notaRepository = notaRepository;
        this.alumnoRepository = alumnoRepository;
    }

    /** Busca una nota por su identificador o indica que no existe. */
    @Override
    public Nota obtenerPorId(Long id) {
        return notaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado la nota con id " + id));
    }

    /** Devuelve todas las notas almacenadas. */
    @Override
    public List<Nota> obtenerTodos() {
        return notaRepository.findAll();
    }

    /** Persiste una nota y devuelve la entidad guardada. */
    @Override
    public Nota añadir(Nota nota) {
        return notaRepository.save(nota);
    }

    /** Elimina la nota que tiene el identificador indicado. */
    @Override
    public void borrarPorId(Long id) {
        notaRepository.deleteById(id);
    }

    /**
     * Crea una nota usando el idioma asociado al alumno y la guarda en el repositorio.
     *
     * @throws AlumnoNotFoundException si no existe el alumno solicitado
     * @throws IllegalStateException si el alumno todavía no tiene un idioma asignado
     */
    @Transactional
    @Override
    public Nota añadirParaAlumno(Long alumnoId, double puntuacion) {
        var alumno = alumnoRepository.findById(alumnoId)
                .orElseThrow(() -> new AlumnoNotFoundException(alumnoId));

        if (alumno.getIdioma() == null) {
            throw new IllegalStateException("El alumno seleccionado no tiene un idioma asignado.");
        }

        Nota nota = new Nota();
        nota.setAlumno(alumno);
        nota.setIdioma(alumno.getIdioma());
        nota.setPuntuacion(puntuacion);
        return notaRepository.save(nota);
    }

    /** Calcula la media aritmética de todas las notas del alumno indicado. */
    @Override
    public double obtenerNotaMediaAlumno(Long alumnoId) {
        if (!alumnoRepository.existsById(alumnoId)) {
            throw new AlumnoNotFoundException(alumnoId);
        }

        // average() no produce valor cuando no hay notas; en ese caso se devuelve 0.
        return notaRepository.findByAlumno_Id(alumnoId).stream()
                .mapToDouble(Nota::getPuntuacion)
                .average()
                .orElse(0.0);
    }
}
