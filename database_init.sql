-- Script de inicialización de base de datos AUTOEXPRESS
-- SQLite Database

-- ============================================
-- Tabla VEHICULO
-- ============================================
CREATE TABLE IF NOT EXISTS VEHICULO (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    placa TEXT UNIQUE NOT NULL,
    marca TEXT,
    modelo TEXT,
    anio INTEGER,
    precioCompra REAL,
    precioVenta REAL,
    kilometraje INTEGER,
    estado TEXT DEFAULT 'Disponible',
    descripcion TEXT,
    color TEXT,
    destacado INTEGER DEFAULT 0,
    vendido INTEGER DEFAULT 0,
    fechaIngreso TEXT,
    fechaActualizacion TEXT,
    fechaVenta TEXT,
    notas TEXT,
    rutaImagenes TEXT,
    promocion INTEGER DEFAULT 0,
    tipoVehiculo TEXT,
    combustible TEXT,
    transmision TEXT
);

-- ============================================
-- Tabla TRANSACCION
-- ============================================
CREATE TABLE IF NOT EXISTS TRANSACCION (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    idVehiculo INTEGER,
    tipo TEXT NOT NULL,
    formaPago TEXT,
    fecha TEXT,
    ganancia REAL,
    monto REAL,
    descripcion TEXT,
    clienteProveedor TEXT,
    numeroComprobante TEXT,
    rutaComprobante TEXT,
    FOREIGN KEY (idVehiculo) REFERENCES VEHICULO(id)
);

-- ============================================
-- Índices para optimización
-- ============================================
CREATE INDEX IF NOT EXISTS idx_vehiculo_placa ON VEHICULO(placa);
CREATE INDEX IF NOT EXISTS idx_vehiculo_vendido ON VEHICULO(vendido);
CREATE INDEX IF NOT EXISTS idx_vehiculo_marca ON VEHICULO(marca);
CREATE INDEX IF NOT EXISTS idx_vehiculo_modelo ON VEHICULO(modelo);
CREATE INDEX IF NOT EXISTS idx_vehiculo_anio ON VEHICULO(anio);
CREATE INDEX IF NOT EXISTS idx_vehiculo_estado ON VEHICULO(estado);
CREATE INDEX IF NOT EXISTS idx_transaccion_vehiculo ON TRANSACCION(idVehiculo);
CREATE INDEX IF NOT EXISTS idx_transaccion_tipo ON TRANSACCION(tipo);

-- ============================================
-- Datos de ejemplo (opcional)
-- ============================================

-- Vehículos disponibles
INSERT INTO VEHICULO (placa, marca, modelo, anio, precioCompra, precioVenta, kilometraje, estado, descripcion, color, destacado, vendido, fechaIngreso, fechaActualizacion, tipoVehiculo, combustible, transmision, promocion)
VALUES 
('ABC123', 'Toyota', 'Corolla', 2020, 45000000, 52000000, 35000, 'Disponible', 'Excelente estado, un solo dueño', 'Blanco', 1, 0, '2024-01-15T10:30:00', '2024-01-15T10:30:00', 'Sedan', 'Gasolina', 'Automática', 0),
('DEF456', 'Mazda', 'CX-5', 2019, 55000000, 63000000, 42000, 'Disponible', 'SUV en perfectas condiciones', 'Gris', 1, 0, '2024-02-10T14:20:00', '2024-02-10T14:20:00', 'SUV', 'Gasolina', 'Automática', 1),
('GHI789', 'Chevrolet', 'Spark', 2021, 28000000, 33000000, 18000, 'Disponible', 'Ideal para la ciudad, bajo consumo', 'Rojo', 0, 0, '2024-03-05T09:15:00', '2024-03-05T09:15:00', 'Hatchback', 'Gasolina', 'Manual', 1);

-- Vehículos vendidos
INSERT INTO VEHICULO (placa, marca, modelo, anio, precioCompra, precioVenta, kilometraje, estado, descripcion, color, destacado, vendido, fechaIngreso, fechaActualizacion, fechaVenta, tipoVehiculo, combustible, transmision)
VALUES 
('JKL012', 'Honda', 'Civic', 2018, 38000000, 45000000, 55000, 'Vendido', 'Buen estado general', 'Negro', 0, 1, '2023-12-01T11:00:00', '2024-01-20T16:45:00', '2024-01-20T16:45:00', 'Sedan', 'Gasolina', 'Automática'),
('MNO345', 'Nissan', 'Sentra', 2019, 42000000, 48000000, 38000, 'Vendido', 'Impecable', 'Plateado', 0, 1, '2024-01-05T08:30:00', '2024-02-15T10:20:00', '2024-02-15T10:20:00', 'Sedan', 'Gasolina', 'Manual');

-- Transacciones de compra
INSERT INTO TRANSACCION (idVehiculo, tipo, formaPago, fecha, ganancia, monto, descripcion, clienteProveedor, numeroComprobante)
VALUES 
(1, 'COMPRA', 'Transferencia', '2024-01-15T10:30:00', 0, 45000000, 'Compra inicial', 'Distribuidor XYZ', 'C-2024-001'),
(2, 'COMPRA', 'Efectivo', '2024-02-10T14:20:00', 0, 55000000, 'Compra directa', 'Particular', 'C-2024-002'),
(3, 'COMPRA', 'Transferencia', '2024-03-05T09:15:00', 0, 28000000, 'Compra en lote', 'Concesionario ABC', 'C-2024-003');

-- Transacciones de venta
INSERT INTO TRANSACCION (idVehiculo, tipo, formaPago, fecha, ganancia, monto, descripcion, clienteProveedor, numeroComprobante)
VALUES 
(4, 'VENTA', 'Transferencia', '2024-01-20T16:45:00', 7000000, 45000000, 'Venta al contado', 'Juan Pérez', 'V-2024-001'),
(5, 'VENTA', 'Financiación', '2024-02-15T10:20:00', 6000000, 48000000, 'Venta con financiación bancaria', 'María González', 'V-2024-002');

-- Actualizar ganancias
UPDATE TRANSACCION SET ganancia = 7000000 WHERE id = 4;
UPDATE TRANSACCION SET ganancia = 6000000 WHERE id = 5;

-- Verificación de datos
SELECT 'Total de vehículos:', COUNT(*) FROM VEHICULO;
SELECT 'Vehículos disponibles:', COUNT(*) FROM VEHICULO WHERE vendido = 0;
SELECT 'Vehículos vendidos:', COUNT(*) FROM VEHICULO WHERE vendido = 1;
SELECT 'Total transacciones:', COUNT(*) FROM TRANSACCION;
