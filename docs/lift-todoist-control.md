# Control De Implementacion Lift

Este documento se actualiza por tandas durante la conversion de Lift a Lift. Solo se marcan tareas como hechas cuando el cambio esta implementado y verificado por pruebas, build o inspeccion clara.

## Checklist Principal

| Estado | ID Todoist | Tarea | Verificacion |
| --- | --- | --- | --- |
| Pendiente | 6ggJjMCJRRq62cvx | Fijar check de seleccion multiple al anadir ejercicios abajo a la derecha | UI crear rutina |
| Pendiente | 6ggJjM9qHVqVG6Hx | Corregir defaults raros tipo `68` en series | Tests defaults/inspeccion |
| Pendiente | 6ggJjMFmgmpFC68Q | Colapsar/expandir `Calentamiento` y `Principal` | UI crear rutina |
| Pendiente | 6ggJjMFxhV24Pfxx | Redisenar `Ver todo` de Progreso sin repetir Inicio | UI progreso |
| Pendiente | 6ggJjMGmhM4Gf2jx | Alinear colores de calendario/sesiones/series con Inicio | UI semana/progreso |
| Hecho | 6ggJm52fwChGGG7Q | Renombrar app a Lift | `:app:compileDebugKotlin` |
| Pendiente | 6ggJm52qHpcf9pVQ | Revisar Entrenar/detalle y quitar imagenes antiguas incorrectas | UI entrenar |
| Pendiente | 6ggJm5332XhwqX3Q | Optimizar carga de la app | Build + inspeccion |
| Pendiente | 6ggJm5747488F8Jx | Mejorar mezcla de colores manteniendo verde principal | UI/theme |
| Pendiente | 6ggJm57JJFC92PWQ | Corregir porcentaje de sesion y mostrar lista completa | Tests + UI sesion |
| Pendiente | 6ggJm55cmx8gvcvQ | Reordenar ejercicios durante creacion | UI crear rutina |
| Pendiente | 6ggJm56Hjw7cRvXx | Reducir exceso de tarjetas en crear/ver ejercicios | UI crear/detalle |
| Pendiente | 6ggJmqw3RHCpGChQ | Tarjetas de progreso horizontales anchas | UI progreso |
| Pendiente | 6ggJmqxg2fhgwPWQ | Quitar Racha como seccion navegable de Progreso | UI progreso |
| Pendiente | 6ggJmr2pfw5XmGmQ | Mostrar racha semanal en Inicio con insignia Lift | UI inicio |
| Pendiente | 6ggJmqwfjMxGvQ6x | Detalle de sesiones por ejercicio semana/mes | UI progreso/sesiones |
| Pendiente | 6ggJp53gGcrrwgqx | Quitar tarjeta de Series en Hoy | UI inicio |
| Pendiente | 6ggJp7hfxX7v8V5x | Mejorar vista Semana desde Hoy | UI semana |
| Pendiente | 6ggJpjwJfx7c47hx | Optimizar codigo general | Tests + build |
| Pendiente | 6ggJpjvPpfRGVwGQ | Preparar persistencia/navegacion para integridad futura | Tests + arquitectura |
| Pendiente | 6ggJpjxmWw6Q9QxQ | Mejorar seleccion de segundos | UI descanso |
| Pendiente | 6ggJpm3p7hrf7vQQ | Pantalla/panel de descanso con rueda de 5 segundos | UI descanso |
| Pendiente | 6ggJpm3f63vRjgqx | Mejorar recordatorios en Perfil | UI perfil |

## Registro De Errores

| Estado | Fecha | Error | Accion |
| --- | --- | --- | --- |
| Cerrado | 2026-05-18 | Pendiente ejecutar tests/build tras el primer bloque de renombre | `:app:compileDebugKotlin` exitoso |

## Checkpoints

| Commit | Estado | Nota |
| --- | --- | --- |
| c77e82b | Hecho | Punto de partida limpio antes de la conversion a Lift |
| Pendiente | - | Renombre Lift y logo base compilando | Crear commit `checkpoint:` |
