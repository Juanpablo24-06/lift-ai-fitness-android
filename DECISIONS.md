# Decisions - Lift

Este archivo guarda decisiones que no conviene redescubrir en cada sesion.

## 2026-05-09 - Documentacion Base Del Proyecto

Decision: separar instrucciones, arquitectura, decisiones y aprendizajes en archivos distintos.

Motivo: `AGENTS.md` estaba cumpliendo demasiadas funciones a la vez. Ahora queda como instrucciones para agentes; `README.md` describe el proyecto; `ARCHITECTURE.md` explica estructura tecnica; `WORKLOG.md` guarda errores y comandos reutilizables.

## 2026-05-09 - Base Visual Oscura Y Tactil

Decision: la nueva referencia de `Inicio` en modo oscuro pasa a ser la base visual principal de Lift.

Motivo: el producto debe sentirse como una app Android premium de entrenamiento personal: oscura, fisica, saludable, energetica pero calmada. El modo claro sigue soportado, pero debe traducir el mismo sistema de tarjetas grandes, capsulas, acentos controlados y jerarquia limpia.

Regla practica: usar fondo `#000000`, superficies carbon `#15161A`/`#18191D`/`#202126` y acentos controlados. El verde `#22C767` existe como senal saludable/completado, pero no debe dominar toda la app; naranja, violeta, azul y menta reparten acciones y estados. Evitar divisores fuertes, bordes blancos, glassmorphism, neon, sombras dramaticas y degradados pesados.

## Producto Local-First Sin Login

Decision: Lift abre directamente en `Inicio` y no tiene login.

Motivo: la app busca uso personal y rapido. Agregar autenticacion o backend ahora aumentaria complejidad sin aportar al objetivo actual.

## Modo Claro Y Oscuro Como Direccion Principal

Decision: Lift debe soportar modo claro, oscuro y sistema como parte real del producto. El modo claro conserva la direccion calida/sage; el oscuro debe ser calmo, natural, legible y coherente con la misma personalidad.

Motivo: el usuario considera el modo oscuro importante. No debe tratarse como pendiente menor ni como preferencia guardada que la app ignora.

## Compose Real, No Screenshots

Decision: las referencias visuales se recrean como UI nativa Compose.

Motivo: usar screenshots como interfaz impediria interaccion real, accesibilidad, adaptabilidad y mantenimiento.

## Stitch Como Referencia, No Clon Literal

Decision: `stitch/` es referencia visual complementaria, no contrato pixel-perfect.

Motivo: el proyecto evoluciono hacia `Diseño final/` y assets generados. Stitch ayuda a entender direccion, pero la app debe adaptarse al producto real y al telefono.

## Persistencia Simple Con SharedPreferences

Decision: mantener `SharedPreferences` y `LiftStateCodec` mientras el producto sigue local-first.

Motivo: suficiente para perfil, rutinas, ejercicios, medidas y sesiones locales. No introducir Room/backend hasta que haya una necesidad clara.

## Rutinas Activables Y Pausables

Decision: cada `SavedRoutine` tiene estado `isEnabled`. `Inicio` y `Entrenar` solo deben tomar rutinas activadas como rutina activa/recomendada.

Motivo: el usuario puede crear muchas rutinas sin que todas compitan por la sesion del dia. Desactivar una rutina debe pausarla sin borrarla; borrar sigue perteneciendo al detalle de rutina.

## 2026-05-10 - Semana Con Entreno Y Recuperacion

Decision: la planificacion semanal de rutinas usa solo dos estados visibles: `Entreno` y `Recuperación`. Se elimina `Libre`.

Motivo: `Libre` no tenia una responsabilidad clara frente a `Descanso`. `Recuperación` comunica que ese dia forma parte intencional del plan y no debe contarse como fallo, sesion pendiente ni ausencia de datos.

## 2026-05-10 - Programacion Opcional De Rutinas

Decision: una rutina puede tener `startDate` y/o `endDate`, pero ambas fechas son opcionales. Si no hay fechas, la rutina activada queda disponible desde hoy y sin vencimiento.

