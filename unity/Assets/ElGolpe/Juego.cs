using System.Collections;
using System.Collections.Generic;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

public class Juego : MonoBehaviour
{
    [Header("Mapa")]
    public Transform suelo;
    public GameObject pared;
    public GameObject caja;
    public GameObject salida;
    public GameObject obraPrefab;

    [Header("Personajes")]
    public Jugador jugadorPrefab;
    public Vigilante guardiaPrefab;
    public Vigilante camaraPrefab;

    [Header("Interfaz")]
    public Transform camara;
    public Text objetivo;
    public GameObject hudPartida;
    public Image barraSospecha;
    public BotonPulsado arriba;
    public BotonPulsado abajo;
    public BotonPulsado izquierda;
    public BotonPulsado derecha;
    public BotonPulsado saltar;
    public GameObject menu;
    public Dropdown desplegable;
    public GameObject botonMenu;

    [Header("Login")]
    public GameObject panelLogin;
    public InputField campoNombre;
    public InputField campoPassword;
    public Text mensaje;

    Museo[] museos;
    Museo museo; // el que se esta jugando
    float inicio; // Time.time al empezar, para el tiempo de la partida
    Jugador jugador;
    GameObject obra;
    List<Vigilante> vigilantes = new List<Vigilante>();
    bool jugando = false;
    bool robada = false;
    float sospecha = 0; // de 0 a 1, si llega a 1 te han pillado
    static int reintento = -1; // museo del desplegable a jugar al recargar la escena, -1 si ninguno

    void Start()
    {
        menu.SetActive(false);
        // si ya ha entrado antes (vuelve del menu) no hace falta otra vez el login
        if (Api.usuario == null) panelLogin.SetActive(true);
        else StartCoroutine(CargarMuseos());
    }

    // Boton Entrar
    public void Entrar()
    {
        mensaje.text = "Entrando...";
        Login datos = new Login { nombre = campoNombre.text, password = campoPassword.text };
        StartCoroutine(Api.Peticion("POST", "usuarios/login", datos, (codigo, texto) =>
        {
            if (codigo == 200)
            {
                Api.usuario = JsonUtility.FromJson<Usuario>(texto);
                StartCoroutine(CargarMuseos());
            }
            else if (codigo == 401) mensaje.text = "Nombre o contraseña incorrectos";
            else if (codigo == 400) mensaje.text = "Escribe el nombre y la contraseña";
            else mensaje.text = "No se puede conectar con el servidor";
        }));
    }

    // Pone los museos del servidor en el desplegable
    IEnumerator CargarMuseos()
    {
        yield return Api.Peticion("GET", "museos", null, (codigo, texto) =>
        {
            if (codigo != 200)
            {
                panelLogin.SetActive(true);
                mensaje.text = "No se puede conectar con el servidor";
                return;
            }
            museos = Api.LeerMuseos(texto);
            List<string> nombres = new List<string>();
            foreach (Museo m in museos) nombres.Add(m.nombre + " (nivel " + m.dificultad + ")");
            desplegable.ClearOptions();
            desplegable.AddOptions(nombres);
            panelLogin.SetActive(false);
            menu.SetActive(true);

            // viene del boton Reintentar: empieza el mismo museo
            if (reintento >= 0)
            {
                desplegable.value = reintento;
                reintento = -1;
                Jugar();
            }
        });
    }

    // Boton Jugar: pide al servidor el mapa del museo elegido
    public void Jugar()
    {
        int id = museos[desplegable.value].id;
        StartCoroutine(Api.Peticion("GET", "museos/" + id, null, (codigo, texto) =>
        {
            if (codigo == 200) Empezar(JsonUtility.FromJson<Museo>(texto));
            else Debug.LogError("No se ha podido cargar el museo " + id + " (codigo " + codigo + ")");
        }));
    }

    void Empezar(Museo elegido)
    {
        museo = elegido;
        Mapa mapa = new Mapa(string.Join("\n", museo.mapa));
        if (mapa.Error() != null)
        {
            Debug.LogError(mapa.Error());
            return;
        }

        mapa.Construir(suelo, pared, caja);
        Instantiate(salida, Mapa.Posicion(mapa.Buscar("S")[0]), Quaternion.identity);
        obra = Instantiate(obraPrefab, Mapa.Posicion(mapa.Buscar("O")[0]), Quaternion.identity);
        jugador = Instantiate(jugadorPrefab, Mapa.Posicion(mapa.Buscar("E")[0]), Quaternion.identity);
        jugador.juego = this;
        foreach (string nombre in mapa.Vigilantes()) PonerVigilante(nombre, mapa.Ruta(nombre));

        menu.SetActive(false);
        hudPartida.SetActive(true);
        objetivo.text = "Roba " + museo.nombreObra;
        inicio = Time.time;
        jugando = true;
    }

