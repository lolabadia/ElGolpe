// Funciones comunes a todas las páginas: URL de la API y sesión del usuario.

const API = "/dsaApp/elgolpe";

// Devuelve el usuario guardado al hacer login, o null si no hay sesión.
function getUsuario() {
    try {
        return JSON.parse(localStorage.getItem("usuario"));
    } catch (e) {
        return null;
    }
}

function guardarUsuario(usuario) {
    localStorage.setItem("usuario", JSON.stringify(usuario));
}

function cerrarSesion() {
    localStorage.removeItem("usuario");
    window.location.replace("login.html");
}

// Para las páginas que necesitan sesión: si no hay usuario, vuelve al login.
function comprobarSesion() {
    const usuario = getUsuario();
    if (!usuario || usuario.id === undefined) {
        localStorage.removeItem("usuario");
        window.location.replace("login.html");
        return null;
    }
    return usuario;
}

// Para login y registro: si ya hay sesión, no tiene sentido volver a entrar.
function redirigirSiHaySesion() {
    const usuario = getUsuario();
    if (usuario && usuario.id !== undefined) {
        window.location.replace("tienda.html");
    }
}

function mostrarMensaje(texto) {
    document.getElementById("mensaje").textContent = texto;
}
