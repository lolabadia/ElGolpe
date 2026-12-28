using System.Collections.Generic;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEngine.UI;

// La partida: pone el mapa y los personajes, y mira si robas, ganas o te pillan.
public class Juego : MonoBehaviour
{
    [Header("Mapa")]
    [SerializeField] private Transform suelo;
    [SerializeField] private GameObject pared;
    [SerializeField] private GameObject caja;
    [SerializeField] private GameObject salida;
    [SerializeField] private GameObject obraPrefab;

    [Header("Personajes")]
    [SerializeField] private Jugador jugadorPrefab;
    [SerializeField] private Vigilante guardiaPrefab;
    [SerializeField] private Vigilante camaraPrefab;

    [Header("Interfaz")]
    [SerializeField] private Transform camara;
    [SerializeField] private Text objetivo;
    [SerializeField] private GameObject hudPartida;
    [SerializeField] private Image barraSospecha;
    [SerializeField] private BotonPulsado arriba;
    [SerializeField] private BotonPulsado abajo;
    [SerializeField] private BotonPulsado izquierda;
    [SerializeField] private BotonPulsado derecha;
    [SerializeField] private BotonPulsado saltar;
    [SerializeField] private GameObject menu;
    [SerializeField] private Dropdown desplegable;
    [SerializeField] private GameObject botonMenu; // sale en la pausa y al acabar

    TextAsset[] mapas;
    bool jugando;
    Jugador jugador;
    GameObject obra;
    Vector3 posSalida;
    float sospecha; // 0 = nadie te ha visto, 1 = te han pillado
    readonly List<Vigilante> vigilantes = new List<Vigilante>();

    // Al empezar se ve el menu; en el desplegable salen los archivos de la carpeta Resources/Mapas
    void Start()
    {
        mapas = Resources.LoadAll<TextAsset>("Mapas");
        desplegable.ClearOptions();
        foreach (TextAsset archivo in mapas) desplegable.options.Add(new Dropdown.OptionData(archivo.name));
        desplegable.RefreshShownValue();
    }

    // Lo llama el boton Jugar
    public void Jugar()
    {
        Mapa mapa = new Mapa(mapas[desplegable.value].text);
        string fallo = mapa.Fallo();
        if (fallo != null)
        {
            Debug.LogError("El mapa no vale: " + fallo);
            return;
        }

        menu.SetActive(false);
        mapa.Construir(suelo, pared, caja);
        PonerPersonajes(mapa);

        objetivo.text = "Roba la obra";
        hudPartida.SetActive(true);
        jugando = true;
    }

    void PonerPersonajes(Mapa mapa)
    {
        posSalida = Mapa.Posicion(mapa.Buscar("S")[0]);
        Instantiate(salida, posSalida, Quaternion.identity);
        obra = Instantiate(obraPrefab, Mapa.Posicion(mapa.Buscar("O")[0]), Quaternion.identity);
        jugador = Instantiate(jugadorPrefab, Mapa.Posicion(mapa.Buscar("E")[0]), Quaternion.identity);
        foreach (string nombre in mapa.Vigilantes()) PonerVigilante(nombre, mapa.Ruta(nombre));
    }

    // El guardia recorre todas sus casillas. La camara se queda en la primera y va mirando a las demas
    void PonerVigilante(string nombre, List<Vector2Int> ruta)
    {
        bool esCamara = nombre[0] == 'C';
        Vigilante v = Instantiate(esCamara ? camaraPrefab : guardiaPrefab, Mapa.Posicion(ruta[0]), Quaternion.identity);
        v.EnCirculo = !esCamara && Mapa.AlLado(ruta[0], ruta[ruta.Count - 1]); // acaba al lado de donde empieza
        if (esCamara) ruta.RemoveAt(0);
        foreach (Vector2Int casilla in ruta) v.Ruta.Add(Mapa.Posicion(casilla));
        vigilantes.Add(v);
    }

    void Update()
    {
        if (!jugando) return;
        if (Input.GetKeyDown(KeyCode.Escape)) Pausar(!botonMenu.activeSelf);
        if (botonMenu.activeSelf) return;
        LeerBotones();

        // Robar pasando por encima, y ganar al llegar a la salida con la obra
        if (obra.activeSelf && Cerca(obra.transform.position))
        {
            obra.SetActive(false);
            objetivo.text = "Escapa por la salida";
        }
        if (!obra.activeSelf && Cerca(posSalida)) Terminar();

        // La sospecha sube mientras te ven y baja poco a poco cuando no
        bool visto = false;
        foreach (Vigilante v in vigilantes)
            if (v.Ve(jugador.transform.position)) visto = true;
        sospecha = Mathf.Clamp01(sospecha + (visto ? 1.2f : -0.4f) * Time.deltaTime);
        if (sospecha >= 1) Terminar();
        barraSospecha.rectTransform.localScale = new Vector3(sospecha, 1, 1);
    }

    // La camara sigue al jugador
    void LateUpdate()
    {
        if (!jugando) return;
        camara.position = jugador.transform.position - camara.forward * 11;
    }

    bool Cerca(Vector3 punto)
    {
        Vector3 distancia = jugador.transform.position - punto;
        distancia.y = 0;
        return distancia.magnitude < 0.7f;
    }

    // Para el juego y saca el boton de volver al menu, o lo contrario
    void Pausar(bool pausa)
    {
        Time.timeScale = pausa ? 0 : 1;
        jugador.enabled = !pausa;
        botonMenu.SetActive(pausa);
    }

    // Al ganar o si te pillan se queda parado, y Esc ya no lo quita
    void Terminar()
    {
        jugando = false;
        Pausar(true);
    }

    // Lo llama el boton. Recarga la escena, que empieza en el menu
    public void VolverAlMenu()
    {
        Time.timeScale = 1;
        SceneManager.LoadScene(SceneManager.GetActiveScene().buildIndex);
    }

    // Flechas y boton de saltar de la pantalla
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
}
