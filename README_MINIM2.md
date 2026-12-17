MINIMO2 Lucas Diez del Corral Ejercicio5

QUE ESTA HECHO
- Backend: nueva ruta GET /dsaApp/elgolpe/media en MediaService.java.
- Android: nueva actividad VideosActivity que pide los videos con Retrofit (getVideos() en ElGolpeApi) y los muestra en una lista. Se entra desde el boton "Videos de suport" de la pantalla principal.

QUE FUNCIONA
- La ruta devuelve los videos en JSON.
- La app muestra la lista con la descripcion y el enlace de cada video.
- Al tocar un video se abre el video fuera de la app.
- Si el servidor no responde sale un aviso.