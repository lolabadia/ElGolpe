using System;
using System.Collections;
using System.Text;
using UnityEngine;
using UnityEngine.Networking;

// Peticiones al servidor. Son las mismas rutas que usan la web y Android (ver el README)
public static class Api
{
    // El usuario que ha entrado. Es static para que no se pierda al volver al menu (se recarga la escena)
    public static Usuario usuario;

    // En el emulador de Android el ordenador es 10.0.2.2
    public static string Url
    {
        get
        {
            if (Application.platform == RuntimePlatform.Android) return "http://10.0.2.2:8080/dsaApp/elgolpe/";
            return "http://localhost:8080/dsaApp/elgolpe/";
        }
    }

    // Hace la peticion y al acabar llama a fin(codigo, respuesta). Si no hay conexion el codigo es 0
    public static IEnumerator Peticion(string metodo, string ruta, object cuerpo, Action<long, string> fin)
    {
        using (UnityWebRequest web = new UnityWebRequest(Url + ruta, metodo))
        {
            if (cuerpo != null)
            {
                web.uploadHandler = new UploadHandlerRaw(Encoding.UTF8.GetBytes(JsonUtility.ToJson(cuerpo)));
                web.SetRequestHeader("Content-Type", "application/json");
            }
            web.downloadHandler = new DownloadHandlerBuffer();
            yield return web.SendWebRequest();
            fin(web.responseCode, web.downloadHandler.text);
        }
    }

    // JsonUtility no sabe leer una lista suelta, hay que meterla dentro de un objeto
    public static Museo[] LeerMuseos(string json)
    {
        return JsonUtility.FromJson<ListaMuseos>("{\"lista\":" + json + "}").lista;
    }

    public static ObjetoInventario[] LeerInventario(string json)
    {
        return JsonUtility.FromJson<ListaInventario>("{\"lista\":" + json + "}").lista;
    }
}

// Lo que se envia y se recibe. Los nombres tienen que ser iguales que en el servidor

[Serializable]
public class Login
{
    public string nombre;
    public string password;
}

[Serializable]
public class Usuario
{
    public int id;
    public string nombre;
    public int monedas;
}

[Serializable]
public class Museo
{
    public int id;
    public string nombre;
    public int dificultad;
    public int recompensa;
    public string nombreObra;
    public string[] mapa; // solo viene en GET museos/{id}, una fila por linea
}

[Serializable]
public class ListaMuseos
{
    public Museo[] lista;
}

[Serializable]
public class ObjetoInventario
{
    public int objetoId;
    public string nombre;
    public int cantidad;
}

[Serializable]
public class ListaInventario
{
    public ObjetoInventario[] lista;
}

[Serializable]
public class ObjetoUsado
{
    public int objetoId;
    public int cantidad;
}

[Serializable]
public class Partida
{
    public int museoId;
    public bool exito;
    public int tiempoSegundos;
    public ObjetoUsado[] objetosUsados = new ObjetoUsado[0]; // solo lo gastado en la partida
}

[Serializable]
public class ResultadoPartida
{
    public int monedasGanadas;
    public int monedasTotales;
}
