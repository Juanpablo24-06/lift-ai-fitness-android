# Control De Implementacion Lift

Este documento se actualiza por tandas durante la conversion de Lift a Lift. Solo se marcan tareas como hechas cuando el cambio esta implementado y verificado por pruebas, build o inspeccion clara.

## Checklist Principal

| Estado | ID Todoist | Tarea | Verificacion |
| --- | --- | --- | --- |
| Hecho | 6ggJjMCJRRq62cvx | Fijar check de seleccion multiple al anadir ejercicios abajo a la derecha | FAB fijo en `CreateRoutineAddExerciseScreen` + compile |
| Hecho | 6ggJjM9qHVqVG6Hx | Corregir defaults raros tipo `68` en series | `routineDefaultsDoNotMergeRepRangesIntoLargeNumbers` |
| Hecho | 6ggJjMFmgmpFC68Q | Colapsar/expandir `Calentamiento` y `Principal` | Secciones compactables + compile |
| Hecho | 6ggJjMFxhV24Pfxx | Redisenar `Ver todo` de Progreso sin repetir Inicio | Progreso con tarjetas horizontales y detalle |
| Hecho | 6ggJjMGmhM4Gf2jx | Alinear colores de calendario/sesiones/series con Inicio | Calendario usa semantica verde/hecho |
| Hecho | 6ggJm52fwChGGG7Q | Renombrar app a Lift | `:app:compileDebugKotlin` |
| Hecho | 6ggJm52qHpcf9pVQ | Revisar Entrenar/detalle y quitar imagenes antiguas incorrectas | Detalle compacto editable + compile |
| Hecho | 6ggJm5332XhwqX3Q | Optimizar carga de la app | Store aislado + catalogo lazy + tests |
| Hecho | 6ggJm5747488F8Jx | Mejorar mezcla de colores manteniendo verde principal | Progreso/inicio balancean verde, naranja, violeta, azul |
| Hecho | 6ggJm57JJFC92PWQ | Corregir porcentaje de sesion y mostrar lista completa | `sessionCompletionFraction` + overview completo |
| Hecho | 6ggJm55cmx8gvcvQ | Reordenar ejercicios durante creacion | Controles subir/bajar por seccion |
| Hecho | 6ggJm56Hjw7cRvXx | Reducir exceso de tarjetas en crear/ver ejercicios | Filas compactas en creacion y detalle |
| Hecho | 6ggJmqw3RHCpGChQ | Tarjetas de progreso horizontales anchas | `MetricWideCard` |
| Hecho | 6ggJmqxg2fhgwPWQ | Quitar Racha como seccion navegable de Progreso | Progreso no muestra tile de racha |
| Hecho | 6ggJmr2pfw5XmGmQ | Mostrar racha semanal en Inicio con insignia Lift | `WeeklyStreakBadge` con logo Lift |
| Hecho | 6ggJmqwfjMxGvQ6x | Detalle de sesiones por ejercicio semana/mes | `SessionPeriodSummary` + filas por ejercicio |
| Hecho | 6ggJp53gGcrrwgqx | Quitar tarjeta de Series en Hoy | Eliminada de `TodayProgressCards` |
| Hecho | 6ggJp7hfxX7v8V5x | Mejorar vista Semana desde Hoy | Semana usa colores y explicacion por dia |
| Hecho | 6ggJpjwJfx7c47hx | Optimizar codigo general | Helpers puros + store + tests |
| Hecho | 6ggJpjvPpfRGVwGQ | Preparar persistencia/navegacion para integridad futura | `LiftStateStore` separa persistencia cruda |
| Hecho | 6ggJpjxmWw6Q9QxQ | Mejorar seleccion de segundos | Inputs numericos y ruedas por pasos |
| Hecho | 6ggJpm3p7hrf7vQQ | Pantalla/panel de descanso con rueda de 5 segundos | Descanso en creacion/custom con 0..600 step 5 |
| Hecho | 6ggJpm3f63vRjgqx | Mejorar recordatorios en Perfil | Rueda hora/min AM-PM + dias explicados |

## Registro De Errores

| Estado | Fecha | Error | Accion |
| --- | --- | --- | --- |
| Cerrado | 2026-05-18 | Pendiente ejecutar tests/build tras el primer bloque de renombre | `:app:compileDebugKotlin` exitoso |
| Cerrado | 2026-05-18 | Unit test fallo porque progreso usaba `sets` historico aunque habia `setPlans` | `SessionProgress.totalPlannedSetCount` usa `effectiveSetPlans` como verdad |

## Checkpoints

| Commit | Estado | Nota |
| --- | --- | --- |
| c77e82b | Hecho | Punto de partida limpio antes de la conversion a Lift |
| 71013ff | Hecho | Renombre Lift y logo base compilando | `checkpoint: convert app identity to Lift` |
| Pendiente | - | Arquitectura, crear rutina, entrenar, progreso y perfil con unit tests | Crear commit `checkpoint:` tras build final |
