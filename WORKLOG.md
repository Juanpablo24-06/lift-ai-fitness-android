# Worklog - Lift

Este archivo guarda aprendizajes reutilizables, comandos reales y errores que no conviene repetir. No es un diario de cada cambio.

## Comandos

Build debug:

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
```

Tests unitarios + build debug:

```bash
JAVA_HOME=/opt/android-studio/jbr ./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

APK generado:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Las skills locales privadas y el tooling interno de agentes no forman parte de esta copia publica. Para procesos repetibles, documentar primero el aprendizaje en `WORKLOG.md` o la decision en `DECISIONS.md`.

## Verificacion Visual

Cuando la tarea sea visual o de UX, validar en telefono fisico si es posible. Este proyecto no debe darse por terminado solo porque compile o se vea aceptable en escritorio/emulador.

Elegir verificaciones proporcionales al cambio y conservar los datos de usuario. Combinar cuando corresponda:

- inspeccion estatica
- build debug
- capturas existentes
- instalacion/prueba en telefono fisico

## Estado compartido y publicación

- Los ViewModels envían acciones a repositorios compartidos. `ActiveSessionRepository` coordina pantalla, minirreproductor y notificaciones; los gestos y la geometría permanecen en Compose.
- La copia pública conserva su historial, licencia MIT y atribución del desarrollo con IA. No importar el historial privado ni publicar credenciales, firmas, preferencias de usuario, configuraciones de máquina o herramientas internas.
- Las capturas y el GIF usan datos ficticios en un paquete aislado; esos datos no se incorporan a la APK distribuida.
- En Windows, `scripts/publish-github-debug.ps1 -Mode Prepare` incrementa la versión, ejecuta pruebas y lint, compila debug y verifica el certificado. Después de guardar y subir el código de esa versión, `-Mode Publish -NotesFile <archivo>` verifica de nuevo el APK y la versión pública antes de crear la release.
- El contrato usa `v<VERSION_NAME>-debug-<VERSION_CODE>` y un único asset APK. La firma estable esperada es pública; su clave y contraseña permanecen fuera del repositorio. Si el certificado difiere del lanzamiento anterior, resolver la compatibilidad antes de publicar o autorizar expresamente la transición con `-AllowLegacySignatureChange` y un aviso visible para los usuarios.

Capturas historicas de dispositivo viven en:

```text
tmp/device/
tmp/device_screens/
```

## Aprendizajes

