# Gestión de notas de la Escuela Oficial de Idiomas

Aplicación web con Spring Boot, Spring MVC, Spring Data JPA, H2, Thymeleaf y
Lombok. Este documento resume el ejercicio original, su resolución actual y el
ejercicio adicional del formulario.

## 1. Enunciado original

Se pide desarrollar una aplicación para gestionar alumnos, idiomas y notas:

- **Alumno:** identificador autogenerado, nombre, edad y si es mayor de edad.
- **Idioma:** identificador autogenerado y nombre.
- **Nota:** identificador autogenerado, alumno, idioma y puntuación.
- Cada entidad debe disponer de un repositorio JPA y un servicio con operaciones
  CRUD.
- `NotaService` debe calcular la media de todas las notas de un alumno y lanzar
  `AlumnoNotFoundException` cuando ese alumno no exista.
- Un controlador de dominio debe atender `GET /aprobado/{id}`, mostrar el id y
  la media del alumno, y responder con 404 si no existe.

### Relación entre alumno e idioma

El enunciado inicial indica que un alumno puede estar matriculado en varios
idiomas, lo que normalmente se modelaría como una relación muchos-a-muchos.
Posteriormente se solicitó cambiarla a muchos-a-uno. Por eso, **la versión
actual** permite que:

- Cada alumno tenga un idioma (`@ManyToOne` en `Alumno`).
- Un idioma tenga varios alumnos (`@OneToMany` en `Idioma`).

La clave foránea `idioma_id` está en la tabla de alumnos. Para volver al
requisito original de varios idiomas por alumno habría que restaurar la relación
`@ManyToMany`.

## 2. Modelo y persistencia

Las entidades están en `src/main/java/com/eoi/notas/domain`:

- `Alumno` guarda sus datos y referencia el idioma asignado.
- `Idioma` guarda su nombre y expone la colección inversa de alumnos.
- `Nota` referencia obligatoriamente un alumno y un idioma, además de guardar
  la puntuación.

Los identificadores usan `@GeneratedValue(strategy = GenerationType.IDENTITY)`,
por lo que los asigna la base de datos. Lombok genera los getters, setters y
constructores sin argumentos.

Los repositorios extienden `JpaRepository`, que proporciona las operaciones
CRUD habituales. `NotaRepository` añade `findByAlumno_Id(...)` para recuperar
las notas de un alumno.

## 3. Servicios e interfaces

El contrato de cada servicio está en `src/main/java/com/eoi/notas/service`:

- `AlumnoService`
- `IdiomaService`
- `NotaService`

Las clases `AlumnoServiceImpl`, `IdiomaServiceImpl` y `NotaServiceImpl`, en
`service/impl`, implementan esos contratos y utilizan los repositorios JPA.
Los controladores dependen de las interfaces, no de las clases concretas.

`NotaService` incluye:

- Operaciones CRUD de notas.
- `obtenerNotaMediaAlumno(id)`, que calcula la media de las notas del alumno.
  Devuelve `0` si el alumno existe, pero todavía no tiene notas.
- `añadirParaAlumno(id, puntuacion)`, que busca al alumno, comprueba que exista
  y que tenga un idioma asignado, y guarda la nota asociada a ambos.

Si no existe el alumno, se lanza `AlumnoNotFoundException`.

## 4. Consulta de la media

`AprobadoController` es un controlador MVC de dominio (`@Controller`), no una
API REST. La ruta:

```text
GET /aprobado/{id}
```

calcula la media y devuelve la vista Thymeleaf `aprobado.html`, que muestra el
identificador y la nota media. Si el alumno no existe, el controlador convierte
la excepción de dominio en `ResponseStatusException` con estado HTTP 404.

## 5. Ejercicio adicional: formulario para registrar notas

Se añadió una funcionalidad MVC para dar de alta una nota desde el navegador:

1. `GET /notas/nueva` muestra el formulario y carga los alumnos disponibles.
2. El usuario elige un alumno e introduce una puntuación entre 0 y 10.
3. `POST /notas/nueva` valida los datos en el servidor.
4. El servicio obtiene el idioma asignado al alumno y registra la nota.
5. Si se guarda correctamente, se redirige a `/aprobado/{id}` para ver la media
   actualizada.
6. Si hay errores de validación, se vuelve al formulario mostrando los
   mensajes. Si el alumno no existe, se devuelve 404.

El formulario está en `src/main/resources/templates/nota-formulario.html`; el
objeto que recibe sus campos es `NotaForm`. La página de inicio está en
`src/main/resources/templates/inicio.html` y enlaza al formulario y a las
consultas de ejemplo.

## 6. Datos de ejemplo y H2

`src/main/resources/data.sql` carga al iniciar dos idiomas, dos alumnos y dos
notas para cada alumno. La base de datos configurada en
`src/main/resources/application.properties` es H2 en memoria, así que los datos
se reinician al volver a arrancar la aplicación.

Con los datos iniciales:

- Ana López (id 1): Inglés, notas 8 y 9; media **8,5**.
- Luis García (id 2): Francés, notas 7 y 8; media **7,5**.

También está habilitada la consola H2 en `/h2-console` durante el desarrollo.

## 7. Ejecutar y probar

Desde PowerShell, en la carpeta raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`. Para ejecutar las
pruebas y empaquetar el proyecto:

```powershell
.\mvnw.cmd verify
```

Las pruebas cubren los servicios, las relaciones JPA, las rutas MVC y el flujo
de guardar una nota y recalcular la media usando H2.
