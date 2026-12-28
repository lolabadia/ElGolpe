using System;
using System.Collections.Generic;
using UnityEngine;

// Lee el texto del mapa, mira si tiene fallos y construye el suelo, las paredes y las cajas.
//
// Una linea por fila y las casillas separadas por espacios:
//   # pared   . suelo   B caja (se salta y te tapa)   E entrada   S salida   O obra
//   G1,1 G1,2 G1,3...  ruta entera del guardia 1, casilla a casilla
//   C1,1               donde esta la camara 1; C1,2 C1,3... las casillas hacia las que va mirando
// Los pasillos tienen que ser de 2 casillas o mas para que quepa la ladrona.
public class Mapa
{
    const float Lado = 0.5f; // lo que mide una casilla (y los prefabs de la pared y la caja)

    readonly List<string[]> filas = new List<string[]>();

    // ---------- 1. LEER ----------

    public Mapa(string texto)
    {
        foreach (string linea in texto.Split('\n'))
        {
            string[] casillas = linea.Split(new[] { ' ', '\t', '\r' }, StringSplitOptions.RemoveEmptyEntries);
            if (casillas.Length > 0) filas.Add(casillas);
        }
    }

    // Todas las casillas donde pone eso (x = columna, y = fila, la 0 arriba)
    public List<Vector2Int> Buscar(string texto)
    {
        List<Vector2Int> sitios = new List<Vector2Int>();
        for (int y = 0; y < filas.Count; y++)
            for (int x = 0; x < filas[y].Length; x++)
                if (filas[y][x] == texto) sitios.Add(new Vector2Int(x, y));
        return sitios;
    }

    // Nombres de los guardias y las camaras: por cada G1,1 o C1,1 que hay, G1 o C1
    public List<string> Vigilantes()
    {
        List<string> nombres = new List<string>();
        foreach (string[] fila in filas)
            foreach (string casilla in fila)
                if (casilla.EndsWith(",1")) nombres.Add(casilla.Split(',')[0]);
        return nombres;
    }

    // Casillas de un vigilante en orden: G1,1 G1,2 G1,3... hasta que no hay mas
    public List<Vector2Int> Ruta(string nombre)
    {
        List<Vector2Int> ruta = new List<Vector2Int>();
        List<Vector2Int> sitios = Buscar(nombre + ",1");
        while (sitios.Count > 0)
        {
            ruta.Add(sitios[0]);
            sitios = Buscar(nombre + "," + (ruta.Count + 1));
        }
        return ruta;
    }

    // ---------- 2. COMPROBAR ----------

    // Devuelve el fallo, o null si el mapa esta bien
    public string Fallo()
    {
        for (int y = 0; y < filas.Count; y++)
        {
            if (filas[y].Length != filas[0].Length) return "la fila " + y + " no tiene las mismas casillas que la primera";
            for (int x = 0; x < filas[y].Length; x++)
            {
                string c = filas[y][x], sitio = " en columna " + x + ", fila " + y;
                bool borde = x == 0 || y == 0 || x == filas[y].Length - 1 || y == filas.Count - 1;
                bool vigilante = (c[0] == 'G' || c[0] == 'C') && c.Contains(",");
                if (borde && c != "#") return "no esta cerrado: falta pared" + sitio;
                if (!vigilante && (c.Length != 1 || !"#.BESO".Contains(c))) return "no se que es " + c + sitio;
            }
        }

        foreach (string letra in new[] { "E", "O", "S" })
            if (Buscar(letra).Count != 1) return "tiene que haber una " + letra + " y hay " + Buscar(letra).Count;

        int sueltas = 0; // casillas de vigilantes que no estan en ninguna ruta
        foreach (string[] fila in filas)
            foreach (string c in fila)
                if (c.Contains(",")) sueltas++;

        foreach (string nombre in Vigilantes())
        {
            List<Vector2Int> ruta = Ruta(nombre);
            sueltas -= ruta.Count;
            if (ruta.Count < 2) return "falta " + nombre + ",2";
            for (int i = 1; i < ruta.Count; i++)
                if (!AlLado(ruta[i - 1], ruta[i])) return nombre + "," + (i + 1) + " no esta al lado de " + nombre + "," + i;
        }
        if (sueltas > 0) return "hay numeros de guardias o camaras repetidos o que no van seguidos";
        return null;
    }

    public static bool AlLado(Vector2Int a, Vector2Int b)
    {
        return Mathf.Abs(a.x - b.x) + Mathf.Abs(a.y - b.y) == 1;
    }

    // ---------- 3. CONSTRUIR ----------

    public void Construir(Transform suelo, GameObject pared, GameObject caja)
    {
        int ancho = filas[0].Length, alto = filas.Count;
        suelo.position = new Vector3((ancho - 1) * Lado / 2, -0.05f, -(alto - 1) * Lado / 2);
        suelo.localScale = new Vector3(ancho * Lado, 0.1f, alto * Lado);

        foreach (Vector2Int c in Buscar("#")) Poner(pared, c);
        foreach (Vector2Int c in Buscar("B")) Poner(caja, c);
    }

    void Poner(GameObject pieza, Vector2Int casilla)
    {
        UnityEngine.Object.Instantiate(pieza, Posicion(casilla), Quaternion.identity);
    }

    // Sitio del mundo donde cae una casilla
    public static Vector3 Posicion(Vector2Int casilla)
    {
        return new Vector3(casilla.x, 0, -casilla.y) * Lado;
    }
}
