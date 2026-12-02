CREATE TABLE IF NOT EXISTS alumnos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(15) NOT NULL UNIQUE,
    correo VARCHAR(120) NOT NULL UNIQUE,
    carrera VARCHAR(120) NOT NULL,
    ciclo SMALLINT NOT NULL CHECK (ciclo >= 1 AND ciclo <= 12),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_alumnos_estado ON alumnos (estado);
CREATE INDEX IF NOT EXISTS idx_alumnos_carrera ON alumnos (carrera);
CREATE INDEX IF NOT EXISTS idx_alumnos_apellidos ON alumnos (apellidos);
