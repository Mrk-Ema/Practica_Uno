-- Datos de ejemplo para JavaBeans Cafe
-- Ejecutar DESPUES de script.sql (que crea la base y las tablas).

USE javabeans_cafe;

-- Empleados
INSERT INTO empleado (dpi, nombre_completo, rol, jornada, salario, fecha_contratacion, estado) VALUES
('1234567890123', 'Ana Lopez', 'MESERO', 'MATUTINA', 3500.00, '2025-02-10', 1),
('2345678901234', 'Carlos Ruiz', 'MESERO', 'VESPERTINA', 3500.00, '2025-03-15', 1),
('3456789012345', 'Maria Gomez', 'BARISTA', 'MATUTINA', 4000.00, '2025-01-20', 1),
('4567890123456', 'Jose Perez', 'COCINA', 'VESPERTINA', 3800.00, '2025-04-05', 1),
('5678901234567', 'Luis Morales', 'ADMINISTRADOR', 'MATUTINA', 6000.00, '2025-01-05', 1);

-- Mesas
INSERT INTO mesa (numero, capacidad, estado) VALUES
(1, 2, 'LIBRE'),
(2, 4, 'LIBRE'),
(3, 4, 'LIBRE'),
(4, 6, 'LIBRE'),
(5, 2, 'OCUPADA'),
(6, 6, 'LIBRE');

-- Insumos
INSERT INTO insumo (codigo, nombre, unidad, stock, stock_minimo, costo) VALUES
(1, 'Granos de cafe', 'Kgs', 20.00, 5.00, 45.00),
(2, 'Azucar', 'Kgs', 15.00, 5.00, 12.00),
(3, 'Leche', 'Lts', 10.00, 3.00, 18.00),
(4, 'Harina', 'Kgs', 12.00, 4.00, 15.00),
(5, 'Chocolate', 'Kgs', 8.00, 3.00, 30.00),
(6, 'Jamon', 'Kgs', 6.00, 2.00, 40.00),
(7, 'Pan', 'Und', 40.00, 10.00, 2.00),
(8, 'Fresa', 'Kgs', 5.00, 2.00, 25.00);

-- Productos
INSERT INTO producto (codigo, nombre, categoria, precio, foto) VALUES
(1, 'Capuchino', 'BEBIDA_CALIENTE', 20.00, NULL),
(2, 'Cafe Americano', 'BEBIDA_CALIENTE', 12.00, NULL),
(3, 'Chocolate Caliente', 'BEBIDA_CALIENTE', 18.00, NULL),
(4, 'Licuado de Fresa', 'BEBIDA_FRIA', 22.00, NULL),
(5, 'Pastel de Chocolate', 'POSTRE', 25.00, NULL),
(6, 'Sandwich de Jamon', 'COMIDA', 30.00, NULL);

-- Recetas (que insumos usa cada producto)
INSERT INTO receta (codigo_producto, codigo_insumo, cantidad) VALUES
(1, 1, 0.02),
(1, 2, 0.02),
(1, 3, 0.15),
(2, 1, 0.015),
(2, 2, 0.01),
(3, 5, 0.05),
(3, 3, 0.20),
(3, 2, 0.02),
(4, 8, 0.15),
(4, 2, 0.02),
(4, 3, 0.10),
(5, 4, 0.20),
(5, 5, 0.10),
(5, 2, 0.15),
(5, 3, 0.10),
(6, 7, 2.00),
(6, 6, 0.10);

-- Compras de insumos
INSERT INTO compra_insumo (codigo, codigo_insumo, fecha, cantidad, costo_total) VALUES
(1, 1, '2026-08-01 08:00:00', 10.00, 450.00),
(2, 3, '2026-08-01 08:10:00', 8.00, 144.00),
(3, 7, '2026-08-02 08:00:00', 30.00, 60.00),
(4, 6, '2026-08-02 08:15:00', 4.00, 160.00);

-- Cuentas ya pagadas (para los reportes)
INSERT INTO cuenta (codigo, numero_mesa, dpi_mesero, fecha_hora_apertura, fecha_hora_cierre, estado, propina, total) VALUES
(1, 1, '1234567890123', '2026-08-03 10:00:00', '2026-08-03 10:30:00', 'PAGADA', 5.00, 45.00),
(2, 2, '2345678901234', '2026-08-03 11:00:00', '2026-08-03 11:45:00', 'PAGADA', 4.00, 70.00),
(3, 3, '1234567890123', '2026-08-04 12:00:00', '2026-08-04 12:50:00', 'PAGADA', 6.00, 74.00),
(4, 4, '2345678901234', '2026-08-04 13:00:00', '2026-08-04 13:40:00', 'PAGADA', 3.00, 47.00);

-- Detalle de cuentas
INSERT INTO detalle_cuenta (codigo, codigo_cuenta, codigo_producto, cantidad, subtotal) VALUES
(1, 1, 1, 2, 40.00),
(2, 2, 2, 3, 36.00),
(3, 2, 6, 1, 30.00),
(4, 3, 5, 2, 50.00),
(5, 3, 3, 1, 18.00),
(6, 4, 4, 2, 44.00);

-- Nominas
INSERT INTO nomina (codigo, dpi_empleado, fecha_emision, tipo, monto, estado) VALUES
(1, '1234567890123', '2026-07-30', 'FIN_DE_MES', 2450.00, 'PAGADO'),
(2, '2345678901234', '2026-07-30', 'FIN_DE_MES', 2450.00, 'PAGADO'),
(3, '3456789012345', '2026-07-30', 'FIN_DE_MES', 2800.00, 'PAGADO'),
(4, '4567890123456', '2026-07-30', 'FIN_DE_MES', 2660.00, 'PENDIENTE'),
(5, '5678901234567', '2026-07-30', 'FIN_DE_MES', 4200.00, 'PENDIENTE');