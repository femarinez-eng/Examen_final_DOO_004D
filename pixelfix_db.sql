CREATE DATABASE IF NOT EXISTS pixelfix_db;
USE pixelfix_db;

CREATE TABLE cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL
);

CREATE TABLE orden_servicio (
    codigo CHAR(8) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio_lanzamiento INT NOT NULL,
    descripcion_falla VARCHAR(200) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    almacenamiento INT,
    fuente_poder VARCHAR(10),
    tipo_pantalla VARCHAR(10),
    incluye_cargador BOOLEAN,
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

INSERT INTO cliente VALUES
('18456732-6','Camila Rojas Soto','987654321'),
('20134587-1','Matías Fuentes Vera','956781234'),
('17890245-8','Valentina Araya Pino','912345678');

INSERT INTO orden_servicio VALUES
('ORD-1001','Sobremesa','18456732-6','Sony','PlayStation 5',2020,'Sobrecalentamiento','Ingresada',825,'Interna',NULL,NULL),
('ORD-1002','Portatil','18456732-6','Nintendo','Switch OLED',2021,'No carga','En diagnostico',NULL,NULL,'OLED',TRUE),
('ORD-1003','Sobremesa','20134587-1','Nintendo','Wii',2006,'No lee discos','En reparacion',0,'Externa',NULL,NULL),
('ORD-1004','Portatil','20134587-1','Sony','PSP 3000',2008,'Botones pegados','Lista para retiro',NULL,NULL,'LCD',FALSE),
('ORD-1005','Sobremesa','17890245-8','Microsoft','Xbox Series S',2020,'Ventilador ruidoso','Ingresada',512,'Interna',NULL,NULL);
