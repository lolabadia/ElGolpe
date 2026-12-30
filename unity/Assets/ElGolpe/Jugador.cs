using UnityEngine;

public class Jugador : MonoBehaviour
{
    public float velocidad = 3f;
    public float fuerzaSalto = 6f;
    public float gravedad = 20f;

    [HideInInspector] public Juego juego;
    [HideInInspector] public Vector2 botones; // joystick de la pantalla
    [HideInInspector] public bool botonSaltar;

    CharacterController controller;
    float velocidadY;

    void Start()
    {
        controller = GetComponent<CharacterController>();
    }

    void Update()
    {
        float x = Input.GetAxisRaw("Horizontal") + botones.x;
        float z = Input.GetAxisRaw("Vertical") + botones.y;

        // Girado segun la camara, para que arriba sea arriba en la pantalla
        Vector3 direccion = new Vector3(x, 0, z).normalized;
        direccion = Quaternion.Euler(0, Camera.main.transform.eulerAngles.y, 0) * direccion;
        if (direccion != Vector3.zero) transform.forward = direccion;

        if (controller.isGrounded)
        {
            velocidadY = -1;
            if (Input.GetKey(KeyCode.Space) || botonSaltar) velocidadY = fuerzaSalto;
        }
        else
        {
            velocidadY -= gravedad * Time.deltaTime;
        }

        Vector3 movimiento = direccion * velocidad;
        movimiento.y = velocidadY;
        controller.Move(movimiento * Time.deltaTime);

        if (Input.GetKeyDown(KeyCode.E)) AlternarPuertas();
    }

    // Una puerta a menos de 1 unidad, o null si no hay ninguna
    public Puerta PuertaCerca()
    {
        Puerta cerca = null;
        foreach (Puerta puerta in Puerta.puertas)
        {
            if (Vector3.Distance(transform.position, puerta.transform.position) < 1) cerca = puerta;
        }
        return cerca;
    }

    // Abre o cierra la puerta que tiene cerca (con las de su pasillo)
    public void AlternarPuertas()
    {
        Puerta cerca = PuertaCerca();
        if (cerca == null) return;
        if (cerca.bloqueada && !juego.UsarGanzua()) return; // sin ganzua no se abre
        cerca.Alternar();
    }

    void OnTriggerEnter(Collider otro)
    {
        if (otro.CompareTag("Obra")) juego.Robar();
        if (otro.CompareTag("Salida")) juego.Salir();
    }
}
