CREATE DATABASE IF NOT EXISTS american_express
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE american_express;

-- TIPOS DE ENCOMIENDA

CREATE TABLE tipo_encomienda (
                                 id_tipo INT PRIMARY KEY,
                                 descripcion VARCHAR(30) NOT NULL UNIQUE
);

-- NAVES

CREATE TABLE Nave (
                      tipoNave INT PRIMARY KEY,
                      nombreNave VARCHAR(60) NOT NULL,
                      nombreCapitan VARCHAR(60) NOT NULL,
                      tonelaje INT NOT NULL,
                      tieneEscudo BOOLEAN NOT NULL,
                      tieneArmas BOOLEAN NOT NULL,

                      CHECK (tipoNave IN (1, 2)),
                      CHECK (
                          (tipoNave = 1 AND tonelaje = 50)
                              OR
                          (tipoNave = 2 AND tonelaje = 25)
                          )
);

-- ENCOMIENDAS

CREATE TABLE encomienda (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            id_tipo INT NOT NULL,
                            codigo VARCHAR(30) NOT NULL UNIQUE,
                            destino VARCHAR(100) NOT NULL,
                            tipoNave INT NOT NULL,
                            estado VARCHAR(20) NOT NULL,
                            peligrosidadDestino VARCHAR(20) NOT NULL,
                            aniosLuzFueraGalaxia INT NOT NULL,
                            activarEscudo BOOLEAN NOT NULL DEFAULT FALSE,
                            activarArmas BOOLEAN NOT NULL DEFAULT FALSE,
                            nombreNaveEnvio VARCHAR(60) NOT NULL,
                            nombreCapitanEnvio VARCHAR(60) NOT NULL,
    -- Atributos de Paquete
                            peso INT,
                            fragilidad BOOLEAN,

    -- Atributos de Criatura
                            cantidadCriatura INT,
                            tipoCriatura VARCHAR(50),
                            hostilidadCriatura BOOLEAN,

                            FOREIGN KEY (id_tipo)
                                REFERENCES tipo_encomienda(id_tipo),

                            FOREIGN KEY (tipoNave)
                                REFERENCES Nave(tipoNave),

                            CHECK (aniosLuzFueraGalaxia >= 0),
                            CHECK (peso BETWEEN 1 AND 5),
                            CHECK (cantidadCriatura BETWEEN 1 AND 5),
                            CHECK (estado IN ('Recibido', 'En orbita', 'Entregado')),
                            CHECK (peligrosidadDestino IN ('Hostil', 'Neutral', 'Pacifico'))
);

-- TIPOS PREESTABLECIDOS

INSERT INTO tipo_encomienda
VALUES (1, 'Paquete');

INSERT INTO tipo_encomienda
VALUES (2, 'Criatura');

-- NAVES PREESTABLECIDAS

INSERT INTO Nave
VALUES (1, 'Planet Express', 'Leela', 50, TRUE, TRUE);

INSERT INTO Nave
VALUES (2, 'Discovery', 'Fry', 25, TRUE, FALSE);