# Product Spec - Ethos

## Objetivo

Ethos es una app Android local-first para crear, organizar, ejecutar y registrar rutinas de entrenamiento. Debe sentirse como un acompanante personal calmado y claro, centrado en ayudar al usuario a entrenar sin friccion.

No es una red social, no es una plataforma con login, no es un dashboard de rendimiento avanzado y no necesita backend por ahora.

## Direccion Actual

- La app abre en `Hoy`.
- No hay login.
- Prioridad actual: fidelidad visual, estructura de pantallas, componentes reutilizables y arquitectura mantenible.
- La persistencia local ya cubre perfil, rutinas, ejercicios personalizados, medidas y sesiones.
- Las rutinas pueden estar activadas o pausadas. Pausar no borra la rutina; solo evita que aparezca como recomendacion activa.
- Se pueden usar datos de muestra para mostrar estados completos, pero no hardcodear grandes datasets dentro de composables.

## Navegacion Principal

La bottom navigation contiene exactamente:

1. `Hoy`
2. `Rutinas`
3. `Entrenar`
4. `Progreso`
5. `Perfil`

`Entrenar` debe sentirse como accion central o destacada cuando el diseno lo permita.

## Pantallas Principales

### Hoy

Estado sin rutina:

- saludo
- fecha discreta
- tarjeta principal de decision rapida
- duracion si hay una rutina activa disponible; no mostrar `Casa`
- CTA principal para crear rutina, elegir una rutina activa o empezar segun contexto
- resumen semanal ligero
- proximo paso como vista previa parcial

Estado con rutina:

- saludo
- fecha discreta
- tarjeta de sesion de hoy
- titulo de rutina
- duracion en capsula; no mostrar ubicacion/casa
- CTA para empezar entrenamiento
- ilustracion integrada de entrenamiento si existe asset real
- resumen semanal ligero
- proximo paso parcial, sin convertir `Hoy` en pantalla de sesion

Reglas especificas:

- `Hoy` responde "que hago ahora".
- Solo usa rutinas activadas. Las rutinas pausadas no deben aparecer como recomendacion del dia.
- No mostrar avatar/perfil en el header de `Hoy`.
- No mostrar campanas, notificaciones remotas ni elementos sociales falsos.
- No listar toda la rutina, historiales ni metricas densas.
- La tarjeta principal puede tener una luz muy sutil recorriendo el borde; debe ser lenta, difuminada y no llamar mas la atencion que el CTA.
- Si el usuario toca la tarjeta principal y hay rutina activa, se abre el detalle de esa rutina; el CTA `Empezar` sigue iniciando la sesion.
- La tarjeta principal no debe usar luces de borde si se perciben como decoracion excesiva.
- La entrada animada de modulos debe sentirse premium y ligera; no repetir la animacion completa cada vez que el usuario vuelve a `Hoy` dentro de la misma sesion.

### Rutinas

Estado vacio:

- titulo de pantalla
- empty-state claro
- CTA para crear rutina
- sugerencias como `Fuerza en casa`, `Movilidad`, `Cuerpo completo`

Estado con rutinas:

- header simple sin filtro superior
- tarjeta resumen compacta con conteo de rutinas activas y accion `+`
- lista de rutinas guardadas como tarjetas tocables completas
- cada rutina muestra titulo, objetivo/nivel, duracion y dias programados
- cada rutina muestra sus dias de ejecucion de forma liviana dentro de su propia tarjeta
- no repetir como texto la cantidad de dias si los dias ya se ven en la tira semanal
- cada rutina tiene toggle para activar/pausar
- activar/pausar es persistente y no destruye datos
- las rutinas pausadas se ven mas suaves, pero siguen legibles
- las rutinas activas aparecen arriba; al pausar una rutina debe bajar con una animacion suave y poco llamativa
- una rutina puede tener inicio y/o fin programado, pero no es obligatorio para crearla
- borrar rutina pertenece al detalle de rutina, no a la lista principal
- no usar flechas para abrir rutina; la tarjeta completa abre el detalle

### Entrenar

Estado sin entrenamiento activo:

- titulo
- empty-state de inicio
- ilustracion relacionada con empezar entrenamiento
- CTA para elegir rutina
- accion secundaria para crear rutina
- historial reciente si existe

Sesion activa:

- rutina activa
- lista de ejercicios
- progreso de ejercicios completados
- finalizar sesion guarda `WorkoutSession` y envia a `Progreso`

### Progreso

Estado vacio:

- titulo
- ilustracion de progreso
- metricas vacias: `Sesiones`, `Minutos`, `Racha`
- explicacion de lo que se vera: constancia, tiempo, volumen, evolucion

Estado con datos:

- sesiones registradas
- medidas corporales
- resumen simple, no dashboard denso
- accion para agregar medida

### Perfil

Perfil local y ajustes:

- avatar
- nombre
- objetivo
- equipo disponible
- notificaciones
- unidades
- tema
- accesos: editar perfil, recordatorios, ayuda
- no mostrar secciones redundantes si los accesos ya estan representados arriba; mantener la pantalla clara y sin bloques repetidos

