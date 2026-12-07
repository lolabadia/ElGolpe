// Página de la tienda: lista los objetos (GET /tienda/objetos) y compra (POST /usuarios/{id}/compras).

const usuario = comprobarSesion();

function mostrarUsuario() {
    document.getElementById("nombreUsuario").textContent = usuario.nombre;
    document.getElementById("monedas").textContent = usuario.monedas;
}

function crearFila(o) {
    const fila = document.createElement("tr");
    fila.innerHTML =
        "<td>" + o.nombre + "</td>" +
        "<td>" + o.descripcion + "</td>" +
        "<td>" + o.precio + " monedas</td>" +
        "<td><input type='number' min='1' max='99' step='1' value='1' id='cant" + o.id + "' style='width:50px'></td>" +
        "<td><button>Comprar</button></td>";
    fila.querySelector("button").addEventListener("click", function () {
        comprar(o.id);
    });
    return fila;
}

async function cargarObjetos() {
    const tabla = document.getElementById("tablaObjetos");
    try {
        const res = await fetch(API + "/tienda/objetos");
        const objetos = await res.json();
        tabla.innerHTML = "";
        objetos.forEach(function (o) {
            tabla.appendChild(crearFila(o));
        });
    } catch (err) {
        tabla.innerHTML = "<tr><td colspan='5'>No se puede conectar con el servidor.</td></tr>";
    }
}

async function comprar(objetoId) {
    const texto = document.getElementById("cant" + objetoId).value;
    const error = validarCantidad(texto);
    if (error !== null) {
        mostrarMensaje(error);
        return;
    }
    const cantidad = Number(texto);

    try {
        const res = await fetch(API + "/usuarios/" + usuario.id + "/compras", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ objetoId: objetoId, cantidad: cantidad })
        });

        if (res.status === 201) {
            const compra = await res.json();
            usuario.monedas = compra.monedasRestantes;
            guardarUsuario(usuario);
            mostrarUsuario();
            mostrarMensaje("Compra realizada. Has gastado " + compra.precioTotal + " monedas.");
        } else if (res.status === 402) {
            mostrarMensaje("No tienes monedas suficientes.");
        } else if (res.status === 400) {
            mostrarMensaje(await motivoDelServidor(res, "La cantidad no es válida."));
        } else if (res.status === 404) {
            mostrarMensaje("No existe el usuario o el objeto.");
        } else {
            mostrarMensaje("Error " + res.status);
        }
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

if (usuario) {
    mostrarUsuario();
    document.getElementById("cerrarSesion").addEventListener("click", cerrarSesion);
    cargarObjetos();
}
