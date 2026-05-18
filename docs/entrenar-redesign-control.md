# Rediseño De Entrenar Y Rutinas - Control

## Checklist Principal

| Estado | Tarea | Evidencia |
| --- | --- | --- |
| Hecho | Crear documento de control y registrar estado inicial | `git status --short` limpio; telefono ADB conectado |
| Hecho | Extender modelos de rutina/sesion por serie | `RoutineSetPlan`, `RoutineExercise.setPlans`, `WorkoutSetLog`, `WorkoutExerciseLog.setLogs` |
| Hecho | Agregar duracion estimada calculada desde ejercicios | `RoutineDuration.kt` |
| En curso | Cubrir codec, validadores, duracion y logs con unit tests | `:app:testDebugUnitTest` paso tras primera tanda |
| Hecho | Redisenar creacion de rutina en secciones Semana y Ejercicios | `CreateRoutineScreen.kt`; `compileDebugKotlin` paso |
| Hecho | Compactar selector semanal con animacion Entreno/Recuperacion | Selector corto con `animateColorAsState` |
| Hecho | Implementar programacion Inicio/Fin con calendario interno y rango visible | Creacion y detalle usan calendario inline |
| Hecho | Cambiar hora a Hora preferida con selector tipo rueda y AM/PM | `TimeWheelCard` |
| Hecho | Hacer que ejercicios empiece vacio y se agregue desde boton dedicado | Calentamiento/Principal vacios + boton `Anadir` |
| En curso | Mover busqueda para anadir ejercicio a pantalla interna propia | `create_routine_add_exercise/{section}` agregado; falta compilar/verificar |
| Hecho | Ocultar Guardar rutina hasta tener ejercicio principal | Boton reemplazado por aviso hasta que haya principal |
| Hecho | Conservar draft al retroceder y permitir volver tocando titulo superior | `RoutineDraft` y header clicable |
| Hecho | Actualizar detalle de rutina con secciones, orden, series y valores | `RoutineDetailScreen.kt` |
| Hecho | Reorganizar sesion activa con cronometro total y temporizadores por ejercicio | `ActiveSessionScreen`; `:app:testDebugUnitTest` paso |
| Hecho | Registrar series reales del dia sin modificar rutina base | `WorkoutSetLog` + `buildWorkoutSessionFromLogs` |
| Hecho | Confirmar salida/cancelacion tras iniciar rutina | Tarjeta interna de cancelacion |
| Hecho | Agregar servicio/notificacion real de sesion con cronometro y avisos | `TrainingSessionNotificationService` + permisos manifest |
| Hecho | Actualizar metricas desde logs detallados reales | `EthosMetrics` y `ProgressScreen` leen logs efectivos |
| Pendiente | Actualizar README/PRODUCT/ARCHITECTURE/DECISIONS/WORKLOG si cambia conocimiento reusable |  |
| Pendiente | Ejecutar tests unitarios |  |
| Pendiente | Ejecutar assembleDebug si el estado local es coherente |  |
| Pendiente | Instalar/verificar en telefono conectado y registrar hallazgos |  |
| En curso | Corregir Material You y arranque visual | Dynamic color por defecto/fallback + splash nativo con logo animado |
| En curso | Ajustar app a pantallas 90/120 Hz | Preferencia de refresh rate y carga bajo demanda de tabs |

## Registro De Errores

| Estado | Fuente | Error / Sintoma | Correccion |
| --- | --- | --- | --- |
| Cerrado | Plan inicial | Aun no se ejecuto verificacion despues de cambios | `:app:testDebugUnitTest` paso tras modelo/duracion |
| Cerrado | Compilacion UI crear/detalle | Riesgo de errores por firma de navegacion y Compose | `:app:compileDebugKotlin` paso despues de creacion/detalle |
| Cerrado | Sesion activa/notificacion | Riesgo de errores de manifest, permiso y logs por serie | `:app:testDebugUnitTest` paso tras servicio y logs |
| Abierto | Telefono / crear rutina | En `Semana`, el CTA inferior queda pegado a la barra gestual y el texto de dias de entreno se corta como `Entren` | Texto abreviado; pendiente verificar `navigationBarsPadding` en telefono |
| Abierto | Producto / anadir ejercicio | El buscador aparece debajo de la seccion en vez de abrir pantalla interna | Mover a `CreateRoutineAddExerciseScreen` |
| Abierto | Perfil / Material You | Dynamic color puede quedar apagado por default o fallback antiguo claro | Default/fallback a Material You + oscuro; pendiente verificar |
| Abierto | Arranque / rendimiento | Inicio carga trabajo de `Entrenar` antes de necesitarlo y no muestra logo animado | Splash nativo + `beyondViewportPageCount = 0`; pendiente verificar |
| Abierto | Fluidez / pantalla alta tasa | No se pide refresh alto de forma explicita | Configuracion de refresh preferido y boost por toque; pendiente verificar |
| Cerrado | Compilacion / refresh rate | Kotlin fallo por sombrear `preferredRefreshRate` local con el campo de `LayoutParams` | Usar `this.preferredRefreshRate`; `:app:compileDebugKotlin` paso |
| Cerrado | Recursos / splash | `android:postSplashScreenTheme` no existe en el SDK usado | El theme real se cambia en `MainActivity`; se quito el atributo |

## Notas De Ejecucion

- Estado inicial: workspace limpio antes de crear este documento.
- Telefono detectado por ADB: `22021211RG`.
- La maquina tiene margen razonable al inicio; evitar emulador y builds innecesarios.
- Ajuste de alcance del usuario: no hace falta preservar rutinas creadas en versiones anteriores; se puede priorizar el nuevo modelo y borrar datos viejos si hace falta.
