package com.eoi.notas.repository;

import com.eoi.notas.domain.Idioma;
import org.springframework.data.jpa.repository.JpaRepository;

/** Proporciona operaciones CRUD JPA para la entidad Idioma. */
public interface IdiomaRepository extends JpaRepository<Idioma, Long> {
}
