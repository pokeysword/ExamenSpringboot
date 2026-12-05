package com.eoi.notas.service;

import com.eoi.notas.domain.Alumno;
import com.eoi.notas.domain.Idioma;
import com.eoi.notas.domain.Nota;
import com.eoi.notas.exception.AlumnoNotFoundException;
import com.eoi.notas.repository.AlumnoRepository;
import com.eoi.notas.repository.NotaRepository;
import com.eoi.notas.service.impl.NotaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de las reglas de negocio del servicio de notas. */
@ExtendWith(MockitoExtension.class)
class NotaServiceTest {

    /** Repositorio simulado para comprobar las operaciones sobre notas. */
    @Mock
    private NotaRepository notaRepository;

    /** Repositorio simulado para comprobar las búsquedas de alumnos. */
    @Mock
    private AlumnoRepository alumnoRepository;

    /** Servicio construido con los repositorios simulados por Mockito. */
    @InjectMocks
    private NotaServiceImpl notaService;

    /** Comprueba la media aritmética de las notas existentes del alumno. */
    @Test
    void calculaLaMediaDeLasNotasDelAlumno() {
        Nota primeraNota = new Nota();
        primeraNota.setPuntuacion(6.0);
        Nota segundaNota = new Nota();
        segundaNota.setPuntuacion(8.0);
        when(alumnoRepository.existsById(7L)).thenReturn(true);
        when(notaRepository.findByAlumno_Id(7L)).thenReturn(List.of(primeraNota, segundaNota));

        assertEquals(7.0, notaService.obtenerNotaMediaAlumno(7L));
    }

    /** Comprueba que se lanza la excepción de dominio cuando el alumno no existe. */
    @Test
    void fallaSiElAlumnoNoExiste() {
        when(alumnoRepository.existsById(7L)).thenReturn(false);

        assertThrows(AlumnoNotFoundException.class, () -> notaService.obtenerNotaMediaAlumno(7L));
        verify(notaRepository, org.mockito.Mockito.never()).findByAlumno_Id(7L);
    }

    /** Comprueba que un alumno existente sin notas obtiene media cero. */
    @Test
    void devuelveCeroSiElAlumnoNoTieneNotas() {
        when(alumnoRepository.existsById(7L)).thenReturn(true);
        when(notaRepository.findByAlumno_Id(7L)).thenReturn(List.of());

        assertEquals(0.0, notaService.obtenerNotaMediaAlumno(7L));
    }

    /** Comprueba que una nueva nota se asocia al alumno y al idioma que tiene asignado. */
    @Test
    void añadeNotaEnElIdiomaDelAlumno() {
        Idioma ingles = new Idioma();
        ingles.setNombre("Inglés");
        Alumno alumno = new Alumno();
        alumno.setId(7L);
        alumno.setIdioma(ingles);
        when(alumnoRepository.findById(7L)).thenReturn(Optional.of(alumno));
        when(notaRepository.save(any(Nota.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Nota nota = notaService.añadirParaAlumno(7L, 8.5);

        assertEquals(alumno, nota.getAlumno());
        assertEquals(ingles, nota.getIdioma());
        assertEquals(8.5, nota.getPuntuacion());
    }

    /** Comprueba que no se registra una nota si el alumno no tiene idioma matriculado. */
    @Test
    void noAñadeNotaSiElAlumnoNoTieneIdioma() {
        Alumno alumno = new Alumno();
        when(alumnoRepository.findById(7L)).thenReturn(Optional.of(alumno));

        assertThrows(IllegalStateException.class, () -> notaService.añadirParaAlumno(7L, 8.5));
        verify(notaRepository, org.mockito.Mockito.never()).save(any(Nota.class));
    }
}
