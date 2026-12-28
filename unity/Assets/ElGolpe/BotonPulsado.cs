using UnityEngine;
using UnityEngine.EventSystems;

// Boton de la pantalla que se puede mantener pulsado (flechas y saltar en el movil)
public class BotonPulsado : MonoBehaviour, IPointerDownHandler, IPointerUpHandler, IPointerExitHandler
{
    public bool Pulsado { get; private set; }

    public void OnPointerDown(PointerEventData datos) { Pulsado = true; }
    public void OnPointerUp(PointerEventData datos) { Pulsado = false; }
    public void OnPointerExit(PointerEventData datos) { Pulsado = false; }
}
