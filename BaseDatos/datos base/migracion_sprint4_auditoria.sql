-- ============================================================================
-- MIGRACIÓN SPRINT 4 — Nuevos Requerimientos de Auditoría (Sistema Polaris)
-- Ejecutar sobre la base de datos existente dbpolaris2025 antes de desplegar
-- el backend actualizado.
-- ============================================================================

-- RSF-N03 / RSF-N04: se amplía el ciclo de vida del pedido con ENTREGADO y
-- CANCELADO, y se agrega el campo obligatorio de motivo de cancelación.
ALTER TABLE pedido
    MODIFY COLUMN estado ENUM('ESPERA','PREPARACION','LISTO','ENTREGADO','CANCELADO') NOT NULL;

ALTER TABLE pedido
    ADD COLUMN motivoCancelacion VARCHAR(255) NULL AFTER mesa;

-- RSNF-N02: las contraseñas existentes en texto plano deben regenerarse como
-- hash BCrypt. El siguiente UPDATE reemplaza la contraseña semilla '123456'
-- del empleado 'Pedro' por su hash BCrypt (factor de costo 10). Verificado:
-- BCrypt.checkpw("123456", hash) = true. Cambiar por una contraseña real
-- antes de pasar a producción.
UPDATE empleado
SET password = '$2b$10$A9UIVt/bxaCwp8NeY0dCBeBluSxesJfUWW89WlJP3hl.Uq7SLQT4y'
WHERE idEmpleado = '11111111-1111-1111-1111-111111111111';

-- Nota: cualquier otro empleado insertado antes de esta migración con
-- contraseña en texto plano debe re-registrarse mediante el endpoint
-- POST /empleado/insert para que su contraseña quede cifrada con BCrypt.
