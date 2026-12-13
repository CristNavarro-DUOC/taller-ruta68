
DROP DATABASE IF EXISTS taller_ruta68;
CREATE DATABASE taller_ruta68 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taller_ruta68;

-- ------------------------------ Cliente ------------------------------
CREATE TABLE cliente (
    id        INT          NOT NULL AUTO_INCREMENT,
    rut       VARCHAR(10)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE = InnoDB;

-- ------------------------------ Vehículo -----------------------------
CREATE TABLE vehiculo (
    id         INT          NOT NULL AUTO_INCREMENT,
    patente    VARCHAR(6)   NOT NULL,
    marca      VARCHAR(30)  NOT NULL,
    modelo     VARCHAR(30)  NOT NULL,
    anio       SMALLINT     NOT NULL,
    id_cliente INT          NOT NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (id),
    CONSTRAINT uq_vehiculo_patente UNIQUE (patente),
    CONSTRAINT fk_vehiculo_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_vehiculo_anio CHECK (anio >= 1980),
    CONSTRAINT ck_vehiculo_patente CHECK (patente REGEXP '^([A-Z]{4}[0-9]{2}|[A-Z]{2}[0-9]{4})$')
) ENGINE = InnoDB;

-- ------------------- Orden de servicio (elemento principal) -----------
CREATE TABLE orden_servicio (
    codigo        CHAR(7)     NOT NULL,
    tipo          VARCHAR(12) NOT NULL,
    id_vehiculo   INT         NOT NULL,
    kilometraje   INT         NOT NULL,
    fecha_ingreso DATE        NOT NULL,
    estado        VARCHAR(15) NOT NULL DEFAULT 'INGRESADA',
    CONSTRAINT pk_orden_servicio PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_vehiculo FOREIGN KEY (id_vehiculo) REFERENCES vehiculo (id),
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^OT-[0-9]{4}$'),
    CONSTRAINT ck_orden_tipo CHECK (tipo IN ('MANTENCION', 'REPARACION', 'REVISION')),
    CONSTRAINT ck_orden_km CHECK (kilometraje BETWEEN 0 AND 999999),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('INGRESADA', 'EN_REPARACION', 'LISTA', 'ENTREGADA'))
) ENGINE = InnoDB;

-- ----------- Detalle propio de cada tipo (herencia: una tabla por subclase) -----------
CREATE TABLE mantencion_preventiva (
    codigo           CHAR(7)     NOT NULL,
    tipo_aceite      VARCHAR(15) NOT NULL,
    cantidad_filtros TINYINT     NOT NULL,
    CONSTRAINT pk_mantencion PRIMARY KEY (codigo),
    CONSTRAINT fk_mantencion_orden FOREIGN KEY (codigo) REFERENCES orden_servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_mantencion_aceite CHECK (tipo_aceite IN ('MINERAL', 'SEMISINTETICO', 'SINTETICO')),
    CONSTRAINT ck_mantencion_filtros CHECK (cantidad_filtros BETWEEN 1 AND 4)
) ENGINE = InnoDB;

CREATE TABLE reparacion_mecanica (
    codigo           CHAR(7)     NOT NULL,
    horas_trabajo    TINYINT     NOT NULL,
    sistema_afectado VARCHAR(15) NOT NULL,
    CONSTRAINT pk_reparacion PRIMARY KEY (codigo),
    CONSTRAINT fk_reparacion_orden FOREIGN KEY (codigo) REFERENCES orden_servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_reparacion_horas CHECK (horas_trabajo BETWEEN 1 AND 40),
    CONSTRAINT ck_reparacion_sistema CHECK (sistema_afectado IN ('MOTOR', 'FRENOS', 'SUSPENSION', 'TRANSMISION'))
) ENGINE = InnoDB;

CREATE TABLE revision_electrica (
    codigo            CHAR(7)     NOT NULL,
    puntos_revision   TINYINT     NOT NULL,
    nivel_complejidad VARCHAR(15) NOT NULL,
    CONSTRAINT pk_revision PRIMARY KEY (codigo),
    CONSTRAINT fk_revision_orden FOREIGN KEY (codigo) REFERENCES orden_servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_revision_puntos CHECK (puntos_revision BETWEEN 1 AND 20),
    CONSTRAINT ck_revision_nivel CHECK (nivel_complejidad IN ('BASICO', 'INTERMEDIO', 'AVANZADO'))
) ENGINE = InnoDB;

-- ------------------------- Datos ficticios de ejemplo ----------------
INSERT INTO cliente (rut, nombre, telefono) VALUES
    ('12345678-5', 'Juan Pérez',     '912345678'),
    ('15678234-3', 'María González', '987654321'),
    ('9876543-3',  'Pedro Soto',     '223456789');

INSERT INTO vehiculo (patente, marca, modelo, anio, id_cliente) VALUES
    ('KLRT45', 'Toyota',    'Yaris',  2018, 1),
    ('HJFG21', 'Hyundai',   'Tucson', 2020, 2),
    ('BX1234', 'Chevrolet', 'Spark',  2010, 3);

INSERT INTO orden_servicio (codigo, tipo, id_vehiculo, kilometraje, fecha_ingreso, estado) VALUES
    ('OT-0001', 'MANTENCION', 1, 45200, CURDATE() - INTERVAL 20 DAY, 'ENTREGADA'),
    ('OT-0002', 'REPARACION', 2, 38900, CURDATE() - INTERVAL 5 DAY,  'EN_REPARACION'),
    ('OT-0003', 'REVISION',   3, 120400, CURDATE() - INTERVAL 1 DAY, 'INGRESADA'),
    ('OT-0004', 'MANTENCION', 1, 50100, CURDATE() - INTERVAL 3 DAY,  'LISTA');

INSERT INTO mantencion_preventiva (codigo, tipo_aceite, cantidad_filtros) VALUES
    ('OT-0001', 'SEMISINTETICO', 2),
    ('OT-0004', 'SINTETICO', 3);

INSERT INTO reparacion_mecanica (codigo, horas_trabajo, sistema_afectado) VALUES
    ('OT-0002', 4, 'FRENOS');

INSERT INTO revision_electrica (codigo, puntos_revision, nivel_complejidad) VALUES
    ('OT-0003', 6, 'INTERMEDIO');

