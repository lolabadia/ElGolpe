// Validación de los formularios en el navegador (issue #32).
// Son las mismas reglas que comprueba el servidor en util/Validador.java.
// Cada función devuelve null si el dato es correcto, o el mensaje de error.

const NOMBRE_MIN = 3;
const NOMBRE_MAX = 20;
const PASSWORD_MIN = 4;
const PASSWORD_MAX = 50;
const CANTIDAD_MAX = 99;

function validarNombre(nombre) {
    if (nombre.trim() === "") return "Falta el nombre.";
    if (nombre.length < NOMBRE_MIN || nombre.length > NOMBRE_MAX)
        return "El nombre debe tener entre " + NOMBRE_MIN + " y " + NOMBRE_MAX + " caracteres.";
    if (!/^[A-Za-z0-9_]+$/.test(nombre))
        return "El nombre solo puede tener letras, números y _ (sin espacios ni acentos).";
    return null;
}

function validarEmail(email) {
    if (email.trim() === "") return "Falta el email.";
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return "El email no es válido.";
    return null;
}

function validarPassword(password) {
    if (password === "") return "Falta la contraseña.";
    if (password.length < PASSWORD_MIN || password.length > PASSWORD_MAX)
        return "La contraseña debe tener entre " + PASSWORD_MIN + " y " + PASSWORD_MAX + " caracteres.";
    return null;
}

function validarCantidad(texto) {
    const cantidad = Number(texto);
    if (!Number.isInteger(cantidad) || cantidad < 1 || cantidad > CANTIDAD_MAX)
        return "La cantidad debe ser un número entero entre 1 y " + CANTIDAD_MAX + ".";
    return null;
}

// Devuelve el primer error de la lista, o null si todos los datos son correctos.
function primerError(errores) {
    for (const e of errores) {
        if (e !== null) return e;
    }
    return null;
}

// El servidor explica en el cuerpo de la respuesta por qué ha devuelto 400.
async function motivoDelServidor(res, porDefecto) {
    const texto = await res.text();
    return texto !== "" ? texto + "." : porDefecto;
}
