// Bloquea las páginas interiores (tienda, inventario) si no se ha hecho login (issue #26).
// Se carga en el <head> SIN defer, así redirige al login antes de que se vea la página.

(function () {
    function haySesion() {
        try {
            const usuario = JSON.parse(localStorage.getItem("usuario"));
            return usuario !== null && usuario.id !== undefined;
        } catch (e) {
            return false;
        }
    }

    if (!haySesion()) {
        window.location.replace("login.html");
    }

    // Si se cierra sesión y se vuelve atrás con el navegador, la página sale de la caché: se comprueba otra vez.
    window.addEventListener("pageshow", function () {
        if (!haySesion()) {
            window.location.replace("login.html");
        }
    });
})();
