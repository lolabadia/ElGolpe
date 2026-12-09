# Despliegue de El Golpe en la maquina de la asignatura (dsa3.upc.edu)

> Preparado pero **todavia no probado en la maquina real**. Los pasos pueden necesitar algun retoque.

## Idea
Es el mismo servidor de siempre (Jersey + Grizzly) pero arrancado en `dsa3.upc.edu`. No hay Docker:
se clona el repo y se arranca con Maven. La web (`public/`) la sirve el propio servidor.

## Que se ha cambiado en el codigo
- `Main.java` escucha en `0.0.0.0` (acepta conexiones de otros ordenadores, no solo del propio).
- Puerto y nombre publico por variables de entorno: `SERVER_PORT` (8080 por defecto) y `SERVER_PUBLIC_HOST`
  (para que Swagger apunte a la direccion buena).
- Si no hay teclado (`nohup`, `screen`), el servidor ya no se apaga solo.
- Swagger usa una URL relativa (`/dsaApp/swagger.json`).
- `start_server.sh`: comprueba `conf/db.properties` y que el puerto este libre, y arranca con Maven.
- Android: `ApiClient` tiene `USAR_PRODUCCION` para cambiar de `10.0.2.2` a `dsa3.upc.edu`.

## Pasos en el servidor
```bash
ssh usuario@dsa3.upc.edu
git clone https://github.com/lolabadia/ElGolpe.git
cd ElGolpe

# 1. Base de datos (una vez). El esquema NO crea la base, hay que crearla antes
sudo mariadb -e "CREATE DATABASE IF NOT EXISTS elgolpe CHARACTER SET utf8mb4;"
sudo mariadb elgolpe < src/main/resources/esquema.sql

# 2. Datos de conexion (este fichero no va a git)
cp conf/db.properties.example conf/db.properties
nano conf/db.properties          # usuario y password de MariaDB

# 3. Arrancar (se queda en marcha aunque cierres el SSH)
SERVER_PUBLIC_HOST=dsa3.upc.edu:8080 nohup ./start_server.sh > server.log 2>&1 &
tail -f server.log               # esperar a "Jersey app started"
```
Si el 8080 esta ocupado por otro grupo: `SERVER_PORT=8081 SERVER_PUBLIC_HOST=dsa3.upc.edu:8081 ...`

## Comprobar (desde otro ordenador)
- Web: `http://dsa3.upc.edu:8080/`
- Swagger: `http://dsa3.upc.edu:8080/swagger/`

## Parar o actualizar
```bash
pkill -f exec:java               # parar
git pull                         # actualizar
# y volver a arrancar con el paso 3
```
Si el esquema cambia, volver a ejecutar `sudo mariadb elgolpe < src/main/resources/esquema.sql` (se puede repetir sin perder datos).

## Android
En `android/.../api/ApiClient.java` poner `USAR_PRODUCCION = true` (y el puerto correcto) antes de generar la app para la demo.
El manifest ya tiene `usesCleartextTraffic="true"` porque el servidor va por http.
