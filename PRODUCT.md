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
- `Inicio` termina con exactamente dos destinos de progreso: `Historial de entrenamientos` y `Progreso por ejercicio`. Los minutos, series y racha se consultan dentro de sus detalles, no como tarjetas repetidas en el inicio.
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

Se presenta como una capsula flotante centrada, sin una franja opaca de ancho completo detras. La seleccion ocupa una capsula interna y se desplaza de forma continua con el dedo durante el swipe entre tabs, respetando los insets de navegacion de Android.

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
- `Tu semana` en `Inicio` muestra 7 puntos semanales. Al tocarla abre el detalle semanal, donde esos puntos se estiran con una transicion suave y escalonada a barras verticales con minutos a la derecha. El detalle permite retroceder y avanzar por semanas; las mismas siete barras interpolan altura, ancho, color y escala sin reiniciar la entrada. Las semanas futuras muestran el plan previsto según las rutinas vigentes. Cada barra selecciona un dia y actualiza un unico panel inferior; no repetir los siete dias como otra lista de tarjetas.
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
- boton flotante `+` abajo a la derecha, encima de la bottom nav; al tocarlo gira a `X` y despliega `Nueva rutina` y `Nuevo ejercicio` por encima
- no mostrar tarjeta separada de `rutina activa`; el estado de hoy vive en `Inicio`
- buscador de ejercicios colapsado; los ejercicios solo aparecen cuando el usuario abre la busqueda
- al abrir el buscador, una vista interna suave sube hasta la parte superior, reemplaza visualmente la cabecera de `Entrenar`, enfoca el campo y muestra filtros/resultados con aire; el contenido anterior permanece montado debajo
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
- cabecera con el nombre de la rutina, resumen superior y lista compacta de todos los ejercicios
- cualquier serie puede marcarse o editarse sin imponer un orden en modo manual; los cambios de ejercicios y series viven solo en el borrador de esta sesión
- barra de progreso de series completadas
- temporizador por ejercicio cuando corresponde
- registro editable por serie: repeticiones, tiempo, peso, asistencia o distancia segun el tipo cerrado del ejercicio
- las series se presentan en una tabla adaptada al ejercicio, con `Anterior` tomado del historial real cuando existe
- el descanso se define a nivel de ejercicio y aplica a todas sus series
- notas dentro de cada ejercicio
- añadir serie está disponible dentro de cada ejercicio; deslizar una serie hacia la derecha muestra la acción de eliminarla
- mantener pulsado un ejercicio colapsa la lista y activa el modo de organización; arrastrar cambia el orden temporal y `Listo` sale de ese modo
- el footer inferior ofrece `Finalizar` y `Enfoque`; mientras se organiza queda solo `Listo`
- modo enfoque directo: vista fija, sin scroll, con una sola serie o descanso visible; `Manual` vuelve al plan completo sin perder datos
- al retroceder despues de comenzar, minimizar la sesion y conservarla disponible en la misma superficie continua de navegacion: la capsula compacta se expande hacia arriba, sin hueco ni segunda tarjeta, y muestra rutina, estado y tiempo; cancelar o descartar requiere una accion explicita
- notificacion foreground con cronometro, avisos y acciones para completar la serie actual, controlar el temporizador u omitir el descanso; esas acciones actualizan el mismo borrador local
- finalizar sesion guarda `WorkoutSession` con logs por serie y vuelve a `Inicio`, donde el progreso se ve al final

### Progreso En Inicio

Estado vacio:

- titulo
- dos tarjetas conectadas a pantallas internas aunque esten vacias: `Historial de entrenamientos` y `Progreso por ejercicio`
- explicacion de lo que se vera sin datos ficticios

Estado con datos:

- sesiones registradas
- resumen simple, no dashboard denso
- cada tarjeta abre su detalle conectado: historial de sesiones o registros por ejercicio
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

### Crear Rutina

