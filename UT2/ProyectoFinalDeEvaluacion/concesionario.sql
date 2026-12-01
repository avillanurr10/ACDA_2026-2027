CREATE DATABASE IF NOT EXISTS acda_ut2 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE acda_ut2;

CREATE TABLE IF NOT EXISTS motos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    cilindrada INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- Añade el stock si ya existe la tabla del ejercicio anterior.
SET @sql_stock = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'motos' AND column_name = 'stock'),
    'SELECT 1',
    'ALTER TABLE motos ADD COLUMN stock INT NOT NULL DEFAULT 1'
);
PREPARE migracion FROM @sql_stock;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    dni VARCHAR(15) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    correo VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ventas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    id_cliente INT NOT NULL,
    id_moto INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    total DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_ventas_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ventas_moto FOREIGN KEY (id_moto) REFERENCES motos(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Carga los ejemplos solo si las tres tablas están vacías.
START TRANSACTION;
SET @cargar_ejemplos = NOT EXISTS (SELECT 1 FROM motos)
    AND NOT EXISTS (SELECT 1 FROM clientes) AND NOT EXISTS (SELECT 1 FROM ventas);

INSERT INTO motos (marca, modelo, cilindrada, precio, stock)
SELECT 'Yamaha', 'MT-07', 689, 7799.00, 4 WHERE @cargar_ejemplos
UNION ALL SELECT 'Honda', 'CB650R', 649, 8650.00, 3 WHERE @cargar_ejemplos
UNION ALL SELECT 'Kawasaki', 'Z900', 948, 10299.00, 2 WHERE @cargar_ejemplos;

INSERT INTO clientes (nombre, dni, telefono, correo)
SELECT 'Laura Gómez Pérez', '12345678A', '600111222', 'laura.gomez@email.com' WHERE @cargar_ejemplos
UNION ALL SELECT 'Carlos Ruiz Díaz', '87654321B', '600333444', 'carlos.ruiz@email.com' WHERE @cargar_ejemplos;

INSERT INTO ventas (fecha, id_cliente, id_moto, cantidad, total)
SELECT CURDATE(), c.id, m.id, 1, m.precio
FROM clientes c CROSS JOIN motos m
WHERE @cargar_ejemplos AND c.dni = '12345678A' AND m.marca = 'Yamaha' AND m.modelo = 'MT-07';
COMMIT;
