# Lift

Lift es una app Android local-first para crear rutinas, organizar entrenamientos, iniciar sesiones y seguir progreso sin login ni backend.

La experiencia es calmada, clara y ligera: un compañero personal de entrenamiento con rutinas, registro de series y progreso basado en lo que realmente entrenaste.

## Descargar

[Descargar la última APK debug](https://github.com/Juanpablo24-06/lift-ai-fitness-android/releases/latest) · Android 12 o superior.

La APK publicada usa la firma estable y se instala sin datos de demostración precargados. Los datos ficticios que aparecen en las capturas y el GIF se crearon únicamente para presentar la app.

**Compatibilidad con versiones antiguas:** la APK pública `v1.0-debug-4` usa un certificado distinto de la firma estable actual. Una APK con la firma actual no puede instalarse encima de esa versión. Desinstalar Lift elimina sus datos locales; conserva tu instalación anterior si necesitas esos datos. Las instalaciones que ya usan la firma estable actual pueden actualizarse conservando el mismo paquete y un `versionCode` superior.

## Desarrollo con IA

Lift se desarrolla con asistencia de IA en Codex y dirección humana. El proceso y los criterios de esta copia pública están descritos en [AI_DEVELOPMENT.md](AI_DEVELOPMENT.md).

## Lift en movimiento

Un recorrido por la app real: navegación entre pantallas, detalle de rutina y sesión de entrenamiento.

<p align="center">
  <img src="docs/images/recorrido.gif" width="330" alt="Demostración de Lift: navegación, rutinas y sesión de entrenamiento">
</p>

## Capturas

Datos ficticios de demostración: Alex, rutinas de fuerza y movilidad, series con pesos y repeticiones e historial de entrenamientos. Las capturas y la grabación se tomaron el 23 de octubre de 2026 en una instalación aislada de la versión 1.0 (`versionCode 26`), sin modificar los datos de la app original.

<table>
  <tr><th>Inicio</th><th>Entrenar</th><th>Detalle de rutina</th></tr>
  <tr>
    <td><img src="docs/images/inicio.png" width="250" alt="Inicio de Alex: Fuerza total, semana de entrenamiento e historial"></td>
    <td><img src="docs/images/entrenar.png" width="250" alt="Rutinas de demostración: Fuerza total, Movilidad y core y Tren superior"></td>
    <td><img src="docs/images/rutina.png" width="250" alt="Fuerza total: calendario semanal, calentamiento y ejercicios principales"></td>
  </tr>
</table>

<table>
  <tr><th>Historial</th><th>Sesión activa</th></tr>
  <tr>
    <td><img src="docs/images/progreso.png" width="250" alt="Historial de entrenamientos con sesiones de fuerza y movilidad de ejemplo"></td>
    <td><img src="docs/images/sesion.png" width="250" alt="Sesión de Fuerza total con registro de series y descanso"></td>
  </tr>
</table>

## Qué puedes hacer

- Organizar rutinas con días de entrenamiento, recuperación y recordatorios opcionales.
- Buscar ejercicios en el catálogo offline o crear los tuyos con su propio método de registro.
- Entrenar con series, pesos, repeticiones, tiempos y descansos; minimizar la sesión y continuar después.
- Consultar el historial y el progreso por ejercicio a partir de sesiones guardadas.
- Registrar medidas y elegir tema, colores y unidades desde el perfil local.

## Tecnología

Kotlin, Jetpack Compose, Material 3 y Navigation Compose. Android 12 o superior (`minSdk 31`), con `compileSdk` y `targetSdk 36`.

La app usa capas y MVVM con flujo unidireccional: los ViewModels exponen estado de solo lectura y envían acciones a repositorios compartidos. `SharedPreferences` conserva los datos locales; `ActiveSessionRepository` coordina la sesión entre pantalla, controles minimizados y notificación. La geometría, los gestos y las animaciones permanecen en Compose.

## Estado Actual

- En primera apertura muestra onboarding local para nombre, avatar, enfoque, equipo y unidades. Despues abre directo en `Inicio`.
- Interfaz principal con modo oscuro como referencia visual: fondo negro, tarjetas carbon grandes, acentos controlados y navegacion integrada. El modo claro sigue soportado con fondos calidos y el mismo lenguaje tactil. `Tema` permite elegir tematica (`Verde`, `Morado + naranja`, `Rojo + azul`) y Material You como opcion separada; dynamic color esta apagado por defecto para preservar colores Lift y, si se activa, solo toma acentos del telefono.
- Navegacion principal: `Inicio`, `Entrenar`, `Perfil`; se puede deslizar horizontalmente entre esas tabs y ver la pantalla vecina durante el gesto. La bottom nav es una capsula flotante sin franja de fondo, y su seleccion acompana continuamente el desplazamiento real del dedo; entra/sale con animacion cuando se abren pantallas internas. `Rutinas` se muestra directamente dentro de `Entrenar` y `Progreso` aparece al final de `Inicio`.
- Rutinas, ejercicios personalizados con detalle, medidas y sesiones se guardan localmente.
- El catalogo base usa la biblioteca offline grande del repo: muestra nombres en espanol y conserva los nombres originales en ingles solo como alias de busqueda. La busqueda acepta prefijos de palabra, musculo y equipo sin confundir texto en mitad de otra palabra.
- `Inicio` termina con dos destinos de progreso: `Historial de entrenamientos` y `Progreso por ejercicio`; ambos leen registros reales y las medidas corporales viven en `Perfil`.
- `Entrenar` usa un boton flotante `+` abajo a la derecha que gira a `X` y despliega `Nueva rutina` / `Nuevo ejercicio`. La lista no muestra una tarjeta de rutina activa separada; cada rutina tiene su propia accion `Comenzar`.
- Crear rutina usa una pantalla unificada para nombre, dias, ejercicios y recordatorio opcional: no pide objetivo, nivel, fechas de programacion ni minutos manuales. La duracion se estima desde ejercicios, series, tiempos y descansos.
- Las rutinas se pueden activar o pausar sin borrarlas; `Inicio` y `Entrenar` solo usan rutinas activadas y vigentes para la fecha actual. El recordatorio global vive en `Perfil` y cada rutina decide sus dias y hora.
- Las rutinas nuevas no se programan por fecha desde el creador. Si no tienen fechas, quedan disponibles desde hoy y sin vencimiento.
- La semana de una rutina distingue solo `Entreno` y `Recuperación`; no existe un tercer estado `Libre`.
- La sesion activa muestra la rutina completa en formato compacto, registra series reales por ejercicio (`reps`, tiempo, peso/resistencia y descanso) sin modificar la plantilla y conserva borradores, notas y temporizadores si Android recrea el proceso.
- Al retroceder despues de comenzar una sesion, Lift guarda el borrador y la minimiza como una barra sobre la navegacion; tocarla restaura la sesion sin reiniciar el tiempo. Finalizar o descartar son acciones explicitas.
- La sesion activa usa notificacion foreground iniciada por el usuario para mostrar cronometro y avisos de cambio de ejercicio/descanso.
- Las pantallas abiertas desde tarjetas o detalles internos entran como vistas internas suaves; cuando no necesitan la barra inferior, esta se oculta con animacion y vuelve al retroceder. La sesion minimizada se representa como mini reproductor sobre esa barra.
- Persistencia actual: `SharedPreferences` mediante `LiftRepository`; la migración a MVVM conserva los formatos guardados y los datos existentes.
- Logo/splash propio con simbolo transparente de pulso, hoja y energia; el launcher usa la misma marca sobre fondo Lift oscuro.

## Documentacion Del Proyecto

- `AGENTS.md`: reglas de trabajo para Codex/agentes: como leer contexto, que respetar y que evitar.
- `PROJECT_MAP.md`: indice operativo para elegir scope y archivos antes de tocar codigo.
- `PRODUCT.md`: objetivo de producto, pantallas, flujos, textos y criterios de aceptacion.
- `ARCHITECTURE.md`: estructura tecnica, capas, rutas, persistencia y limites entre modulos.
- `DECISIONS.md`: decisiones duraderas y por que se tomaron; sirve para no redescubrir debates.
- `WORKLOG.md`: comandos reales, errores encontrados, soluciones aplicadas y aprendizajes que conviene recordar.

## Referencias Visuales

Fuente principal:

```text
Diseño final/
```

Fuente complementaria:

```text
stitch/
```

La referencia principal es la base oscura/tactil definida en `Inicio` y extendida a `Rutinas`: tarjetas carbon, mucho aire, acentos controlados y acciones claras. `stitch/lift_breath/DESIGN.md` queda como apoyo historico para una app fitness calmada y respirable, no como clon literal.

## Build

Windows (PowerShell):

```powershell
.\gradlew.bat :app:assembleDebug
```

Linux:

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
```

Tests unitarios + build debug local:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

```bash
JAVA_HOME=/opt/android-studio/jbr ./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

APK generado:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Verificacion

Para cambios visuales o de flujo, compilar no alcanza. Validar en telefono fisico cuando sea posible:

- navegacion entre tabs
- scroll
- legibilidad
- rendimiento
- assets sin fondos incorrectos
- flujos de crear rutina, crear ejercicio, medidas y sesion activa

## Actualizaciones mediante GitHub Releases

Este repositorio público contiene el código fuente y el canal de distribución de Lift. La app consulta las releases públicas para buscar actualizaciones.

Lift distribuye por ahora únicamente APK `debug`, firmados de forma estable, desde las Releases públicas de `Juanpablo24-06/lift-ai-fitness-android`. La app consulta la última release una vez al entrar en `Perfil`; no requiere login, cuenta de Google ni token.

- `Actualizar` comprueba la release, pide confirmación, descarga el APK dentro de la app mediante `DownloadManager` y abre el instalador de Android. Intenta instalar encima de Lift y conservar los datos locales.
- `Instalación limpia` comprueba y descarga primero el APK dentro de Lift. Solo cuando Android confirma que terminó habilita la desinstalación. El archivo queda en `Descargas`; tras desinstalar, el usuario debe abrirlo manualmente desde la notificación o el administrador de archivos. Este flujo elimina todos los datos locales.
- Android no permite una instalación silenciosa. La primera vez puede solicitar permiso para instalar aplicaciones desde Lift y siempre muestra su confirmación de instalación.

El contrato de publicación usa etiquetas `v<VERSION_NAME>-debug-<VERSION_CODE>` y un único asset APK. Como el repositorio es público, cualquier persona que conozca su dirección puede descargar esas compilaciones.

### Firma y versiones

Las compilaciones debug publicadas usan la firma estable local. Si esa firma no está disponible, Android Studio y `assembleDebug` usan la clave debug local de Android únicamente para desarrollo; esos APK no deben publicarse ni pueden actualizar una instalación firmada con el certificado estable. El script de publicación exige la firma estable mediante `-Plift.requireStableSigning=true`, verifica el certificado y solo publica debug. Release también permanece bloqueado sin la firma estable:

```text
Keystore: ~/.config/lift/lift-release.jks
Contraseña: ~/.config/lift/release-store.pass
Alias: lift-release
SHA-256: 9D:45:1F:59:0B:EF:60:F7:A9:4F:E9:AD:DD:88:F4:C7:41:5E:B7:B9:7D:36:D2:C3:A5:3F:02:10:DF:A7:89:5D
```

El keystore y la contraseña nunca deben copiarse al repositorio. Si falta alguno, release y la publicación fallan con un mensaje explícito; Android Studio, tests unitarios y builds debug locales siguen funcionando con la firma debug local.

Para que una actualización se instale encima de otra deben conservarse `applicationId = com.juan.lift`, el certificado anterior y un `versionCode` superior. `version.properties` es la fuente de verdad local de `VERSION_CODE` y `VERSION_NAME`; el script de publicación incrementa el código bajo un bloqueo para no reutilizarlo en dos publicaciones locales simultáneas. El cambio de `version.properties` debe conservarse en el historial del proyecto.

Una instalación existente firmada con la antigua clave debug no es actualizable con la clave estable. Esa primera transición requiere desinstalar Lift e instalar una compilación estable; después los APK debug publicados pueden instalarse encima si mantienen firma, paquete y un `versionCode` creciente.

### Publicar

El script valida Java, Gradle, autenticación de GitHub CLI, visibilidad pública del repositorio, firma local, tests, APK y certificado antes de subir. Compara el contador local con las releases remotas, incrementa `versionCode` y solo admite debug. No guarda credenciales ni tokens.

Debug:

```bash
./scripts/publish-github-debug.sh "Notas de la versión"
```

En Windows (PowerShell), la preparación y la publicación son pasos separados para que el código de la versión quede guardado en `main` antes de crear la release:

```powershell
.\scripts\publish-github-debug.ps1 -Mode Prepare
# Guardar y subir el código con version.properties actualizado.
.\scripts\publish-github-debug.ps1 -Mode Publish -NotesFile .\tmp\release-notes.md
```

No existe un comando de publicación release mientras rija la decisión debug-only. `version.properties` y las etiquetas remotas forman conjuntamente el contador autoritativo; no se debe subir un APK por fuera del script.

> **Advertencia para Google Play:** antes de publicar allí hay que retirar el autoactualizador externo y el permiso `REQUEST_INSTALL_PACKAGES` de esa variante, y usar el mecanismo de actualización de Google Play.

## Notas

La carpeta `Diseño final/` contiene referencias visuales y assets fuente. El entorno Python local de esa carpeta (`Diseño final/venv/`) no se versiona.

## Licencia

MIT. Ver [LICENSE](LICENSE). Los sonidos de terceros conservan su licencia, documentada en [docs/MIXKIT_SOUNDS.md](docs/MIXKIT_SOUNDS.md).
