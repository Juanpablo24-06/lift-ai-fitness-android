# Rediseño De Entrenar Y Rutinas - Control

## Checklist Principal

| Estado | Tarea | Evidencia |
| --- | --- | --- |
| Hecho | Crear documento de control y registrar estado inicial | `git status --short` limpio; telefono ADB conectado |
| Hecho | Extender modelos de rutina/sesion por serie | `RoutineSetPlan`, `RoutineExercise.setPlans`, `WorkoutSetLog`, `WorkoutExerciseLog.setLogs` |
| Hecho | Agregar duracion estimada calculada desde ejercicios | `RoutineDuration.kt` |
| Hecho | Cubrir codec, validadores, duracion y logs con unit tests | `EthosStateCodecTest`, `EthosMetricsTest`, `RoutineDurationTest` |
| Hecho | Redisenar creacion de rutina en secciones Semana y Ejercicios | `CreateRoutineScreen.kt`; `compileDebugKotlin` paso |
| Hecho | Compactar selector semanal con animacion Entreno/Recuperacion | Selector corto con `animateColorAsState`; sin ruta vieja del tercer paso |
| Hecho | Implementar programacion Inicio/Fin con calendario interno y rango visible | Creacion y detalle usan calendario inline |
| Hecho | Cambiar hora a Hora preferida con selector tipo rueda y AM/PM | `TimeWheelCard` |
| Hecho | Hacer que ejercicios empiece vacio y se agregue desde boton dedicado | Calentamiento/Principal vacios + boton `Anadir` |
| Hecho | Mover busqueda para anadir ejercicio a pantalla interna propia | Verificado en telefono: pantalla `Anadir ejercicio`, retorno a `Ejercicios` con item agregado |
| Hecho | Ocultar Guardar rutina hasta tener ejercicio principal | Boton reemplazado por aviso hasta que haya principal |
| Hecho | Conservar draft al retroceder y permitir volver tocando titulo superior | `RoutineDraft` y header clicable |
| Hecho | Actualizar detalle de rutina con secciones, orden, series y valores | `RoutineDetailScreen.kt` |
| Hecho | Reorganizar sesion activa con cronometro total y temporizadores por ejercicio | `ActiveSessionScreen`; `:app:testDebugUnitTest` paso |
| Hecho | Registrar series reales del dia sin modificar rutina base | `WorkoutSetLog` + `buildWorkoutSessionFromLogs` |
| Hecho | Confirmar salida/cancelacion tras iniciar rutina | Tarjeta interna de cancelacion |
| Hecho | Agregar servicio/notificacion real de sesion con cronometro y avisos | `TrainingSessionNotificationService` + permisos manifest |
| Hecho | Actualizar metricas desde logs detallados reales | `EthosMetrics` y `ProgressScreen` leen logs efectivos |
| Hecho | Actualizar README/PRODUCT/ARCHITECTURE/DECISIONS/WORKLOG si cambia conocimiento reusable | Docs actualizados con onboarding, Material You, descanso por ejercicio, splash y arranque |
| Hecho | Ejecutar tests unitarios | `JAVA_HOME=/opt/android-studio/jbr ./gradlew :app:testDebugUnitTest --no-daemon` paso |
| Hecho | Ejecutar assembleDebug si el estado local es coherente | `JAVA_HOME=/opt/android-studio/jbr ./gradlew :app:assembleDebug --no-daemon` paso |
| Hecho | Instalar/verificar en telefono conectado y registrar hallazgos | `adb install -r`; verificacion de Semana/Ejercicios/Anadir ejercicio |
| Hecho | Corregir Material You y arranque visual | Dynamic color apagado por defecto/fallback; splash nativo con simbolo transparente |
| Hecho | Ajustar app a pantallas 90/120 Hz | Preferencia de refresh rate, boost por toque y animaciones Compose por tiempo |
| Hecho | Corregir colores de Inicio con paleta Ethos consistente | `TodayScreen` usa acentos Ethos controlados y Material You no se activa por defecto |
| Hecho | Restringir campos numericos a teclado/entrada numerica | Crear rutina, medidas, perfil, crear ejercicio y sesion activa usan `KeyboardType` + sanitizado |
| Hecho | Permitir quitar fecha al tocar de nuevo el mismo dia | Calendario de creacion y detalle alterna seleccion de inicio/fin |
| Hecho | Mover descanso a nivel de ejercicio con selector tipo rueda | Descanso unico por ejercicio con `RestWheel`; series solo reps/tiempo/peso |
| Hecho | Mostrar kg en campos de peso | Crear rutina y sesion activa muestran `Peso (kg)` |
| Hecho | Permitir seleccionar varios ejercicios antes de volver | Pantalla `Anadir ejercicio` con seleccion multiple y check verde inferior derecho |
| Hecho | Compactar sesion activa para ver todos los ejercicios | `RoutineExerciseOverview` muestra la rutina completa y mantiene barra de progreso |
| Hecho | Redisenar logo/splash sin cuadrado visible | `ethos_splash_icon.xml` transparente y sin `windowSplashScreenIconBackgroundColor` |
| Hecho | Crear onboarding inicial real, claro y animado | `OnboardingScreen` con pasos animados, nombre, avatar, enfoque, equipo y unidades |
| Hecho | Optimizar y ordenar codigo para futuras actualizaciones | Onboarding evita construir `NavHost`; helpers pequenos para descanso, inputs y chips |

