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

-- Museos (issue #9). El mapa son 'alto' filas de 'ancho' caracteres unidas con salto de linea:
--   # pared   . suelo   E entrada del jugador   O la obra que se roba
-- ON DUPLICATE KEY UPDATE: si el museo ya existe (con el mapa vacio de antes) se le pone el mapa.
INSERT INTO museo (id, nombre, dificultad, ancho, alto, mapa, recompensa, nombreObra) VALUES
    (1, 'BCBL', 1, 12, 8, CONCAT_WS(CHAR(10),
        '############',
        '#E.........#',
        '#.####.###.#',
        '#......#...#',
        '#.####...#.#',
        '#.#..#.#.#.#',
        '#....#.#..O#',
        '############'), 150, 'La Dama Azul'),
    (2, 'EESAB', 2, 12, 8, CONCAT_WS(CHAR(10),
        '############',
        '#E.....#...#',
        '#.####.#.#.#',
        '#.#....#.#.#',
        '#.#.####.#.#',
        '#.#......#.#',
        '#.########O#',
        '############'), 300, 'El Retrato'),
    (3, 'EETAC', 3, 12, 8, CONCAT_WS(CHAR(10),
        '############',
        '#E..#......#',
        '#.#.#.####.#',
        '#.#...#....#',
        '#.####.#.###',
        '#......#...#',
        '#.######.O.#',
        '############'), 500, 'El Códice Perdido')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), dificultad = VALUES(dificultad), ancho = VALUES(ancho),
    alto = VALUES(alto), mapa = VALUES(mapa), recompensa = VALUES(recompensa), nombreObra = VALUES(nombreObra);

-- Vigilantes. x = columna, y = fila (desde 0, arriba a la izquierda), siempre sobre suelo.
-- GUARDIA: camina de un punto a otro de 'ruta' ("x,y;x,y"). CAMARA: fija, solo mira hacia 'direccion'.
INSERT IGNORE INTO vigilante (id, museoId, tipo, x, y, direccion, ruta) VALUES
    (1, 1, 'GUARDIA', 2, 3, 'ESTE', '2,3;6,3'),
    (2, 1, 'CAMARA', 8, 5, 'NORTE', ''),
    (3, 2, 'GUARDIA', 3, 3, 'ESTE', '3,3;6,3'),
    (4, 2, 'GUARDIA', 8, 1, 'SUR', '8,1;8,4'),
    (5, 2, 'CAMARA', 4, 1, 'ESTE', ''),
    (6, 2, 'CAMARA', 10, 2, 'SUR', ''),
    (7, 3, 'GUARDIA', 5, 1, 'ESTE', '5,1;10,1'),
    (8, 3, 'GUARDIA', 7, 3, 'ESTE', '7,3;10,3'),
    (9, 3, 'GUARDIA', 1, 2, 'SUR', '1,2;1,5'),
    (10, 3, 'CAMARA', 3, 3, 'ESTE', ''),
    (11, 3, 'CAMARA', 8, 5, 'SUR', '');
