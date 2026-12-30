using System;
using System.Collections.Generic;
using UnityEngine;

// El mapa es un texto con las casillas separadas por espacios:
// # pared   . suelo   B caja   E entrada   S salida   O obra   D puerta
// L cuadro de luz   P puerta electrica (se abre estando 3 segundos en las L)
// G1,1 G1,2 G1,3...  camino del guardia 1
// C1,1 es la camara 1 y C1,2 C1,3... hacia donde mira
// Los pasillos tienen que ser de 2 casillas o mas
public class Mapa
{
    const float Lado = 0.5f; // igual que los prefabs de la pared y la caja

    List<string[]> filas = new List<string[]>();
    List<GameObject> puertasElectricas = new List<GameObject>();

    public Mapa(string texto)
    {
        foreach (string linea in texto.Split('\n'))
        {
            string[] casillas = linea.Split(new char[] { ' ', '\r' }, StringSplitOptions.RemoveEmptyEntries);
            if (casillas.Length > 0) filas.Add(casillas);
        }
    }

    public List<Vector2Int> Buscar(string texto)
    {
        List<Vector2Int> sitios = new List<Vector2Int>();
        for (int y = 0; y < filas.Count; y++)
        {
            for (int x = 0; x < filas[y].Length; x++)
            {
                if (filas[y][x] == texto) sitios.Add(new Vector2Int(x, y));
            }
        }
        return sitios;
    }

    // Devuelve G1, G2, C1...
    public List<string> Vigilantes()
    {
        List<string> nombres = new List<string>();
        foreach (string[] fila in filas)
        {
            foreach (string casilla in fila)
            {
                if (casilla.EndsWith(",1")) nombres.Add(casilla.Split(',')[0]);
            }
        }
        return nombres;
    }

    // Busca G1,1, luego G1,2... hasta que no hay mas
    public List<Vector2Int> Ruta(string nombre)
    {
        List<Vector2Int> ruta = new List<Vector2Int>();
        int numero = 1;
        List<Vector2Int> sitios = Buscar(nombre + "," + numero);
        while (sitios.Count > 0)
        {
            ruta.Add(sitios[0]);
            numero++;
            sitios = Buscar(nombre + "," + numero);
        }
        return ruta;
    }

    // Devuelve null si el mapa esta bien
    public string Error()
    {
        if (Buscar("E").Count != 1) return "Tiene que haber una entrada (E)";
        if (Buscar("O").Count != 1) return "Tiene que haber una obra (O)";
        if (Buscar("S").Count != 1) return "Tiene que haber una salida (S)";
        if (!EstaCerrado()) return "El mapa no esta cerrado";
        if (HayOtroError()) return "Hay otro error en el mapa";
        return null;
    }

    bool EstaCerrado()
    {
        foreach (string[] fila in filas)
        {
            if (fila[0] != "#" || fila[fila.Length - 1] != "#") return false;
        }
        foreach (string casilla in filas[0])
        {
            if (casilla != "#") return false;
        }
        foreach (string casilla in filas[filas.Count - 1])
        {
            if (casilla != "#") return false;
        }
        return true;
    }

    // Filas de distinto largo, letras que no existen o caminos mal numerados
    bool HayOtroError()
    {
        int numeros = 0;
        foreach (string[] fila in filas)
        {
            if (fila.Length != filas[0].Length) return true;
            foreach (string casilla in fila)
            {
                if (casilla.Contains(",")) numeros++;
                else if (casilla.Length != 1 || !"#.BESODLP".Contains(casilla)) return true;
            }
        }

        foreach (string nombre in Vigilantes())
        {
            int pasos = Ruta(nombre).Count;
            if (pasos < 2) return true;
            numeros -= pasos;
        }
        return numeros != 0;
    }

    public void Construir(Transform suelo, GameObject pared, GameObject caja)
    {
        float ancho = filas[0].Length * Lado;
        float alto = filas.Count * Lado;
        suelo.localScale = new Vector3(ancho, 0.1f, alto);
        suelo.position = new Vector3((ancho - Lado) / 2, -0.05f, -(alto - Lado) / 2);

        foreach (Vector2Int casilla in Buscar("#"))
        {
            GameObject.Instantiate(pared, Posicion(casilla), Quaternion.identity);
        }
        foreach (Vector2Int casilla in Buscar("D"))
        {
            GameObject puerta = GameObject.Instantiate(pared, Posicion(casilla), Quaternion.identity);
            puerta.AddComponent<Puerta>();
            foreach (Renderer r in puerta.GetComponentsInChildren<Renderer>()) r.material.color = new Color(0.55f, 0.3f, 0.1f); // marron
        }
        // No llevan el script Puerta: asi no se abren con la E ni con ganzua
        foreach (Vector2Int casilla in Buscar("P"))
        {
            GameObject puerta = GameObject.Instantiate(pared, Posicion(casilla), Quaternion.identity);
            foreach (Renderer r in puerta.GetComponentsInChildren<Renderer>()) r.material.color = new Color(0.2f, 0.4f, 0.8f); // azul
            puertasElectricas.Add(puerta);
        }
        // Copia el suelo del ancho de una casilla, un poco mas alto para que se vea encima
        foreach (Vector2Int casilla in Buscar("L"))
        {
            Transform marca = GameObject.Instantiate(suelo, Posicion(casilla) + Vector3.down * 0.04f, Quaternion.identity);
            marca.localScale = new Vector3(Lado, 0.1f, Lado);
            marca.GetComponent<Renderer>().material.color = Color.yellow;
            GameObject.Destroy(marca.GetComponent<Collider>());
        }
        foreach (Vector2Int casilla in Buscar("B"))
        {
            GameObject.Instantiate(caja, Posicion(casilla), Quaternion.identity);
        }
    }

    // Si esa posicion esta sobre una casilla L
    public bool EnCuadroDeLuz(Vector3 posicion)
    {
        int x = Mathf.RoundToInt(posicion.x / Lado);
        int y = Mathf.RoundToInt(-posicion.z / Lado);
        return Buscar("L").Contains(new Vector2Int(x, y));
    }

    // Quita las puertas P, ya no se vuelven a cerrar
    public void AbrirPuertasElectricas()
    {
        foreach (GameObject puerta in puertasElectricas) puerta.SetActive(false);
    }

    public static Vector3 Posicion(Vector2Int casilla)
    {
        return new Vector3(casilla.x * Lado, 0, -casilla.y * Lado);
    }
}
