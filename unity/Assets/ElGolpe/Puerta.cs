using System.Collections.Generic;
using UnityEngine;

// Empieza cerrada: bloquea al jugador y la vista de los guardias
// y bloqueada: la primera vez hace falta una ganzua
public class Puerta : MonoBehaviour
{
    // Todas las puertas del mapa. Abierta no tiene collider y no se puede buscar con la fisica
    public static List<Puerta> puertas = new List<Puerta>();

    public bool bloqueada = true;
    bool abierta = false;

    void Awake()
    {
        puertas.Add(this);
    }

    void OnDestroy()
    {
        puertas.Remove(this); // al volver al menu se recarga la escena
    }

    // Abre o cierra esta puerta y las pegadas a ella (las del mismo pasillo)
    public void Alternar()
    {
        bool abrir = !abierta;
        foreach (Puerta puerta in puertas)
        {
            if (Vector3.Distance(transform.position, puerta.transform.position) < 0.6f) puerta.Poner(abrir);
        }
    }

    void Poner(bool abrir)
    {
        abierta = abrir;
        bloqueada = false; // ya no hace falta otra ganzua
        foreach (Collider c in GetComponentsInChildren<Collider>()) c.enabled = !abierta;
        foreach (Renderer r in GetComponentsInChildren<Renderer>()) r.enabled = !abierta;
    }
}
