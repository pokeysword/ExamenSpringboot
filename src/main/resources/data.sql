-- Crea los idiomas de ejemplo para que puedan asignarse a los alumnos.
INSERT INTO idioma (nombre) VALUES ('Inglés');
INSERT INTO idioma (nombre) VALUES ('Francés');

-- Crea dos alumnos y los asocia a un idioma existente mediante su nombre.
INSERT INTO alumno (nombre, edad, es_mayor_edad, idioma_id)
VALUES ('Ana López', 20, TRUE, (SELECT id FROM idioma WHERE nombre = 'Inglés'));
INSERT INTO alumno (nombre, edad, es_mayor_edad, idioma_id)
VALUES ('Luis García', 17, FALSE, (SELECT id FROM idioma WHERE nombre = 'Francés'));

-- Añade dos notas para Ana en Inglés; los identificadores se resuelven desde los nombres.
INSERT INTO nota (alumno_id, idioma_id, puntuacion)
VALUES (
    (SELECT a.id FROM alumno a WHERE a.nombre = 'Ana López'),
    (SELECT i.id FROM idioma i WHERE i.nombre = 'Inglés'),
    8.0
);
INSERT INTO nota (alumno_id, idioma_id, puntuacion)
VALUES (
    (SELECT a.id FROM alumno a WHERE a.nombre = 'Ana López'),
    (SELECT i.id FROM idioma i WHERE i.nombre = 'Inglés'),
    9.0
);

-- Añade dos notas para Luis en Francés.
INSERT INTO nota (alumno_id, idioma_id, puntuacion)
VALUES (
    (SELECT a.id FROM alumno a WHERE a.nombre = 'Luis García'),
    (SELECT i.id FROM idioma i WHERE i.nombre = 'Francés'),
    7.0
);
INSERT INTO nota (alumno_id, idioma_id, puntuacion)
VALUES (
    (SELECT a.id FROM alumno a WHERE a.nombre = 'Luis García'),
    (SELECT i.id FROM idioma i WHERE i.nombre = 'Francés'),
    8.0
);
