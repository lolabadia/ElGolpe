using UnityEngine;
using UnityEngine.EventSystems;

// Los botones normales de Unity solo avisan al soltar, este sabe si se mantiene pulsado
public class BotonPulsado : MonoBehaviour, IPointerDownHandler, IPointerUpHandler
{
    public bool Pulsado = false;

    public void OnPointerDown(PointerEventData datos)
    {
        Pulsado = true;
    }

    public void OnPointerUp(PointerEventData datos)
    {
        Pulsado = false;
    }
}
