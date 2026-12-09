#!/bin/bash
# Arranca el servidor de El Golpe. Uso:  ./start_server.sh
# Opcional: SERVER_PORT=8081 SERVER_PUBLIC_HOST=dsa3.upc.edu:8081 ./start_server.sh
cd "$(dirname "$0")" || exit 1

export SERVER_PORT="${SERVER_PORT:-8080}"

if [ ! -f conf/db.properties ]; then
    echo "Falta conf/db.properties: copia conf/db.properties.example y pon el usuario y la contrasena de MariaDB."
    exit 1
fi

if (echo > /dev/tcp/127.0.0.1/"$SERVER_PORT") 2>/dev/null; then
    echo "El puerto $SERVER_PORT ya esta ocupado. Prueba con otro: SERVER_PORT=8081 ./start_server.sh"
    exit 1
fi

echo "Arrancando en el puerto $SERVER_PORT..."
exec mvn -q clean compile exec:java
