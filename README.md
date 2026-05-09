# Ethos

Ethos es una app Android local-first para crear rutinas, organizar entrenamientos, iniciar sesiones y seguir progreso sin login ni backend.

La experiencia buscada es calmada, clara y ligera: un companero personal de entrenamiento, no una app fitness agresiva ni una pantalla de metricas saturada.

## Estado Actual

- Abre directo en `Hoy`.
- Interfaz principal con modo oscuro como referencia visual: fondo negro, tarjetas carbon grandes, acentos controlados y navegacion integrada. El modo claro sigue soportado con fondos calidos y el mismo lenguaje tactil.
- Navegacion principal: `Hoy`, `Rutinas`, `Entrenar`, `Progreso`, `Perfil`.
- Rutinas, ejercicios personalizados, medidas y sesiones se guardan localmente.
- Persistencia actual: `SharedPreferences` mediante `EthosRepository`.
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

La nueva referencia principal es la pantalla `Hoy` oscura/tactil definida en `PRODUCT.md` y registrada en `DECISIONS.md`. `stitch/ethos_breath/DESIGN.md` queda como apoyo historico para una app fitness calmada y respirable, no como clon literal.

## Build

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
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
