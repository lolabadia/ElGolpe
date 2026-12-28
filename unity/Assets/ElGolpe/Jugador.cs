using UnityEngine;

// La ladrona: se mueve con WASD, las flechas o los botones de la pantalla, y salta con Espacio.
public class Jugador : MonoBehaviour
{
    [SerializeField] private float velocidad = 3f;
    [SerializeField] private float fuerzaSalto = 6f;
    [SerializeField] private float gravedad = 20f;
    [HideInInspector] public Vector2 botones; // lo que se pulsa en la pantalla
    [HideInInspector] public bool botonSaltar;

    CharacterController cuerpo;
    float caida;

    void Start()
    {
        cuerpo = GetComponent<CharacterController>();
    }

    void Update()
    {
        // Arriba es hacia donde mira la camara
        float x = Input.GetAxisRaw("Horizontal") + botones.x, z = Input.GetAxisRaw("Vertical") + botones.y;
        Vector3 direccion = Quaternion.Euler(0, Camera.main.transform.eulerAngles.y, 0) * new Vector3(x, 0, z).normalized;
        if (direccion != Vector3.zero) transform.forward = direccion;

        if (!cuerpo.isGrounded) caida -= gravedad * Time.deltaTime;
        else if (Input.GetKey(KeyCode.Space) || botonSaltar) caida = fuerzaSalto;
        else caida = -1; // un poco hacia abajo, para seguir tocando el suelo

        cuerpo.Move((direccion * velocidad + Vector3.up * caida) * Time.deltaTime);
    }
}
