package com.eoi.notas.repository;

import com.eoi.notas.domain.Alumno;
import com.eoi.notas.domain.Idioma;
import com.eoi.notas.domain.Nota;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Prueba la persistencia de relaciones entre alumnos, idiomas y notas en H2. */
@DataJpaTest
class NotaRepositoryTest {

    /** Repositorio real de alumnos proporcionado por la configuración de prueba. */
    @Autowired
    private AlumnoRepository alumnoRepository;

    /** Repositorio real de idiomas proporcionado por la configuración de prueba. */
    @Autowired
    private IdiomaRepository idiomaRepository;

    /** Repositorio real de notas proporcionado por la configuración de prueba. */
    @Autowired
    private NotaRepository notaRepository;

    /** Comprueba que varios alumnos pueden compartir idioma y tener notas independientes. */
    @Test
    void persisteVariosAlumnosEnUnIdiomaYBuscaNotasPorAlumno() {
        // Crea y persiste el idioma que compartirán los alumnos.
        Idioma ingles = new Idioma();
        ingles.setNombre("Inglés");
        ingles = idiomaRepository.save(ingles);

        // Crea dos alumnos con una relación muchos-a-uno al mismo idioma.
        Alumno ana = new Alumno();
        ana.setNombre("Ana");
        ana.setIdioma(ingles);
        Alumno luis = new Alumno();
        luis.setNombre("Luis");
        luis.setIdioma(ingles);
        ingles.setAlumnos(new HashSet<>(List.of(ana, luis)));
        alumnoRepository.saveAll(List.of(ana, luis));

        // Registra una nota de Ana en el idioma seleccionado.
        Nota nota = new Nota();
        nota.setAlumno(ana);
        nota.setIdioma(ingles);
        nota.setPuntuacion(8.0);
        notaRepository.save(nota);

        // Comprueba las relaciones guardadas y la búsqueda derivada de notas por alumno.
        assertEquals(ingles.getId(), alumnoRepository.findById(ana.getId()).orElseThrow().getIdioma().getId());
        assertEquals(2, idiomaRepository.findById(ingles.getId()).orElseThrow().getAlumnos().size());
        assertEquals(1, notaRepository.findByAlumno_Id(ana.getId()).size());
    }
}