Motivo: el usuario puede preparar bloques de entrenamiento por ciclos sin que todas las rutinas activadas compitan inmediatamente en `Inicio`. La programacion debe ordenar la recomendacion activa, no bloquear la creacion de rutinas.

## 2026-05-10 - Navegacion Principal De Tres Tabs

Decision: la bottom navigation principal queda reducida a `Inicio`, `Entrenar` y `Perfil`.

Motivo: `Inicio` debe concentrar el resumen diario y progreso ligero, mientras `Entrenar` concentra accion y gestion de rutinas. `Rutinas` sigue existiendo como gestor interno dentro de `Entrenar`; `Progreso` se integra como tarjetas al final de `Inicio`. El usuario puede moverse entre tabs principales con swipe horizontal.

## 2026-05-10 - Swipe Real Entre Tabs Principales

Decision: `Inicio`, `Entrenar` y `Perfil` se renderizan dentro de un `HorizontalPager` cuando el usuario esta en una tab principal.

Motivo: el gesto horizontal debe mostrar la pantalla vecina mientras el dedo arrastra, no solo cambiar de pantalla al soltar. Las rutas internas como `Rutinas`, crear rutina, detalle, medidas o sesion activa siguen usando `NavHost` normal para no interferir con sus flujos.

Regla practica: cambiar entre tabs principales no debe navegar de nuevo el `NavHost` si ya se esta en una tab principal. El pager controla la pagina visible; la bottom nav marca inmediatamente el destino tocado o arrastrado y confirma la pagina al asentarse, evitando saltos, parpadeos y recomposiciones pesadas.

Implementacion: separar tabs principales de rutas internas. El tap en bottom nav solo cambia la pagina seleccionada del `HorizontalPager`; el `NavHost` no navega entre `Inicio`, `Entrenar` y `Perfil` mientras ya se esta dentro de la shell principal. Mantener separado el estado visible de la bottom nav (`visibleTabRoute`) del destino programatico del pager (`pagerTargetRoute`), porque actualizar ambos desde el swipe manual puede disparar animaciones encima del gesto. Asi se evitan recargas visuales y trabas.

## 2026-05-10 - Material You Opcional

Decision: Material You/dynamic color es un switch independiente dentro de `Tema`; no reemplaza las opciones `Claro`, `Oscuro` y `Sistema`.

Motivo: el usuario puede elegir el comportamiento de brillo/tema por separado de si desea que la paleta venga del telefono. Si dynamic color esta apagado o no esta disponible, Lift usa su paleta propia para conservar la direccion visual.

Regla practica: Material You adapta acentos, seleccion y controles menores. No debe adaptar fondo ni superficies principales; esas se mantienen desde la paleta Lift para evitar que el telefono vuelva toda la app azul, verde o sin contraste. Los CTAs principales reutilizables pueden usar un acento Lift estable aunque Material You este activo.

## 2026-05-10 - Rutinas Visibles Dentro De Entrenar

Decision: `Entrenar` muestra una seccion `Rutinas` inline con tarjetas, toggles y acceso al detalle.

Motivo: el usuario no quiere que gestionar rutinas sea una seccion escondida detras de otro tap. `Entrenar` debe servir como centro de accion y gestion ligera sin obligar a abrir `Rutinas` para ver los planes guardados.

Regla practica: no duplicar una version reducida de rutinas dentro de `Entrenar`. Reutilizar el mismo componente de lista/gestor para que crear, activar, pausar y abrir detalle funcionen igual que en la ruta interna `routines`.

Implementacion: exponer la lista como `LazyListScope.routinesSectionItems`, no como una columna gigante dentro de un unico item. Esto mantiene el scroll fluido cuando haya mas rutinas y evita mantener dos variantes visuales.

## Interacciones Custom Sin Ripple Rectangular

Decision: las tarjetas, capsulas y superficies visuales custom deben evitar el ripple rectangular grande cuando cubre toda la tarjeta y rompe el lenguaje tactil de Lift.

