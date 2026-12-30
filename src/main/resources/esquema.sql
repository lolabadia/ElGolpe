-- Esquema de la base de datos de El Golpe.
-- Se puede ejecutar varias veces: no borra datos existentes.
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    monedas INT NOT NULL
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS objeto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255),
    precio INT NOT NULL,
    efecto VARCHAR(30) NOT NULL
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS entrada_inventario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuarioId INT NOT NULL,
    objetoId INT NOT NULL,
    cantidad INT NOT NULL,
    UNIQUE KEY usuario_objeto (usuarioId, objetoId),
    FOREIGN KEY (usuarioId) REFERENCES usuario (id),
    FOREIGN KEY (objetoId) REFERENCES objeto (id)
) DEFAULT CHARSET = utf8mb4;

-- Bases antiguas: entrada_inventario tenia PRIMARY KEY (usuarioId, objetoId) y no tenia id (issue #25).
-- Primero el UNIQUE (la clave foranea de usuarioId usa ese indice), despues se cambia la clave primaria.
-- Solo se hace si falta la columna id, asi el script se puede ejecutar varias veces sin perder datos.
ALTER TABLE entrada_inventario ADD UNIQUE KEY IF NOT EXISTS usuario_objeto (usuarioId, objetoId);
SET @sinId = (SELECT COUNT(*) = 0 FROM information_schema.COLUMNS
              WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'entrada_inventario' AND COLUMN_NAME = 'id');
SET @sql = IF(@sinId,
              'ALTER TABLE entrada_inventario DROP PRIMARY KEY, ADD COLUMN id INT AUTO_INCREMENT PRIMARY KEY FIRST',
              'DO 0');
PREPARE migrar FROM @sql;
EXECUTE migrar;
DEALLOCATE PREPARE migrar;

CREATE TABLE IF NOT EXISTS compra (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuarioId INT NOT NULL,
    objetoId INT NOT NULL,
    cantidad INT NOT NULL,
    precioTotal INT NOT NULL,
    fecha VARCHAR(10) NOT NULL,
    FOREIGN KEY (usuarioId) REFERENCES usuario (id),
    FOREIGN KEY (objetoId) REFERENCES objeto (id)
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS museo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    dificultad INT NOT NULL,
    ancho INT NOT NULL,
    alto INT NOT NULL,
    mapa TEXT,
    recompensa INT NOT NULL,
    nombreObra VARCHAR(100)
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS vigilante (
    id INT AUTO_INCREMENT PRIMARY KEY,
    museoId INT NOT NULL,
    tipo VARCHAR(10) NOT NULL CHECK (tipo IN ('GUARDIA', 'CAMARA')),
    x INT NOT NULL,
    y INT NOT NULL,
    direccion VARCHAR(10),
    ruta TEXT,
    FOREIGN KEY (museoId) REFERENCES museo (id)
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS partida (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuarioId INT NOT NULL,
    museoId INT NOT NULL,
    exito BOOLEAN NOT NULL,
    tiempoSegundos INT NOT NULL,
    monedasGanadas INT NOT NULL,
    fecha VARCHAR(10) NOT NULL,
    FOREIGN KEY (usuarioId) REFERENCES usuario (id),
    FOREIGN KEY (museoId) REFERENCES museo (id)
) DEFAULT CHARSET = utf8mb4;

-- Catalogo de la tienda
INSERT IGNORE INTO objeto (id, nombre, descripcion, precio, efecto) VALUES
    (1, 'Ganzúa', 'Abre puertas cerradas', 50, 'ABRIR_PUERTA'),
    (2, 'Bomba de humo', 'Te da una vida extra', 120, 'VIDA_EXTRA'),
    (3, 'Zapatillas silenciosas', 'Te mueves mas rapido', 200, 'MAS_VELOCIDAD');

-- Museos (issue #9). Los mapas tienen el formato del juego de Unity (issue #58, ver unity/Assets/ElGolpe/Mapa.cs
-- y src/main/java/edu/upc/dsa/util/Mapa.java): 'alto' filas de 'ancho' casillas separadas por espacios.
--   # pared   . suelo   B caja   E entrada   S salida   O la obra que se roba   D puerta
--   L cuadro de luz   P puerta electrica (se abre estando 3 segundos en las L)
--   G1,1 G1,2...  camino del guardia 1, en orden (va y vuelve)
--   C1,1 es la camara 1 y C1,2 C1,3... las casillas hacia donde mira
-- Los pasillos tienen que ser de 2 casillas o mas.
-- ON DUPLICATE KEY UPDATE: si el museo ya existe se le pone el mapa nuevo.
INSERT INTO museo (id, nombre, dificultad, ancho, alto, mapa, recompensa, nombreObra) VALUES
    (1, 'BCBL', 1, 22, 14, CONCAT_WS(CHAR(10),
        '# # # # # # # # # # # # # # # # # # # # # #',
        '# E . . . . . . . . . . . . . . . . . . . #',
        '# . S . . . . . . . . . . . . . . . . . . #',
        '# . . # # # # # # # # . . # # # # # # P P #',
        '# . . # # # # # # # # . . # # # # # # . . #',
        '# . . G1,1 . . . . . . . G1,2 . # # . . . . . . #',
        '# . . . . . . . . . . . . # # . . . . . . #',
        '# . . # # # # # # # # . . . . . . # # . . #',
        '# . . # # # # # # # # . . . . C1,2 C1,3 # # . . #',
        '# . . # # . . . . # # . . # # C1,1 . # # . . #',
        '# . . # # . . . . # # . . # # . . # # . . #',
        '# L L . . . . . . # # . . # # . . . . . . #',
        '# L L . . . . . . # # . . # # . . . . . O #',
        '# # # # # # # # # # # # # # # # # # # # # #'), 150, 'La Dama Azul'),
    (2, 'EESAB', 2, 22, 14, CONCAT_WS(CHAR(10),
        '# # # # # # # # # # # # # # # # # # # # # #',
        '# E . . . B . . . . . C1,4 C1,1 # G2,1 . . . . C2,2 C2,1 #',
        '# . S . . B . . . . . C1,3 C1,2 # . . . . . . C2,3 #',
        '# . . . . . . . . . . . . # . . . B . . . #',
        '# . . # # # # # # # B . . # . . . # . . . #',
        '# . . # # . . . . . . . . # . . . # . B B #',
        '# . . # # G1,2 . . . . . . G1,1 # . . . # . . . #',
        '# . . # # . . . . . . . . # G2,2 . . # . . . #',
        '# D D # # . . . B # # # # # . . . # . . . #',
        '# . . . . . . . . . . . . . . . . P . . L #',
        '# . . . . . . . . . . . . . . . . P . . . #',
        '# . . . # . . . . . . . . . . . . # . . O #',
        '# . . . # G1,3 . . . . . . . G1,4 . . . # . . . #',
        '# # # # # # # # # # # # # # # # # # # # # #'), 300, 'El Retrato'),
    (3, 'EETAC', 3, 22, 14, CONCAT_WS(CHAR(10),
        '# # # # # # # # # # # # # # # # # # # # # #',
        '# E . . . . . # # G1,1 . . . . . . . . . G1,2 . #',
        '# . S . . . . # # . . . . . . . . . . . . #',
        '# G3,1 . # # . . # # . . # # # # # # # # . . #',
        '# . . # # . . # # . . # # # # # # # # . . #',
        '# . . # # C1,1 C1,2 . . . . # # G2,1 . . . . . G2,2 . #',
        '# . . # # . C1,3 . . . . # # . . . . . . . . #',
        '# . . # # # # # # # # . . # # . . # # # # #',
        '# . . # # # # # # # # . . # # . . # # # # #',
        '# G3,2 . . . . D . . . . . . # # C2,1 . . . . . #',
        '# . . . . . D . . . . . . # # C2,2 C2,3 . . . . #',
        '# . . # # # # # # # # # # # # . . . . . . #',
        '# . . # # # # # # # # # # # # . . . O . . #',
        '# # # # # # # # # # # # # # # # # # # # # #'), 500, 'El Códice Perdido'),
    (4, 'RDIT', 4, 26, 16, CONCAT_WS(CHAR(10),
        '# # # # # # # # # # # # # # # # # # # # # # # # # #',
        '# . . . . . . . . . . . . . . . . . # # # # # # # #',
        '# . . . . . . . . G2,1 . . . . . . . G2,2 # # # # # # # #',
        '# . . . . # # # . . . . # # . . # # # # # # # # # #',
        '# E . . . # G1,1 . . . . . . . . . . G1,2 . . B . . . . #',
        '# . S # # # G1,5 . . . B . . . . . . . . . B . . . . #',
        '# . . # # # . . # # # # # # # # . . . . . . . . . #',
        '# . . . . . . . # # # # # # # # . . . . . . . . . #',
        '# . . . . . . . # # # # # # # # . . # # # . . # # #',
        '# . . # # # . . . . . . . . B . . . # . . . . . . #',
        '# . . # # # . . . . . . . . . . . . D . . . . . . #',
        '# . . # # # G1,4 . . . . . . . . . . G1,3 D . . . . . . #',
        '# . . # . . . # . . # # C1,3 . # # # # # . . B B . . #',
        '# . . . . . . . . . # # . . . . . . C1,2 . . . . O . #',
        '# . . . . B . . . . # # C1,1 . . . . . . . . . . . . #',
        '# # # # # # # # # # # # # # # # # # # # # # # # # #'), 800, 'El Prisma de Luz'),
    (5, 'CTTC', 5, 28, 18, CONCAT_WS(CHAR(10),
        '# # # # # # # # # # # # # # # # # # # # # # # # # # # #',
        '# L L . . B . . . . . . . . . . . . . . . P . . . . O #',
        '# L L . . B . . . . . . . . . . . . . . . P . . . . . #',
        '# . . . . . . . B . . . # # # # # # # . . # C1,2 . . . . #',
        '# . . . . . . . B . . . # # # # # # # . . # B . . . . #',
        '# . . # # # # # . . . . # # # # # # # . . # B . . . C1,1 #',
        '# . . # # # # # . . . . # # # # # # # . . # # C1,3 . # # #',
        '# . . # # # G1,1 . . . . . . G2,3 G1,2 . . . . . . G2,4 # . . . . #',
        '# . . . . . G1,5 . . . . . . . . . . . . . . . # C2,2 . . . #',
        '# . . . . . . . # # # # # . . # . . # # . . # B . . . #',
        '# . . # # # . . # # # # # . . # . . # # . . # B . . . #',
        '# . . # # # . . . . . . . . . . . . . . . G2,5 C2,3 . . . . #',
        '# . . # # # G1,4 . . . . . . G2,2 G1,3 . . . . . . G2,1 . . . . C2,1 #',
        '# . . E . # # # # # # # . . # # # # # . . # # # . . # #',
        '# . . . S # # # # . . . . . # # # # # . . # # # . . # #',
        '# . . . . . . . . . . . . . . . . . . . . . . . . . . #',
        '# . . . . . . . . . B . . . . . . . . . . . . . . . . #',
        '# # # # # # # # # # # # # # # # # # # # # # # # # # # #'), 1200, 'La Maqueta de Oro')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), dificultad = VALUES(dificultad), ancho = VALUES(ancho),
    alto = VALUES(alto), mapa = VALUES(mapa), recompensa = VALUES(recompensa), nombreObra = VALUES(nombreObra);

-- Los vigilantes ahora van dentro del mapa: se borran los de la tabla que habia antes (issue #58).
DELETE FROM vigilante WHERE museoId IN (1, 2, 3);