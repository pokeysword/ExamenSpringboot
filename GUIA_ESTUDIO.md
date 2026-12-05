# Guía de estudio: gestión de notas de la EOI

Guía para preparar el ejercicio en papel. En los fragmentos se omiten los
`package` y los `import`, y no se incluyen los datos de `data.sql`.

## 1. Qué hay que construir

La aplicación gestiona tres entidades:

- **Alumno**: id, nombre, edad, mayoría de edad e idioma asignado.
- **Idioma**: id, nombre y alumnos asociados.
- **Nota**: id, alumno, idioma y puntuación.

La estructura habitual en Spring es:

```text
Entidad -> Repository -> Service (interfaz e implementación) -> Controller
```

JPA persiste las entidades; el repositorio consulta la base de datos; el
servicio contiene las operaciones y reglas de negocio; el controlador conecta
las peticiones web con el servicio y la vista.

## 2. Relaciones que hay que recordar

La versión actual del ejercicio usa una relación **muchos-a-uno** entre
`Alumno` e `Idioma`: muchos alumnos pueden compartir idioma y cada alumno tiene
un idioma asignado. La clave foránea está en `Alumno`.

```text
Alumno * ---- 1 Idioma
```

`Nota` referencia tanto al alumno como al idioma, con dos relaciones
`@ManyToOne`.

## 3. Entidades

Las tres entidades repiten el patrón del identificador autogenerado. Con
Lombok, `@Data` y `@NoArgsConstructor` evitan escribir los métodos de acceso y
el constructor vacío. `@Data` genera getters, setters, `toString`, `equals` y
`hashCode`. En las relaciones JPA se excluyen `toString`, `equals` y `hashCode`
para evitar recorrer asociaciones circulares.

### Alumno

```java
@Entity
@Data
@NoArgsConstructor
public class Alumno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private int edad;
    private boolean esMayorEdad;

    @ManyToOne
    @JoinColumn(name = "idioma_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Idioma idioma;
}
```

### Idioma

`mappedBy = "idioma"` indica que la relación se define en el atributo
`idioma` de `Alumno`; la colección de aquí es el lado inverso.

```java
@Entity
@Data
@NoArgsConstructor
public class Idioma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @OneToMany(mappedBy = "idioma")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Alumno> alumnos = new HashSet<>();
}
```

### Nota

```java
@Entity
@Data
@NoArgsConstructor
public class Nota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alumno_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Alumno alumno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idioma_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Idioma idioma;

    private double puntuacion;
}
```

## 4. Repositorios

Al extender `JpaRepository<Entidad, Long>`, se heredan operaciones como
`save`, `findById`, `findAll`, `deleteById` y `existsById`.

```java
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
}

public interface IdiomaRepository extends JpaRepository<Idioma, Long> {
}

public interface NotaRepository extends JpaRepository<Nota, Long> {
    List<Nota> findByAlumno_Id(Long alumnoId);
}
```

`findByAlumno_Id` es una consulta derivada del nombre: busca las notas cuyo
alumno tenga ese id. El guion bajo permite navegar desde `Nota.alumno` hasta
`Alumno.id`.

## 5. Servicios y CRUD

Separa el contrato de su implementación. Cada entidad tiene una interfaz de
servicio y una clase `@Service` que implementa esa interfaz e inyecta su
repositorio mediante el constructor.

Contrato CRUD típico:

```java
public interface AlumnoService {
    Alumno obtenerPorId(Long id);
    List<Alumno> obtenerTodos();
    Alumno añadir(Alumno alumno);
    void borrarPorId(Long id);
}
```

`IdiomaService` y `NotaService` siguen el mismo patrón, sustituyendo el tipo.
La implementación delega en el repositorio:

```java
@Service
public class AlumnoServiceImpl implements AlumnoService {
    private final AlumnoRepository alumnoRepository;

    public AlumnoServiceImpl(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @Override
    public List<Alumno> obtenerTodos() {
        return alumnoRepository.findAll();
    }

    @Override
    public Alumno añadir(Alumno alumno) {
        return alumnoRepository.save(alumno);
    }

    @Override
    public void borrarPorId(Long id) {
        alumnoRepository.deleteById(id);
    }

    // obtenerPorId: findById(id).orElseThrow(...)
}
```

Al escribir `obtenerPorId`, recuerda que `findById` devuelve un `Optional`.
Hay que devolver el valor o lanzar una excepción si no existe.

## 6. Excepción de alumno inexistente

La media debe distinguir entre un alumno inexistente y uno que todavía no
tiene notas. Para el primero se lanza una excepción de dominio:

```java
public class AlumnoNotFoundException extends RuntimeException {
    public AlumnoNotFoundException(Long id) {
        super("No se ha encontrado el alumno con id " + id);
    }
}
```

## 7. Reglas de negocio de las notas

`NotaService` añade dos operaciones al CRUD:

```java
Nota añadirParaAlumno(Long alumnoId, double puntuacion);
double obtenerNotaMediaAlumno(Long alumnoId);
```

### Calcular la media