Motivo: el diseno actual usa tarjetas fisicas, oscuras y muy redondeadas. Un rectangulo semitransparente sobre toda la superficie se percibe como bug visual. Para esas superficies usar `noRippleClickable` o feedback mas discreto; los componentes Material nativos como `Switch` pueden conservar su comportamiento si encaja.

## Skills Visuales Locales

Decision: instalar `imagegen-frontend-web` solo como skill local del proyecto.

Motivo: puede ayudar en art direction y referencias visuales, pero no debe ensuciar el sistema global ni sustituir criterio de implementacion nativa.

## Crear Skills Solo Para Procesos Repetibles

Decision: las futuras skills locales deben nacer de procesos dificiles, repetidos o fragiles, no de cada aprendizaje suelto.

Motivo: una skill agrega contexto y puede condicionar demasiado al agente. Para conocimiento simple alcanza `WORKLOG.md` o `DECISIONS.md`; los procesos repetibles de esta copia pública se documentan sin incluir tooling privado.

## Validacion Local Proporcional (actualiza la restriccion de hardware anterior)

Decision: se permite ejecutar emuladores y la app localmente cuando aporten evidencia al trabajo autorizado. Preferir pruebas automaticas dirigidas y revision visual de estados relevantes, sin ciclos innecesarios de capturas o analisis por IA.

Motivo: la computadora actual ya no requiere la antigua restriccion de potencia. La prioridad de eficiencia es el costo de uso de IA; no se reduce la validacion necesaria ni el requisito de rendimiento en telefonos modestos.

## 2026-05-11 - Progreso Solo Con Datos Reales

Decision: `Inicio` y `Progreso` no deben mostrar graficas, tendencias, volumen o marcas personales como si existieran si no salen de sesiones o medidas guardadas.

Motivo: el valor principal de esta etapa es que la app sea funcional y confiable. Si una metrica no tiene datos suficientes, se muestra como vacia, pendiente o conectada a futuros registros, no como demostracion ficticia.

## 2026-05-11 - Catalogo Offline Grande Como Base

Decision: usar la biblioteca offline grande del repo para alimentar el buscador de ejercicios y la creacion de rutinas, manteniendo los IDs antiguos de `BaseExercises` para no romper rutinas guardadas.

Motivo: `Entrenar` necesita servir para buscar ejercicios sin crear rutina, y crear rutinas necesita una base amplia. El costo es que compilar Kotlin tarda mas al incluir el catalogo generado; se acepta manteniendo la compilacion y la experiencia de uso verificadas; no implica una prohibicion de emuladores.

## 2026-05-12 - Tabs Principales Sin Recargar NavHost

Decision: la bottom nav y el swipe mueven el `HorizontalPager` directamente; el `NavHost` queda reservado para flujos internos.

Motivo: navegar el `NavHost` entre tabs principales en cada tap producia recomposiciones pesadas en telefono y hacia que la barra pareciera trabarse, especialmente al volver a `Inicio`.

Regla practica: durante swipe manual, la bottom nav debe inferir el destino desde `currentPage + currentPageOffsetFraction` con un umbral pequeno y usar `targetPage` solo como apoyo. Si solo espera `currentPage`/`settledPage`, se siente tarde; si el swipe cambia tambien el destino programatico, el pager puede pelear con el dedo.

## 2026-09-01 - Bottom Nav Como Capsula Flotante

Decision: la navegacion principal se presenta como una sola capsula flotante centrada, sin una superficie opaca de ancho completo detras. Dentro de ella, una capsula de seleccion se desplaza entre `Inicio`, `Entrenar` y `Perfil`.

Motivo: mantiene visible el contenido hasta el borde y hace que la navegacion se sienta como un control tactil propio de Lift. Durante swipe manual, la posicion y el enfasis visual deben interpolar con la posicion fraccionaria del pager; al tocar un destino, la misma capsula acompana la animacion o el salto ya definido por `MainTabsPager`.

## 2026-05-12 - Ejercicios Con Detalle E Imagen Opcional

