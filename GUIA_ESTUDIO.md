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

### Responsabilidad de cada capa

- **Entidad**: representa un concepto que se guarda en la base de datos.
- **Repositorio**: define cómo acceder a los datos. Spring Data crea la
  implementación de `JpaRepository`, así que normalmente no escribes SQL.
- **Servicio**: resuelve una operación de negocio y coordina uno o varios
  repositorios.
- **Controlador**: recibe la petición HTTP, obtiene sus parámetros, llama al
  servicio y elige una vista o un estado HTTP.
- **Vista**: presenta los atributos que el controlador añade al `Model`.

Ejemplo de recorrido al consultar una media:

```text
GET /aprobado/5
  -> AprobadoController obtiene id = 5
  -> NotaService calcula la media
  -> NotaRepository busca las notas del alumno
  -> el Controller añade id y media al Model
  -> Thymeleaf renderiza aprobado.html
```

La regla para decidir dónde escribir código es: si define datos, va en la
entidad; si lee o guarda, en el repositorio; si combina operaciones o aplica
reglas, en el servicio; si responde a una URL, en el controlador.

## 2. Relaciones que hay que recordar

La versión actual del ejercicio usa una relación **muchos-a-uno** entre
`Alumno` e `Idioma`: muchos alumnos pueden compartir idioma y cada alumno tiene
un idioma asignado. La clave foránea está en `Alumno`.

```text
Alumno * ---- 1 Idioma
```

`Nota` referencia tanto al alumno como al idioma, con dos relaciones
`@ManyToOne`.

Esto deja dos relaciones diferentes:

```text
Idioma 1 ---- * Alumno
Alumno 1 ---- * Nota
Idioma 1 ---- * Nota
```

La segunda y la tercera significan que una nota concreta pertenece a un solo
alumno y a un solo idioma, mientras que cada alumno o idioma puede aparecer en
varias notas.

En una relación bidireccional, el lado que contiene `@JoinColumn` es el dueño
de la clave foránea. Aquí `Alumno.idioma` guarda `idioma_id`; `Idioma.alumnos`
solo permite recorrer la relación en sentido inverso. `mappedBy` debe coincidir
exactamente con el nombre del atributo Java del lado dueño (`idioma`), no con
el nombre de la columna (`idioma_id`).

No confundas el requisito inicial con la versión actual: si un alumno pudiera
estar matriculado en varios idiomas, ya no serviría el `@ManyToOne` actual y
habría que modelar muchos-a-muchos, normalmente con una tabla intermedia.

## 3. Entidades

Las tres entidades repiten el patrón del identificador autogenerado. Con
Lombok, `@Data` y `@NoArgsConstructor` evitan escribir los métodos de acceso y
el constructor vacío. `@Data` genera getters, setters, `toString`, `equals` y
`hashCode`. En las relaciones JPA se excluyen `toString`, `equals` y `hashCode`
para evitar recorrer asociaciones circulares.

### Cómo leer las anotaciones de JPA

- `@Entity`: JPA debe tratar la clase como una tabla persistente.
- `@Id`: marca la clave primaria.
- `@GeneratedValue(strategy = GenerationType.IDENTITY)`: la base de datos
  genera el identificador al insertar la fila.
- `@ManyToOne`: muchos objetos de esta clase pueden referirse al mismo objeto
  relacionado.
- `@JoinColumn(name = "...")`: nombra la columna que almacena la clave
  foránea.
- `@OneToMany(mappedBy = "...")`: declara el lado inverso de una relación
  uno-a-muchos; no crea otra clave foránea.
- `optional = false` y `nullable = false`: indican que la relación es
  obligatoria en el modelo y en la columna, respectivamente.
- `fetch = FetchType.LAZY`: aplaza la carga de la relación hasta que se
  necesite.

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

### Tipos de campo y construcción de entidades

- Se usa `Long` para los ids porque pueden no tener valor antes de insertar la
  entidad. No uses `long` si necesitas representar ese estado nulo.
- `double` es suficiente para la puntuación persistida; en el formulario se usa
  `Double`, que además puede representar un campo todavía vacío.
- `@NoArgsConstructor` genera el constructor sin argumentos que necesita JPA.
- En `Idioma`, se inicializa `alumnos` con un `HashSet` para poder añadir
  alumnos sin tener que comprobar si la colección es `null`.
- Las exclusiones Lombok en las relaciones evitan que `toString`, `equals` y
  `hashCode` recorran un ciclo como `Alumno -> Idioma -> alumnos -> Alumno`.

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

### Qué operaciones usar

