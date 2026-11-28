-- NekoMori · Esquema MySQL 8 · Datos de prueba FICTICIOS
CREATE DATABASE IF NOT EXISTS nekomori CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nekomori;

CREATE TABLE usuario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(120) NOT NULL UNIQUE,
  nombre_usuario VARCHAR(40) NOT NULL UNIQUE,
  contrasena_hash VARCHAR(100) NOT NULL,
  fecha_nacimiento DATE NOT NULL,
  creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE mascota (
  id INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id INT NOT NULL UNIQUE,
  nombre VARCHAR(40) NOT NULL,
  hambre TINYINT NOT NULL DEFAULT 50,
  higiene TINYINT NOT NULL DEFAULT 50,
  animo TINYINT NOT NULL DEFAULT 50,
  monedas INT NOT NULL DEFAULT 0,
  actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE articulo (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(60) NOT NULL,
  tipo ENUM('COMIDA','OBJETO') NOT NULL,
  precio INT NOT NULL,
  efecto VARCHAR(120)
);

CREATE TABLE inventario (
  usuario_id INT NOT NULL,
  articulo_id INT NOT NULL,
  cantidad INT NOT NULL DEFAULT 1,
  PRIMARY KEY (usuario_id, articulo_id),
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE,
  FOREIGN KEY (articulo_id) REFERENCES articulo(id)
);

CREATE TABLE progreso_historia (
  usuario_id INT NOT NULL,
  capitulo TINYINT NOT NULL,
  completado BOOLEAN NOT NULL DEFAULT FALSE,
  decision VARCHAR(60),
  PRIMARY KEY (usuario_id, capitulo),
  FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE protectora (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  ciudad VARCHAR(60),
  descripcion VARCHAR(300),
  enlace_donacion VARCHAR(200)   -- enlace simbólico, no hay pasarela de pago
);

CREATE TABLE animal (
  id INT AUTO_INCREMENT PRIMARY KEY,
  protectora_id INT NOT NULL,
  nombre VARCHAR(40) NOT NULL,
  edad_meses INT,
  historia VARCHAR(300),
  FOREIGN KEY (protectora_id) REFERENCES protectora(id) ON DELETE CASCADE
);

-- Datos de prueba ficticios
INSERT INTO protectora (nombre, ciudad, descripcion, enlace_donacion) VALUES
 ('Huellas de Ejemplo', 'Ciudad Ficticia', 'Protectora ficticia de gatos para pruebas.', 'https://example.org/donar'),
 ('Gatos del Ejemplo', 'Villa Inventada', 'Protectora ficticia con colonia felina.', 'https://example.org/donar'),
 ('Refugio Bigotes', 'Pueblo de Prueba', 'Refugio ficticio de gatos rescatados.', 'https://example.org/donar');

INSERT INTO animal (protectora_id, nombre, edad_meses, historia) VALUES
 (1,'Nube',8,'Gatita ficticia rescatada de una caja.'),
 (1,'Tigre',24,'Gato ficticio muy sociable.'),
 (2,'Luna',12,'Gatita ficticia de la colonia.'),
 (2,'Sombra',36,'Gato ficticio tímido que busca hogar.'),
 (3,'Miel',6,'Gatita ficticia juguetona.'),
 (3,'Bruno',60,'Gato ficticio mayor y tranquilo.');

INSERT INTO articulo (nombre, tipo, precio, efecto) VALUES
 ('Croquetas','COMIDA',5,'hambre -20'),
 ('Pescado','COMIDA',10,'hambre -40'),
 ('Leche templada','COMIDA',8,'hambre -15, ánimo +5'),
 ('Cepillo','OBJETO',12,'higiene +30'),
 ('Pelota','OBJETO',7,'ánimo +20'),
 ('Manta','OBJETO',15,'ánimo +10');