Orden recomendado:

1. Comprobar que existe el alumno; si no, lanzar
   `AlumnoNotFoundException`.
2. Obtener las notas con `findByAlumno_Id`.
3. Convertir las puntuaciones a `double` y calcular la media.
4. Si no hay notas, devolver `0.0`.

```java
@Override
public double obtenerNotaMediaAlumno(Long alumnoId) {
    if (!alumnoRepository.existsById(alumnoId)) {
        throw new AlumnoNotFoundException(alumnoId);
    }

    return notaRepository.findByAlumno_Id(alumnoId).stream()
            .mapToDouble(Nota::getPuntuacion)
            .average()
            .orElse(0.0);
}
```

El `existsById` es importante: una lista vacía puede significar que el alumno
existe pero todavía no tiene notas.

### Crear una nota para un alumno

El servicio busca al alumno, comprueba que tenga idioma, crea la nota con las
dos relaciones y la guarda:

```java
@Transactional
@Override
public Nota añadirParaAlumno(Long alumnoId, double puntuacion) {
    Alumno alumno = alumnoRepository.findById(alumnoId)
            .orElseThrow(() -> new AlumnoNotFoundException(alumnoId));

    if (alumno.getIdioma() == null) {
        throw new IllegalStateException("El alumno no tiene idioma asignado.");
    }

    Nota nota = new Nota();
    nota.setAlumno(alumno);
    nota.setIdioma(alumno.getIdioma());
    nota.setPuntuacion(puntuacion);

    return notaRepository.save(nota);
}
```

La puntuación debe estar entre 0 y 10 cuando se recibe desde el formulario.

## 8. Controlador de la media

`AprobadoController` es MVC: devuelve el nombre de una vista, no un objeto JSON.
La ruta es `GET /aprobado/{id}`.

```java
@Controller
public class AprobadoController {
    private final NotaService notaService;

    public AprobadoController(NotaService notaService) {
        this.notaService = notaService;
    }

    @GetMapping("/aprobado/{id}")
    public String obtenerNotaMedia(@PathVariable Long id, Model model) {
        try {
            double media = notaService.obtenerNotaMediaAlumno(id);
            model.addAttribute("alumnoId", id);
            model.addAttribute("notaMedia", media);
            return "aprobado";
        } catch (AlumnoNotFoundException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }
    }
}
```

En un controlador MVC se usa `@Controller`. `@PathVariable` obtiene el id de la
ruta y `Model` pasa datos a Thymeleaf. La vista `aprobado.html` recibe
`alumnoId` y `notaMedia`. Si el alumno no existe, la respuesta debe ser HTTP
404.

## 9. Ampliación: formulario para registrar una nota

Esta parte se añadió como ejercicio adicional; si el examen solo pide el
enunciado original, prioriza las secciones anteriores.

### Objeto del formulario

Usa `Double` (no `double`) para poder detectar un campo vacío:

```java
@Data
@NoArgsConstructor
public class NotaForm {
    @NotNull(message = "Selecciona un alumno.")
    private Long alumnoId;

    @NotNull(message = "Introduce una puntuación.")
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private Double puntuacion;
}
```

El controlador activa estas restricciones con `@Valid` en el parámetro del
`@ModelAttribute`; `BindingResult` va inmediatamente después para recoger los
errores.

### Flujo del controlador

- `GET /notas/nueva`: añade un `NotaForm` vacío y la lista de alumnos al
  `Model`; devuelve `"nota-formulario"`.
- `POST /notas/nueva`: recibe el formulario con `@ModelAttribute`, valida y
  llama a `notaService.añadirParaAlumno(...)`.
- Si hay errores de validación, vuelve a cargar los alumnos y devuelve la
  misma vista.
- Si guarda la nota, redirige a
  `"redirect:/aprobado/" + idDelAlumno`.
- Si el alumno no existe, responde 404. Si el alumno no tiene idioma, muestra
  el error en el formulario.

Validaciones que debes recordar:

1. Se ha seleccionado un alumno.
2. Se ha introducido una puntuación.
3. La puntuación está entre 0 y 10, ambos incluidos.

Tras detectar errores en `BindingResult`, no se debe guardar la nota.

## 10. Repaso rápido antes del examen

- ¿Cuál es el lado propietario de `Alumno`–`Idioma`? `Alumno`, porque declara
  `@ManyToOne` y la columna `idioma_id`.
- ¿Qué significa `mappedBy = "idioma"`? Que `Idioma.alumnos` es el lado inverso.
- ¿Qué aporta `JpaRepository`? CRUD sin implementarlo a mano.
- ¿Cómo se consulta por el id del alumno? `findByAlumno_Id(alumnoId)`.
- ¿Qué devuelve la media si no hay notas? `0.0`, pero solo después de comprobar
  que el alumno existe.
- ¿Qué código HTTP se devuelve si no existe? 404.
- ¿Qué vista muestra la media? `aprobado`.
- ¿Qué debe hacer el POST del formulario? Validar, guardar mediante el
  servicio y redirigir a la media del alumno.
