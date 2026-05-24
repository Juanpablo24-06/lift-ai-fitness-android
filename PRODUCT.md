# Product Spec - Lift

## Objetivo

Lift es una app Android local-first para crear, organizar, ejecutar y registrar rutinas de entrenamiento. Debe sentirse como un acompanante personal calmado y claro, centrado en ayudar al usuario a entrenar sin friccion.

No es una red social, no es una plataforma con login, no es un dashboard de rendimiento avanzado y no necesita backend por ahora.

## Direccion Actual

- La app abre en `Inicio`.
- No hay login.
- Prioridad actual: fidelidad visual, estructura de pantallas, componentes reutilizables y arquitectura mantenible.
- La persistencia local ya cubre perfil, rutinas, ejercicios personalizados, medidas y sesiones.
- Las metricas de progreso deben salir de sesiones, series y medidas guardadas; no mostrar graficas o valores ficticios como si fueran datos reales.
- Las rutinas pueden estar activadas o pausadas. Pausar no borra la rutina; solo evita que aparezca como recomendacion activa.
- Las medidas corporales pertenecen a `Perfil`; `Progreso` resume entrenamiento registrado.
- Las pantallas internas que no necesitan la bottom nav deben esconderla con una transicion suave y devolverla al retroceder.
- La primera apertura muestra un onboarding real, local y ligero para nombre, avatar, enfoque, equipo y unidades. Despues de completarlo, la app abre en `Inicio`.
- Material You/dynamic color queda apagado por defecto para no romper los colores de `Inicio`; se puede activar en `Perfil > Tema`.
- El splash debe mostrar un simbolo propio de Lift sin cuadrado visible, sobre fondo negro.
- La app debe pedir la tasa alta de refresco disponible cuando el dispositivo lo soporte y mantener animaciones basadas en tiempo, no en frames fijos.
- Se pueden usar datos de muestra para mostrar estados completos, pero no hardcodear grandes datasets dentro de composables.

## Navegacion Principal

La bottom navigation contiene exactamente:

1. `Inicio`
2. `Entrenar`
3. `Perfil`

`Rutinas` vive visible dentro de `Entrenar` como gestor de planes. `Progreso` vive al final de `Inicio` como tarjetas de resumen.

## Pantallas Principales

### Inicio

Estado sin rutina:

- saludo
- fecha discreta
- bloque principal de decision rapida, libre sobre el fondo de la pantalla
- duracion si hay una rutina activa disponible; no mostrar `Casa`
- CTA principal para crear rutina, elegir una rutina activa o empezar segun contexto
- resumen semanal ligero basado en rutinas activas de la semana
- tarjetas compactas de progreso al final

Estado con rutina:

- saludo
- fecha discreta
- bloque de sesion de hoy
- titulo de rutina
- duracion en capsula; no mostrar ubicacion/casa
- CTA para empezar entrenamiento
- ilustracion integrada de entrenamiento si existe asset real
- resumen semanal ligero basado en rutinas activas de la semana
- tarjetas compactas de progreso al final

Reglas especificas:

