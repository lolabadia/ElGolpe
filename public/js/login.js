// Página de login: inicia sesión con POST /usuarios/login y guarda el usuario.

redirigirSiHaySesion();

async function login(datos) {
    const res = await fetch(API + "/usuarios/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos)
    });

    if (res.status === 200) {
        const usuario = await res.json();
        guardarUsuario(usuario);
        window.location.href = "tienda.html";
    } else if (res.status === 401) {
        mostrarMensaje("Nombre o contraseña incorrectos.");
    } else if (res.status === 400) {
        mostrarMensaje(await motivoDelServidor(res, "Rellena el nombre y la contraseña."));
    } else {
        mostrarMensaje("Error " + res.status);
    }
}

async function enviarFormulario(e) {
    e.preventDefault();

    const datos = {
        nombre: document.getElementById("nombre").value.trim(),
        password: document.getElementById("password").value
    };

    if (datos.nombre === "" || datos.password === "") {
        mostrarMensaje("Rellena el nombre y la contraseña.");
        return;
    }

    try {
        await login(datos);
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

document.getElementById("formLogin").addEventListener("submit", enviarFormulario);
