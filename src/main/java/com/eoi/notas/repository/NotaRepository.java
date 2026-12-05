package com.eoi.notas.repository;

import com.eoi.notas.domain.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Proporciona operaciones CRUD JPA y búsquedas específicas para notas. */
public interface NotaRepository extends JpaRepository<Nota, Long> {

    /** Recupera todas las notas cuyo alumno tiene el identificador indicado. */
    List<Nota> findByAlumno_Id(Long alumnoId);
}
