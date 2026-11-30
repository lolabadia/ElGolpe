// Funciones comunes a todas las páginas: URL de la API y sesión del usuario.

const API = "/dsaApp/elgolpe";

// Devuelve el usuario guardado al hacer login, o null si no hay sesión.
function getUsuario() {
    return JSON.parse(localStorage.getItem("usuario"));
}

function guardarUsuario(usuario) {
    localStorage.setItem("usuario", JSON.stringify(usuario));
}

function cerrarSesion() {
    localStorage.removeItem("usuario");
    window.location.href = "login.html";
}

// Para las páginas que necesitan sesión: si no hay usuario, vuelve al login.
function comprobarSesion() {
    const usuario = getUsuario();
    if (!usuario) {
        window.location.href = "login.html";
    }
    return usuario;
}

function mostrarMensaje(texto) {
    document.getElementById("mensaje").textContent = texto;
}
