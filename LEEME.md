# Mari · Inicio para tablet

Para Mariesmy. El fondo se inspira en el Roque Nublo de Gran Canaria.

Mari es una pantalla de inicio horizontal para Android 10 o superior, diseñada para la Galaxy Tab A7 SM-T500. Funciona con la pantalla táctil y con controles de dirección, selección y atrás. La aplicación está en español.

## Probar sin cambiar el inicio

1. Instala el archivo Mari-1.0.apk en tu tablet. No necesitas root ni desbloquear el gestor de arranque. Si Android te pide autorizar la instalación desde Mis archivos, concede ese permiso solo para esta instalación y retíralo después. Mantén activado Play Protect.
2. Pulsa **Abrir** o toca **Mari** en la lista de aplicaciones. Si Android te pide elegir pantalla de inicio, selecciona **Solo una vez** para probar.
3. Pulsa un acceso de la portada para abrir su aplicación. Si falta, Mari ofrece abrir su ficha de Google Play o cambiar el acceso. La disponibilidad de cada plataforma depende de tu modelo, versión de Android y región.
4. Si te gusta, abre el engranaje de Mari y pulsa **Elegir inicio**. Selecciona **Mari** en Android. También puedes ir a **Ajustes → Aplicaciones → Elegir aplicaciones predeterminadas → Aplicación de inicio**.

Si ya usas ADB en Ubuntu o Windows, otra opción es abrir una terminal en la carpeta del APK, conectar la tablet de confianza por USB y ejecutar estos comandos. En PowerShell, usa `.\adb.exe` si has abierto la carpeta de Platform Tools y ADB no está en el PATH.

```sh
adb devices
adb install -r Mari-1.0.apk
adb shell am start -n es.mari.inicio/.Inicio
```

Desactiva la depuración USB al terminar. El APK se instala de forma independiente del asistente de limpieza de la Tab A7. Si tienes ese asistente, puedes omitir Easy TV Launcher. Deja habilitado Inicio de One UI.

## Personaliza la portada

- **Editar** abre cuatro posiciones. Toca el nombre de una app para sustituirla o usa las flechas para cambiar el orden. Elegir otra favorita intercambia ambas posiciones.
- **Pulsación larga** sobre una tarjeta abre su selector de aplicaciones.
- **Todas las apps** muestra las aplicaciones que se pueden abrir desde el perfil actual. Desliza para recorrerlas.
- **Engranaje** permite elegir otro fondo, recuperar el original o abrir los ajustes de inicio, Wi-Fi y Android. Las imágenes horizontales de proporción 5 a 3 funcionan especialmente bien. El fondo se recorta desde el centro.
- Con un mando o teclado, usa las flechas, el botón central o Intro y Atrás. El botón Inicio lo gestiona Android.

## Volver a Samsung

Abre el engranaje de Mari, pulsa **Elegir inicio** y elige **Inicio de One UI**. Si no puedes acceder a la portada, desliza desde arriba dos veces, pulsa el engranaje del sistema y cambia la aplicación de inicio desde Aplicaciones. Puedes desinstalar Mari después. Al quitarla se borran sus preferencias y su copia del fondo personal.

## Privacidad y reproducción

El único permiso declarado es ACCESS_NETWORK_STATE para el indicador Wi-Fi. El reloj, la batería y la conectividad se actualizan al volver al inicio y cada minuto mientras está visible. Mari carece del permiso INTERNET. No añade publicidad, estadísticas, rastreadores, cuentas, servicios ni sincronización. No lee contraseñas ni se conecta con las cuentas de streaming.

Las favoritas y una copia de tamaño limitado del fondo que elijas se guardan en la propia aplicación. No se modifican las fotos originales. El selector de documentos de Android gestiona el acceso a la imagen. El listado de aplicaciones se obtiene del sistema y se mantiene en memoria.

Cada servicio conserva sus propias políticas, anuncios, permisos, suscripción y restricciones de reproducción. Mari no incorpora películas ni reproduce vídeo, no modifica Widevine ni cambia la resolución de streaming. Si usas Netflix, revisa **Mi Netflix → Menú → Configuración de aplicación → Diagnóstico → Especificaciones de reproducción**. Las marcas de las plataformas identifican sus aplicaciones. Mari es un proyecto independiente.

## Compilar el código

Proyecto Java sin bibliotecas externas en la aplicación. Identificador de la edición instalada `es.mari.inicio`. Android mínimo API 29, objetivo API 34 y compilación API 35.

- En Linux, instala un JDK 17 o 21, zip, OpenSSL, Android SDK Platform 35 y Android SDK Build Tools 35.0.0. Define ANDROID_HOME y ejecuta `bash compilar.sh`. El script valida la firma y la alineación del resultado en la carpeta salida.
- El script crea una clave de firma propia en la primera ejecución. Conserva en privado la carpeta `~/.local/share/mari-firma`. Puedes cambiar esa ruta con MARI_KEY_DIR. Una compilación local con una firma distinta no puede sustituir al APK distribuido. Para conservar ambas ediciones puedes utilizar la variante debug.
- Alternativa para desarrollo en Android Studio con Gradle 8.9 y JDK 17. Abre la carpeta Mari con el archivo settings.gradle. Si tienes Gradle 8.9 instalado, ejecuta `gradle :app:assembleDebug`. El identificador de depuración termina en .dev. La clave privada del APK de distribución no forma parte del proyecto.

La imagen de paisaje incluida se creó para este proyecto. El archivo de instalación no incluye otras aplicaciones ni depende de servidores del desarrollador.
