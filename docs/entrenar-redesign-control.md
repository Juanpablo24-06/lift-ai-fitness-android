# Rediseño De Entrenar Y Rutinas - Control

## Checklist Principal

| Estado | Tarea | Evidencia |
| --- | --- | --- |
| En curso | Crear documento de control y registrar estado inicial | `git status --short` limpio; telefono ADB conectado |
| Hecho | Extender modelos de rutina/sesion por serie | `RoutineSetPlan`, `RoutineExercise.setPlans`, `WorkoutSetLog`, `WorkoutExerciseLog.setLogs` |
| Hecho | Agregar duracion estimada calculada desde ejercicios | `RoutineDuration.kt` |
| En curso | Cubrir codec, validadores, duracion y logs con unit tests | `:app:testDebugUnitTest` paso tras primera tanda |
| Hecho | Redisenar creacion de rutina en secciones Semana y Ejercicios | `CreateRoutineScreen.kt`; `compileDebugKotlin` paso |
| Hecho | Compactar selector semanal con animacion Entreno/Recuperacion | Selector corto con `animateColorAsState` |
| Hecho | Implementar programacion Inicio/Fin con calendario interno y rango visible | Creacion y detalle usan calendario inline |
| Hecho | Cambiar hora a Hora preferida con selector tipo rueda y AM/PM | `TimeWheelCard` |
| Hecho | Hacer que ejercicios empiece vacio y se agregue desde boton dedicado | Calentamiento/Principal vacios + boton `Anadir` |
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

## Registro De Errores

| Estado | Fuente | Error / Sintoma | Correccion |
| --- | --- | --- | --- |
| Cerrado | Plan inicial | Aun no se ejecuto verificacion despues de cambios | `:app:testDebugUnitTest` paso tras modelo/duracion |
| Cerrado | Compilacion UI crear/detalle | Riesgo de errores por firma de navegacion y Compose | `:app:compileDebugKotlin` paso despues de creacion/detalle |
| Cerrado | Sesion activa/notificacion | Riesgo de errores de manifest, permiso y logs por serie | `:app:testDebugUnitTest` paso tras servicio y logs |

## Notas De Ejecucion

- Estado inicial: workspace limpio antes de crear este documento.
- Telefono detectado por ADB: `22021211RG`.
- La maquina tiene margen razonable al inicio; evitar emulador y builds innecesarios.
- Ajuste de alcance del usuario: no hace falta preservar rutinas creadas en versiones anteriores; se puede priorizar el nuevo modelo y borrar datos viejos si hace falta.