Decision: los ejercicios muestran imagen solo cuando hay una ilustracion especifica; si no, usan una ficha textual con icono sobrio. Al tocar un ejercicio se abre una pantalla interna de detalle, no una expansion inline de la tarjeta, para conservar el scroll exacto al volver. Los ejercicios personalizados guardan descripcion, dificultad, valores base e instrucciones.

Motivo: una imagen placeholder repetida empeora la confianza del catalogo. Para esta etapa es mejor una ficha honesta y util, preparada para sumar imagenes reales progresivamente.

## 2026-05-12 - Progreso Con Destinos Separados

Decision: las tarjetas compactas de `Inicio` y las metricas de `Progreso` deben abrir rutas internas distintas: sesiones, tiempo, racha y volumen. La semana grande de `Inicio` abre `week_detail`; las medidas corporales viven en `Perfil`.

Motivo: tocar dos tarjetas y llegar al mismo lugar hace que el progreso se sienta falso aunque los datos sean reales. La semana ya tiene una tarjeta principal en `Inicio`, asi que repetirla dentro de progreso agrega ruido. Las medidas son parte del perfil local de la persona, no del resumen de entrenamiento.

## 2026-05-12 - Tematicas Separadas De Claro/Oscuro

Decision: `ThemePreference` controla claro/oscuro/sistema y `ColorThemePreference` controla la tematica de acento. `Verde` vuelve a ser el default; `Morado + naranja` y `Rojo + azul` quedan como opciones.

Motivo: el usuario queria reducir el verde excesivo sin convertir la app entera en azul/naranja. Separar brillo, tematica y Material You permite ajustar apariencia sin romper la identidad ni la legibilidad.

## 2026-05-12 - Entrenar Crea Rutinas Con FAB

Decision: dentro de `Entrenar`, crear rutina usa un boton flotante `+` abajo a la derecha encima de la bottom nav. La seccion de rutinas no muestra tarjeta de rutina activa ni repite resumen/accion de crear; cada rutina tiene su propio `Comenzar`.

Motivo: `Inicio` ya responde que toca hoy. `Entrenar` debe ser gestor y buscador, no repetir una tarjeta de sesion activa. El FAB deja la accion de crear siempre disponible sin agregar otra tarjeta antigua dentro del scroll.

## 2026-07-13 - Entrenar Usa Creacion Rapida Y Busqueda Elevada

Decision: el FAB de `Entrenar` conserva su posicion, pero el `+` gira a `X` y despliega `Nueva rutina` y `Nuevo ejercicio` como acciones ligeras. El buscador ya no inserta resultados dentro del scroll principal: abre una vista interna opaca que sube suavemente, ocupa la cabecera y mantiene `Entrenar` montado debajo.

Motivo: rutina y ejercicio son creaciones hermanas, mientras que cargar busqueda, filtros, resultados y rutinas en una sola composicion hacia que la pantalla se sintiera acumulada. La capa interna da continuidad sin un cambio brusco ni perder el estado anterior.

## 2026-05-12 - Pantallas Internas Animadas Y Bottom Nav Temporal

Decision: las rutas internas usan transiciones suaves de fade/slide y la bottom nav se oculta con `AnimatedVisibility` cuando la pantalla abierta no la necesita. Vistas internas dentro de una tab, como detalle de ejercicio en `Entrenar` o secciones de `Perfil`, avisan a la shell para esconder la barra y la devuelven al cerrar.

Motivo: cortar la barra de golpe al abrir Semana, Progreso, detalles o Perfil se sentia tosco. La app debe mantener una sensacion tactil y continua sin convertir cada click en una animacion pesada.

## 2026-05-17 - Crear Rutina Sin Objetivo/Nivel/Minutos

Decision: crear rutina queda reducido a `Semana` y `Ejercicios`. No se pide objetivo, nivel ni minutos manuales. La duracion se estima desde ejercicios, series, tiempos y descansos.

Motivo: el usuario quiere que la rutina se configure desde lo que realmente se va a entrenar. Los minutos escritos a mano y los objetivos genericos alargaban el flujo sin aportar registro real.

Actualizacion: desde 2026-07-04, `Semana` y `Ejercicios` ya no son pasos visuales separados; la decision vigente esta en `Crear Rutina Unificado Sin Programacion Por Fecha`.

