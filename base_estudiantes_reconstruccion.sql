CREATE DATABASE IF NOT EXISTS base_estudiantes
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE base_estudiantes;

CREATE TABLE IF NOT EXISTS estudiantes (
  id_estudiantes INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  lastname VARCHAR(120) NOT NULL,
  dni VARCHAR(30) NOT NULL,
  ruc VARCHAR(30) NULL DEFAULT '',
  emails VARCHAR(150) NULL DEFAULT '',
  PRIMARY KEY (id_estudiantes)
);

CREATE TABLE IF NOT EXISTS materias (
  Id_materias INT NOT NULL AUTO_INCREMENT,
  Carrera VARCHAR(120) NOT NULL,
  Materias VARCHAR(150) NOT NULL,
  Codigo VARCHAR(50) NULL DEFAULT '',
  Modalidad VARCHAR(50) NULL DEFAULT '',
  Docente VARCHAR(120) NULL DEFAULT '',
  PRIMARY KEY (Id_materias)
);

CREATE TABLE IF NOT EXISTS usuarios (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  username VARCHAR(80) NOT NULL,
  contrasena VARCHAR(120) NOT NULL,
  rol VARCHAR(30) NOT NULL,
  id_estudiante INT NULL,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  nombre VARCHAR(120) NULL,
  apellidos VARCHAR(120) NULL,
  correo VARCHAR(150) NULL,
  titulo VARCHAR(150) NULL,
  PRIMARY KEY (id_usuario),
  UNIQUE KEY uk_usuarios_username (username),
  KEY idx_usuarios_estudiante (id_estudiante),
  CONSTRAINT fk_usuarios_estudiantes
    FOREIGN KEY (id_estudiante) REFERENCES estudiantes (id_estudiantes)
    ON DELETE SET NULL
    ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS fotos_perfil (
  id_perfil INT NOT NULL,
  tipo_perfil VARCHAR(30) NOT NULL,
  foto LONGBLOB NULL,
  PRIMARY KEY (id_perfil, tipo_perfil)
);

CREATE TABLE IF NOT EXISTS asistencias_clases (
  id_clase_asistencia INT NOT NULL AUTO_INCREMENT,
  nombre_clase VARCHAR(150) NOT NULL,
  orden INT NOT NULL,
  fecha VARCHAR(20) NULL DEFAULT '',
  horas VARCHAR(20) NULL DEFAULT '',
  contenido VARCHAR(255) NULL DEFAULT '',
  id_materia_asistencia INT NULL,
  PRIMARY KEY (id_clase_asistencia),
  KEY idx_asistencias_clases_materia (id_materia_asistencia),
  CONSTRAINT fk_asistencias_clases_materias
    FOREIGN KEY (id_materia_asistencia) REFERENCES materias (Id_materias)
    ON DELETE SET NULL
    ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS asistencias_registros (
  id_estudiante_asistencia INT NOT NULL,
  id_clase_asistencia INT NOT NULL,
  estado CHAR(1) NOT NULL DEFAULT 'F',
  PRIMARY KEY (id_estudiante_asistencia, id_clase_asistencia),
  KEY idx_asistencias_registros_clase (id_clase_asistencia),
  CONSTRAINT fk_asistencias_registros_estudiantes
    FOREIGN KEY (id_estudiante_asistencia) REFERENCES estudiantes (id_estudiantes)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT fk_asistencias_registros_clases
    FOREIGN KEY (id_clase_asistencia) REFERENCES asistencias_clases (id_clase_asistencia)
    ON DELETE CASCADE
    ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS notas (
  idnotas INT NOT NULL AUTO_INCREMENT,
  id_estudiante INT NULL,
  id_materia INT NULL,
  nombre_student VARCHAR(100) NOT NULL,
  materia VARCHAR(100) NOT NULL,
  nota1 DECIMAL(5,2) NULL DEFAULT 0,
  nota2 DECIMAL(5,2) NULL DEFAULT 0,
  nota3 DECIMAL(5,2) NULL DEFAULT 0,
  sumaTotal DECIMAL(5,2) NULL DEFAULT 0,
  promedio DECIMAL(5,2) NULL DEFAULT 0,
  status VARCHAR(45) NULL,
  supletorio DECIMAL(5,2) NULL DEFAULT 0,
  PRIMARY KEY (idnotas),
  UNIQUE KEY uk_notas_estudiante_materia (id_estudiante, id_materia),
  KEY idx_notas_estudiante (id_estudiante),
  KEY idx_notas_materia (id_materia),
  CONSTRAINT fk_notas_estudiantes
    FOREIGN KEY (id_estudiante) REFERENCES estudiantes (id_estudiantes)
    ON DELETE SET NULL
    ON UPDATE CASCADE,
  CONSTRAINT fk_notas_materias
    FOREIGN KEY (id_materia) REFERENCES materias (Id_materias)
    ON DELETE SET NULL
    ON UPDATE CASCADE
);

INSERT INTO usuarios (username, contrasena, rol, activo, correo, titulo)
VALUES
  ('admin', '12345', 'Administrador', 1, 'admin', ''),
  ('docente', '12345', 'Docente', 1, 'docente', 'Docente')
ON DUPLICATE KEY UPDATE
  contrasena = VALUES(contrasena),
  rol = VALUES(rol),
  activo = VALUES(activo),
  correo = VALUES(correo),
  titulo = VALUES(titulo);
