SET NAMES utf8mb4;

DROP DATABASE IF EXISTS tecnocel;
CREATE DATABASE tecnocel CHARACTER SET utf8mb4;
USE tecnocel;

CREATE TABLE tipo_equipo (
                             id_tipo      INT          NOT NULL,
                             descripcion  VARCHAR(30)  NOT NULL,
                             CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo)
);

INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Smartphone');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'Teléfono básico');

CREATE TABLE cliente (
                         rut       VARCHAR(10)  NOT NULL,
                         nombre    VARCHAR(100) NOT NULL,
                         telefono  CHAR(9)      NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

CREATE TABLE equipo (
                        id                 INT          NOT NULL AUTO_INCREMENT,
                        id_tipo            INT          NOT NULL,
                        imei               CHAR(15)     NOT NULL,
                        marca              VARCHAR(50)  NOT NULL,
                        modelo             VARCHAR(50)  NOT NULL,
                        anio_fabricacion   INT          NOT NULL,
                        falla              VARCHAR(255) NOT NULL,
                        estado             VARCHAR(20)  NOT NULL,
                        rut_cliente        VARCHAR(10)  NOT NULL,
                        almacenamiento_gb  INT          NULL,
                        sistema_operativo  VARCHAR(10)  NULL,
                        tipo_teclado       VARCHAR(10)  NULL,
                        cantidad_sim       INT          NULL,
                        CONSTRAINT pk_equipo PRIMARY KEY (id),
                        CONSTRAINT uq_equipo_imei UNIQUE (imei),
                        CONSTRAINT fk_equipo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
                        CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
                        CONSTRAINT ck_equipo_anio CHECK (anio_fabricacion BETWEEN 2010 AND 2026),
                        CONSTRAINT ck_equipo_almacenamiento CHECK (almacenamiento_gb BETWEEN 32 AND 1024),
                        CONSTRAINT ck_equipo_cantidad_sim CHECK (cantidad_sim BETWEEN 1 AND 2)
);