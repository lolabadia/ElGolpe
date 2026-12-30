// Página del ránking (issue #50): por museos completados (GET /ranking) y por monedas (GET /ranking/monedas).
// No hace falta estar logueado para verlo.

// Los segundos como minutos:segundos, por ejemplo 125 -> "2:05".
function tiempo(segundos) {
    const min = Math.floor(segundos / 60);
    const seg = segundos % 60;
    return min + ":" + (seg < 10 ? "0" : "") + seg;
}

async function cargarRanking() {
    const tabla = document.getElementById("tablaMuseos");
    try {
        const res = await fetch(API + "/ranking");
        const ranking = await res.json();
        tabla.innerHTML = "";
        ranking.forEach(function (r) {
            const fila = document.createElement("tr");
            fila.innerHTML =
                "<td>" + r.posicion + "</td>" +
                "<td>" + r.nombre + "</td>" +
                "<td>" + r.museosCompletados + "</td>" +
                "<td>" + tiempo(r.tiempoTotal) + "</td>";
            tabla.appendChild(fila);
        });
        if (ranking.length === 0) {
            tabla.innerHTML = "<tr><td colspan='4'>Todavía nadie ha completado ningún museo.</td></tr>";
        }
    } catch (err) {
        tabla.innerHTML = "<tr><td colspan='4'>No se puede conectar con el servidor.</td></tr>";
    }
}

async function cargarRankingMonedas() {
    const tabla = document.getElementById("tablaMonedas");
    try {
        const res = await fetch(API + "/ranking/monedas");
        const ranking = await res.json();
        tabla.innerHTML = "";
        ranking.forEach(function (r) {
            const fila = document.createElement("tr");
            fila.innerHTML =
                "<td>" + r.posicion + "</td>" +
                "<td>" + r.nombre + "</td>" +
                "<td>" + r.monedas + "</td>";
            tabla.appendChild(fila);
        });
        if (ranking.length === 0) {
            tabla.innerHTML = "<tr><td colspan='3'>Todavía no hay jugadores.</td></tr>";
        }
    } catch (err) {
        tabla.innerHTML = "<tr><td colspan='3'>No se puede conectar con el servidor.</td></tr>";
    }
}

cargarRanking();
cargarRankingMonedas();