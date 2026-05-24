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

Motivo: una skill agrega contexto y puede condicionar demasiado al agente. Para conocimiento simple alcanza `WORKLOG.md` o `DECISIONS.md`; para un flujo con pasos claros, validacion y uso frecuente, una skill local en `.agents/skills/` puede acelerar el trabajo.

## No Ejecutar Apps Pesadas En Esta Computadora

Decision: no levantar emuladores ni ejecutar la app localmente en esta computadora salvo pedido explicito.

Motivo: el hardware puede no aguantar bien flujos pesados. Para este proyecto conviene priorizar build, analisis estatico, capturas existentes y validacion en telefono fisico.

## 2026-05-11 - Progreso Solo Con Datos Reales

Decision: `Inicio` y `Progreso` no deben mostrar graficas, tendencias, volumen o marcas personales como si existieran si no salen de sesiones o medidas guardadas.

Motivo: el valor principal de esta etapa es que la app sea funcional y confiable. Si una metrica no tiene datos suficientes, se muestra como vacia, pendiente o conectada a futuros registros, no como demostracion ficticia.

## 2026-05-11 - Catalogo Offline Grande Como Base

Decision: usar la biblioteca offline grande del repo para alimentar el buscador de ejercicios y la creacion de rutinas, manteniendo los IDs antiguos de `BaseExercises` para no romper rutinas guardadas.

Motivo: `Entrenar` necesita servir para buscar ejercicios sin crear rutina, y crear rutinas necesita una base amplia. El costo es que compilar Kotlin tarda mas al incluir el catalogo generado; se acepta mientras la app siga compilando en esta maquina sin emulador.

## 2026-05-12 - Tabs Principales Sin Recargar NavHost

Decision: la bottom nav y el swipe mueven el `HorizontalPager` directamente; el `NavHost` queda reservado para flujos internos.

Motivo: navegar el `NavHost` entre tabs principales en cada tap producia recomposiciones pesadas en telefono y hacia que la barra pareciera trabarse, especialmente al volver a `Inicio`.

Regla practica: durante swipe manual, la bottom nav debe inferir el destino desde `currentPage + currentPageOffsetFraction` con un umbral pequeno y usar `targetPage` solo como apoyo. Si solo espera `currentPage`/`settledPage`, se siente tarde; si el swipe cambia tambien el destino programatico, el pager puede pelear con el dedo.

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

## 2026-05-12 - Pantallas Internas Animadas Y Bottom Nav Temporal

Decision: las rutas internas usan transiciones suaves de fade/slide y la bottom nav se oculta con `AnimatedVisibility` cuando la pantalla abierta no la necesita. Vistas internas dentro de una tab, como detalle de ejercicio en `Entrenar` o secciones de `Perfil`, avisan a la shell para esconder la barra y la devuelven al cerrar.

Motivo: cortar la barra de golpe al abrir Semana, Progreso, detalles o Perfil se sentia tosco. La app debe mantener una sensacion tactil y continua sin convertir cada click en una animacion pesada.

## 2026-05-17 - Crear Rutina Sin Objetivo/Nivel/Minutos

Decision: crear rutina queda reducido a `Semana` y `Ejercicios`. No se pide objetivo, nivel ni minutos manuales. La duracion se estima desde ejercicios, series, tiempos y descansos.

Motivo: el usuario quiere que la rutina se configure desde lo que realmente se va a entrenar. Los minutos escritos a mano y los objetivos genericos alargaban el flujo sin aportar registro real.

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
