DROP TABLE IF EXISTS clientes CASCADE;

CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(10) NOT NULL,
    edad INTEGER NOT NULL CHECK (edad >= 18),
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_clientes_identificacion ON clientes(identificacion);
CREATE INDEX idx_clientes_estado ON clientes(estado);
CREATE INDEX idx_clientes_nombre ON clientes(nombre);



INSERT INTO clientes (nombre, genero, edad, identificacion, direccion, telefono, contrasena, estado) VALUES
('Jose Lema', 'M', 35, '098254785', 'Otavalo sn y principal', '098254785', '$2a$10$xPCrKvKjFrKVS5TqNjfk3eqzI8pL2XOXV5hs8Ox7nXdZ1ZjKxK7jK', 'ACTIVO'),
('Marianela Montalvo', 'F', 28, '097548965', 'Amazonas y NNUU', '097548965', '$2a$10$yQDsSvLkGsLWT6urOkglO.0JlGkMNh8PYXWls9Px8oYe1YlLxL8mK', 'ACTIVO'),
('Juan Osorio', 'M', 42, '098874587', '13 junio y Equinoccial', '098874587', '$2a$10$zRDtTwMlHtMXU7vsPlhmP.1KmHlNi9QZYWX2mt0Qy9pZf2YmMy9nL', 'ACTIVO');

SELECT id, nombre, identificacion, estado FROM clientes;

DROP TABLE IF EXISTS movimientos CASCADE;
DROP TABLE IF EXISTS cuentas CASCADE;

CREATE TABLE cuentas (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(20) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(20) NOT NULL CHECK (tipo_cuenta IN ('AHORROS', 'CORRIENTE')),
    saldo DECIMAL(15, 2) NOT NULL DEFAULT 0.00 CHECK (saldo >= 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    cliente_id VARCHAR(50) NOT NULL,
    version INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE movimientos (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('DEBITO', 'CREDITO')),
    valor DECIMAL(15, 2) NOT NULL CHECK (valor > 0),
    saldo DECIMAL(15, 2) NOT NULL,
    descripcion VARCHAR(200),
    cuenta_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cuenta_id) REFERENCES cuentas(id) ON DELETE RESTRICT
);

CREATE INDEX idx_cuentas_numero ON cuentas(numero_cuenta);
CREATE INDEX idx_cuentas_cliente ON cuentas(cliente_id);
CREATE INDEX idx_cuentas_estado ON cuentas(estado);
CREATE INDEX idx_movimientos_cuenta ON movimientos(cuenta_id);
CREATE INDEX idx_movimientos_fecha ON movimientos(fecha);
CREATE INDEX idx_movimientos_tipo ON movimientos(tipo_movimiento);

INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo, estado, cliente_id) VALUES
('478758', 'AHORROS', 2000.00, 'ACTIVO', '1'),
('225487', 'CORRIENTE', 100.00, 'ACTIVO', '2'),
('495878', 'AHORROS', 0.00, 'ACTIVO', '3'),
('496825', 'AHORROS', 540.00, 'ACTIVO', '2'),
('585545', 'CORRIENTE', 1000.00, 'ACTIVO', '1');

INSERT INTO movimientos (fecha, tipo_movimiento, valor, saldo, descripcion, cuenta_id) VALUES
('2022-02-10 10:00:00', 'DEBITO', 575.00, 1425.00, 'Retiro de 575',
    (SELECT id FROM cuentas WHERE numero_cuenta = '478758'));

UPDATE cuentas SET saldo = 1425.00, updated_at = CURRENT_TIMESTAMP
WHERE numero_cuenta = '478758';

INSERT INTO movimientos (fecha, tipo_movimiento, valor, saldo, descripcion, cuenta_id) VALUES
('2022-02-10 11:00:00', 'CREDITO', 600.00, 700.00, 'Deposito de 600',
    (SELECT id FROM cuentas WHERE numero_cuenta = '225487'));

UPDATE cuentas SET saldo = 700.00, updated_at = CURRENT_TIMESTAMP
WHERE numero_cuenta = '225487';

