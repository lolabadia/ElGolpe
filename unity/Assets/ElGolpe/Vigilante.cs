using System.Collections.Generic;
using UnityEngine;

// Sirve para los guardias y para las camaras
public class Vigilante : MonoBehaviour
{
    public bool esCamara;
    public float velocidad = 1.5f;
    public float giro = 20f; // grados por segundo, solo la camara
    public float alcance = 100f;
    public float angulo = 60f;
    public Color colorCono = Color.yellow;
    public MeshFilter cono;
    public LayerMask obstaculos;

    // Radio del jugador (0.3) + su skin (0.08) + radio del guardia (0.3): no se pueden acercar mas de 0.68
    const float DistanciaToque = 0.75f;

    [HideInInspector] public List<Vector3> ruta = new List<Vector3>();

    int destino = 0;
    bool enCirculo = false;

    void Start()
    {
        cono.mesh = new Mesh();
        cono.GetComponent<Renderer>().material.color = new Color(colorCono.r, colorCono.g, colorCono.b, 0.35f);

        if (esCamara) ruta.RemoveAt(0); // en la primera casilla esta la camara, mira a las demas
        else enCirculo = Vector3.Distance(ruta[0], ruta[ruta.Count - 1]) < 0.6f; // acaba al lado de donde empieza
    }

    void Update()
    {
        if (esCamara) Girar();
        else Caminar();
        DibujarCono();
    }

    void Caminar()
    {
        Vector3 falta = ruta[destino] - transform.position;
        if (falta != Vector3.zero) transform.forward = falta;
        transform.position = Vector3.MoveTowards(transform.position, ruta[destino], velocidad * Time.deltaTime);
        if (transform.position == ruta[destino]) SiguienteCasilla();
    }

    void Girar()
    {
        Quaternion mirar = Quaternion.LookRotation(ruta[destino] - transform.position);
        transform.rotation = Quaternion.RotateTowards(transform.rotation, mirar, giro * Time.deltaTime);
        if (Quaternion.Angle(transform.rotation, mirar) < 1) SiguienteCasilla();
    }

    void SiguienteCasilla()
    {
        destino++;
        if (destino == ruta.Count)
        {
            destino = 0;
            if (!enCirculo) ruta.Reverse(); // vuelve por donde ha venido
        }
    }

    // Distancia hasta la primera pared o caja
    float DistanciaPared(Vector3 direccion)
    {
        RaycastHit choque;
        Vector3 ojos = transform.position + Vector3.up * 0.6f;
        if (Physics.Raycast(ojos, direccion, out choque, alcance, obstaculos)) return choque.distance;
        return alcance;
    }

    public bool VeA(Vector3 jugador)
    {
        Vector3 direccion = jugador - transform.position;
        direccion.y = 0;
        if (Vector3.Angle(transform.forward, direccion) > angulo / 2) return false;
        return direccion.magnitude < DistanciaPared(direccion);
    }

    // Si el jugador le toca, aunque sea por la espalda. Las camaras no tocan
    public bool Toca(Vector3 jugador)
    {
        if (esCamara) return false;
        Vector3 direccion = jugador - transform.position;
        direccion.y = 0; // solo la distancia en el suelo
        return direccion.magnitude < DistanciaToque;
    }

    // Lanza rayos en abanico y une los puntos donde chocan con triangulos
    // Tecnica del tutorial "Field of view visualisation (E02)" de Sebastian Lague:
    // https://www.youtube.com/watch?v=73Dc5JTCmKI
    void DibujarCono()
    {
        int rayos = 60;
        Vector3[] puntos = new Vector3[rayos + 2];
        int[] triangulos = new int[rayos * 3];

        puntos[0] = Vector3.zero;
        for (int i = 0; i <= rayos; i++)
        {
            float grados = -angulo / 2 + angulo * i / rayos;
            Vector3 direccion = Quaternion.Euler(0, grados, 0) * Vector3.forward;
            puntos[i + 1] = direccion * DistanciaPared(transform.rotation * direccion);
        }

        for (int i = 0; i < rayos; i++)
        {
            triangulos[i * 3] = 0;
            triangulos[i * 3 + 1] = i + 1;
            triangulos[i * 3 + 2] = i + 2;
        }

        cono.mesh.vertices = puntos;
        cono.mesh.triangles = triangulos;
    }
}
