using System.Collections.Generic;
using UnityEngine;

// Guardia (camina por su ruta) o camara (quieta, gira hacia sus casillas). Los dos ven hasta la primera pared o caja.
public class Vigilante : MonoBehaviour
{
    [SerializeField] private bool esCamara;
    [SerializeField] private float velocidad = 1.5f;
    [SerializeField] private float giro = 20f; // grados por segundo que gira la camara
    [SerializeField] private float alcance = 100f;
    [SerializeField] private float angulo = 60f;
    [SerializeField] private Color colorCono = Color.yellow;
    [SerializeField] private MeshFilter cono;
    [SerializeField] private LayerMask obstaculos;

    public readonly List<Vector3> Ruta = new List<Vector3>();
    [HideInInspector] public bool EnCirculo;

    int destino;
    int sentido = 1; // 1 = avanza por la ruta, -1 = vuelve hacia atras

    void Start()
    {
        cono.mesh = new Mesh();
        cono.GetComponent<Renderer>().material.color = new Color(colorCono.r, colorCono.g, colorCono.b, 0.35f);
    }

    void Update()
    {
        if (esCamara) Girar();
        else Caminar();
        DibujarCono();
    }

    void Caminar()
    {
        Vector3 falta = Ruta[destino] - transform.position;
        if (falta != Vector3.zero) transform.forward = falta;
        transform.position = Vector3.MoveTowards(transform.position, Ruta[destino], velocidad * Time.deltaTime);
        if (transform.position == Ruta[destino]) SiguienteCasilla();
    }

    void Girar()
    {
        Quaternion hacia = Quaternion.LookRotation(Ruta[destino] - transform.position);
        transform.rotation = Quaternion.RotateTowards(transform.rotation, hacia, giro * Time.deltaTime);
        if (Quaternion.Angle(transform.rotation, hacia) < 1) SiguienteCasilla();
    }

    // En circulo da vueltas; si no, al llegar al final vuelve por donde ha venido
    void SiguienteCasilla()
    {
        if (Ruta.Count == 1) return;
        if (EnCirculo)
        {
            destino = (destino + 1) % Ruta.Count;
            return;
        }
        if (destino == 0) sentido = 1;
        if (destino == Ruta.Count - 1) sentido = -1;
        destino += sentido;
    }

    // Ve un punto si esta dentro de su angulo y no hay una pared o una caja en medio
    public bool Ve(Vector3 punto)
    {
        Vector3 hacia = punto - transform.position;
        hacia.y = 0;
        return Vector3.Angle(transform.forward, hacia) < angulo / 2 && hacia.magnitude < DistanciaLibre(hacia);
    }

    // Lo que hay hasta la primera pared o caja en esa direccion
    float DistanciaLibre(Vector3 direccion)
    {
        Vector3 ojos = transform.position + Vector3.up * 0.6f;
        return Physics.Raycast(ojos, direccion, out RaycastHit golpe, alcance, obstaculos) ? golpe.distance : alcance;
    }

    // Un abanico de triangulos, cada uno hasta donde llega la vista
    void DibujarCono()
    {
        const int trozos = 60;
        Vector3[] puntos = new Vector3[trozos + 2]; // el 0 es el propio vigilante
        int[] triangulos = new int[trozos * 3];
        for (int i = 0; i <= trozos; i++)
        {
            Vector3 direccion = Quaternion.Euler(0, -angulo / 2 + angulo * i / trozos, 0) * Vector3.forward;
            puntos[i + 1] = direccion * DistanciaLibre(transform.rotation * direccion);
            if (i == trozos) break;
            triangulos[i * 3 + 1] = i + 1;
            triangulos[i * 3 + 2] = i + 2;
        }
        cono.mesh.vertices = puntos;
        cono.mesh.triangles = triangulos;
    }
}
