-- =====================================================================
-- American Express Intergaláctico - Base de Datos (MySQL 8)
-- Sistema de gestión de encomiendas
-- Patrón de tabla única
-- =====================================================================

DROP DATABASE IF EXISTS american_express;
CREATE DATABASE american_express
CHARACTER SET utf8mb4
COLLATE utf8mb4_spanish_ci;

USE american_express;

-- ======================================================
-- Catálogo de tipos de encomienda
-- ======================================================

CREATE TABLE tipo_encomienda (
                                 id_tipo INT NOT NULL,
                                 descripcion VARCHAR(30) NOT NULL,

                                 CONSTRAINT pk_tipo_encomienda
                                     PRIMARY KEY (id_tipo),

                                 CONSTRAINT uq_tipo_encomienda
                                     UNIQUE (descripcion)
);

-- ======================================================
-- Tabla principal de encomiendas
-- ======================================================

CREATE TABLE encomienda (
                            id INT NOT NULL AUTO_INCREMENT,
                            id_tipo INT NOT NULL,

                            codigo VARCHAR(30) NOT NULL,
                            destino VARCHAR(100) NOT NULL,

                            estado VARCHAR(20) NOT NULL,
                            peligrosidad_destino VARCHAR(20) NOT NULL,

                            anios_luz_fuera_galaxia INT NOT NULL,

                            tipo_nave INT NOT NULL,
                            nombre_nave VARCHAR(60) NOT NULL,
                            nombre_capitan VARCHAR(60) NOT NULL,
                            tonelaje INT NOT NULL,

                            tiene_escudo BOOLEAN NOT NULL,
                            tiene_armas BOOLEAN NOT NULL,

    -- SOLO PAQUETE
                            peso INT NULL,
                            fragilidad BOOLEAN NULL,

    -- SOLO CRIATURA
                            cantidad_criatura INT NULL,
                            tipo_criatura VARCHAR(50) NULL,
                            hostilidad_criatura BOOLEAN NULL,

                            CONSTRAINT pk_encomienda
                                PRIMARY KEY (id),

                            CONSTRAINT fk_encomienda_tipo
                                FOREIGN KEY (id_tipo)
                                    REFERENCES tipo_encomienda(id_tipo),

                            CONSTRAINT ck_anios_luz
                                CHECK (anios_luz_fuera_galaxia >= 0),

                            CONSTRAINT ck_tipo_nave
                                CHECK (tipo_nave IN (1,2))
);

-- ======================================================
-- Datos iniciales
-- ======================================================

INSERT INTO tipo_encomienda
VALUES (1, 'Paquete');

INSERT INTO tipo_encomienda
VALUES (2, 'Criatura');