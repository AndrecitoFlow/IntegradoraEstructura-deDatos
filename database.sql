CREATE DATABASE IF NOT EXISTS carwash CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE carwash;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  usuario VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  rol ENUM('ADMINISTRADOR','VENDEDOR') NOT NULL DEFAULT 'VENDEDOR',
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS paquetes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL UNIQUE,
  descripcion VARCHAR(500) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  duracion_minutos INT NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT chk_paquete_precio CHECK (precio > 0),
  CONSTRAINT chk_paquete_duracion CHECK (duracion_minutos > 0)
);

CREATE TABLE IF NOT EXISTS tarjetas (
  numero_binario CHAR(8) PRIMARY KEY,
  creada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_tarjeta_binaria CHECK (numero_binario REGEXP '^[01]{8}$')
);

CREATE TABLE IF NOT EXISTS servicios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  numero_tarjeta CHAR(8) NOT NULL,
  nombre_cliente VARCHAR(100) NOT NULL,
  nombre_empleado VARCHAR(50) NOT NULL,
  matriculas VARCHAR(15) NOT NULL,
  paquete VARCHAR(80) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  fecha DATE NOT NULL,
  creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_servicio_tarjeta FOREIGN KEY (numero_tarjeta) REFERENCES tarjetas(numero_binario),
  CONSTRAINT chk_servicio_precio CHECK (precio > 0)
);

CREATE INDEX idx_servicios_tarjeta ON servicios(numero_tarjeta);
CREATE INDEX idx_servicios_fecha ON servicios(fecha);
