using System.Collections.Generic;
using UnityEngine;

// Empieza cerrada: bloquea al jugador y la vista de los guardias
public class Puerta : MonoBehaviour
{
    // Todas las puertas del mapa. Abierta no tiene collider y no se puede buscar con la fisica
    public static List<Puerta> puertas = new List<Puerta>();

    bool abierta = false;

    void Awake()
    {
        puertas.Add(this);
    }

    void OnDestroy()
    {
        puertas.Remove(this); // al volver al menu se recarga la escena
    }

    public void Alternar()
    {
        abierta = !abierta;
        foreach (Collider c in GetComponentsInChildren<Collider>()) c.enabled = !abierta;
        foreach (Renderer r in GetComponentsInChildren<Renderer>()) r.enabled = !abierta;
    }
}
