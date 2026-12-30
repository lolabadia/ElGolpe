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
    Mapa mapa;
    float inicio; // Time.time al empezar, para el tiempo de la partida
    Text cronometro; // copia del texto del objetivo, arriba a la derecha
    Image pantallaRoja; // se ve mientras un vigilante ve al jugador
    Jugador jugador;
    GameObject obra;
    List<Vigilante> vigilantes = new List<Vigilante>();
    bool jugando = false;
    bool robada = false;
    float sospecha = 0; // de 0 a 1, si llega a 1 te han pillado
    float segundosLuz = 0; // los que lleva seguidos en el cuadro de luz
    bool luzCortada = false;
    static int reintento = -1; // museo del desplegable a jugar al recargar la escena, -1 si ninguno

    // Objetos de la tienda (los ids son los del servidor)
    const int Ganzua = 1;     // abre una puerta (y las de su pasillo)
    const int Bomba = 2;      // vida extra
    const int Zapatillas = 3; // mas velocidad
    int ganzuas = 0;          // las que le quedan
    int ganzuasUsadas = 0;
    int bombas = 0;           // las que le quedan
    int bombasUsadas = 0;
    bool conZapatillas = false; // si tiene se gasta una al empezar
    float invisibleHasta = 0;   // Time.time hasta el que los vigilantes no le ven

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

    // Boton Jugar
    public void Jugar()
    {
        StartCoroutine(PrepararPartida(museos[desplegable.value].id));
    }

    // Pide al servidor el inventario y despues el mapa del museo elegido
    IEnumerator PrepararPartida(int id)
    {
        yield return Api.Peticion("GET", "usuarios/" + Api.usuario.id + "/inventario", null, (codigo, texto) =>
        {
            if (codigo != 200) return; // se juega sin objetos
            foreach (ObjetoInventario o in Api.LeerInventario(texto))
            {
                if (o.objetoId == Ganzua) ganzuas = o.cantidad;
                if (o.objetoId == Bomba) bombas = o.cantidad;
                if (o.objetoId == Zapatillas) conZapatillas = o.cantidad > 0;
            }
        });

        yield return Api.Peticion("GET", "museos/" + id, null, (codigo, texto) =>
        {
            if (codigo == 200) Empezar(JsonUtility.FromJson<Museo>(texto));
            else Debug.LogError("No se ha podido cargar el museo " + id + " (codigo " + codigo + ")");
        });
    }

    void Empezar(Museo elegido)
    {
        museo = elegido;
        mapa = new Mapa(string.Join("\n", museo.mapa));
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
        if (conZapatillas) jugador.velocidad *= 1.5f;
        foreach (string nombre in mapa.Vigilantes()) PonerVigilante(nombre, mapa.Ruta(nombre));

        menu.SetActive(false);
        hudPartida.SetActive(true);
        objetivo.text = "Roba " + museo.nombreObra;
        PonerCronometro();
        PonerPantallaRoja();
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
        if (!luzCortada) ActualizarLuz();
        ActualizarSospecha();
        if (jugando) cronometro.text = Tiempo(Mathf.FloorToInt(Time.time - inicio));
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

    // Con 3 segundos seguidos en el cuadro de luz se abren las puertas electricas
    void ActualizarLuz()
    {
        if (mapa.EnCuadroDeLuz(jugador.transform.position))
        {
            segundosLuz += Time.deltaTime;
            objetivo.text = "Cortando la luz: " + Mathf.CeilToInt(3 - segundosLuz) + "... " + Falta();
            if (segundosLuz >= 3)
            {
                luzCortada = true;
                mapa.AbrirPuertasElectricas();
                objetivo.text = "¡Puertas eléctricas abiertas! " + Falta();
            }
        }
        else if (segundosLuz > 0) // ha salido antes de tiempo
        {
            segundosLuz = 0;
            objetivo.text = Falta();
        }
    }

    // Lo que le falta por hacer, para el texto del objetivo
    string Falta()
    {
        return robada ? "Escapa por la salida" : "Roba " + museo.nombreObra;
    }

    void ActualizarSospecha()
    {
        bool visto = false;
        bool tocado = false;
        foreach (Vigilante vigilante in vigilantes)
        {
            if (vigilante.VeA(jugador.transform.position)) visto = true;
            if (vigilante.Toca(jugador.transform.position)) tocado = true;
        }
        if (Time.time < invisibleHasta) // humo de la bomba
        {
            visto = false;
            tocado = false;
        }
        pantallaRoja.enabled = visto;

        if (visto) sospecha += 1.2f * Time.deltaTime;
        else sospecha -= 0.4f * Time.deltaTime;
        if (tocado) sospecha = 1; // tocar a un guardia es como llenar la barra
        sospecha = Mathf.Clamp01(sospecha);

        barraSospecha.rectTransform.localScale = new Vector3(sospecha, 1, 1);
        if (sospecha == 1)
        {
            if (bombas > 0) UsarBomba();
            else Terminar(false);
        }
    }

    // Vida extra: la sospecha vuelve a 0 y no le ven durante 3 segundos
    void UsarBomba()
    {
        bombas--;
        bombasUsadas++;
        sospecha = 0;
        invisibleHasta = Time.time + 3;
        objetivo.text = "¡Bomba de humo! (te quedan " + bombas + ") " + Falta();
    }

    // Lo llama el jugador en una puerta bloqueada. Devuelve si tenia ganzua
    public bool UsarGanzua()
    {
        if (ganzuas == 0)
        {
            objetivo.text = "Necesitas una ganzúa para abrir la puerta. " + Falta();
            return false;
        }
        ganzuas--;
        ganzuasUsadas++;
        objetivo.text = "¡Has gastado una ganzúa! (te quedan " + ganzuas + ") " + Falta();
        return true;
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
        pantallaRoja.enabled = false;
        Pausar(true);
        PonerBotonReintentar();
        cronometro.text = Tiempo(segundos); // se queda con el tiempo que se envia
        if (exito) objetivo.text = "¡Robo conseguido!";
        else objetivo.text = "¡Te han pillado!";
        GuardarPartida(exito, segundos);
    }

    // Envia el resultado al servidor, que suma las monedas si ha ganado
    void GuardarPartida(bool exito, int segundos)
    {
        Partida partida = new Partida { museoId = museo.id, exito = exito, tiempoSegundos = segundos };

        // solo lo gastado: el servidor no acepta cantidades de 0
        List<ObjetoUsado> usados = new List<ObjetoUsado>();
        if (ganzuasUsadas > 0) usados.Add(new ObjetoUsado { objetoId = Ganzua, cantidad = ganzuasUsadas });
        if (bombasUsadas > 0) usados.Add(new ObjetoUsado { objetoId = Bomba, cantidad = bombasUsadas });
        if (conZapatillas) usados.Add(new ObjetoUsado { objetoId = Zapatillas, cantidad = 1 });
        partida.objetosUsados = usados.ToArray();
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

    // Copia el texto del objetivo arriba a la derecha, donde no tapa nada
    void PonerCronometro()
    {
        cronometro = Instantiate(objetivo, objetivo.transform.parent);
        RectTransform rect = cronometro.GetComponent<RectTransform>();
        rect.anchorMin = new Vector2(1, 1);
        rect.anchorMax = new Vector2(1, 1);
        rect.pivot = new Vector2(1, 1);
        rect.anchoredPosition = new Vector2(-20, -20);
        rect.sizeDelta = new Vector2(150, 40);
        cronometro.alignment = TextAnchor.UpperRight;
        cronometro.text = Tiempo(0);
    }

    // Imagen roja transparente que ocupa toda la pantalla, escondida hasta que le ven
    void PonerPantallaRoja()
    {
        pantallaRoja = new GameObject("PantallaRoja").AddComponent<Image>();
        pantallaRoja.transform.SetParent(objetivo.canvas.transform, false);
        pantallaRoja.transform.SetAsFirstSibling(); // detras de los textos y los botones
        pantallaRoja.rectTransform.anchorMin = Vector2.zero;
        pantallaRoja.rectTransform.anchorMax = Vector2.one;
        pantallaRoja.rectTransform.sizeDelta = Vector2.zero;
        pantallaRoja.color = new Color(1, 0, 0, 0.25f);
        pantallaRoja.raycastTarget = false; // no bloquea los clics
        pantallaRoja.enabled = false;
    }

    // Segundos en formato m:ss (75 -> "1:15")
    string Tiempo(int segundos)
    {
        return (segundos / 60) + ":" + (segundos % 60).ToString("00");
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
