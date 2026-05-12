# Architecture - Ethos

## Resumen

Ethos es una app Android nativa con Kotlin, Jetpack Compose, Material 3 y Navigation Compose. El estado de usuario se guarda localmente con `SharedPreferences` a traves de `EthosRepository`.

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
app/src/main/java/com/example/app_de_ejercicios/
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
: Estado persistido actual de la app, modelos guardables, codec y repositorio. `EthosRepository` expone `state` como estado Compose y persiste cada cambio. `SavedRoutine.isEnabled` junto con `startDate`/`endDate` define si una rutina puede participar como rutina activa/recomendada hoy.

`config/`
: Datos base y catalogos. La biblioteca grande de ejercicios esta partida en varios `ExerciseLibraryDataPartXX.kt` y alimenta el catalogo offline usado por `BaseExercises`.

`ui/theme/`
: Colores, tipografia, shapes y `EthosTheme`. La app respeta `ThemePreference.LIGHT`, `DARK` y `SYSTEM`, mas el flag independiente `EthosProfile.dynamicColorEnabled` para Material You/dynamic color con fallback a la paleta Ethos.

`ui/components/`
: Componentes reutilizables, mapeo de assets, tarjetas, botones, rows y patrones visuales comunes. Tambien contiene utilidades de interaccion como `noRippleClickable` para superficies custom donde el ripple Material rectangular rompe el diseno.

`ui/navigation/`
: Rutas, tabs principales, bottom navigation y `MainTabsPager`. El pager mueve visualmente entre `Inicio`, `Entrenar` y `Perfil`; al asentarse sincroniza la ruta real del `NavHost` para que los subflujos vuelvan al tab correcto.

`ui/screens/`
: Pantallas concretas: `today`, `routines`, `train`, `progress`, `profile`, `exercises` y flujos de creacion. `routines` expone `routinesSectionItems` para que `Entrenar` reutilice el gestor de rutinas como items lazy, sin mantener una segunda lista paralela.

## Flujo Principal

1. `MainActivity` crea `EthosRepository`.
2. `EthosTheme` recibe la preferencia de tema y el flag Material You; elige claro, oscuro, sistema o dynamic color cuando Android lo soporte. En dynamic color permite que el fondo venga del sistema y recalcula superficies elevadas para que las tarjetas no desaparezcan contra el fondo.
3. `EthosApp` configura `NavHost` con inicio en `AppTab.HOY.route`, etiquetado como `Inicio`.
4. Las pantallas reciben `state` y callbacks del repositorio.
5. El bottom navigation aparece solo en las tres rutas principales; esas tabs se renderizan en `HorizontalPager` para permitir swipe horizontal con previsualizacion durante el arrastre.

## Rutas

Tabs principales:

- `today`
- `train`
- `profile`

Subflujos:

- `routines`
- `progress`
- `create_routine_step_1`
- `create_routine_step_2`
- `create_routine_step_3`
- `exercise_library`
- `create_exercise`
- `add_measure`
- `active_session`
- `routine_detail`

## Persistencia

`EthosRepository` usa `SharedPreferences` con key `state`.

Operaciones principales:

- guardar perfil
- guardar/eliminar rutina
- activar/pausar rutina con `setRoutineEnabled`
- guardar/eliminar ejercicio personalizado
- guardar/eliminar medida corporal
- guardar sesion finalizada

Las metricas reutilizables de semana y progreso viven en `data/EthosMetrics.kt` para que `Inicio`, `Progreso` y los tests usen el mismo calculo.

`EthosRepository.activeRoutine` solo debe devolver rutinas activadas y vigentes para la fecha actual. Las rutinas pausadas, futuras o vencidas siguen guardadas y editables, pero no alimentan `Inicio` ni `Entrenar`.

El formato serializado vive en `EthosStateCodec`. Si se cambian modelos persistidos, revisar compatibilidad de decode/encode y agregar tests para campos nuevos. `isEnabled`, `startDate`, `endDate`, `dynamicColorEnabled`, la seccion de ejercicio de rutina y los campos ampliados de sesion deben mantener compatibilidad con estados antiguos.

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
