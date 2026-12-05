package com.eoi.notas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/** Representa un idioma y los alumnos que lo tienen asignado. */
@Entity
@Data
@NoArgsConstructor
public class Idioma {

    /** Identificador autogenerado por la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre del idioma, por ejemplo, Inglés o Francés. */
    private String nombre;

    /** Colección inversa de alumnos; la clave foránea se guarda en Alumno. */
    @OneToMany(mappedBy = "idioma")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Alumno> alumnos = new HashSet<>();
}
