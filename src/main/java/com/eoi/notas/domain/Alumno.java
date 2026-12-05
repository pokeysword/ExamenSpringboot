package com.eoi.notas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/** Representa a un alumno y al idioma en el que está matriculado. */
@Entity
@Data
@NoArgsConstructor
public class Alumno {

    /** Identificador autogenerado por la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre completo del alumno. */
    private String nombre;

    /** Edad del alumno expresada en años. */
    private int edad;

    /** Indica si el alumno es mayor de edad. */
    private boolean esMayorEdad;

    /** Idioma asociado; varios alumnos pueden estar matriculados en el mismo idioma. */
    @ManyToOne
    @JoinColumn(name = "idioma_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Idioma idioma;
}
