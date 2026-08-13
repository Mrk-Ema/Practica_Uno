-- Si no existe el esquema, lo crea
CREATE DATABASE IF NOT EXISTS javabeans_cafe;

USE javabeans_cafe;

-- Tabla empleado
CREATE TABLE IF NOT EXISTS empleado (
    dpi                VARCHAR(13)  NOT NULL,
    nombre_completo    VARCHAR(60)  NOT NULL,
    rol                ENUM('MESERO','COCINA','BARISTA','ADMINISTRADOR') NOT NULL,
    jornada            ENUM('MATUTINA','VESPERTINA','NOCTURNA') NOT NULL,
    salario            DECIMAL(10,2) NOT NULL,
    fecha_contratacion DATE NOT NULL,
    estado             BOOLEAN DEFAULT TRUE,
    CONSTRAINT PK_EMPLEADO PRIMARY KEY (dpi),
    CONSTRAINT UQ_EMPLEADO_NOMBRE UNIQUE (nombre_completo)
);

-- Tabla nomina
CREATE TABLE IF NOT EXISTS nomina (
    codigo        INT AUTO_INCREMENT NOT NULL,
    dpi_empleado  VARCHAR(13) NOT NULL,
    fecha_emision DATE NOT NULL,
    tipo          ENUM('QUINCENA','FIN_DE_MES') NOT NULL,
    monto         DECIMAL(10,2) NOT NULL,
    estado        ENUM('PENDIENTE','PAGADO') DEFAULT 'PENDIENTE',
    CONSTRAINT PK_NOMINA PRIMARY KEY (codigo),
    CONSTRAINT FK_NOMINA_EMPLEADO FOREIGN KEY (dpi_empleado)
        REFERENCES empleado(dpi) ON DELETE RESTRICT
);

-- Tabla mesa
CREATE TABLE IF NOT EXISTS mesa (
    numero    INT NOT NULL,
    capacidad INT NOT NULL,
    estado    ENUM('LIBRE','OCUPADA') DEFAULT 'LIBRE',
    CONSTRAINT PK_MESA PRIMARY KEY (numero)
);

-- Tabla producto
CREATE TABLE IF NOT EXISTS producto (
    codigo    INT AUTO_INCREMENT NOT NULL,
    nombre    VARCHAR(45) NOT NULL,
    categoria ENUM('BEBIDA_CALIENTE','BEBIDA_FRIA','POSTRE','COMIDA') NOT NULL,
    precio    DECIMAL(10,2) NOT NULL,
    foto      LONGBLOB,
    CONSTRAINT PK_PRODUCTO PRIMARY KEY (codigo)
);

-- Tabla insumo
CREATE TABLE IF NOT EXISTS insumo (
    codigo       INT AUTO_INCREMENT NOT NULL,
    nombre       VARCHAR(45) NOT NULL,
    unidad       VARCHAR(10) NOT NULL,
    stock        DECIMAL(10,2) NOT NULL,
    stock_minimo DECIMAL(10,2) NOT NULL,
    costo        DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_INSUMO PRIMARY KEY (codigo)
);

-- Tabla receta
CREATE TABLE IF NOT EXISTS receta (
    codigo_producto INT NOT NULL,
    codigo_insumo   INT NOT NULL,
    cantidad        DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_RECETA PRIMARY KEY (codigo_producto, codigo_insumo),
    CONSTRAINT FK_RECETA_PRODUCTO FOREIGN KEY (codigo_producto)
        REFERENCES producto(codigo) ON DELETE CASCADE,
    CONSTRAINT FK_RECETA_INSUMO FOREIGN KEY (codigo_insumo)
        REFERENCES insumo(codigo) ON DELETE RESTRICT
);

-- Tabla compra_insumo
CREATE TABLE IF NOT EXISTS compra_insumo (
    codigo        INT AUTO_INCREMENT NOT NULL,
    codigo_insumo INT NOT NULL,
    fecha         DATETIME NOT NULL,
    cantidad      DECIMAL(10,2) NOT NULL,
    costo_total   DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_COMPRA_INSUMO PRIMARY KEY (codigo),
    CONSTRAINT FK_COMPRA_INSUMO FOREIGN KEY (codigo_insumo)
        REFERENCES insumo(codigo) ON DELETE RESTRICT
);

-- Tabla cuenta
CREATE TABLE IF NOT EXISTS cuenta (
    codigo              INT AUTO_INCREMENT NOT NULL,
    numero_mesa         INT NOT NULL,
    dpi_mesero          VARCHAR(13) NOT NULL,
    fecha_hora_apertura DATETIME NOT NULL,
    fecha_hora_cierre   DATETIME NULL,
    estado              ENUM('ABIERTA','PAGADA') DEFAULT 'ABIERTA',
    propina             DECIMAL(10,2) DEFAULT 0,
    total               DECIMAL(10,2) DEFAULT 0,
    CONSTRAINT PK_CUENTA PRIMARY KEY (codigo),
    CONSTRAINT FK_CUENTA_MESA FOREIGN KEY (numero_mesa)
        REFERENCES mesa(numero) ON DELETE RESTRICT,
    CONSTRAINT FK_CUENTA_EMPLEADO FOREIGN KEY (dpi_mesero)
        REFERENCES empleado(dpi) ON DELETE RESTRICT
);

-- Tabla detalle_cuenta
CREATE TABLE IF NOT EXISTS detalle_cuenta (
    codigo          INT AUTO_INCREMENT NOT NULL,
    codigo_cuenta   INT NOT NULL,
    codigo_producto INT NOT NULL,
    cantidad        INT NOT NULL,
    subtotal        DECIMAL(10,2) NOT NULL,
    CONSTRAINT PK_DETALLE_CUENTA PRIMARY KEY (codigo),
    CONSTRAINT FK_DETALLE_CUENTA FOREIGN KEY (codigo_cuenta)
        REFERENCES cuenta(codigo) ON DELETE CASCADE,
    CONSTRAINT FK_DETALLE_PRODUCTO FOREIGN KEY (codigo_producto)
        REFERENCES producto(codigo) ON DELETE RESTRICT
);