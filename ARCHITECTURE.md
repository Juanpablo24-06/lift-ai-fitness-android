# Architecture - Lift

## Resumen

Lift es una app Android nativa con Kotlin, Jetpack Compose, Material 3 y Navigation Compose. El estado de usuario se guarda localmente con `SharedPreferences` a traves de `LiftStateStore`, expuesto a UI mediante `LiftRepository`.

No hay backend, login ni sincronizacion remota. La prioridad actual es una UI nativa clara, local-first y facil de seguir trabajando.

## Stack

- Kotlin.
- Jetpack Compose.
- Material 3.
- Navigation Compose.
- Android Gradle Plugin 9.0.1.
- Min SDK 31, target/compile SDK 36.
- Persistencia local simple con `SharedPreferences`.

## Mapa De Carpetas

```text
app/src/main/java/com/juan/lift/
  MainActivity.kt
  config/
  data/
  types/
  ui/
    components/
    navigation/
    screens/
    theme/
```

## Capas

`types/`
: Modelos historicos o generales de dominio. No debe depender de UI.

`data/`
: Estado persistido actual de la app, modelos guardables, codec, helpers puros y repositorio. `LiftRepository` expone `state` como estado Compose y delega persistencia en `data/local/LiftStateStore`, de modo que luego se pueda cambiar `SharedPreferences` por Room, archivo, sync local o API sin rehacer pantallas. `SavedRoutine.isEnabled` junto con `startDate`/`endDate` define si una rutina puede participar como rutina activa/recomendada hoy. `RoutineSetPlan` guarda la plantilla por serie de una rutina y `WorkoutSetLog` guarda lo que paso ese dia sin modificar la plantilla.

`ExerciseCatalogSnapshot` centraliza la vista combinada de ejercicios base y personalizados: lista deduplicada, `byId`, conteos y filtros de busqueda/categoria. Las pantallas que necesitan catalogo deben crearlo con `remember(state.customExercises) { exerciseCatalogSnapshot(state.customExercises) }` y reutilizarlo, en vez de reconstruir listas o mapas durante recomposiciones, busquedas o timers.

`data/local/`
: Persistencia cruda. Hoy implementa `SharedPreferencesLiftStateStore`; no contiene reglas de UI ni calculos de producto.

`config/`
: Datos base y catalogos. La biblioteca grande de ejercicios esta partida en varios `ExerciseLibraryDataPartXX.kt` y alimenta el catalogo offline usado por `BaseExercises`. El catalogo y el indice de busqueda se construyen de forma lazy para no cargar cientos de ejercicios durante el arranque inicial.

`ui/theme/`
: Colores, tipografia, shapes y `LiftTheme`. La app respeta `ThemePreference.LIGHT`, `DARK` y `SYSTEM`, `ColorThemePreference` para la tematica (`GREEN`, `VIOLET_ORANGE`, `RED_BLUE`) y el flag independiente `LiftProfile.dynamicColorEnabled` para Material You/dynamic color. Dynamic color esta apagado por defecto y, si se activa, solo injerta acentos del telefono sobre las superficies Lift para no romper contraste ni materialidad.

`ui/components/`
: Componentes reutilizables, mapeo de assets, tarjetas, botones, rows y patrones visuales comunes. Tambien contiene utilidades de interaccion como `noRippleClickable` para superficies custom donde el ripple Material rectangular rompe el diseno.

`ui/navigation/`
: Rutas, tabs principales, bottom navigation y `MainTabsPager`. El pager mueve visualmente entre `Inicio`, `Entrenar` y `Perfil`; cambiar entre tabs principales no navega de nuevo el `NavHost`, para evitar recargas y trabas en telefono. La bottom nav usa un estado visible separado del destino programatico del pager y lee el desplazamiento real durante swipe manual para marcar el destino antes de que el pager termine de asentarse. La shell tambien recibe senales de overlays internos (`Entrenar` detalle de ejercicio, `Perfil` secciones) para esconder la bottom nav con `AnimatedVisibility` cuando la vista abierta no la necesita.

`ui/screens/`
: Pantallas concretas: `today`, `routines`, `train`, `progress`, `profile`, `exercises` y flujos de creacion. `routines` expone `routinesSectionItems` para que `Entrenar` reutilice el gestor de rutinas como items lazy, sin mantener una segunda lista paralela.

## Flujo Principal

