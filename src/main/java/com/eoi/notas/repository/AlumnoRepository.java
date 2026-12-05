package com.eoi.notas.repository;

import com.eoi.notas.domain.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;

/** Proporciona operaciones CRUD JPA para la entidad Alumno. */
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
}
