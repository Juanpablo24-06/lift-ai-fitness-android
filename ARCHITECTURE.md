# Architecture - Lift

## Resumen

Lift es una app Android nativa con Kotlin, Jetpack Compose, Material 3 y Navigation Compose. El estado de usuario se guarda localmente con `SharedPreferences` a traves de `LiftStateStore`, expuesto a UI mediante `LiftRepository`.

No hay backend, login ni sincronizacion remota. La prioridad actual es una UI nativa clara, local-first y facil de seguir trabajando.

## Stack

- Kotlin.
- Jetpack Compose.
- Material 3.
- Navigation Compose.
- Android Gradle Plugin 9.3.1.
- Min SDK 31, target/compile SDK 36.
- Persistencia local simple con `SharedPreferences`.

## Mapa De Carpetas

```text
app/src/main/java/com/juan/lift/
  MainActivity.kt
  app/
  config/
  data/
    local/
  domain/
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
: Estado persistido, modelos guardables, codec, proyecciones puras y repositorios. `LiftRepository` publica `StateFlow<LiftAppState>` de solo lectura y serializa actualizaciones; la persistencia queda en `data/local/LiftStateStore`. No depende de pantallas ni componentes visuales. `SavedRoutine.isEnabled`, sus días y `startDate`/`endDate` determinan la participación en recomendaciones. `RoutineSetPlan` conserva la plantilla; `WorkoutSetLog` registra lo ocurrido en una sesión.

`ActiveWorkoutSessionSnapshot` y su codec describen la sesión recuperable. `ActiveSessionRepository` es el único coordinador de sus escritores: pantalla, miniplayer y notificación. Protege identidad y revisión de la sesión, calcula tiempo transcurrido sin persistir cada tick y conserva el borrador si falla la finalización. `ActiveWorkoutSessionStore` únicamente lee, escribe y limpia almacenamiento crudo. Los cambios durante el entrenamiento nunca mutan la plantilla de `SavedRoutine`.

`ExerciseCatalogSnapshot` centraliza listas, lookup y filtros del catálogo base y personalizado. Los ViewModels reutilizan ese snapshot y ejecutan búsquedas cancelables en `Dispatchers.Default`. `ExerciseSearchViewModel` conserva consulta y paginación; `ExercisePickerState` comparte la búsqueda dentro del dueño de un flujo de rutina. Abrir búsqueda en Entrenar activa su carga; no se materializan índices de búsqueda durante cada recomposición o tick.

`CalendarClock` ofrece una fecha compartida para recomendaciones y métricas. `RoutineEditorDraft` aloja las identidades y operaciones puras del editor; la geometría de arrastre permanece en UI.

`domain/`
: Reglas y coordinación que cruzan operaciones: comandos/reductor de sesión, `FinishWorkoutSession` y selección/orden de rutinas. La finalización guarda historial de forma durable antes de limpiar recuperación y usa una identidad estable para reintentos. No se introduce un caso de uso por cada setter trivial.

`app/`
: `LiftApplication` y `LiftContainer` componen dependencias con vida de aplicación. La Activity y el servicio usan los mismos repositorios. `FeatureViewModelFactories` arma los ViewModels sin un framework de inyección.

`data/local/`
: Adaptadores crudos de SharedPreferences y archivos de imágenes. No contiene reglas de UI ni cálculos de producto. `ExerciseImageFiles` importa y elimina únicamente archivos de su directorio privado, y limpia importaciones incompletas.

`config/`
: Datos base y catalogos. La biblioteca grande de ejercicios esta partida en varios `ExerciseLibraryDataPartXX.kt` y alimenta el catalogo offline usado por `BaseExercises`. El catalogo y el indice de busqueda se construyen de forma lazy para no cargar cientos de ejercicios durante el arranque inicial.

`ui/theme/`
: Colores, tipografia, shapes y `LiftTheme`. La app respeta `ThemePreference.LIGHT`, `DARK` y `SYSTEM`, `ColorThemePreference` para la tematica (`GREEN`, `VIOLET_ORANGE`, `RED_BLUE`) y el flag independiente `LiftProfile.dynamicColorEnabled` para Material You/dynamic color. Dynamic color esta apagado por defecto y, si se activa, solo injerta acentos del telefono sobre las superficies Lift para no romper contraste ni materialidad.

`ui/components/`
: Componentes reutilizables, mapeo de assets, tarjetas, botones, rows y patrones visuales comunes. Tambien contiene utilidades de interaccion como `noRippleClickable` para superficies custom donde el ripple Material rectangular rompe el diseno.

`ui/navigation/`
: Rutas, tabs principales, bottom navigation y `MainTabsPager`. El pager mueve visualmente entre `Inicio`, `Entrenar` y `Perfil`; cambiar entre tabs principales no navega de nuevo el `NavHost`, para evitar recargas y trabas en telefono. La bottom nav es una capsula flotante y usa un estado visible separado del destino programatico del pager; su indicador lee la posicion fraccionaria real durante swipe manual para acompanarlo antes de que el pager termine de asentarse. Cuando existe una sesion recuperable, la misma superficie de la capsula se expande hacia arriba y aloja la fila de sesion sobre las tabs, con una transicion continua y sin segunda tarjeta ni hueco. La shell recibe senales de overlays internos para esconder toda la superficie con `AnimatedVisibility` cuando la vista abierta no la necesita.

`ui/screens/`
: Pantallas y ViewModels por funcionalidad. Compose observa estado con `collectAsStateWithLifecycle` y envía acciones; conserva foco, permisos nativos, scroll, selección visual, geometría y animación. Los borradores y validación viven en ViewModels con `SavedStateHandle`. Los selectores de creación reutilizan el dueño de su flujo. `routinesSectionItems` mantiene una sola lista reutilizable en Entrenar y Rutinas.

`MainOverviewViewModel` comparte las proyecciones de Inicio y Rutinas; `ProgressViewModel` sirve todas las vistas de progreso; `WeekViewModel` conserva semana y selección. Perfil aplica parches sobre el perfil actual para no sobrescribir campos con copias obsoletas. `RoutineDetailViewModel` sigue la vida de la escena retenida, mantiene el contenido saliente durante el cierre y protege frente al cierre tardío de otra rutina. No hay un ViewModel por tarjeta.

## Flujo Principal

1. `MainActivity` carga las dependencias de `LiftApplication` en IO y obtiene `LiftAppViewModel`; aplica tema y pide una tasa de refresco alta si el dispositivo la ofrece.
2. `LiftTheme` recibe la preferencia de claro/oscuro/sistema, la tematica de color y el flag Material You; cuando Android soporta dynamic color copia acentos/seleccion del sistema sobre la base Lift. El fondo, las superficies principales y los CTAs reutilizables permanecen controlados por Lift para que las tarjetas no desaparezcan ni la app quede dominada por un color del wallpaper.
3. Si `onboardingCompleted` es `false`, `LiftApp` renderiza solo `OnboardingScreen` y no crea `NavHost` ni `HorizontalPager`; esto reduce trabajo en arranque frio.
4. Tras onboarding, `LiftApp` configura `NavHost` con inicio en `AppTab.HOY.route`, etiquetado como `Inicio`.
5. Las pantallas reciben sus ViewModels/proyecciones de solo lectura y callbacks de navegación. Las acciones compartidas pasan por `LiftAppViewModel`; no acceden al almacenamiento crudo ni conservan copias mutables del dominio en `remember`.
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

El detalle de rutina es una escena retenida coordinada por `RoutineSceneHost`, no una segunda ruta duplicada. Su ViewModel conserva el editor hasta que concluye la transición.

## Persistencia

`LiftRepository` usa `LiftStateStore`; la implementacion actual `SharedPreferencesLiftStateStore` usa store `lift_store` con key `state`.

Operaciones principales:

- guardar perfil
- guardar/eliminar rutina
- activar/pausar rutina con `setRoutineEnabled`
- guardar/eliminar ejercicio personalizado
- guardar/eliminar medida corporal
- guardar sesion finalizada
- iniciar, recuperar, actualizar y limpiar la sesión mediante `ActiveSessionRepository`

Las metricas reutilizables de semana, racha semanal y progreso viven en `data/LiftMetrics.kt` para que `Inicio`, `Progreso` y los tests usen el mismo calculo. La sesion activa usa `SessionProgress.kt` para calcular porcentaje real por series completadas, no por indice visual del ejercicio actual.

Las pantallas internas de progreso comparten esos helpers y solo leen `WorkoutSession`, `WorkoutExerciseLog` y `WorkoutSetLog`: sesiones, tiempo, racha y volumen no deben derivar datos ficticios ni compartir destino por accidente. `WorkoutSessionBuilder.kt` agrega logs por serie en sesiones reales. `week_detail` usa los mismos calculos semanales para la tarjeta grande de `Inicio`; las medidas corporales viven en `Perfil`.

`RoutineSelection` y la proyección de rutinas recomiendan únicamente planes activos y vigentes. Los planes pausados, futuros o vencidos siguen gestionables. Una sesión ya iniciada puede seguir mostrándose y continuarse aunque su plantilla cambie después.

El formato serializado vive en `LiftStateCodec`. Si se cambian modelos persistidos, agregar tests de compatibilidad. La migración a MVVM conserva los formatos y datos existentes; no migra persistencia ni limpia datos.

`RoutineExercise.restSeconds` es la fuente del descanso del ejercicio. `RoutineSetPlan.restSeconds` se mantiene serializado para logs/plantillas, pero las pantallas de creacion normalizan todas las series al descanso del ejercicio para no editarlo repetido por serie.

## Notificaciones De Sesion

`TrainingSessionNotificationService` es un foreground service iniciado por el usuario, con tipo `specialUse`, canal y chronometer. Sus acciones conservan el reductor `TrainingNotificationActions` y se aplican mediante el `ActiveSessionRepository` compartido. El servicio no escribe al store por fuera del coordinador; las acciones de sesiones antiguas no pueden revivirlas. `ActiveSessionViewModel` observa la misma revisión y envía comandos explícitos. La finalización de pantalla y shell comparte `FinishWorkoutSession`.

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