    void PonerVigilante(string nombre, List<Vector2Int> casillas)
    {
        Vigilante prefab = guardiaPrefab;
        if (nombre.StartsWith("C")) prefab = camaraPrefab;

        Vigilante vigilante = Instantiate(prefab, Mapa.Posicion(casillas[0]), Quaternion.identity);
        foreach (Vector2Int casilla in casillas) vigilante.ruta.Add(Mapa.Posicion(casilla));
        vigilantes.Add(vigilante);
    }

    void Update()
    {
        if (!jugando) return;

        if (Input.GetKeyDown(KeyCode.Escape)) Pausar(!botonMenu.activeSelf);
        if (botonMenu.activeSelf) return;

        LeerBotones();
        ActualizarSospecha();
    }

    void LateUpdate()
    {
        if (jugando) camara.position = jugador.transform.position - camara.forward * 11;
    }

    void LeerBotones()
    {
        Vector2 direccion = Vector2.zero;
        if (arriba.Pulsado) direccion.y += 1;
        if (abajo.Pulsado) direccion.y -= 1;
        if (derecha.Pulsado) direccion.x += 1;
        if (izquierda.Pulsado) direccion.x -= 1;
        jugador.botones = direccion;
        jugador.botonSaltar = saltar.Pulsado;
    }

    void ActualizarSospecha()
    {
        bool visto = false;
        foreach (Vigilante vigilante in vigilantes)
        {
            if (vigilante.VeA(jugador.transform.position)) visto = true;
        }

        if (visto) sospecha += 1.2f * Time.deltaTime;
        else sospecha -= 0.4f * Time.deltaTime;
        sospecha = Mathf.Clamp01(sospecha);

        barraSospecha.rectTransform.localScale = new Vector3(sospecha, 1, 1);
        if (sospecha == 1) Terminar(false);
    }

    // Lo llama el jugador al tocar la obra
    public void Robar()
    {
        robada = true;
        obra.SetActive(false);
        objetivo.text = "Escapa por la salida";
    }

    // Lo llama el jugador al tocar la salida
    public void Salir()
    {
        if (robada) Terminar(true);
    }

    void Terminar(bool exito)
    {
        int segundos = Mathf.RoundToInt(Time.time - inicio); // Time.time no avanza en pausa
        jugando = false;
        Pausar(true);
        PonerBotonReintentar();
        if (exito) objetivo.text = "¡Robo conseguido!";
        else objetivo.text = "¡Te han pillado!";
        GuardarPartida(exito, segundos);
    }

    // Envia el resultado al servidor, que suma las monedas si ha ganado
    void GuardarPartida(bool exito, int segundos)
    {
        Partida partida = new Partida { museoId = museo.id, exito = exito, tiempoSegundos = segundos };
        StartCoroutine(Api.Peticion("POST", "usuarios/" + Api.usuario.id + "/partidas", partida, (codigo, texto) =>
        {
            if (codigo == 201)
            {
                ResultadoPartida resultado = JsonUtility.FromJson<ResultadoPartida>(texto);
                Api.usuario.monedas = resultado.monedasTotales;
                if (exito) objetivo.text += " +" + resultado.monedasGanadas + " monedas (tienes " + resultado.monedasTotales + ")";
            }
            else if (codigo == 403) objetivo.text += " Este nivel aun esta bloqueado, la partida no cuenta";
            else objetivo.text += " No se ha podido guardar la partida";
        }));
    }

    void Pausar(bool pausa)
    {
        if (pausa) Time.timeScale = 0;
        else Time.timeScale = 1;
        jugador.enabled = !pausa;
        botonMenu.SetActive(pausa);
    }

    // Copia el boton del menu debajo de el, solo al terminar (en la pausa no sale)
    void PonerBotonReintentar()
    {
        GameObject copia = Instantiate(botonMenu, botonMenu.transform.parent);
        copia.GetComponent<RectTransform>().anchoredPosition += new Vector2(0, -60);
        copia.GetComponentInChildren<Text>().text = "Reintentar";

        // la copia trae el clic de VolverAlMenu del editor: se cambia por uno nuevo
        Button boton = copia.GetComponent<Button>();
        boton.onClick = new Button.ButtonClickedEvent();
        boton.onClick.AddListener(Reintentar);
    }

    // Boton Reintentar: recarga la escena y vuelve a jugar el mismo museo
    void Reintentar()
    {
        reintento = desplegable.value;
        VolverAlMenu();
    }

    // Boton Volver al menu
    public void VolverAlMenu()
    {
        Time.timeScale = 1;
        SceneManager.LoadScene("Juego");
    }
}
