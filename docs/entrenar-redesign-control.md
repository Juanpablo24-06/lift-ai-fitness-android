# Rediseño De Entrenar Y Rutinas - Control

## Checklist Principal

| Estado | Tarea | Evidencia |
| --- | --- | --- |
| En curso | Crear documento de control y registrar estado inicial | `git status --short` limpio; telefono ADB conectado |
| Hecho | Extender modelos de rutina/sesion por serie | `RoutineSetPlan`, `RoutineExercise.setPlans`, `WorkoutSetLog`, `WorkoutExerciseLog.setLogs` |
| Hecho | Agregar duracion estimada calculada desde ejercicios | `RoutineDuration.kt` |
| En curso | Cubrir codec, validadores, duracion y logs con unit tests | `:app:testDebugUnitTest` paso tras primera tanda |
| Pendiente | Redisenar creacion de rutina en secciones Semana y Ejercicios |  |
| Pendiente | Compactar selector semanal con animacion Entreno/Recuperacion |  |
| Pendiente | Implementar programacion Inicio/Fin con calendario interno y rango visible |  |
| Pendiente | Cambiar hora a Hora preferida con selector tipo rueda y AM/PM |  |
| Pendiente | Hacer que ejercicios empiece vacio y se agregue desde boton dedicado |  |
| Pendiente | Ocultar Guardar rutina hasta tener ejercicio principal |  |
| Pendiente | Conservar draft al retroceder y permitir volver tocando titulo superior |  |
| Pendiente | Actualizar detalle de rutina con secciones, orden, series y valores |  |
| Pendiente | Reorganizar sesion activa con cronometro total y temporizadores por ejercicio |  |
| Pendiente | Registrar series reales del dia sin modificar rutina base |  |
| Pendiente | Confirmar salida/cancelacion tras iniciar rutina |  |
| Pendiente | Agregar servicio/notificacion real de sesion con cronometro y avisos |  |
| Pendiente | Actualizar metricas desde logs detallados reales |  |
| Pendiente | Actualizar README/PRODUCT/ARCHITECTURE/DECISIONS/WORKLOG si cambia conocimiento reusable |  |
| Pendiente | Ejecutar tests unitarios |  |
| Pendiente | Ejecutar assembleDebug si el estado local es coherente |  |
| Pendiente | Instalar/verificar en telefono conectado y registrar hallazgos |  |

## Registro De Errores

| Estado | Fuente | Error / Sintoma | Correccion |
| --- | --- | --- | --- |
| Cerrado | Plan inicial | Aun no se ejecuto verificacion despues de cambios | `:app:testDebugUnitTest` paso tras modelo/duracion |

## Notas De Ejecucion

- Estado inicial: workspace limpio antes de crear este documento.
- Telefono detectado por ADB: `22021211RG`.
- La maquina tiene margen razonable al inicio; evitar emulador y builds innecesarios.
- Ajuste de alcance del usuario: no hace falta preservar rutinas creadas en versiones anteriores; se puede priorizar el nuevo modelo y borrar datos viejos si hace falta.