## Registro De Errores

| Estado | Fuente | Error / Sintoma | Correccion |
| --- | --- | --- | --- |
| Cerrado | Plan inicial | Aun no se ejecuto verificacion despues de cambios | `:app:testDebugUnitTest` paso tras modelo/duracion |
| Cerrado | Compilacion UI crear/detalle | Riesgo de errores por firma de navegacion y Compose | `:app:compileDebugKotlin` paso despues de creacion/detalle |
| Cerrado | Sesion activa/notificacion | Riesgo de errores de manifest, permiso y logs por serie | `:app:testDebugUnitTest` paso tras servicio y logs |
| Cerrado | Telefono / crear rutina | En `Semana`, el CTA inferior queda pegado a la barra gestual y el texto de dias de entreno se corta como `Entren` | Texto abreviado + `navigationBarsPadding`; verificado en telefono |
| Cerrado | Producto / anadir ejercicio | El buscador aparece debajo de la seccion en vez de abrir pantalla interna | `CreateRoutineAddExerciseScreen` verificada en telefono |
| Cerrado | Perfil / Material You | Dynamic color podia romper colores de Inicio desde el default/fallback | Default/fallback a Material You apagado; se conserva como switch manual |
| Cerrado | Arranque / rendimiento | Inicio carga trabajo de `Entrenar` antes de necesitarlo y no muestra logo animado | Splash nativo + `beyondViewportPageCount = 0`; instalado y lanzado sin crash |
| Cerrado | Fluidez / pantalla alta tasa | No se pedia refresh alto de forma explicita | Configuracion de refresh preferido y boost por toque en `MainActivity` |
| Cerrado | Compilacion / refresh rate | Kotlin fallo por sombrear `preferredRefreshRate` local con el campo de `LayoutParams` | Usar `this.preferredRefreshRate`; `:app:compileDebugKotlin` paso |
| Cerrado | Recursos / splash | `android:postSplashScreenTheme` no existe en el SDK usado | El theme real se cambia en `MainActivity`; se quito el atributo |
| Cerrado | Telefono / anadir ejercicio | Al seleccionar un ejercicio, volvia a `Semana` en vez de `Ejercicios` | Navegacion vuelve a `CREAR_RUTINA_2` con `popUpTo`; verificado en telefono |
| Cerrado | Usuario / Inicio | Colores de Inicio todavia se percibian mal | Acentos de Inicio ajustados + Material You apagado por defecto |
| Cerrado | Usuario / formularios | Campos numericos aceptaban letras o teclado completo | `KeyboardType.Number/Decimal` y sanitizado en campos numericos |
| Cerrado | Usuario / calendario | Tocar el mismo dia no quitaba la fecha | Toggle de mismo dia en inicio/fin |
| Cerrado | Usuario / series | Descanso aparecia por serie y se repetia de forma ruidosa | Descanso unico por ejercicio con rueda |
| Cerrado | Usuario / anadir ejercicio | Se agregaba uno por vez y volver no quedaba claro | Seleccion multiple + check verde inferior derecho |
| Cerrado | Usuario / sesion activa | Detalle del ejercicio ocupaba demasiado; no se veian todos los ejercicios | Lista compacta completa en sesion activa |
| Cerrado | Usuario / splash | Logo aparecia con cuadrado detras | Asset transparente y splash sin fondo de icono |
| Cerrado | Usuario / primera apertura | Onboarding anterior era basico | Onboarding animado con nombre/preferencias |
| Cerrado | Compilacion / limpieza tercer paso | Al quitar la ruta vieja del tercer paso quedo `@Composable` duplicado | Se elimino la anotacion repetida en `CreateRoutineScreen.kt` |

## Notas De Ejecucion

- Estado inicial: workspace limpio antes de crear este documento.
- Telefono detectado por ADB: `22021211RG`.
- La maquina tiene margen razonable al inicio; evitar emulador y builds innecesarios.
- Ajuste de alcance del usuario: no hace falta preservar rutinas creadas en versiones anteriores; se puede priorizar el nuevo modelo y borrar datos viejos si hace falta.
- Checkpoint antes de nueva tanda del 2026-05-17: `bb19e56 checkpoint: refine routine creation and launch polish`.
- El telefono sera desconectado para la siguiente tanda; no usar emulador ni procesos visuales pesados locales.