## 2026-05-17 - Plantilla Por Serie Y Registro Del Dia

Decision: `RoutineSetPlan` guarda lo planeado por serie dentro de la rutina, y `WorkoutSetLog` guarda lo realizado ese dia. Editar reps, tiempo, peso o resistencia durante una sesion no cambia la rutina base.

Motivo: la app debe permitir registrar lo que paso en el entrenamiento sin destruir la plantilla que el usuario habia creado.

## 2026-05-17 - Notificacion Real De Sesion Activa

Decision: la sesion activa usa un foreground service con notificacion persistente y cronometro iniciado por el usuario. Los avisos de fin de tiempo/descanso salen del estado de la pantalla de sesion.

Motivo: si el usuario esta entrenando, necesita ver el tiempo correcto fuera de la app y recibir avisos de transicion sin inventar un sistema de alarmas remoto.

## 2026-05-17 - Onboarding Antes De La Shell Principal

Decision: una instalacion nueva abre un onboarding local para nombre, avatar, enfoque, equipo y unidades. Mientras no se complete, `LiftApp` no construye `NavHost` ni `HorizontalPager`.

Motivo: la primera apertura necesita sentirse real y clara, y evitar componer tabs pesadas antes de tiempo ayuda a que el arranque sea mas rapido en telefono modesto.

## 2026-05-17 - Material You No Es Default

Decision: `dynamicColorEnabled` queda apagado por defecto y el decoder usa `false` cuando el campo no existe. Material You sigue disponible como switch en `Perfil > Tema`.

Motivo: los colores de `Inicio` deben mantenerse Lift y no depender del wallpaper del telefono. Material You solo debe ser una opcion, no la apariencia inicial.

## 2026-05-17 - Descanso A Nivel De Ejercicio

Decision: el descanso se edita una vez por ejercicio con selector tipo rueda y se aplica a todas sus series. Las series editan reps, tiempo y peso/resistencia.

Motivo: repetir descanso en cada serie hacia la creacion mas larga y ruidosa. El usuario piensa el descanso como parte del ejercicio, no como un valor manual repetido en cada fila.

## 2026-05-17 - Logo Transparente Y Splash Sin Cuadro

Decision: el splash usa un vector transparente propio de Lift sobre fondo negro y no declara `windowSplashScreenIconBackgroundColor`. El launcher reutiliza el mismo simbolo sobre fondo Lift oscuro.

Motivo: el fondo de icono de Android estaba generando un cuadrado visible detras del logo. La marca debe sentirse integrada, como Gmail al abrir, no como una imagen pegada.

## 2026-05-24 - Catalogo Y Assets Optimizados Como Base

Decision: Lift mantiene el mismo diseno visible, pero el catalogo de ejercicios queda organizado alrededor de `ExerciseCatalogSnapshot`, assets livianos y carga bajo demanda.

Motivo: el usuario quiere seguir agregando funciones sin que `Entrenar`, biblioteca o sesion activa se traben en telefono modesto. El catalogo puede crecer mucho, por lo que la app no debe reconstruir listas/mapas completos ni decodificar imagenes grandes para miniaturas.

Regla practica: usar `exerciseCatalogSnapshot(customExercises)` como unica entrada para base + personalizados. Usar `find(id)` para lookups puntuales, `byId` solo cuando de verdad se necesita el mapa completo, `filterExercises`/`filterBaseExercises`/`filterCustomExercises` para busqueda, y paginar resultados con `LazyColumn` keyed. Las filas usan `thumb_*`; las imagenes de mayor resolucion quedan para detalles o ilustraciones grandes.

## 2026-07-04 - Project Map Como Router De Trabajo

Decision: `AGENTS.md` deja de exigir leer todos los `.md` principales para cualquier tarea y pasa a exigir primero `PROJECT_MAP.md`. El mapa define scopes, archivos principales, cruces normales y limites de cada area. `README.md`, `PRODUCT.md`, `ARCHITECTURE.md`, `DECISIONS.md` y `WORKLOG.md` siguen siendo fuentes de verdad, pero se leen completas solo cuando el scope o el riesgo lo justifica.

