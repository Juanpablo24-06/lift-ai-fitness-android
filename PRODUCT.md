# Product Spec - Ethos

## Objetivo

Ethos es una app Android local-first para crear, organizar, ejecutar y registrar rutinas de entrenamiento. Debe sentirse como un acompanante personal calmado y claro, centrado en ayudar al usuario a entrenar sin friccion.

No es una red social, no es una plataforma con login, no es un dashboard de rendimiento avanzado y no necesita backend por ahora.

## Direccion Actual

- La app abre en `Hoy`.
- No hay login.
- Prioridad actual: fidelidad visual, estructura de pantallas, componentes reutilizables y arquitectura mantenible.
- La persistencia local ya cubre perfil, rutinas, ejercicios personalizados, medidas y sesiones.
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
- avatar o perfil local
- resumen semanal en estado cero
- empty-state principal
- ilustracion fitness
- CTA para crear rutina
- acciones rapidas: `Nueva rutina`, `Nuevo ejercicio`, `Ver progreso`

Estado con rutina:

- saludo
- racha o resumen semanal
- tarjeta de entrenamiento de hoy
- titulo de rutina
- duracion
- calorias estimadas si corresponde
- lista corta de ejercicios
- CTA para empezar entrenamiento

Ejercicios de muestra aceptables:

- Sentadilla goblet
- Flexiones
- Remo con mancuernas
- Plancha

### Rutinas

Estado vacio:

- titulo de pantalla
- filtro tipo `Todas`
- empty-state claro
- CTA para crear rutina
- sugerencias como `Fuerza en casa`, `Movilidad`, `Cuerpo completo`

Estado con rutinas:

- lista de rutinas guardadas
- acceso a detalle
- accion para crear nueva rutina
- posibilidad de activar o borrar segun flujo actual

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
- cada dia puede ser entrenamiento o descanso
- selector de horario sugerido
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

- saludo, subtexto breve, fecha y avatar/perfil local
- tarjeta principal de sesion con CTA claro
- resumen semanal ligero
- proximo paso como vista previa parcial
- bottom navigation integrada al fondo, sin divisor fuerte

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
- Las ilustraciones se integran sin fondos checkerboard.
- No se usan screenshots como UI.
- El codigo se mantiene modular y entendible.
- El build debug compila antes de declarar una tarea como terminada.