- Las referencias principales de diseño estan en `Diseño final/`.
- `stitch/lift_breath/DESIGN.md` describe una direccion calmada, editorial y respirable; usarla como apoyo, no como clon literal.
- En modo edge-to-edge, las pantallas principales deben respetar status bar desde el contenedor de navegacion y dejar `BottomNavClearance` suficiente; si no, la bottom nav pisa tarjetas y los headers quedan debajo de los iconos del sistema.
- Para mantener claro/oscuro coherentes, no usar constantes oscuras como color directo de tarjetas principales; preferir helpers theme-aware como `liftTintedSurface`, `liftBlueSurface` y `liftSoftSurface`.
- En `Inicio`, el bloque principal muestra solo duracion como metadata visible; no volver a agregar `Casa` en esa pantalla.
- En `Inicio`, no volver a agregar luces alrededor del bloque principal: terminan compitiendo con el CTA y se perciben decorativas.
- En `Inicio`, no reintroducir `Próximo paso`; el detalle del ejercicio pertenece a `Entrenar`/sesion activa.
- Las rutinas pausadas/desactivadas siguen existiendo, pero `activeRoutine` debe ignorarlas para `Inicio` y `Entrenar`.
- Las rutinas con fecha futura o ya vencida tambien deben quedar fuera de `activeRoutine`; siguen visibles y editables en `Rutinas`.
- En la semana de rutina, `Recuperación` reemplaza a `Descanso/Libre`: es descanso planificado y no cuenta como fallo.
- La tarjeta `Tu semana` de `Inicio` debe calcular plan y sesiones de todas las rutinas activas/vigentes de la semana actual; en Inicio usa 7 puntos semanales y el detalle `week_detail` los anima hacia barras verticales con minutos a la derecha. Verde = hecho en dia planificado, naranja = pendiente, morado = extra; dias sin entrenamiento real ni pendiente actual/futura no dibujan barra.
- La navegacion principal actual tiene 3 tabs (`Inicio`, `Entrenar`, `Perfil`) y usa `HorizontalPager` para swipe real con previsualizacion durante el arrastre. En taps de bottom nav, el destino visible se marca desde el tap y el pager cancela la animacion anterior si llega otro tap rapido; no usar `currentPage` para pisar el destino durante animaciones programaticas.
- Durante swipe manual entre tabs, actualizar la bottom nav desde el desplazamiento real (`currentPage + currentPageOffsetFraction`) con un umbral pequeno y usar `targetPage` solo como apoyo; si se espera solo al settled/current page, la barra se siente retrasada cuando el usuario estira hacia los lados.
- Mantener `visibleTabRoute` separado de `pagerTargetRoute`: el swipe manual puede cambiar lo que marca la barra, pero no debe cambiar el destino programatico del pager hasta que la pagina se asiente. Si se mezclan, el gesto puede disparar una animacion encima del arrastre.
- Cuando ya se esta en una tab principal, no llamar `navController.navigate()` para pasar a otra tab principal: deja que el `HorizontalPager` mueva la pagina visible. Navegar de nuevo el `NavHost` hace que el swipe se sienta torpe y puede repetir animaciones/cargas.
- `Rutinas` se muestra inline dentro de `Entrenar`; la ruta `routines` puede seguir existiendo como flujo interno, pero no debe ser el unico modo de ver/activar/pausar planes.
- `Entrenar` no debe usar una lista reducida propia de rutinas. Debe reutilizar `routinesSectionItems` para evitar dos fuentes visuales y funcionales que se rompan distinto.
- Para la navegacion principal, bottom nav/pager deben cambiar `visibleTabRoute` sin navegar de nuevo el `NavHost` cuando ya se esta dentro de una tab principal. Navegar cada tap produce una carga visible y puede hacer que volver a `Inicio` se sienta trabado en telefono.
- El pager principal no debe confirmar pagina al primer estado idle: solo confirmar cuando realmente hubo scroll/animacion. Confirmar el idle inicial puede rebotar de `Inicio` a `Entrenar` o al reves segun la ruta previa.
- En `Inicio`, evitar animaciones de entrada escalonadas en frio: hacen que la app parezca tardar en abrir en telefono fisico. Preferir render inmediato y reservar animaciones para cambios puntuales.
- Material You vive como flag independiente de `ThemePreference`; al agregar campos nuevos a `LiftProfile`, anexarlos al final de la linea `profile` en `LiftStateCodec` para preservar estados antiguos. Con dynamic color, copiar solo acentos/acciones del telefono y mantener fondo/superficies Lift.
- En Material You, no usar directamente la paleta dinamica completa: los fondos y `surfaceContainer*` deben seguir siendo Lift para mantener separacion tonal entre fondo, tarjetas y capsulas. Si el wallpaper vuelve el `primary` demasiado verde/azul, reservar Material You para acentos/seleccion y usar CTAs Lift controlados.
- En `Entrenar`, el buscador colapsado debe transformarse en el campo de texto al abrirse. No agregar una segunda barra debajo: se ve duplicado y desplaza innecesariamente la lista.
- Mientras el buscador de `Entrenar` esta abierto, deshabilitar el `userScrollEnabled` del pager principal para que los gestos horizontales sobre chips o resultados no cambien de tab.
- En `Entrenar`, crear rutina vive como FAB abajo a la derecha, no como tarjeta dentro del scroll. Si se reutiliza `routinesSectionItems` dentro de `Entrenar`, ocultar resumen y acciones de crear para no duplicar jerarquia.
- Detalles internos que se abren encima de una tab principal deben esconder la bottom nav con estado coordinado desde `MainTabsPager`. No dejar que paginas precompuestas del pager pisen ese estado con `false`; mantener estado por tab y combinarlo segun la pagina seleccionada.
- Para vistas internas dentro de la misma tab, mantener el contenido anterior montado y abrir el detalle con `AnimatedVisibility` encima. Asi el back conserva buscador, filtros y scroll sin reinventar navegacion.
- El detalle de rutina debe recibir `routineId` por argumento de ruta (`routine_detail/{routineId}`), no por estado temporal de pantalla; asi no se rompe al abrir una rutina desde `Entrenar` o tras recomposiciones.
- `LiftStateCodec` debe leer el valor real de `onboarding`, no marcarlo como completado solo porque la linea exista. Los IDs nuevos usan UUID para evitar colisiones al crear rutinas/ejercicios en rafaga.
- Si al tocar una tarjeta aparece un rectangulo transparente grande que cubre la superficie, revisar usos de `clickable`/`Surface(onClick)` y cambiar superficies custom a `noRippleClickable`.
- La bottom navigation debe respetar gestos Android y no pisar contenido; mantener clearance suficiente abajo y evitar que tarjetas queden seleccionables visualmente detras del nav.
- No usar `Modifier.animateItemPlacement()` en `LazyColumn` hasta alinear Compose compile/runtime: en telefono produjo `NoSuchMethodError` al abrir `Rutinas`. Preferir listas sin esa API o migrar toda la pila Compose antes de reactivar animacion de reorden.
- El codec de estado debe tolerar lineas viejas/corruptas e IDs vacios o duplicados; un dato persistido antiguo no debe cerrar una pantalla Compose por keys inestables.
- Evitar respuestas genericas para instalacion en Xiaomi/HyperOS. Si aparece `INSTALL_FAILED_USER_RESTRICTED` o `reason (-15)`, suele apuntar al flujo de seguridad del instalador de Xiaomi, no necesariamente a un APK roto.
- No mostrar fondos checkerboard en la app. Si un asset parece transparente, verificar que la transparencia sea real.
- El proyecto tiene hardware objetivo modesto; priorizar UI ligera, menos animacion y composables claros.
- Si un flujo empieza a repetirse, evaluar dificultad: nota reutilizable para conocimiento simple, decision para criterio duradero, skill local para proceso repetible, skill + script para proceso fragil o propenso a errores.