Motivo: el proyecto ya tiene suficiente documentacion para orientar bien a agentes y personas, pero leerla completa por defecto encarece tareas pequeñas y puede mezclar contexto innecesario. Un router corto mantiene foco sin perder seguridad.

Regla practica: actualizar `PROJECT_MAP.md` cuando cambien responsabilidades entre bloques, aparezcan archivos clave o un scope empiece a requerir/evitar otro archivo. No usarlo como diario ni reemplazar `WORKLOG.md`.

## 2026-07-04 - Crear Rutina Unificado Sin Programacion Por Fecha

Decision: el creador de rutinas pasa a una sola pantalla con nombre, dias, secciones de ejercicios y recordatorio opcional. Se elimina la programacion por fecha del flujo de creacion.

Motivo: el usuario quiere un flujo mas directo donde semana y ejercicios conviven en la misma superficie, con acciones inferiores adaptativas y menos decision administrativa antes de armar el entrenamiento.

Regla practica: no reintroducir pasos separados `Semana`/`Ejercicios` como experiencia obligatoria ni calendario de inicio/fin dentro del creador. Los ejercicios agregados se muestran como tarjetas compactas expandibles; tocar la tarjeta abre la configuracion de series, reps, tiempo, peso/resistencia y descanso. El recordatorio inicia apagado, muestra solo icono y, al activarse, guarda/muestra la hora elegida sin fila de dias.

## 2026-07-10 - Rutinas Sin Dias Y Editor Compartido

Decision: una rutina puede guardarse sin dias, pero queda pausada. Activarla o empezarla requiere elegir al menos un dia; si la edicion se abrio por ese motivo, guardar los dias activa la rutina. La unica validacion estructural de ejercicios es que exista al menos uno en cualquier seccion.

Motivo: los dias y la distribucion entre `Calentamiento` y `Principal` no deben bloquear un borrador valido ni imponer una organizacion artificial. A la vez, una rutina sin programacion no debe alimentar `Inicio`, `Entrenar` ni una sesion activa.

Regla practica: creacion y detalle reutilizan `RoutineExerciseEditor`, `RoutineEditorState` y `VerticalWheelPicker`. El estado visual estable de cada tarjeta usa identificadores temporales de UI y no cambia IDs ni el codec persistido. El descanso sigue siendo un unico valor total en segundos, limitado a `5..300` en pasos de `5`.

## 2026-07-10 - Patrones De Lectura Y Edicion Integrados

Decision: las pantallas de detalle que alternan lectura y edicion usan un encabezado fijo con degradado hacia el fondo, acciones inferiores flotantes sin panel solido y controles de dominio ocultos en lectura. La expansion permanece disponible; intentar modificar un valor bloqueado anima brevemente el lapiz, sin mensajes.

Motivo: lectura y edicion deben sentirse como estados de una misma pantalla, no como dos disenos distintos ni como formularios permanentemente activos.

Regla practica: reutilizar variantes `editable` de los componentes existentes. Hora y minutos pueden usar rueda; opciones binarias como AM/PM deben ser directas. El valor de una rueda que se confirma debe leerse desde el elemento visualmente centrado, incluso antes de que termine la inercia.

## 2026-07-10 - Estructura Compartida De Rutinas

Decision: creacion, detalle y edicion comparten `RoutineHeaderRow`, `RoutineDaysSelector`, `RoutineExerciseSwipeContainer` y `RoutineExerciseSelectionBar`. El detalle puede mantener su header fijo con degradado, pero la fila base, medidas y tipografia nacen del mismo componente que creacion.

Motivo: las tres superficies representan el mismo dominio y no deben evolucionar como disenos paralelos. El modo solo activa u oculta capacidades; no cambia el lenguaje visual.

Regla practica: no agregar bordes de acento alrededor de la tarjeta completa. El resumen informativo no lleva contenedor exterior ni interaccion y se oculta con `shrinkVertically + fadeOut` al editar. El swipe horizontal mantiene `96 dp` de umbral y `132 dp` de recorrido maximo; no crear una segunda fisica para detalle.