## Flujos

### Crear Rutina - Paso 1

- volver
- titulo
- indicador de paso
- informacion basica
- campos: nombre, objetivo, nivel, dias por semana, duracion estimada
- CTA `Continuar`

### Crear Rutina - Paso 2

- volver
- titulo
- indicador de paso
- organizacion de lunes a domingo
- cada dia puede ser `Entreno` o `Recuperación`
- `Recuperación` es descanso intencional dentro del plan, no un fallo ni un dia pendiente
- no usar estado `Libre` en la planificacion semanal
- selector de horario sugerido
- programacion opcional: inicio por fecha o por semanas desde hoy; fin por fecha o por duracion en semanas
- botones `Atras` y `Continuar`

### Crear Rutina - Paso 3

- volver
- titulo
- indicador de paso
- buscador de ejercicios
- estado vacio de ejercicios agregados
- ejercicios sugeridos
- descanso entre ejercicios
- botones `Atras` y `Guardar rutina`

### Biblioteca De Ejercicios

- volver
- titulo y subtitulo
- buscador
- filtros: `Todos`, `Fuerza`, `Movilidad`, `Core`
- estado vacio de biblioteca personal
- CTA para crear ejercicio
- lista de ejercicios base/sugeridos

### Crear Ejercicio

- volver
- titulo y subtitulo
- nombre
- tipo
- musculo principal
- musculos secundarios
- equipo
- metodo de registro
- descanso recomendado
- ilustracion opcional
- CTA `Guardar ejercicio`

## Direccion Visual

La direccion anterior calida/sage como base principal queda reemplazada por una base oscura, tactil y premium inspirada en la nueva referencia de `Hoy`.

La direccion actual:

- modo oscuro como referencia principal del producto
- modo claro soportado con el mismo lenguaje visual, traducido a fondos calidos y superficies claras suaves
- fondo oscuro principal `#000000`
- tarjetas carbon solidas: `#15161A`, `#18191D`, `#202126`
- tarjetas grandes, fisicas, sin bordes duros, con esquinas de 28 a 34 dp
- separacion por espacio, escala, contraste tonal y jerarquia, no por divisores fuertes
- acento verde salud `#22C767`
- acentos controlados: naranja `#FF6A2A`, violeta `#5C56A5`, azul `#4EA3FF`, menta `#6FB99A`
- nativa mobile, no web comprimida
- mucho aire, pocos datos por pantalla y una accion principal clara
- botones y chips tipo capsula
- clics en tarjetas custom deben evitar el ripple rectangular grande; usar un feedback discreto o `noRippleClickable` cuando el Material ripple rompa la ilusion visual
- sin glassmorphism, neon, bordes blancos, sombras dramaticas, gradientes pesados ni fotografia realista

Personalidad:

- calma
- foco
- energia controlada
- tactil y humana
- premium simple
- companero personal de entrenamiento

### Hoy Como Referencia

`Hoy` debe responder "que hago ahora". No debe absorber responsabilidades de `Rutinas`, `Entrenar` o `Progreso`.

Debe priorizar:

- saludo, subtexto breve y fecha
- tarjeta principal de sesion con CTA claro
- resumen semanal ligero
- proximo paso como vista previa parcial
- bottom navigation integrada al fondo, sin divisor fuerte

### Rutinas Como Gestor De Planes

`Rutinas` debe sentirse como el lugar para administrar planes, no como otro calendario. La lista usa el mismo lenguaje de `Hoy`, pero con menos hero y mas densidad util.

Debe priorizar:

- conteo de rutinas activas
- crear rutina con `+` principal
- activar/pausar con toggle real
- dias de ejecucion dentro de cada tarjeta
- detalle al tocar la tarjeta completa
- ausencia de filtros/acciones redundantes hasta que haya volumen real de rutinas

## Componentes Esperados

Reutilizar patrones en `ui/components` cuando aparezcan mas de una vez:

- scaffold/padding comun
- bottom nav
- botones primarios/secundarios
- tarjetas
- metric cards
- empty states
- search bar
- filter chips
- step indicator
- exercise rows
- routine cards
- settings rows
- ilustraciones

## Criterios De Aceptacion

- La app abre directo en `Hoy`.
- No hay login.
- La navegacion principal funciona entre las cinco tabs.
- La UI soporta modo claro y oscuro. El claro sigue la direccion warm/sage; el oscuro debe sentirse igual de calmado, natural y legible.
- Los textos visibles estan en espanol.
- Empty states se sienten intencionales, no abandonados.
- Crear rutina, crear ejercicio, biblioteca, progreso y sesion activa son flujos reales.
- `Rutinas` permite activar o pausar rutinas sin borrarlas.
- `Hoy` y `Entrenar` ignoran rutinas pausadas al elegir la rutina activa.
- Las ilustraciones se integran sin fondos checkerboard.
- No se usan screenshots como UI.
- Los clics en tarjetas custom no muestran rectangulos/ripples grandes que cubran la superficie visual.
- El codigo se mantiene modular y entendible.
- El build debug compila antes de declarar una tarea como terminada.
