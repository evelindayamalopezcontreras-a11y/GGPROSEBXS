# GG PRO SEBXS — Android prototype 0.3

Proyecto Android Studio (Kotlin + WebView) con interfaz HTML, intro MP4 y primeros componentes nativos.

## Abrir y compilar
1. Descarga/extrae el ZIP.
2. Abre la carpeta `GG_PRO_SEBXS_Android` en Android Studio.
3. Deja que Gradle sincronice y compila `app`.
4. Instala el APK de depuración generado en `app/build/outputs/apk/debug/`.

## Permisos
- Superposición: Android debe autorizar "Mostrar sobre otras aplicaciones" desde Ajustes.
- Accesibilidad: activa manualmente "GG PRO SEBXS Key Mapper" en Ajustes > Accesibilidad.

Android exige consentimiento explícito para estos permisos. La app no los activa silenciosamente.

## Qué incluye
- Intro MP4 y pantalla principal dentro de WebView.
- Prototipo de editor visual.
- Guardado local de diseños y puente a preferencias Android.
- Servicio de burbuja flotante.
- Servicio de accesibilidad que escucha teclas y solicita gestos táctiles para controles guardados.

## Limitaciones importantes
Esta es una base de desarrollo, no una APK certificada ni un mapeador universal terminado. La conversión de coordenadas del editor es preliminar y requiere calibración en el dispositivo. Algunos juegos, teclados, capas de seguridad o versiones de Android pueden bloquear o limitar eventos/gestos. No se garantiza compatibilidad con Free Fire ni con cualquier juego. Prueba primero en una app de demostración y revisa los permisos concedidos.

El botón flotante de esta entrega abre GG PRO SEBXS; la pantalla web incluye los controles del prototipo. El siguiente ciclo debe añadir botones nativos para solicitar la superposición y abrir Accesibilidad, además de una pantalla de calibración táctil.

## Icono de la aplicación
El logo de murciélago negro y rojo está configurado como icono launcher (recursos mipmap y adaptive icon). La APK generada desde este proyecto usará ese icono.

## Corrección del flujo de GitHub Actions
El workflow usa `android-actions/setup-android@v4` con aceptación explícita de licencias y Gradle 8.9, compatible con Android Gradle Plugin 8.7.3. Si GitHub muestra otro error, comparte el nuevo registro de la tarea fallida.

## Workflow: corrección del SDK
La compilación ya no usa `android-actions/setup-android`, cuya ejecución intentaba instalar el paquete obsoleto `tools` y fallaba con `Failed to find package 'tools'`. El workflow usa el Android SDK preinstalado en el runner de GitHub, acepta licencias e instala `platform-tools`, `platforms;android-35` y `build-tools;35.0.0` directamente con `sdkmanager`.
