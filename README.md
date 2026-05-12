# Ethos

Ethos es una app Android local-first para crear rutinas, organizar entrenamientos, iniciar sesiones y seguir progreso sin login ni backend.

La experiencia buscada es calmada, clara y ligera: un companero personal de entrenamiento, no una app fitness agresiva ni una pantalla de metricas saturada.

## Estado Actual

- Abre directo en `Inicio`.
- Interfaz principal con modo oscuro como referencia visual: fondo negro, tarjetas carbon grandes, acentos controlados y navegacion integrada. El modo claro sigue soportado con fondos calidos y el mismo lenguaje tactil. Material You es una opcion separada dentro de `Tema`: toma acentos del telefono para controles y seleccion, pero conserva superficies Ethos y CTAs principales controlados.
- Navegacion principal: `Inicio`, `Entrenar`, `Perfil`; se puede deslizar horizontalmente entre esas tabs y ver la pantalla vecina durante el gesto. La bottom nav marca el destino desde el desplazamiento real del dedo, no solo al final del gesto. `Rutinas` se muestra directamente dentro de `Entrenar` y `Progreso` aparece al final de `Inicio`.
- Rutinas, ejercicios personalizados con detalle, medidas y sesiones se guardan localmente.
- El catalogo base de ejercicios usa la biblioteca offline grande del repo y conserva compatibilidad con los ejercicios base antiguos.
- Las tarjetas de progreso abren detalles internos conectados a sesiones, semana, tiempo, racha, volumen y medidas reales; cada tarjeta tiene destino propio.
- Las rutinas se pueden activar o pausar sin borrarlas; `Inicio` y `Entrenar` solo usan rutinas activadas.
- Las rutinas pueden programarse opcionalmente con fecha de inicio y/o fin. Si no tienen fechas, quedan disponibles desde hoy y sin vencimiento.
- La semana de una rutina distingue solo `Entreno` y `Recuperación`; no existe un tercer estado `Libre`.
- Persistencia actual: `SharedPreferences` mediante `EthosRepository`; las sesiones guardan resumen de series completadas cuando se registran desde la sesion activa.
- Launcher icon propio basado en hoja + pulso.
- Skill local visual instalada: `.agents/skills/imagegen-frontend-web`.

## Documentacion Del Proyecto

- `AGENTS.md`: instrucciones operativas para Codex/agentes.
- `PRODUCT.md`: objetivo de producto, pantallas, flujos y criterios de aceptacion.
- `ARCHITECTURE.md`: estructura tecnica, capas, rutas y persistencia.
- `DECISIONS.md`: decisiones duraderas y por que se tomaron.
- `WORKLOG.md`: comandos, aprendizajes y errores que no conviene repetir.

## Referencias Visuales

Fuente principal:

```text
Diseño final/
```

Fuente complementaria:

```text
stitch/
```

La referencia principal es la base oscura/tactil definida en `Inicio` y extendida a `Rutinas`: tarjetas carbon, mucho aire, acentos controlados y acciones claras. `stitch/ethos_breath/DESIGN.md` queda como apoyo historico para una app fitness calmada y respirable, no como clon literal.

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
