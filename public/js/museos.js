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

// Dibuja el mapa: cada casilla es un cuadrado; encima se pone la G/C de los vigilantes.
function dibujarMapa(museo) {
    const mapa = document.getElementById("mapa");
    mapa.innerHTML = "";
    if (museo.mapa.length === 0) {
        mapa.textContent = "Este museo todavía no tiene mapa.";
        return;
    }

    const vigilantes = {};
    museo.vigilantes.forEach(function (v) {
        vigilantes[v.x + "," + v.y] = v.tipo === "GUARDIA" ? "G" : "C";
    });

    const colores = { "#": "#333", ".": "#eee", "E": "#9f9", "O": "#fd5" };
    const tabla = document.createElement("div");
    tabla.style.display = "inline-block";
    museo.mapa.forEach(function (fila, y) {
        const divFila = document.createElement("div");
        divFila.style.height = TAM + "px";
        divFila.style.whiteSpace = "nowrap";
        for (let x = 0; x < fila.length; x++) {
            const celda = document.createElement("span");
            const vig = vigilantes[x + "," + y];
            celda.style.cssText = "display:inline-block;width:" + TAM + "px;height:" + TAM + "px;" +
                "line-height:" + TAM + "px;text-align:center;font:bold 14px monospace;";
            celda.style.background = colores[fila[x]] || "#eee";
            if (vig) {
                celda.textContent = vig;
                celda.style.color = vig === "G" ? "red" : "purple";
            } else if (fila[x] === "E" || fila[x] === "O") {
                celda.textContent = fila[x];
            }
            divFila.appendChild(celda);
        }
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
            "<td>" + v.direccion + "</td>" +
            "<td>" + (v.ruta ? v.ruta : "fija") + "</td>";
        tabla.appendChild(fila);
    });
    if (museo.vigilantes.length === 0) {
        tabla.innerHTML = "<tr><td colspan='4'>Sin vigilantes.</td></tr>";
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
