-- =====================================================================
-- Datos iniciales (se ejecuta en cada arranque, por eso usa ON CONFLICT
-- para no duplicar registros). Sintaxis PostgreSQL.
-- =====================================================================

-- Tipos de usuario
INSERT INTO tipo_usuarios (id, tipo_usuario) VALUES
    (1, 'Administrador'),
    (2, 'Operador Conteo y Muestreo'),
    (3, 'Supervisor')
ON CONFLICT (id) DO NOTHING;

-- Ajusta el contador del ID para que el próximo insert no choque con 1, 2, 3
SELECT setval(pg_get_serial_sequence('tipo_usuarios', 'id'), (SELECT MAX(id) FROM tipo_usuarios));

-- Usuario administrador de prueba (login: admin@rinconsur.cl / admin123)
INSERT INTO usuarios (nombre, email, password, tipo_usuario_id, fecha_registro)
VALUES ('Administrador Rincón Sur', 'admin@rinconsur.cl', 'admin123', 1, 0)
ON CONFLICT (email) DO NOTHING;
