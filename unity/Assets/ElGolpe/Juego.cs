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

    TextAsset[] mapas;
    Jugador jugador;
    GameObject obra;
    List<Vigilante> vigilantes = new List<Vigilante>();
    bool jugando = false;
    bool robada = false;
    float sospecha = 0; // de 0 a 1, si llega a 1 te han pillado

    void Start()
    {
        mapas = Resources.LoadAll<TextAsset>("Mapas");
        List<string> nombres = new List<string>();
        foreach (TextAsset mapa in mapas) nombres.Add(mapa.name);
        desplegable.ClearOptions();
        desplegable.AddOptions(nombres);
    }

    // Boton Jugar
    public void Jugar()
    {
        Mapa mapa = new Mapa(mapas[desplegable.value].text);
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
        objetivo.text = "Roba la obra";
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
        if (sospecha == 1) Terminar();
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
        if (robada) Terminar();
    }

    void Terminar()
    {
        jugando = false;
        Pausar(true);
    }

    void Pausar(bool pausa)
    {
        if (pausa) Time.timeScale = 0;
        else Time.timeScale = 1;
        jugador.enabled = !pausa;
        botonMenu.SetActive(pausa);
    }

    // Boton Volver al menu
    public void VolverAlMenu()
    {
        Time.timeScale = 1;
        SceneManager.LoadScene("Juego");
    }
}