- `save(objeto)`: inserta si no hay id, actualiza si ya existe.
- `findById(id)`: devuelve `Optional<T>` porque puede que no exista.
- `findAll()`: devuelve todas las entidades.
- `deleteById(id)`: elimina por clave primaria.
- `existsById(id)`: comprueba existencia sin tener que cargar la entidad.

Los repositorios se declaran como interfaces vacías porque Spring Data genera
la implementación. Solo se añade un método cuando hace falta una búsqueda
específica, como `findByAlumno_Id`.

## 5. Servicios y CRUD

Separa el contrato de su implementación. Cada entidad tiene una interfaz de
servicio y una clase `@Service` que implementa esa interfaz e inyecta su
repositorio mediante el constructor.

Los tres contratos incluyen las mismas operaciones CRUD; `NotaService` añade
las dos operaciones de negocio:

```java
public interface AlumnoService {
    Alumno obtenerPorId(Long id);
    List<Alumno> obtenerTodos();
    Alumno añadir(Alumno alumno);
    void borrarPorId(Long id);
}

public interface IdiomaService {
    Idioma obtenerPorId(Long id);
    List<Idioma> obtenerTodos();
    Idioma añadir(Idioma idioma);
    void borrarPorId(Long id);
}

public interface NotaService {
    Nota obtenerPorId(Long id);
    List<Nota> obtenerTodos();
    Nota añadir(Nota nota);
    void borrarPorId(Long id);
    Nota añadirParaAlumno(Long alumnoId, double puntuacion);
    double obtenerNotaMediaAlumno(Long alumnoId);
}
```

La implementación CRUD de cada entidad sigue el mismo patrón. Aquí se muestra
completo para `Alumno`; en `Idioma` y `Nota` se sustituyen el tipo y el
repositorio correspondientes.

```java
@Service
public class AlumnoServiceImpl implements AlumnoService {
    private final AlumnoRepository alumnoRepository;

    public AlumnoServiceImpl(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @Override
    public Alumno obtenerPorId(Long id) {
        return alumnoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado el alumno con id " + id));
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
}
```

Al escribir `obtenerPorId`, recuerda que `findById` devuelve un `Optional`.
Hay que devolver el valor o lanzar una excepción si no existe. `añadir` usa
`save`, que sirve tanto para insertar como para actualizar.

CRUD significa **Create, Read, Update, Delete**:

| Operación | Método del servicio | Operación del repositorio |
|---|---|---|
| Leer uno | `obtenerPorId(id)` | `findById(id)` |
| Leer todos | `obtenerTodos()` | `findAll()` |
| Crear o actualizar | `añadir(entidad)` | `save(entidad)` |
| Borrar | `borrarPorId(id)` | `deleteById(id)` |

La interfaz describe lo que el servicio ofrece, no cómo lo hace. La clase
`Impl` contiene el código y se marca con `@Service`. Se inyecta el repositorio
por constructor: así Spring proporciona el objeto y la clase no crea su propia
conexión ni instancia manualmente el repositorio.

En `obtenerPorId`, `orElseThrow` evita devolver `null`: si el Optional está
vacío se crea y lanza la excepción indicada. En el ejercicio las búsquedas
simples usan `RuntimeException`; el caso de alumno inexistente usa la excepción
de dominio específica porque tiene que propagarse hasta el controlador.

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

La excepción hereda de `RuntimeException`, por lo que puede propagarse desde el
servicio sin declarar `throws` en cada firma. Recibe el id para construir un
mensaje útil. No conviertas “alumno inexistente” en una media cero: eso haría
imposible distinguir un error de una lista de notas vacía.

## 7. Implementación completa de `NotaServiceImpl`

Inyecta ambos repositorios por constructor. El CRUD delega en
`NotaRepository`; los dos métodos de negocio comprueban el alumno y calculan la
media o crean una nota.

```java
@Service
public class NotaServiceImpl implements NotaService {
    private final NotaRepository notaRepository;
    private final AlumnoRepository alumnoRepository;

    public NotaServiceImpl(
            NotaRepository notaRepository,
            AlumnoRepository alumnoRepository) {
        this.notaRepository = notaRepository;
        this.alumnoRepository = alumnoRepository;
    }

    @Override
    public Nota obtenerPorId(Long id) {
        return notaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado la nota con id " + id));
    }

    @Override
    public List<Nota> obtenerTodos() {
        return notaRepository.findAll();
    }

    @Override
    public Nota añadir(Nota nota) {
        return notaRepository.save(nota);
    }

    @Override
    public void borrarPorId(Long id) {
        notaRepository.deleteById(id);
    }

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
}
```

