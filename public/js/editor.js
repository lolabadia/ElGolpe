// Editor de mapas (issue #61): se pinta haciendo clic y se guarda con PUT /museos/{id}/mapa.
// Las casillas tienen el mismo texto que en el mapa: "#", ".", "B", "D", "L", "P", "E", "S", "O", "G1,2", "C1,1"...

const TAM = 28; // tamaño de cada casilla, en píxeles
const colores = { "#": "#333", ".": "#eee", "B": "#b5835a", "E": "#9f9", "S": "#9cf", "O": "#fd5", "D": "#8b4513", "L": "#ff0", "P": "#36c" };

let museoId = 0;
let casillas = []; // casillas[y][x]

async function cargarMuseos() {
    const desplegable = document.getElementById("museo");
    try {
        const res = await fetch(API + "/museos");
        const museos = await res.json();
        museos.forEach(function (m) {
            const opcion = document.createElement("option");
            opcion.value = m.id;
            opcion.textContent = m.nombre;
            desplegable.appendChild(opcion);
        });
        cargarMapa();
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

async function cargarMapa() {
    mostrarMensaje("");
    museoId = document.getElementById("museo").value;
    try {
        const res = await fetch(API + "/museos/" + museoId);
        const museo = await res.json();
        casillas = museo.mapa.map(function (fila) {
            return fila.split(" ");
        });
        dibujar();
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

// Las filas como las espera el servidor: casillas separadas por espacios
function filas() {
    return casillas.map(function (fila) {
        return fila.join(" ");
    });
}

function dibujar() {
    const mapa = document.getElementById("mapa");
    mapa.innerHTML = "";
    casillas.forEach(function (fila, y) {
        const divFila = document.createElement("div");
        divFila.style.height = TAM + "px";
        divFila.style.whiteSpace = "nowrap";
        fila.forEach(function (casilla, x) {
            const celda = document.createElement("span");
            celda.style.cssText = "display:inline-block;width:" + TAM + "px;height:" + TAM + "px;" +
                "line-height:" + TAM + "px;text-align:center;font:bold 9px monospace;cursor:pointer;" +
                "outline:1px solid #ccc;";
            celda.style.background = colores[casilla] || "#eee";
            if (casilla.indexOf(",") > 0) {
                // vigilante: se escribe G1,2 para ver el orden del camino
                const esGuardia = casilla[0] === "G";
                celda.style.background = esGuardia ? "#fcc" : "#e5d4f2";
                celda.style.color = esGuardia ? "red" : "purple";
                celda.textContent = casilla;
            } else if (casilla === "E" || casilla === "S" || casilla === "O") {
                celda.textContent = casilla;
            }
            celda.addEventListener("click", function () {
                pintar(x, y);
            });
            divFila.appendChild(celda);
        });
        mapa.appendChild(divFila);
    });

    // para copiar en esquema.sql
    document.getElementById("texto").value = filas().map(function (fila) {
        return "'" + fila + "',";
    }).join("\n");
}

function pintar(x, y) {
    const alto = casillas.length;
    const ancho = casillas[0].length;
    if (x === 0 || y === 0 || x === ancho - 1 || y === alto - 1) return; // el borde siempre es pared

    const herramienta = document.getElementById("herramienta").value;
    const anterior = casillas[y][x];

    // primero se quita lo que habia; si era un vigilante, se renumeran sus otras casillas
    casillas[y][x] = ".";
    if (anterior.indexOf(",") > 0) renumerar(anterior.split(",")[0]);

    let nueva = herramienta;
    if (herramienta === "E" || herramienta === "S" || herramienta === "O") {
        quitar(herramienta); // solo puede haber una
    } else if (herramienta === "G" || herramienta === "C") {
        const nombre = herramienta + document.getElementById("numero").value;
        nueva = nombre + "," + (buscar(nombre).length + 1); // la siguiente casilla del camino
    }
    casillas[y][x] = nueva;
    dibujar();
}

// Cambia por suelo todas las casillas con ese texto
function quitar(texto) {
    casillas.forEach(function (fila) {
        fila.forEach(function (casilla, x) {
            if (casilla === texto) fila[x] = ".";
        });
    });
}

// Las casillas de un vigilante (por ejemplo "G1"), ordenadas por su numero
function buscar(nombre) {
    const sitios = [];
    casillas.forEach(function (fila, y) {
        fila.forEach(function (casilla, x) {
            if (casilla.startsWith(nombre + ",")) sitios.push({ x: x, y: y, numero: parseInt(casilla.split(",")[1]) });
        });
    });
    sitios.sort(function (a, b) {
        return a.numero - b.numero;
    });
    return sitios;
}

// Vuelve a numerar 1, 2, 3... sin huecos y en el mismo orden
function renumerar(nombre) {
    buscar(nombre).forEach(function (s, i) {
        casillas[s.y][s.x] = nombre + "," + (i + 1);
    });
}

async function guardar() {
    try {
        const res = await fetch(API + "/museos/" + museoId + "/mapa", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ filas: filas() })
        });
        if (res.status === 200) mostrarMensaje("Guardado", "ok");
        else if (res.status === 404) mostrarMensaje("Ese museo no existe.");
        else mostrarMensaje(await res.text());
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

document.getElementById("museo").addEventListener("change", cargarMapa);
document.getElementById("guardar").addEventListener("click", guardar);
cargarMuseos();
