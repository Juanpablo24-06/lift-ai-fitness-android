# Project Map - Lift

Este mapa orienta la copia pública. Leer el código actual y solo las fuentes necesarias para cada tarea.

- `README.md`: funciones, capturas, instalación, compilación y publicación.
- `PRODUCT.md`: comportamiento y criterios de producto.
- `ARCHITECTURE.md`: capas, estado, navegación y persistencia.
- `DECISIONS.md`: decisiones duraderas.
- `WORKLOG.md`: comandos y aprendizajes reutilizables.
- `AI_DEVELOPMENT.md`: desarrollo con IA y criterios de publicación.

## Código

Raíz: `app/src/main/java/com/juan/lift/`.

- `app/`: `LiftApplication` y `LiftContainer`; composición de dependencias.
- `data/` y `data/local/`: estado, codecs, repositorios y almacenamiento local.
- `domain/`: coordinación de sesiones y reglas de rutinas.
- `ui/LiftAppViewModel.kt`: acciones y estado compartido de la shell.
- `ui/screens/today/`, `train/`, `routines/`, `progress/`, `profile/` y `flows/`: pantallas y ViewModels.
- `ui/navigation/` y `ui/components/`: navegación, dock, componentes y transiciones.
- `config/` y `types/`: catálogo offline y modelos base.
- `app/src/test/`: pruebas unitarias.

## Medios y distribución

- `docs/images/`: capturas y GIF con datos ficticios, sin datos de usuarios.
- `docs/MIXKIT_SOUNDS.md`: licencia y origen de los sonidos incluidos en la app.
- `scripts/publish-github-debug.sh`: publicador Linux.
- `scripts/publish-github-debug.ps1`: preparación y publicación desde Windows.
- `version.properties`: versión local; las releases remotas también participan en el contador.

No incluir credenciales, firmas, configuraciones de máquina, datos personales ni herramientas privadas.