## Riesgos Abiertos

- El modo oscuro es requisito de producto. `LiftTheme` debe respetar `LIGHT`, `DARK` y `SYSTEM`; no volver a migrar preferencias oscuras a claro en el codec.
- Hay dos familias de modelos: `types/Models.kt` y `data/LiftAppState.kt`. Antes de ampliar dominio, decidir si se consolidan o si `types/` queda como modelo historico/configurable.
- La biblioteca de ejercicios esta dividida en muchos archivos `ExerciseLibraryDataPartXX.kt`; revisar si el build exclusion actual sigue siendo intencional antes de tocar esa zona.
- Al volver a incluir `ExerciseLibraryDataPartXX.kt`, el catalogo offline supera los 800 ejercicios y `compileDebugKotlin` puede tardar alrededor de 2-3 minutos en esta maquina. No confundir esa demora con cuelgue si Gradle sigue en `:app:compileDebugKotlin`.
- Para progreso, preferir helpers puros en `data/LiftMetrics.kt`; evita que `Inicio` y `Progreso` calculen semanas/rachas distinto o muestren datos de muestra como reales.
- `Semana` ya no vive como tarjeta de progreso. `week_detail` queda para la tarjeta grande de semana activa en `Inicio`; progreso usa sesiones, minutos, racha y volumen.
- Si la bottom nav se siente trabada, revisar que ningun tap entre `Inicio`, `Entrenar` y `Perfil` llame `navController.navigate()`, que `animateScrollToPage` no ignore taps mientras hay scroll y que una pagina intermedia no pise el destino seleccionado. El `NavHost` solo debe intervenir al salir a flujos internos o volver desde ellos.
- No usar `lift_dumbbell_single` como imagen universal de ejercicios. Si `hasLiftIllustration` da falso, mostrar icono/ficha textual y reservar imagen para assets especificos.
- `CreateExerciseScreen` debe guardar detalles utiles (`description`, `difficulty`, valores base e `instructions`) porque la biblioteca y el buscador ya pueden expandir cada ejercicio con esos datos.
- En el redisenio de `Entrenar` del 2026-05-17, el usuario aclaro que no hace falta cuidar rutinas creadas en versiones anteriores porque se borraran. No dejar que compatibilidad antigua bloquee el modelo nuevo.
- Crear rutina ahora tiene solo `Semana` y `Ejercicios`; no reintroducir objetivo, nivel ni minutos manuales. La duracion sale de `RoutineDuration.kt`.
- La sesion activa debe guardar `WorkoutSetLog` por serie mediante `buildWorkoutSessionFromLogs`; el registro del dia no modifica `RoutineSetPlan`.
- `TrainingSessionNotificationService` es solo espejo de cronometro/fase/avisos. La pantalla de sesion activa sigue siendo la fuente del estado real.
- Para esta tanda, `:app:testDebugUnitTest` paso despues de modelo, creacion/detalle y sesion/notificacion; `compileDebugKotlin` tarda alrededor de 2-3 minutos y sigue siendo normal con el catalogo grande.
- Nueva tanda 2026-05-17: antes de tocar logo/onboarding/inputs se creo checkpoint `bb19e56 checkpoint: refine routine creation and launch polish`.
- El splash transparente se resuelve quitando `android:windowSplashScreenIconBackgroundColor`; si vuelve el cuadrado detras del logo, revisar primero `values/themes.xml` y `drawable/lift_splash_icon.xml`.
- Para arranque frio, `LiftApp` debe devolver temprano a `OnboardingScreen` cuando `onboardingCompleted=false`; no crear `NavHost`/pager antes de completar el inicio.
- La tasa alta de refresco se pide desde `MainActivity.configureDisplayForHighRefreshRate()`. No usar loops de animacion por frames; Compose debe seguir animaciones por tiempo para adaptarse a 90/120 Hz.
- Los campos numericos nuevos deben combinar `KeyboardType.Number`/`Decimal` con sanitizado; confiar solo en el teclado no evita pegado de letras.
- Desde la conversion a Lift, `LiftRepository` no debe hablar directamente con `SharedPreferences`; usar `data/local/LiftStateStore` para mantener una frontera reemplazable para Room/sync/API futura.
- El catalogo grande y el indice de busqueda de ejercicios deben quedar lazy. No llamar `BaseExercises.all` desde arranque/onboarding; reservarlo para biblioteca, creacion, detalle o sesion cuando ya se necesita.
- En pantallas que usan ejercicios base + personalizados, crear un `ExerciseCatalogSnapshot` con `remember(state.customExercises)` y reutilizar `all`, `byId` y `filterExercises`. Evitar `BaseExercises.all + state.customExercises`, `associateBy` o filtros inline dentro de composables y timers.
- `Entrenar` no debe crear `ExerciseCatalogSnapshot` durante el montaje inicial de la tab: eso fuerza `BaseExercises.all` y el catalogo grande antes de que el usuario busque. Cargar el catalogo bajo demanda al abrir el buscador o preparar sesion activa, y hacer filtros en `Dispatchers.Default`.
- `exerciseCatalogSnapshot(customExercises)` cachea el snapshot base y el ultimo snapshot por instancia de lista personalizada. Mantenerlo como punto unico de entrada para no reconstruir merge/mapas desde varias pantallas.
- La optimizacion 2026-05-24 dejo el catalogo preparado para telefono modesto: assets `drawable-nodpi` reducidos, miniaturas reales `thumb_*` para filas/listas, filtros paginados, indices de busqueda prewarm en background y lookups por ID sin forzar mapa completo. No volver a usar imagenes de 1000+ px como thumbnails ni pedir `catalog.byId` si solo se resuelven unos pocos IDs.
- En buscadores de ejercicios, no agregar delays artificiales cuando `query` esta vacio; el debounce solo aporta al escribir texto. Para listas grandes usar limites/paginacion y `LazyColumn.items` con `key`/`contentType`.
- Antes de dar por cerrada una optimizacion de rendimiento, ejecutar `:app:testDebugUnitTest`, `:app:assembleDebug` e instalar en telefono fisico cuando ADB este disponible. Las mediciones `am start -W` varian entre corridas, asi que usarlas como senal orientativa junto con sensacion real en telefono.
- Para porcentaje de sesion, `RoutineExercise.setPlans` manda sobre el campo historico `sets`. `SessionProgress.totalPlannedSetCount` debe usar `effectiveSetPlans()` para no inflar el total ni mostrar progreso ficticio.
- La racha visible de Lift es semanal: cuenta semanas consecutivas con al menos una sesion guardada. No volver a mostrarla como tarjeta navegable dentro de Progreso; vive como insignia en `Inicio` y abre el listado semanal.

## Verificacion 2026-05-12

- Build usado durante la iteracion:

```bash
JAVA_HOME=/opt/android-studio/jbr PATH=/opt/android-studio/jbr/bin:$PATH ./gradlew :app:assembleDebug --no-daemon
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

- En telefono fisico se verifico que `Semana` abre `week_detail` sin bottom nav y vuelve a `Inicio` con la barra visible.
- En telefono fisico se verifico que `Perfil > Tema` se abre como vista interna sin bottom nav y vuelve al perfil sin cerrar la app.
- En telefono fisico se verifico que el detalle de ejercicio desde el buscador de `Entrenar` oculta la bottom nav y al volver conserva el buscador abierto en la misma posicion.
