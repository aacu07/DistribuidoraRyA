-- =====================================================================
-- Distribuidora R & A - Base de datos (MySQL 8)
-- Crea la base de datos distribuidora_rya, sus tablas y datos iniciales.
-- Patrón de tabla única (Single Table Inheritance).
-- =====================================================================

DROP DATABASE IF EXISTS distribuidora_rya;
CREATE DATABASE distribuidora_rya CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE distribuidora_rya;

-- Catálogo de tipos de bebidas alcohólicas
CREATE TABLE tipo_alcohol (
                              id_tipo      INT          NOT NULL,
                              descripcion  VARCHAR(30)  NOT NULL,
                              CONSTRAINT pk_tipo_alcohol PRIMARY KEY (id_tipo),
                              CONSTRAINT uq_tipo_alcohol_descripcion UNIQUE (descripcion)
);

-- Bebidas alcohólicas registradas.
-- lupulo, color y tiene_gas se usan solo para Cerveza;
-- es_rectificada se usa solo para Pisco;
-- ano_anejamiento se usa solo para Ron.
CREATE TABLE alcohol (
                         id                  INT           NOT NULL AUTO_INCREMENT,
                         id_tipo             INT           NOT NULL,
                         marca               VARCHAR(100)  NOT NULL,
                         nombre              VARCHAR(100)  NOT NULL,
                         mililitros          INT           NOT NULL,
                         porcentaje_alcohol  DOUBLE        NOT NULL,
                         lupulo              VARCHAR(50)   NULL,
                         color               VARCHAR(50)   NULL,
                         tiene_gas           BOOLEAN       NULL,
                         es_rectificada      BOOLEAN       NULL,
                         ano_anejamiento     INT           NULL,
                         es_enviado_frecuentemente BOOLEAN NULL,
                         CONSTRAINT pk_alcohol PRIMARY KEY (id),
                         CONSTRAINT fk_alcohol_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_alcohol (id_tipo),
                         CONSTRAINT ck_alcohol_mililitros CHECK (mililitros > 0),
                         CONSTRAINT ck_alcohol_porcentaje CHECK (porcentaje_alcohol BETWEEN 0 AND 100)
);

-- Datos iniciales
INSERT INTO tipo_alcohol (id_tipo, descripcion) VALUES (1, 'Cerveza');
INSERT INTO tipo_alcohol (id_tipo, descripcion) VALUES (2, 'Pisco');
INSERT INTO tipo_alcohol (id_tipo, descripcion) VALUES (3, 'Ron');