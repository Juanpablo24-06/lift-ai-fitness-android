# Lift

Lift es una app Android local-first para crear rutinas, organizar entrenamientos, iniciar sesiones y seguir progreso sin login ni backend.

La experiencia buscada es calmada, clara y ligera: un companero personal de entrenamiento, no una app fitness agresiva ni una pantalla de metricas saturada.

## Desarrollo Con IA

Este proyecto fue ideado, diseñado, implementado, documentado y refinado de punta a punta con asistencia de IA en Codex, usando modelos de la familia GPT-5 y direccion humana del maintainer.

El proceso completo esta explicado en [`AI_DEVELOPMENT.md`](AI_DEVELOPMENT.md): definicion de producto, direccion visual, implementacion nativa en Compose, checkpoints de Git, optimizacion y preparacion de esta copia publica.

## Estado Actual

- En primera apertura muestra onboarding local para nombre, avatar, enfoque, equipo y unidades. Despues abre directo en `Inicio`.
- Interfaz principal con modo oscuro como referencia visual: fondo negro, tarjetas carbon grandes, acentos controlados y navegacion integrada. El modo claro sigue soportado con fondos calidos y el mismo lenguaje tactil. `Tema` permite elegir tematica (`Verde`, `Morado + naranja`, `Rojo + azul`) y Material You como opcion separada; dynamic color esta apagado por defecto para preservar colores Lift y, si se activa, solo toma acentos del telefono.
- Navegacion principal: `Inicio`, `Entrenar`, `Perfil`; se puede deslizar horizontalmente entre esas tabs y ver la pantalla vecina durante el gesto. La bottom nav marca el destino desde el desplazamiento real del dedo, consume su superficie completa y entra/sale con animacion cuando se abren pantallas internas. `Rutinas` se muestra directamente dentro de `Entrenar` y `Progreso` aparece al final de `Inicio`.
- Rutinas, ejercicios personalizados con detalle, medidas y sesiones se guardan localmente.
- El catalogo base de ejercicios usa la biblioteca offline grande del repo y conserva compatibilidad con los ejercicios base antiguos.
- Las tarjetas de progreso de `Inicio` abren detalles internos conectados a sesiones, tiempo, racha y volumen real; las medidas corporales viven en `Perfil`.
- `Entrenar` usa un boton flotante `+` abajo a la derecha para crear rutinas. La lista no muestra una tarjeta de rutina activa separada; cada rutina tiene su propia accion `Comenzar`.
- Crear rutina usa dos secciones internas, `Semana` y `Ejercicios`: no pide objetivo, nivel ni minutos manuales. La duracion se estima desde ejercicios, series, tiempos y descansos.
- Las rutinas se pueden activar o pausar sin borrarlas; `Inicio` y `Entrenar` solo usan rutinas activadas.
- Las rutinas pueden programarse opcionalmente con fecha de inicio y/o fin. Si no tienen fechas, quedan disponibles desde hoy y sin vencimiento.
- La semana de una rutina distingue solo `Entreno` y `Recuperación`; no existe un tercer estado `Libre`.
- La sesion activa muestra la rutina completa en formato compacto y registra series reales por ejercicio (`reps`, tiempo, peso/resistencia y descanso) sin modificar la plantilla de rutina.
- La sesion activa usa notificacion foreground iniciada por el usuario para mostrar cronometro y avisos de cambio de ejercicio/descanso.
- Las pantallas abiertas desde tarjetas o detalles internos entran como vistas internas suaves y, cuando no necesitan la barra inferior, la barra se oculta con animacion y vuelve al retroceder.
- Persistencia actual: `SharedPreferences` mediante `LiftRepository`; no se preservan como requisito las rutinas de versiones anteriores si el nuevo modelo necesita limpiar datos locales.
- Logo/splash propio con simbolo transparente de pulso, hoja y energia; el launcher usa la misma marca sobre fondo Lift oscuro.

## Documentacion Del Proyecto

- `AGENTS.md`: instrucciones operativas para Codex/agentes.
- `PRODUCT.md`: objetivo de producto, pantallas, flujos y criterios de aceptacion.
- `ARCHITECTURE.md`: estructura tecnica, capas, rutas y persistencia.
- `DECISIONS.md`: decisiones duraderas y por que se tomaron.
- `WORKLOG.md`: comandos, aprendizajes y errores que no conviene repetir.
- `AI_DEVELOPMENT.md`: como se construyo el proyecto con asistencia de IA.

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

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
```

Tests unitarios + build debug:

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

## Notas

La carpeta `Diseño final/` contiene referencias visuales y assets fuente. El entorno Python local de esa carpeta (`Diseño final/venv/`) no se versiona.

## Licencia

MIT. Ver [`LICENSE`](LICENSE).