INSERT INTO movimientos (fecha, tipo_movimiento, valor, saldo, descripcion, cuenta_id) VALUES
('2022-02-08 09:00:00', 'CREDITO', 150.00, 150.00, 'Deposito de 150',
    (SELECT id FROM cuentas WHERE numero_cuenta = '495878'));

UPDATE cuentas SET saldo = 150.00, updated_at = CURRENT_TIMESTAMP
WHERE numero_cuenta = '495878';

INSERT INTO movimientos (fecha, tipo_movimiento, valor, saldo, descripcion, cuenta_id) VALUES
('2022-02-08 10:00:00', 'DEBITO', 540.00, 0.00, 'Retiro de 540',
    (SELECT id FROM cuentas WHERE numero_cuenta = '496825'));

UPDATE cuentas SET saldo = 0.00, updated_at = CURRENT_TIMESTAMP
WHERE numero_cuenta = '496825';


SELECT
    c.id,
    c.numero_cuenta,
    c.tipo_cuenta,
    c.saldo,
    c.estado,
    c.cliente_id
FROM cuentas c
ORDER BY c.id;

SELECT
    m.id,
    m.fecha,
    c.numero_cuenta,
    m.tipo_movimiento,
    m.valor,
    m.saldo,
    m.descripcion
FROM movimientos m
JOIN cuentas c ON m.cuenta_id = c.id
ORDER BY m.fecha;

SELECT
    c.cliente_id,
    COUNT(DISTINCT c.id) as total_cuentas,
    SUM(c.saldo) as saldo_total,
    COUNT(m.id) as total_movimientos
FROM cuentas c
LEFT JOIN movimientos m ON c.id = m.cuenta_id
GROUP BY c.cliente_id
ORDER BY c.cliente_id;


SELECT
    c.numero_cuenta,
    c.tipo_cuenta,
    c.saldo as saldo_actual,
    m.fecha,
    m.tipo_movimiento,
    m.valor,
    m.saldo as saldo_despues_movimiento,
    m.descripcion
FROM cuentas c
LEFT JOIN movimientos m ON c.id = m.cuenta_id
ORDER BY c.numero_cuenta, m.fecha;

SELECT
    c.numero_cuenta,
    c.saldo as saldo_cuenta,
    (SELECT m2.saldo
     FROM movimientos m2
     WHERE m2.cuenta_id = c.id
     ORDER BY m2.fecha DESC
     LIMIT 1) as saldo_ultimo_movimiento,
    CASE
        WHEN c.saldo = (SELECT m2.saldo
                        FROM movimientos m2
                        WHERE m2.cuenta_id = c.id
                        ORDER BY m2.fecha DESC
                        LIMIT 1)
        THEN 'OK'
        ELSE 'ERROR'
    END as validacion
FROM cuentas c
WHERE EXISTS (SELECT 1 FROM movimientos m WHERE m.cuenta_id = c.id);

SELECT
    c.numero_cuenta,
    c.tipo_cuenta,
    c.saldo,
    COALESCE(SUM(CASE WHEN m.tipo_movimiento = 'DEBITO' THEN m.valor ELSE 0 END), 0) as total_debitos,
    COALESCE(SUM(CASE WHEN m.tipo_movimiento = 'CREDITO' THEN m.valor ELSE 0 END), 0) as total_creditos,
    COUNT(m.id) as cantidad_movimientos
FROM cuentas c
LEFT JOIN movimientos m ON c.id = m.cuenta_id
GROUP BY c.id, c.numero_cuenta, c.tipo_cuenta, c.saldo
ORDER BY c.numero_cuenta;

SELECT
    c.numero_cuenta,
    c.cliente_id,
    m.fecha,
    m.tipo_movimiento,
    m.valor,
    m.saldo,
    m.descripcion
FROM movimientos m
JOIN cuentas c ON m.cuenta_id = c.id
WHERE m.fecha BETWEEN '2022-02-01' AND '2022-02-28'
    AND c.cliente_id = '2'
ORDER BY m.fecha;