- `Inicio` responde "que hago ahora".
- Solo usa rutinas activadas. Las rutinas pausadas no deben aparecer como recomendacion del dia.
- No mostrar avatar/perfil en el header de `Inicio`.
- No mostrar campanas, notificaciones remotas ni elementos sociales falsos.
- No listar toda la rutina, historiales ni metricas densas.
- Tocar el bloque principal no abre detalle por ahora; el CTA `Empezar` inicia la sesion.
- El bloque principal no debe usar luces de borde ni efectos decorativos alrededor; el foco debe estar en la rutina, la duracion y el CTA.
- La entrada animada de modulos debe sentirse premium y ligera; no repetir la animacion completa cada vez que el usuario vuelve a `Inicio` dentro de la misma sesion.
- `Tu semana` en `Inicio` muestra 7 puntos semanales. Al tocarla abre el detalle semanal, donde esos puntos se estiran con una transicion suave a barras verticales con minutos a la derecha. Verde es entrenamiento hecho en dia planificado, naranja es plan pendiente, morado es entrenamiento extra en dia no planificado y los dias sin plan ni sesion no dibujan barra.
- `Próximo paso` no se muestra en `Inicio`; ese detalle pertenece al flujo de sesion/entrenamiento.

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
- cada rutina muestra titulo, duracion estimada calculada y dias programados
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
- seccion `Rutinas` visible dentro de la misma pantalla, no escondida tras una ruta obligatoria
- boton flotante `+` abajo a la derecha, encima de la bottom nav, para crear rutina
- no mostrar tarjeta separada de `rutina activa`; el estado de hoy vive en `Inicio`
- buscador de ejercicios colapsado; los ejercicios solo aparecen cuando el usuario abre la busqueda
- al abrir el buscador, la tarjeta `Buscar ejercicios` se convierte en el campo de texto y enfoca el teclado; no debe aparecer una segunda barra duplicada debajo
- mientras el buscador esta abierto, los gestos horizontales sobre filtros/listas de ejercicios no deben arrastrar el pager principal hacia `Inicio` o `Perfil`
- cada ejercicio puede abrir un detalle con descripcion, musculos, equipo, metodo, descanso, dificultad, sugerencia e instrucciones si existen
- las imagenes de ejercicios son opcionales; si un ejercicio no tiene ilustracion especifica, no mostrar placeholder grande
- lista de rutinas con activar/pausar y acceso al detalle tocando la tarjeta
- cada rutina visible en `Entrenar` tiene accion `Comenzar`; si esta pausada o fuera de fecha, comenzar la activa para iniciar esa sesion
- el detalle de ejercicio se abre como una vista interna, no expandiendo la tarjeta; al volver debe conservar el buscador y el scroll exactos
- historial reciente si existe

Sesion activa:

- rutina activa
- cronometro total desde que empieza la rutina
- lista compacta de todos los ejercicios de la rutina, con estado actual/completado/pendiente
- barra de progreso de ejercicios completados
- temporizador por ejercicio cuando corresponde
- registro editable por serie: repeticiones, tiempo y peso/resistencia segun el ejercicio
- el descanso se define a nivel de ejercicio y aplica a todas sus series
- al salir despues de comenzar, preguntar si se desea cancelar la rutina
- notificacion foreground con cronometro de sesion y avisos al terminar tiempos de ejercicio o descanso
- finalizar sesion guarda `WorkoutSession` con logs por serie y vuelve a `Inicio`, donde el progreso se ve al final

### Progreso En Inicio

Estado vacio:

- titulo
- tarjetas conectadas a pantallas internas aunque esten vacias: sesiones, minutos, racha y series/volumen
- explicacion de lo que se vera sin datos ficticios

Estado con datos:

- sesiones registradas
- resumen simple, no dashboard denso
- cada tarjeta abre un detalle distinto y conectado: historial de sesiones, minutos por semana, racha o volumen por ejercicio
- no repetir la tarjeta de semana dentro de progreso; la semana grande de `Inicio` abre su propio detalle semanal

### Perfil

Perfil local y ajustes:

- avatar
- nombre
- objetivo
- equipo disponible
- medidas corporales y acceso para agregar/eliminar registros
- notificaciones
- unidades
- tema
- selector de tematica: `Verde` por defecto, `Morado + naranja` y `Rojo + azul`
- Material You como opcion separada dentro de `Tema`, independiente de claro/oscuro/sistema
- accesos: editar perfil, recordatorios, ayuda
- cada seccion se abre como pantalla interna integrada, no como contenido desplegado debajo de la fila
- no mostrar secciones redundantes si los accesos ya estan representados arriba; mantener la pantalla clara y sin bloques repetidos

## Flujos

### Crear Rutina - Semana

- volver
- titulo
- indicador sin numeros
- campo nombre
- organizacion compacta de lunes a domingo
- cada dia puede ser `Entreno` o `Recuperación`
- `Recuperación` es descanso intencional dentro del plan, no un fallo ni un dia pendiente
- no usar estado `Libre` en la planificacion semanal
- programacion opcional con solo `Inicio` y `Fin`; al tocar se abre calendario interno con rango marcado
- `Fin` no es obligatorio
- selector `Hora preferida` tipo rueda con AM/PM; no filtra los dias de entrenamiento
- CTA `Continuar`

### Crear Rutina - Ejercicios

