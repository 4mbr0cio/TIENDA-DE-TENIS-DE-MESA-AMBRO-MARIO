-- Opcional: datos ficticios de demostración. No modifica productos existentes.
USE tienda_tenis;
INSERT IGNORE INTO marca (nombre) VALUES ('Marca Demo');
INSERT IGNORE INTO producto (sku, marca_id, nombre, tipo, color, precio, stock)
SELECT 'DEMO-G01', id, 'Goma de ataque', 'GOMA', 'Negro', 18000, 10 FROM marca WHERE nombre='Marca Demo';
INSERT IGNORE INTO producto (sku, marca_id, nombre, tipo, color, precio, stock)
SELECT 'DEMO-G02', id, 'Goma de control', 'GOMA', 'Rojo', 16000, 10 FROM marca WHERE nombre='Marca Demo';
INSERT IGNORE INTO producto (sku, marca_id, nombre, tipo, color, precio, stock)
SELECT 'DEMO-M01', id, 'Madero de cinco capas', 'MADERO', NULL, 25000, 6 FROM marca WHERE nombre='Marca Demo';
INSERT IGNORE INTO producto (sku, marca_id, nombre, tipo, color, precio, stock)
SELECT 'DEMO-A01', id, 'Funda', 'ACCESORIO', NULL, 5000, 15 FROM marca WHERE nombre='Marca Demo';
