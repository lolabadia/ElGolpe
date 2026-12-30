package edu.upc.dsa.util;

import edu.upc.dsa.domain.models.TipoVigilante;
import edu.upc.dsa.domain.models.Vigilante;

import java.util.ArrayList;
import java.util.List;

/**
 * Lee un mapa con el formato del juego (el mismo que unity/Assets/ElGolpe/Mapa.cs).
 * Una fila por linea y las casillas separadas por espacios:
 *   #  pared   .  suelo   B  caja   E  entrada   S  salida   O  obra   D  puerta
 *   L  cuadro de luz   P  puerta electrica (se abre estando 3 segundos en las L)
 *   G1,1 G1,2 G1,3...  camino del guardia 1, en orden
 *   C1,1 es la camara 1 y C1,2 C1,3... las casillas hacia donde mira
 * x = columna, y = fila, desde 0 arriba a la izquierda.
 */
public class Mapa {

    private final List<String[]> filas = new ArrayList<>();

    public Mapa(String texto) {
        if (texto == null) return;
        for (String linea : texto.split("\n")) {
            String limpia = linea.trim();
            if (!limpia.isEmpty()) filas.add(limpia.split("\\s+"));
        }
    }

    public boolean estaVacio() {
        return filas.isEmpty();
    }

    public int getAncho() {
        return filas.isEmpty() ? 0 : filas.get(0).length;
    }

    public int getAlto() {
        return filas.size();
    }

    /** Las filas con las casillas separadas por un solo espacio. */
    public List<String> getFilas() {
        List<String> resultado = new ArrayList<>();
        for (String[] fila : filas) resultado.add(String.join(" ", fila));
        return resultado;
    }

    /** Las casillas que son exactamente ese texto, como {x, y}. */
    public List<int[]> buscar(String casilla) {
        List<int[]> sitios = new ArrayList<>();
        for (int y = 0; y < filas.size(); y++) {
            for (int x = 0; x < filas.get(y).length; x++) {
                if (filas.get(y)[x].equals(casilla)) sitios.add(new int[]{x, y});
            }
        }
        return sitios;
    }

    /** G1, G2, C1... en el orden en que aparecen. */
    public List<String> nombresVigilantes() {
        List<String> nombres = new ArrayList<>();
        for (String[] fila : filas) {
            for (String casilla : fila) {
                if (casilla.endsWith(",1")) nombres.add(casilla.split(",")[0]);
            }
        }
        return nombres;
    }

    /** Busca G1,1, luego G1,2... hasta que no hay mas. */
    public List<int[]> ruta(String nombre) {
        List<int[]> ruta = new ArrayList<>();
        int numero = 1;
        List<int[]> sitios = buscar(nombre + "," + numero);
        while (!sitios.isEmpty()) {
            ruta.add(sitios.get(0));
            numero++;
            sitios = buscar(nombre + "," + numero);
        }
        return ruta;
    }

    /** Los vigilantes del mapa. La posicion es la primera casilla y la ruta va como "x,y;x,y". */
    public List<Vigilante> vigilantes(int museoId) {
        List<Vigilante> vigilantes = new ArrayList<>();
        for (String nombre : nombresVigilantes()) {
            List<int[]> ruta = ruta(nombre);
            List<String> pasos = new ArrayList<>();
            for (int[] p : ruta) pasos.add(p[0] + "," + p[1]);
            TipoVigilante tipo = nombre.startsWith("C") ? TipoVigilante.CAMARA : TipoVigilante.GUARDIA;
            vigilantes.add(new Vigilante(0, museoId, tipo, ruta.get(0)[0], ruta.get(0)[1], null,
                    String.join(";", pasos)));
        }
        return vigilantes;
    }

    /** Devuelve null si el mapa esta bien. Son las mismas comprobaciones que hace el juego. */
    public String error() {
        if (filas.isEmpty()) return "El mapa esta vacio";
        if (buscar("E").size() != 1) return "Tiene que haber una entrada (E)";
        if (buscar("O").size() != 1) return "Tiene que haber una obra (O)";
        if (buscar("S").size() != 1) return "Tiene que haber una salida (S)";
        if (!estaCerrado()) return "El mapa no esta cerrado";
        if (hayOtroError()) return "Hay otro error en el mapa";
        return null;
    }

    private boolean estaCerrado() {
        for (String[] fila : filas) {
            if (!fila[0].equals("#") || !fila[fila.length - 1].equals("#")) return false;
        }
        for (String casilla : filas.get(0)) {
            if (!casilla.equals("#")) return false;
        }
        for (String casilla : filas.get(filas.size() - 1)) {
            if (!casilla.equals("#")) return false;
        }
        return true;
    }

    /** Filas de distinto largo, letras que no existen o caminos mal numerados. */
    private boolean hayOtroError() {
        int numeros = 0;
        for (String[] fila : filas) {
            if (fila.length != getAncho()) return true;
            for (String casilla : fila) {
                if (casilla.contains(",")) numeros++;
                else if (casilla.length() != 1 || !"#.BESODLP".contains(casilla)) return true;
            }
        }
        for (String nombre : nombresVigilantes()) {
            int pasos = ruta(nombre).size();
            if (pasos < 2) return true;
            numeros -= pasos;
        }
        return numeros != 0;
    }
}