## 2026-07-19 - Ejercicios Personalizados Con Seguimiento Cerrado

Decision: `SavedExercise.trackingMode` es la unica fuente de verdad del metodo de registro y contiene ocho variantes cerradas. El creador conserva un state holder compartido entre rutas internas, copia fotos al almacenamiento privado y resuelve el visual en orden imagen, icono y predeterminado.

Motivo: una etiqueta libre no alcanza para decidir campos de rutina, sesion e historial. El borrador tampoco puede viajar serializado por argumentos sin volver fragil la navegacion.

Regla practica: el codec sigue en formato v1 y agrega columnas opcionales al final. Los nombres antiguos `REPS`, `TIME` y `RESISTANCE` se migran respectivamente a peso corporal/reps, duracion y asistencia. `RoutineSetPlan` y `WorkoutSetLog` conservan distancia en un campo propio; no reutilizar peso o duracion para representarla.

## 2026-07-19 - Sesion Activa Como Rutina Ejecutable

Decision: al comenzar una rutina se conserva visible su estructura completa. El ejercicio actual integra el registro y cada serie tiene un check tactil; completar una serie inicia automaticamente el descanso configurado y el panel permite sumar tiempo, pausar, reanudar o saltar.

Motivo: separar el entrenamiento en una tarjeta aislada por paso ocultaba el contexto y hacía difícil anticipar lo siguiente. La rutina ejecutable mantiene claridad sin crear un segundo modelo de configuración.

Regla practica: el historial pertenece al ejercicio y deriva de `WorkoutSession.exerciseLogs`. Si la rutina asociada todavía existe se puede abrir; si fue eliminada se conserva el registro con estado inaccesible.

Actualizacion: la sesion manual no tiene un ejercicio obligatorio ni un cursor que bloquee el orden. Cada serie mantiene su propio borrador y puede completarse o corregirse de forma independiente. El modo automatico es una vista de concentracion opcional que recorre la primera serie pendiente sin crear un segundo registro; entrar o salir conserva exactamente el mismo estado.

Las notas se guardan en `WorkoutExerciseLog.note` y son compatibles con sesiones antiguas porque el codec añade el campo al final del registro interno. Los sonidos de sesión usan WAV de Mixkit cargados con `SoundPool`; origen y licencia quedan documentados en `docs/MIXKIT_SOUNDS.md`.

## 2026-07-19 - Retorno Sin Reentrada Visual

Decision: al hacer `popBackStack`, la pantalla destino no ejecuta una transición de entrada. Solo la pantalla superior sale y deja visible la anterior.

Regla practica: los catálogos de ejercicios se inicializan desde `ExerciseCatalogSnapshot` cacheado. No mostrar `Preparando ejercicios` al volver si el mismo catálogo ya existía antes de abrir la pantalla hija.

## 2026-07-20 - Semana Navegable Y Sesion En Dos Modos

Decision: `Tu semana` conserva una sola gráfica contextual, pero permite navegar por semanas. Las barras de cada día se reutilizan por posición y animan altura, ancho, color y escala; una semana futura muestra el plan derivado de las rutinas vigentes.

Decision: la sesión manual conserva la estructura completa de la rutina y el lenguaje visual anterior de Lift. El modo automático es una superficie de concentración distinta, fija y sin scroll: muestra una sola serie o el descanso activo y comparte los mismos borradores con el modo manual.

Regla practica: no convertir el modo automático en una variante de la lista desplazable. El botón Atrás dentro de ese modo vuelve a la sesión manual sin descartar series, campos ni notas.

## 2026-09-16 - Medidas Estables Del Dock De Sesion

Decision: la fila compacta de la sesion minimizada mide `70 dp` y la fila de navegacion principal conserva `68 dp`. Cuando ambas estan visibles, la superficie de la capsula mide `138 dp`, sin contar el inset de navegacion de Android ni el desplazamiento visual sobre ese inset.

