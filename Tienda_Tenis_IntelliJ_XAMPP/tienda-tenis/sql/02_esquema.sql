USE tienda_tenis;

CREATE TABLE IF NOT EXISTS marca (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS producto (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sku VARCHAR(36) NOT NULL UNIQUE,
    marca_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    tipo VARCHAR(16) NOT NULL CHECK (tipo IN ('GOMA','MADERO','ACCESORIO')),
    color VARCHAR(32),
    precio DECIMAL(12,0) NOT NULL CHECK (precio > 0),
    stock INT NOT NULL CHECK (stock >= 0),
    CHECK (tipo <> 'GOMA' OR color IS NOT NULL),
    FOREIGN KEY (marca_id) REFERENCES marca(id)
);

CREATE TABLE IF NOT EXISTS carrito_producto (
    producto_id BIGINT PRIMARY KEY,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    FOREIGN KEY (producto_id) REFERENCES producto(id)
);

CREATE TABLE IF NOT EXISTS carrito_armado (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    goma_derecha_id BIGINT NOT NULL,
    goma_reves_id BIGINT NOT NULL,
    madero_id BIGINT NOT NULL,
    costo_servicio DECIMAL(12,0) NOT NULL CHECK (costo_servicio >= 0),
    descuento_pct DECIMAL(5,2) NOT NULL CHECK (descuento_pct BETWEEN 0 AND 100),
    FOREIGN KEY (goma_derecha_id) REFERENCES producto(id),
    FOREIGN KEY (goma_reves_id) REFERENCES producto(id),
    FOREIGN KEY (madero_id) REFERENCES producto(id)
);

-- Fila que serializa los cambios de catálogo y reserva del carrito compartido.
CREATE TABLE IF NOT EXISTS carrito_control (id INT PRIMARY KEY);
INSERT INTO carrito_control (id) SELECT 1 WHERE NOT EXISTS (SELECT 1 FROM carrito_control WHERE id=1);
