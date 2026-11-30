// Página del inventario: objetos que tiene el usuario (GET /usuarios/{id}/inventario).

const usuario = comprobarSesion();

function mostrarUsuario() {
    document.getElementById("nombreUsuario").textContent = usuario.nombre;
    document.getElementById("monedas").textContent = usuario.monedas;
}

async function cargarInventario() {
    const tabla = document.getElementById("tablaInventario");
    try {
        const res = await fetch(API + "/usuarios/" + usuario.id + "/inventario");

        if (res.status === 404) {
            mostrarMensaje("No existe el usuario. Vuelve a iniciar sesión.");
            return;
        }

        const inventario = await res.json();
        tabla.innerHTML = "";
        if (inventario.length === 0) {
            tabla.innerHTML = "<tr><td colspan='2'>Todavía no tienes objetos.</td></tr>";
        }
        inventario.forEach(function (e) {
            const fila = document.createElement("tr");
            fila.innerHTML = "<td>" + e.nombre + "</td><td>" + e.cantidad + "</td>";
            tabla.appendChild(fila);
        });
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

if (usuario) {
    mostrarUsuario();
    document.getElementById("cerrarSesion").addEventListener("click", cerrarSesion);
    cargarInventario();
}
