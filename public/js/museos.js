// Página de museos: lista (GET /museos) y detalle con mapa y vigilantes (GET /museos/{id}).
// No hace falta estar logueado para ver los museos.

const TAM = 28; // tamaño de cada casilla del mapa, en píxeles

function crearFila(m) {
    const fila = document.createElement("tr");
    fila.innerHTML =
        "<td>" + m.nombre + "</td>" +
        "<td>" + "★".repeat(m.dificultad) + "</td>" +
        "<td>" + m.nombreObra + "</td>" +
        "<td>" + m.recompensa + " monedas</td>" +
        "<td><button>Ver mapa</button></td>";
    fila.querySelector("button").addEventListener("click", function () {
        verMuseo(m.id);
    });
    return fila;
}

async function cargarMuseos() {
    const tabla = document.getElementById("tablaMuseos");
    try {
        const res = await fetch(API + "/museos");
        const museos = await res.json();
        tabla.innerHTML = "";
        museos.forEach(function (m) {
            tabla.appendChild(crearFila(m));
        });
    } catch (err) {
        tabla.innerHTML = "<tr><td colspan='5'>No se puede conectar con el servidor.</td></tr>";
    }
}

// Dibuja el mapa. Cada fila trae las casillas separadas por espacios, con el formato del juego:
// # pared, . suelo, B caja, E entrada, S salida, O obra, D puerta,
// L cuadro de luz, P puerta eléctrica,
// G1,1 G1,2... camino del guardia 1 y C1,1 la camara 1 (C1,2... hacia donde mira).
function dibujarMapa(museo) {
    const mapa = document.getElementById("mapa");
    mapa.innerHTML = "";
    if (museo.mapa.length === 0) {
        mapa.textContent = "Este museo todavía no tiene mapa.";
        return;
    }

    const colores = { "#": "#333", ".": "#eee", "B": "#b5835a", "E": "#9f9", "S": "#9cf", "O": "#fd5", "D": "#8b4513", "L": "#ff0", "P": "#36c" };
    const tabla = document.createElement("div");
    tabla.style.display = "inline-block";
    museo.mapa.forEach(function (fila, y) {
        const divFila = document.createElement("div");
        divFila.style.height = TAM + "px";
        divFila.style.whiteSpace = "nowrap";
        fila.split(" ").forEach(function (casilla) {
            const celda = document.createElement("span");
            celda.style.cssText = "display:inline-block;width:" + TAM + "px;height:" + TAM + "px;" +
                "line-height:" + TAM + "px;text-align:center;font:bold 12px monospace;";
            celda.style.background = colores[casilla] || "#eee";
            if (casilla.indexOf(",") > 0) {
                // casilla de un vigilante: en la primera se pone su nombre (G1, C1) y el resto se colorea
                const partes = casilla.split(",");
                const esGuardia = partes[0][0] === "G";
                celda.style.background = esGuardia ? "#fcc" : "#e5d4f2";
                celda.style.color = esGuardia ? "red" : "purple";
                if (partes[1] === "1") celda.textContent = partes[0];
            } else if (casilla === "E" || casilla === "S" || casilla === "O") {
                celda.textContent = casilla;
            }
            divFila.appendChild(celda);
        });
        tabla.appendChild(divFila);
    });
    mapa.appendChild(tabla);
}

function ponerVigilantes(museo) {
    const tabla = document.getElementById("tablaVigilantes");
    tabla.innerHTML = "";
    museo.vigilantes.forEach(function (v) {
        const fila = document.createElement("tr");
        fila.innerHTML =
            "<td>" + (v.tipo === "GUARDIA" ? "Guardia" : "Cámara") + "</td>" +
            "<td>" + v.x + ", " + v.y + "</td>" +
            "<td>" + v.ruta + "</td>";
        tabla.appendChild(fila);
    });
    if (museo.vigilantes.length === 0) {
        tabla.innerHTML = "<tr><td colspan='3'>Sin vigilantes.</td></tr>";
    }
}

async function verMuseo(id) {
    mostrarMensaje("");
    try {
        const res = await fetch(API + "/museos/" + id);
        if (res.status === 404) {
            mostrarMensaje("Ese museo no existe.");
            return;
        }
        const museo = await res.json();
        document.getElementById("detalleNombre").textContent = museo.nombre;
        document.getElementById("detalleInfo").textContent =
            "Obra: " + museo.nombreObra + " · Recompensa: " + museo.recompensa + " monedas · Tamaño: " +
            museo.ancho + "x" + museo.alto;
        dibujarMapa(museo);
        ponerVigilantes(museo);
        document.getElementById("detalle").hidden = false;
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

cargarMuseos();
