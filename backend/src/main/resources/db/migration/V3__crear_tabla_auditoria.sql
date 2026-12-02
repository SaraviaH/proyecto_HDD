CREATE TABLE IF NOT EXISTS auditoria (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT REFERENCES usuarios (id) ON DELETE SET NULL,
    username VARCHAR(50) NOT NULL,
    accion VARCHAR(20) NOT NULL CHECK (accion IN ('LOGIN', 'CREAR', 'EDITAR', 'ELIMINAR')),
    modulo VARCHAR(50) NOT NULL,
    registro_id BIGINT,
    detalle VARCHAR(500),
    fecha_hora TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_auditoria_fecha_hora ON auditoria (fecha_hora DESC);
CREATE INDEX IF NOT EXISTS idx_auditoria_modulo ON auditoria (modulo);
CREATE INDEX IF NOT EXISTS idx_auditoria_accion ON auditoria (accion);
