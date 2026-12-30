using UnityEngine;
using UnityEngine.EventSystems;

// Va en el fondo del joystick, el pomo es un hijo que sigue al dedo
public class Joystick : MonoBehaviour, IPointerDownHandler, IDragHandler, IPointerUpHandler
{
    public RectTransform pomo;

    // Hacia donde apunta, de largo 1 como mucho. A cero si no se toca
    public Vector2 Direccion { get; private set; }

    const float ZonaMuerta = 0.2f; // cerca del centro no se mueve

    public void OnPointerDown(PointerEventData datos)
    {
        OnDrag(datos);
    }

    public void OnDrag(PointerEventData datos)
    {
        // Pasa el dedo de pixeles a unidades del Canvas, asi va bien en cualquier pantalla
        RectTransform fondo = (RectTransform)transform;
        Vector2 dedo;
        RectTransformUtility.ScreenPointToLocalPointInRectangle(fondo, datos.position, datos.pressEventCamera, out dedo);

        float radio = fondo.rect.width / 2;
        Vector2 desdeCentro = Vector2.ClampMagnitude(dedo - fondo.rect.center, radio); // no sale del circulo
        pomo.anchoredPosition = desdeCentro;

        Direccion = desdeCentro / radio;
        if (Direccion.magnitude < ZonaMuerta) Direccion = Vector2.zero;
    }

    public void OnPointerUp(PointerEventData datos)
    {
        pomo.anchoredPosition = Vector2.zero;
        Direccion = Vector2.zero;
    }
}
