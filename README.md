# Ethos

Ethos es una app Android local-first para crear rutinas, organizar entrenamientos, iniciar sesiones y seguir progreso sin login ni backend.

## Estado actual

- Abre directo en `Hoy`.
- Interfaz light-only con tonos cálidos y sage green.
- Navegación principal: `Hoy`, `Rutinas`, `Entrenar`, `Progreso`, `Perfil`.
- Rutinas, ejercicios personalizados, medidas y sesiones se guardan localmente.
- Launcher icon propio basado en hoja + pulso.

## Build

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
```

APK generado:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Notas

La carpeta `Diseño final/` contiene referencias visuales y assets fuente. El entorno Python local de esa carpeta (`Diseño final/venv/`) no se versiona.
