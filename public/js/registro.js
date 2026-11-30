// Página de registro: crea una cuenta nueva con POST /usuarios/registro.

async function registrar(datos) {
    const res = await fetch(API + "/usuarios/registro", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos)
    });

    if (res.status === 201) {
        const usuario = await res.json();
        mostrarMensaje("Cuenta creada. Empiezas con " + usuario.monedas + " monedas. Ahora inicia sesión.");
    } else if (res.status === 409) {
        mostrarMensaje("Ya existe un usuario con ese nombre.");
    } else if (res.status === 400) {
        mostrarMensaje("Rellena todos los campos.");
    } else {
        mostrarMensaje("Error " + res.status);
    }
}

async function enviarFormulario(e) {
    e.preventDefault();

    const password = document.getElementById("password").value;
    const password2 = document.getElementById("password2").value;
    if (password !== password2) {
        mostrarMensaje("Las contraseñas no coinciden.");
        return;
    }

    const datos = {
        nombre: document.getElementById("nombre").value,
        email: document.getElementById("email").value,
        password: password
    };

    try {
        await registrar(datos);
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

document.getElementById("formRegistro").addEventListener("submit", enviarFormulario);