1. `MainActivity` crea `LiftRepository`, aplica tema y pide una tasa de refresco alta si el dispositivo la ofrece.
2. `LiftTheme` recibe la preferencia de claro/oscuro/sistema, la tematica de color y el flag Material You; cuando Android soporta dynamic color copia acentos/seleccion del sistema sobre la base Lift. El fondo, las superficies principales y los CTAs reutilizables permanecen controlados por Lift para que las tarjetas no desaparezcan ni la app quede dominada por un color del wallpaper.
3. Si `onboardingCompleted` es `false`, `LiftApp` renderiza solo `OnboardingScreen` y no crea `NavHost` ni `HorizontalPager`; esto reduce trabajo en arranque frio.
4. Tras onboarding, `LiftApp` configura `NavHost` con inicio en `AppTab.HOY.route`, etiquetado como `Inicio`.
5. Las pantallas reciben `state` y callbacks del repositorio.
6. El bottom navigation aparece solo en la shell principal; esas tabs se renderizan en `HorizontalPager` para permitir swipe horizontal con previsualizacion durante el arrastre. Las rutas internas salen de esa shell con transiciones suaves y vuelven a la pagina visible esperada. Vistas internas dentro de una tab pueden ocultar la barra temporalmente sin salir del `NavHost`.

## Rutas

Tabs principales:

- `today`
- `train`
- `profile`

Subflujos:

- `routines`
- `progress`
- `progress_sessions`
- `progress_time`
- `progress_streak`
- `progress_volume`
- `week_detail`
- `create_routine_step_1`
- `create_routine_step_2`
- `exercise_library`
- `create_exercise`
- `add_measure`
- `active_session`
- `routine_detail`

## Persistencia

`LiftRepository` usa `LiftStateStore`; la implementacion actual `SharedPreferencesLiftStateStore` usa store `lift_store` con key `state`.

Operaciones principales:

- guardar perfil
- guardar/eliminar rutina
- activar/pausar rutina con `setRoutineEnabled`
- guardar/eliminar ejercicio personalizado
- guardar/eliminar medida corporal
- guardar sesion finalizada

Las metricas reutilizables de semana, racha semanal y progreso viven en `data/LiftMetrics.kt` para que `Inicio`, `Progreso` y los tests usen el mismo calculo. La sesion activa usa `SessionProgress.kt` para calcular porcentaje real por series completadas, no por indice visual del ejercicio actual.

Las pantallas internas de progreso comparten esos helpers y solo leen `WorkoutSession`, `WorkoutExerciseLog` y `WorkoutSetLog`: sesiones, tiempo, racha y volumen no deben derivar datos ficticios ni compartir destino por accidente. `WorkoutSessionBuilder.kt` agrega logs por serie en sesiones reales. `week_detail` usa los mismos calculos semanales para la tarjeta grande de `Inicio`; las medidas corporales viven en `Perfil`.

`LiftRepository.activeRoutine` solo debe devolver rutinas activadas y vigentes para la fecha actual. Las rutinas pausadas, futuras o vencidas siguen guardadas y editables, pero no alimentan `Inicio` ni `Entrenar`.

El formato serializado vive en `LiftStateCodec`. Si se cambian modelos persistidos, agregar tests para campos nuevos. En el rediseño de `Entrenar` no es requisito conservar rutinas locales de versiones anteriores: se prioriza el modelo nuevo por serie y se puede limpiar datos viejos si el flujo lo necesita.

`RoutineExercise.restSeconds` es la fuente del descanso del ejercicio. `RoutineSetPlan.restSeconds` se mantiene serializado para logs/plantillas, pero las pantallas de creacion normalizan todas las series al descanso del ejercicio para no editarlo repetido por serie.

## Notificaciones De Sesion

`training/TrainingSessionNotificationService.kt` es un foreground service iniciado por el usuario desde la sesion activa. Declara tipo `specialUse` para cronometro de entrenamiento, crea su canal y muestra una notificacion persistente con chronometer. La pantalla de sesion sigue siendo la fuente del estado real; el servicio solo refleja cronometro, fase actual y avisos de transicion.

## Assets

Los assets runtime estan en:

```text
app/src/main/res/drawable-nodpi/
```

Las referencias fuente estan en:

```text
Diseño final/
stitch/
```

No usar imagenes de referencia como pantalla completa. Deben convertirse en UI Compose real y assets optimizados.

El splash usa `drawable/lift_splash_icon.xml` como simbolo transparente animado sobre fondo negro; no debe agregarse `windowSplashScreenIconBackgroundColor`, porque Android dibuja un cuadro detras del icono.

## Verificacion

Build recomendado:

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
```

Tests unitarios + build debug:

```bash
JAVA_HOME=/opt/android-studio/jbr ./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Cuando la tarea sea visual, validar en telefono fisico si es posible. Este proyecto debe sentirse fluido en hardware modesto.
