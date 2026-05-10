# AGENTS.md - Ethos

## Objetivo Del Proyecto

Ethos es una app Android local-first para crear rutinas, organizar entrenamientos, iniciar sesiones y seguir progreso sin login ni backend. La app debe sentirse como un companero de entrenamiento calmado, claro y liviano, no como una plataforma fitness agresiva ni un dashboard pesado.

## Antes De Trabajar

1. Lee `README.md`, `PRODUCT.md`, `ARCHITECTURE.md`, `DECISIONS.md` y `WORKLOG.md`.
2. Revisa el estado real del codigo antes de asumir que la documentacion esta actualizada.
3. Respeta cambios locales existentes. Si hay archivos modificados que no tocaste, trabaja alrededor de ellos.
4. Si la tarea es visual, mira primero las referencias en `Diseño final/` y `stitch/`.

## Fuentes De Verdad

- Producto y estado: `README.md`.
- Especificacion de pantallas y direccion de producto: `PRODUCT.md`.
- Estructura tecnica: `ARCHITECTURE.md`.
- Decisiones duraderas: `DECISIONS.md`.
- Aprendizajes, errores y comandos: `WORKLOG.md`.
- Referencias finales de UI/assets: `Diseño final/`.
- Referencias Stitch antiguas o complementarias: `stitch/`, especialmente `stitch/ethos_breath/DESIGN.md`.

## Reglas De Producto

- La app abre directo en `Inicio`.
- No agregar login, backend, networking ni cuentas salvo pedido explicito.
- La navegacion principal tiene tres tabs: `Inicio`, `Entrenar`, `Perfil`.
- `Rutinas` vive como gestor interno dentro de `Entrenar`; `Progreso` vive como resumen al final de `Inicio`.
- Las rutinas pueden activarse o pausarse sin borrarse; `Inicio` y `Entrenar` solo deben usar rutinas activadas.
- `Inicio` y `Entrenar` solo deben usar rutinas activadas y vigentes para la fecha actual; las rutinas futuras o vencidas quedan gestionables en `Rutinas`.
- La semana de rutina usa `Entreno` y `Recuperación`; no reintroducir `Libre`.
- El texto visible de UI debe estar en espanol.
- Priorizar experiencia real en telefono fisico y hardware modesto.
- No ejecutar emuladores ni levantar la app localmente en esta computadora salvo pedido explicito; puede no aguantarlo. Preferir build, inspeccion estatica, capturas existentes y pruebas en telefono fisico.
- Mantener la app local-first usando `SharedPreferences`/estado local hasta que se decida otra persistencia.

## Reglas Visuales

- El modo oscuro tactil es la direccion principal actual.
- Usar fondo negro `#000000`, superficies carbon `#15161A`, `#18191D`, `#202126`, tarjetas grandes y esquinas muy redondeadas.
- El modo claro sigue existiendo, pero debe traducir el mismo lenguaje a fondos calidos y superficies claras suaves.
- Usar acentos controlados: verde `#22C767`, naranja `#FF6A2A`, violeta `#5C56A5`, azul `#4EA3FF` y menta `#6FB99A`.
- Evitar glassmorphism, neon, bordes blancos, sombras dramaticas, degradados pesados, fotos realistas y estilo de dashboard denso.
- Usar ilustraciones/assets como apoyo, no como pantallas estaticas.
- No mostrar fondos tipo checkerboard; verificar transparencia real en assets.
- Si una UI se ve artificial, arreglar estructura, espaciado, jerarquia, contenido y assets antes de maquillar colores.

## Arquitectura Y Codigo

- Mantener dependencias simples y hacia adelante: `types`/`data`/`config` -> `ui/theme` -> `ui/components` -> `ui/navigation` -> `ui/screens`.
- No definir modelos de dominio dentro de pantallas.
- Extraer patrones repetidos a `ui/components`.
- Usar Compose real, no screenshots como UI.
- Mantener estado de dominio fuera de `remember`; `remember` solo para estado local de pantalla.
- No introducir abstracciones grandes si el codigo actual no las necesita.

## Documentacion Viva

Actualiza docs solo cuando aparezca conocimiento reutilizable: decisiones, comandos reales, errores, limitaciones del entorno, rutas clave, reglas visuales o criterios de prueba. No conviertas los `.md` en diario de cada paso.

## Skills Locales

Este proyecto puede usar `.agents/skills/imagegen-frontend-web` cuando haya trabajo visual fuerte o se necesiten referencias de imagen. Usala como apoyo de art direction, no como reemplazo de implementar UI nativa.

Si aparece un proceso dificil que se va a repetir, primero evalua su dificultad. Si es conocimiento simple, documentalo en `WORKLOG.md`; si es una decision duradera, guardala en `DECISIONS.md`; si es un flujo repetible con pasos claros, propone crear una skill local en `.agents/skills/`; si ademas es fragil o propenso a errores, considera skill + script. Mantener las skills pequenas y orientadas a una tarea concreta.