- volver
- titulo `Nueva rutina`
- accion `Listo`
- campo nombre con edicion directa
- organizacion compacta de lunes a domingo
- cada dia puede ser `Entreno` o `Recuperación`
- una rutina nueva empieza sin dias seleccionados; puede guardarse asi y queda pausada, sin mostrar advertencias innecesarias
- activar o empezar una rutina sin dias abre su edicion para elegirlos; al guardar desde ese flujo queda activada
- `Recuperación` es descanso intencional dentro del plan, no un fallo ni un dia pendiente
- no usar estado `Libre` en la planificacion semanal
- no mostrar programacion por fecha ni calendario de inicio/fin en el creador
- `Calentamiento` aparece primero y puede quedar vacio con una explicacion clara
- `Principal` empieza vacio; se puede guardar cuando exista al menos un ejercicio en `Calentamiento` o `Principal`
- los ejercicios no aparecen desde el inicio; un boton dedicado abre el buscador para el lugar elegido
- el buscador para anadir ejercicios es una pantalla interna, permite seleccionar varios ejercicios y volver con un check verde inferior derecho
- no mostrar CTA para crear ejercicio personalizado dentro de este flujo
- cada ejercicio agregado se muestra expandido como tarjeta compacta con imagen/icono y resumen; tocar el encabezado alterna su expansion
- mantener presionado el encabezado del ejercicio inicia el reordenamiento, sin asa visible adicional; durante el gesto se contraen temporalmente todas las tarjetas y al soltar se restaura el estado expandido previo
- cada serie se reordena exclusivamente desde su asa derecha; el gesto conserva todos sus valores y renumera al soltar
- tocar una tarjeta de ejercicio despliega la configuracion de series, reps, tiempo, peso/resistencia y descanso adaptada al diseno compacto
- el descanso se configura una vez por ejercicio con una sola rueda de `5 s` a `5 min`, en pasos de `5 s`; las series heredan ese valor total en segundos
- los campos de peso muestran `kg`; los campos numericos usan teclado numerico/decimal y sanitizan letras
- la duracion de rutina se calcula desde los ejercicios configurados, no se escribe a mano
- la barra inferior combina `Crear rutina` y recordatorio opcional
- al iniciar, el recordatorio esta apagado y solo se ve el icono
- al activar recordatorio y elegir hora, la barra inferior se adapta y muestra la hora con una superficie violeta atenuada
- el selector de recordatorio se abre como sheet inferior arrastrable con ruedas verticales de hora/minutos y selector directo AM/PM; no muestra dias debajo ni flechas para cambiar la hora
- tocar `Listo` en el selector de recordatorio cierra el sheet con una salida rapida hacia abajo
- `Crear rutina` valida que exista al menos un ejercicio en cualquier seccion
- el boton atras cierra primero el detalle, selector, rueda o sheet superior; al volver a la rutina conserva el borrador completo
- el detalle abre todos los ejercicios expandidos y permite contraerlos en modo visualizacion, sin mostrar controles que modifiquen datos
- el detalle mantiene encabezado y acciones principales visibles sin franjas solidas; al intentar modificar un valor bloqueado, el lapiz indica de forma sutil que debe activarse la edicion
- creacion, visualizacion y edicion reutilizan el mismo header base de `58 dp`, selector de dias y tarjetas; las diferencias dependen solo del modo
- las tarjetas de ejercicio no usan contornos morados/naranjas al expandirse; el color queda reservado para detalles internos discretos
- en visualizacion, tiempo estimado y cantidad de ejercicios aparecen como indicadores independientes; al editar se contraen y desaparecen sin dejar espacio
- el swipe horizontal de ejercicios usa los mismos umbrales, animacion y seleccion en creacion y edicion; el scroll vertical y los drags internos conservan prioridad por eje/long press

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
- titulo `Nuevo ejercicio`
- imagen o icono tocable junto al nombre; siempre existe un visual predeterminado
- selectores internos navegables para equipamiento, musculo primario, otros musculos y tipo de ejercicio
- equipamiento y musculo primario son seleccion unica; otros musculos admite busqueda y seleccion multiple
- ocho tipos cerrados de seguimiento: peso/reps, peso corporal, peso añadido, asistencia, duracion, duracion/peso, distancia/duracion y peso/distancia
- los tipos sugeridos dependen del equipamiento, pero nunca ocultan ni eligen automaticamente otras opciones
- indicaciones numeradas que solo crecen al pulsar `+`
- CTA inferior fijo `Crear ejercicio`
- nombre, equipamiento explicito, musculo primario y tipo son obligatorios
- la imagen elegida se copia al almacenamiento interno y el borrador se conserva al visitar selectores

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
- bottom navigation en capsula flotante, sin franja de fondo ni divisor fuerte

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