El orden del cálculo importa: primero se verifica que exista el alumno; después
se obtiene la lista y se calcula la media. Así se distingue entre alumno
inexistente y alumno existente sin notas (media `0.0`). `añadirParaAlumno`
asigna a la nota tanto el alumno como su idioma.

### Cómo razonar el cálculo de la media

La fórmula es:

```text
media = suma de puntuaciones / número de puntuaciones
```

Por ejemplo, para las notas 6, 8 y 10: `(6 + 8 + 10) / 3 = 8`. En el código,
`stream()` recorre la lista, `mapToDouble` extrae el valor de cada `Nota`,
`average()` calcula la media y devuelve un `OptionalDouble`. `orElse(0.0)`
resuelve el caso vacío. Primero hay que verificar que exista el alumno porque
una lista vacía, por sí sola, no indica si el alumno existe.

Si prefieres razonar el algoritmo sin streams, es equivalente a recorrer la
lista, acumular cada `puntuacion` en una suma y dividir por el número de notas,
devolviendo `0.0` si el contador queda en cero.

### Cómo se registra una nota

`añadirParaAlumno` recibe el id y la puntuación, no entidades completas del
navegador. El servicio:

1. Busca el alumno por id.
2. Si no está, lanza `AlumnoNotFoundException`.
3. Comprueba que el alumno tenga idioma.
4. Crea una nota y asigna las relaciones `alumno` e `idioma`.
5. Guarda la nueva entidad con `notaRepository.save`.

El idioma no se vuelve a pedir en el formulario: se copia desde el alumno para
mantener coherentes los datos relacionados. `@Transactional` agrupa la
operación de lectura y escritura en una transacción.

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

### Qué pasa en el endpoint

En `/aprobado/{id}`, las llaves indican que el segmento de la URL es variable.
`@PathVariable Long id` convierte ese segmento al tipo esperado. El controlador
no calcula la media ni consulta el repositorio: delega en `NotaService`.

Cuando el servicio termina correctamente, `model.addAttribute` publica valores
con nombres que la plantilla puede leer. Devolver `"aprobado"` selecciona la
plantilla `aprobado.html`; no es el contenido literal de la respuesta. Si el
servicio lanza `AlumnoNotFoundException`, el controlador la traduce a HTTP 404
con `ResponseStatusException`.

La anotación `@Controller` es apropiada porque se devuelven vistas. En una API
REST se esperaría `@RestController` y datos serializados, lo cual no es lo que
pide este ejercicio.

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
    @DecimalMin(value = "0.0", message = "La puntuación debe estar entre 0 y 10.")
    @DecimalMax(value = "10.0", message = "La puntuación debe estar entre 0 y 10.")
    private Double puntuacion;
}
```

El controlador activa estas restricciones con `@Valid` en el parámetro del
`@ModelAttribute`; `BindingResult` va inmediatamente después para recoger los
errores.

### De la petición al objeto Java

El navegador envía campos de texto; Spring los convierte y los asigna a
`NotaForm` mediante `@ModelAttribute`. Se usa un DTO de formulario y no la
entidad `Nota`: la persona elige `alumnoId` y escribe `puntuacion`, mientras
que el servicio obtiene las entidades relacionadas de forma segura.

`@NotNull` evita campos vacíos. `@DecimalMin` y `@DecimalMax` permiten expresar
un rango decimal inclusivo de 0 a 10. Las restricciones se ejecutan cuando el
controlador recibe el DTO anotado con `@Valid`. Si se envía texto que no puede
convertirse al tipo numérico, Spring también registra un error de binding.

### Flujo del controlador

- `GET /notas/nueva`: añade un `NotaForm` vacío y la lista de alumnos al
  `Model`; devuelve `"nota-formulario"`.
- `POST /notas/nueva`: recibe el formulario con `@Valid @ModelAttribute`,
  seguido inmediatamente por `BindingResult`, y llama a
  `notaService.añadirParaAlumno(...)` solo si no hay errores.
- Si hay errores de validación, vuelve a cargar los alumnos y devuelve la
  misma vista.
- Si guarda la nota, redirige a
  `"redirect:/aprobado/" + idDelAlumno`.
- Si el alumno no existe, responde 404. Si el alumno no tiene idioma, muestra
  el error en el formulario.
- `GET /`: devuelve la vista `inicio`, con enlaces al formulario y consultas
  de ejemplo.

```java
@GetMapping("/notas/nueva")
public String mostrarFormulario(Model model) {
    model.addAttribute("notaForm", new NotaForm());
    cargarAlumnos(model);
    return "nota-formulario";
}

