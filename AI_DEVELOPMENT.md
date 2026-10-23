# Desarrollo Con IA

Lift fue ideado, diseñado, implementado, documentado y refinado de punta a punta con asistencia de IA en Codex, bajo direccion humana del maintainer.

El trabajo se realizo con modelos de la familia GPT-5 dentro de Codex. La IA no solo genero codigo: tambien ayudo a revisar producto, organizar arquitectura, crear checkpoints de Git, escribir documentacion viva, pulir detalles visuales y verificar que la app siguiera siendo local-first, liviana y usable en telefono.

## Como Se Hizo

1. **Direccion de producto**: se definio que Lift fuera una app Android local-first, sin login ni backend, enfocada en rutinas, entrenamiento y progreso honesto.
2. **Diseño visual**: se usaron referencias en `Diseño final/` y `stitch/` para traducir una direccion oscura, tactil y calmada a Jetpack Compose real.
3. **Implementacion nativa**: la app se construyo con Kotlin, Jetpack Compose, Material 3 y Navigation Compose, evitando usar screenshots como interfaz.
4. **Persistencia local**: el estado de perfil, rutinas, ejercicios, medidas y sesiones se guarda con `SharedPreferences` mediante `LiftRepository` y `LiftStateStore`.
5. **Iteracion con historial**: el trabajo avanzo con commits de checkpoint para conservar la evolucion del proyecto y poder volver a estados anteriores.
6. **Optimizacion**: el catalogo grande de ejercicios, busquedas, thumbnails y pantallas principales se ajustaron para hardware Android modesto.
7. **Publicacion segura**: antes de publicar esta copia se revisaron archivos actuales e historial para evitar credenciales, se elimino tooling interno de agentes y se cambio el email de commits por el noreply publico de GitHub.

## Que Significa "Hecho Con IA"

La IA participo en todo el ciclo:

- exploracion del estado real del repo
- toma de decisiones de producto y UX
- implementacion de pantallas y componentes
- refactor de arquitectura y persistencia
- escritura de tests y comandos de verificacion
- documentacion de decisiones, riesgos y aprendizajes
- preparacion de una copia publica con historial preservado

El maintainer dirigio el criterio de producto, pidio cambios, aprobo direcciones y decidio que la app debia mantenerse simple, local, en español y orientada a uso real.

## Trazabilidad

El historial de Git conserva la secuencia de trabajo, las fechas de commits y los mensajes de mantenimiento. Para esta copia publica se reescribio la identidad de autor a una direccion `noreply` de GitHub y se quitaron artefactos internos que no son necesarios para usar o estudiar el proyecto.

## Evolución de la copia pública

La actualización incorpora capas y MVVM con flujo unidireccional, repositorios compartidos para la sesión, formularios restaurables y transiciones nativas. La presentación usa capturas y una grabación reales con datos ficticios en una instalación separada.

Las actualizaciones públicas se integran sobre el historial público existente, sin importar los commits ni las identidades privadas. Se conserva la licencia MIT, el correo noreply de GitHub y la exclusión de credenciales, firmas, datos personales, configuraciones de máquina y herramientas internas. Las APK se publican como debug con firma estable y código de versión creciente; no incluyen los datos de las capturas.