- volver
- titulo
- indicador sin numeros
- `Calentamiento` aparece primero y puede quedar vacio con una explicacion clara
- `Principal` empieza vacio y exige al menos un ejercicio para guardar
- los ejercicios no aparecen desde el inicio; un boton dedicado abre el buscador para el lugar elegido
- el buscador para anadir ejercicios es una pantalla interna, permite seleccionar varios ejercicios y volver con un check verde inferior derecho
- no mostrar CTA para crear ejercicio personalizado dentro de este flujo
- cada ejercicio agregado permite configurar series y editar reps, tiempo y peso/resistencia segun corresponda
- el descanso se configura una vez por ejercicio con selector tipo rueda; las series heredan ese descanso
- los campos de peso muestran `kg`; los campos numericos usan teclado numerico/decimal y sanitizan letras
- la duracion de rutina se calcula desde los ejercicios configurados, no se escribe a mano
- `Guardar rutina` no aparece hasta que exista al menos un ejercicio principal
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
- series/repeticiones o tiempo base
- dificultad
- descripcion
- claves de ejecucion
- ilustracion opcional
- CTA `Guardar ejercicio`

## Direccion Visual

La direccion anterior calida/sage como base principal queda reemplazada por una base oscura, tactil y premium inspirada en la nueva referencia de `Inicio`.

La direccion actual:

- modo oscuro como referencia principal del producto
- modo claro soportado con el mismo lenguaje visual, traducido a fondos calidos y superficies claras suaves
- Material You opcional para adaptar acentos del sistema cuando Android lo soporte; si se desactiva o no esta disponible, se usa la paleta Lift
- Material You apagado por defecto; el color inicial de `Inicio` debe ser Lift estable, no dependiente del wallpaper del telefono
- Material You no debe reemplazar las superficies base de Lift ni volver la app de un solo color. Se usa en acentos, seleccion y controles menores; los CTAs principales pueden mantener acento Lift controlado para evitar exceso de verde/azul del wallpaper.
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

### Inicio Como Referencia

`Inicio` debe responder "que hago ahora". Puede mostrar resumen real de entrenamiento y progreso, pero no debe convertirse en editor de rutinas ni pantalla de sesion activa.

Debe priorizar:

- saludo, subtexto breve y fecha
- tarjeta principal de sesion con CTA claro
- resumen semanal ligero
- proximo paso como vista previa parcial
- progreso compacto al final
- bottom navigation integrada al fondo, sin divisor fuerte

### Rutinas Como Gestor De Planes

`Rutinas` debe sentirse como el lugar para administrar planes, no como otro calendario. La lista usa el mismo lenguaje de `Inicio`, pero con menos hero y mas densidad util. Ya no es tab principal; se abre desde `Entrenar`.

Debe priorizar:

- conteo de rutinas activas
- crear rutina con `+` principal
- cuando se muestra como seccion dentro de `Entrenar`, crear rutina usa el FAB de `Entrenar` y no repite tarjeta/resumen de rutina activa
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

- La app abre directo en `Inicio`.
- No hay login.
- La navegacion principal funciona entre las tres tabs y permite swipe horizontal real entre `Inicio`, `Entrenar` y `Perfil`, mostrando la pantalla vecina mientras se arrastra.
- La UI soporta modo claro y oscuro. El claro sigue la direccion warm/sage; el oscuro debe sentirse igual de calmado, natural y legible.
- Los textos visibles estan en espanol.
- Empty states se sienten intencionales, no abandonados.
- Crear rutina, crear ejercicio, biblioteca, progreso y sesion activa son flujos reales.
- `Rutinas` permite activar o pausar rutinas sin borrarlas.
- `Inicio` y `Entrenar` ignoran rutinas pausadas al elegir la rutina activa.
- Las ilustraciones se integran sin fondos checkerboard.
- No se usan screenshots como UI.
- Los clics en tarjetas custom no muestran rectangulos/ripples grandes que cubran la superficie visual.
- Abrir pantallas internas desde tarjetas, perfil o detalles debe animar suavemente; si la pantalla interna no necesita bottom nav, la barra se oculta y vuelve al retroceder.
- El codigo se mantiene modular y entendible.
- El build debug compila antes de declarar una tarea como terminada.