@PostMapping("/notas/nueva")
public String guardarNota(
        @Valid @ModelAttribute("notaForm") NotaForm notaForm,
        BindingResult bindingResult,
        Model model) {
    if (bindingResult.hasErrors()) {
        cargarAlumnos(model);
        return "nota-formulario";
    }

    try {
        Nota nota = notaService.añadirParaAlumno(
                notaForm.getAlumnoId(), notaForm.getPuntuacion());
        return "redirect:/aprobado/" + nota.getAlumno().getId();
    } catch (AlumnoNotFoundException exception) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, exception.getMessage(), exception);
    } catch (IllegalStateException exception) {
        bindingResult.reject("nota.alumno.sinIdioma", exception.getMessage());
        cargarAlumnos(model);
        return "nota-formulario";
    }
}

private void cargarAlumnos(Model model) {
    model.addAttribute("alumnos", alumnoService.obtenerTodos());
}
```

Fíjate en el orden de los parámetros del POST: `BindingResult` debe ir justo
después del objeto con `@Valid`, para que contenga sus errores. Antes de llamar
al servicio se comprueba `hasErrors()`. Si hay errores, se recarga la lista de
alumnos y se vuelve a mostrar el formulario; si no, se guarda.

Después de guardar, se devuelve una redirección a la consulta de media del
alumno. Es el patrón **Post/Redirect/Get**: al actualizar la página no se
reenvía el formulario y el usuario ve el resultado nuevo. Si el alumno
desapareció entre la carga del formulario y el envío, el servicio lanza la
excepción y el controlador devuelve 404. Si no tiene idioma, se rechaza la
operación y se añade un error general al formulario.

Validaciones que debes recordar:

1. Se ha seleccionado un alumno.
2. Se ha introducido una puntuación.
3. La puntuación está entre 0 y 10, ambos incluidos.

Tras detectar errores en `BindingResult`, no se debe guardar la nota.

En Thymeleaf, el formulario se enlaza con `th:object="${notaForm}"` y cada
campo con `th:field`. Los errores de campo se muestran con `th:errors`; los
errores generales (por ejemplo, alumno sin idioma) se muestran desde los
errores globales. La vista `aprobado` solo necesita mostrar `alumnoId` y
`notaMedia`.

El atributo `alumnos` del `Model` alimenta las opciones del selector; cada
opción envía el id pero puede mostrar el nombre. `th:field` conecta el campo
HTML con la propiedad correspondiente del DTO. Los atributos HTML `min`,
`max` y `required` mejoran la experiencia del navegador, pero no sustituyen la
validación del servidor: una petición puede enviarse sin pasar por esos
controles.

Para activar `@Valid` en una aplicación Spring Boot, incluye la dependencia
`spring-boot-starter-validation`.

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

### Orden recomendado para resolverlo en papel

1. Escribe las tres entidades y sus ids.
2. Añade las relaciones y decide qué lado guarda la clave foránea.
3. Define los tres repositorios y la consulta derivada de notas por alumno.
4. Escribe los contratos CRUD; añade media y alta para alumno a `NotaService`.
5. Implementa los servicios con inyección por constructor y delegación CRUD.
6. Añade la excepción específica y las dos reglas de negocio de notas.
7. Implementa `GET /aprobado/{id}` y la traducción al estado 404.
8. Si piden la ampliación, añade DTO, constraints, GET/POST del formulario y
   los enlaces de Thymeleaf.

### Errores típicos que debes evitar

- Poner `@OneToMany` en `Alumno` cuando el modelo actual pide un idioma por
  alumno.
- Usar `mappedBy = "idioma_id"`; debe ser el atributo Java `idioma`.
- Olvidar que la relación propietaria es la que tiene `@JoinColumn`.
- Calcular la media sin comprobar antes si existe el alumno.
- Dividir entre cero cuando el alumno todavía no tiene notas.
- Crear una nota sin asignar tanto el alumno como el idioma.
- Usar `double` en el DTO y perder la distinción entre “campo vacío” y `0`.
- Colocar `BindingResult` lejos del parámetro `@Valid`.
- Guardar aunque haya errores de validación.
- Devolver el nombre de la vista como `redirect:` cuando se quiere renderizar
  normalmente, o no usar `redirect:` después de registrar el formulario.
- Devolver la entidad desde `@Controller` pensando que se mostrará una página;
  para la vista se devuelve su nombre y se pasan datos por `Model`.