Motivo: los controles contextuales de tiempo, descanso y avance deben adaptarse dentro del panel; agregar acciones no puede hacer crecer progresivamente la capsula ni volverla dominante sobre el contenido.

Regla practica: las medidas viven en `BottomDockDimensions`. Si falta espacio, reducir suavemente iconos, separaciones o contenido contextual; no aumentar la altura fija sin una nueva decision explicita de producto.

## 2026-09-30 - Rutina compacta y expandida

La referencia final conserva fecha y switch agrupados, nombre, ejercicios antes de minutos, semana con barras pequeñas y acción lateral integrada. Se elimina la perforación, los recortes y el corte del ticket; el + sigue siendo independiente. `RoutinePlanHero` es la cabecera real de ambos estados: pliega fecha/acción y transforma las barras en días expandidos sin reemplazar el título.

La transición de 340 ms interpola los límites reales de la tarjeta hacia el viewport. El origen se congela al tocar y descuenta el inset superior; solo se oculta la tarjeta elegida. El detalle real se redistribuye dentro de esa superficie, sin snapshots, overlays compartidos anidados ni duplicación del estado de edición. Navigation Compose conserva back e interrupción; la geometría transitoria se limpia al terminar el regreso.

El dock mantiene ancho adaptativo e insets; el cuello se afina antes de abrir un espacio real entre comenzar y editar. Reutiliza `NavItem` durante el cambio de contenido y conserva cancelar/guardar en edición. Un scrim inferior suave permite distinguir ambos volúmenes de las tarjetas que pasan detrás.

Refinamiento: el título reserva dos líneas con ellipsis y el estado tiene un slot fijo, por lo que el nombre no modifica la altura compacta. Cada barra de día crece hacia su círculo usando un único dibujo y una etiqueta persistente. El dock se dibuja una sola vez fuera de `NavHost`; `MainTabsPager` publica su presentación y el detalle publica callbacks hacia su editor real. Ambos usan el mismo reloj del detalle. La tarjeta original se oculta solo cuando la superficie real ya está colocada; no hay relevo entre destinos de navegación al abrir o cerrar. El origen se conserva hasta retirar el detalle. El dock tiene una capa superior explícita durante toda la expansión. Los taps adicionales no reemplazan el origen durante una transformación.

Si el detalle está desplazado, el cierre primero recupera su cabecera y luego contrae la superficie con el mismo reloj. Iniciar una sesión conserva el detalle montado detrás de la sesión para volver a él; finalizar el entrenamiento cierra esa escena y sigue el flujo normal hacia Inicio.

Pulido: una curva sin rebote distribuye mejor la velocidad de expansión; superficie y contenido usan fases suaves. El cuello del dock termina antes de abrir un espacio de 18 dp, compartido por el dibujo y los controles reales.


El contenido de la lista sale gradualmente con el reloj de la expansion; la superficie y los controles permanecen en capas superiores. El + de Entrenar y Editar comparten un unico control en QuickCreateControlHost. Sus limites se miden en el layout real; el origen se congela al abrir y el dock reserva el destino sin dibujar otro boton. La animacion espera al destino y conserva la misma geometria al cerrar. El menu y el editor mantienen su estado en sus pantallas; el host reutiliza sus callbacks. Las entradas sin origen visible conservan el control habitual del dock.


## Capas, MVVM y flujo unidireccional

Lift usa capas y ViewModels por funcionalidad, con estado de solo lectura y acciones explicitas. No se introduce una arquitectura hexagonal completa ni un caso de uso por setter CRUD. Las reglas compartidas y la finalizacion durable de sesiones viven fuera de Compose.

LiftApplication/LiftContainer conservan las dependencias compartidas por Activity y servicio. Los borradores pertenecen al ViewModel de su flujo y usan SavedStateHandle. Geometria, foco, scroll, permisos y animacion permanecen en UI; las escenas retenidas conservan contenido hasta concluir el cierre.

Se preservan SharedPreferences, codecs y datos. No se anticipa Room, backend o sync. ARCHITECTURE.md describe los limites y docs/MVVM_MIGRATION.md registra la validacion.
