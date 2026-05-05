# AGENTS.md — Ethos Fitness App

## Project Goal

Ethos is a local-first Android fitness app for creating, organizing, executing and tracking workout routines.

The previous version of the app did not match the desired product direction. The current goal is to rebuild the UI and structure around the new final design references provided in the project folders.

The source of truth for the interface is the folder:

- `diseño final/`

The source of truth for illustrations and visual assets is the folder containing the generated ready-to-use images/assets.

The final app must visually match the provided references as closely as possible while being implemented as real native UI, not as static screenshots.

---

## Architecture

This project follows a **Harness Engineering** layered architecture with strict forward-only dependencies:


types → config → ui/theme → ui/navigation → ui/components → ui/screens


### Dependency Rules

* `types/` must not depend on any other project layer.
* `config/` may depend only on `types/`.
* `ui/theme/` may depend only on Compose/Material libraries.
* `ui/navigation/` may depend on `types`, `config`, `ui/theme`, and reusable UI components.
* `ui/components/` may depend on `types`, `config`, and `ui/theme`.
* `ui/screens/` may depend on all previous UI layers, but must not define core domain models.
* Avoid placing business/domain models inside screens.
* Avoid duplicating visual patterns. Extract repeated UI into reusable composables.

---

## Current Product Direction

The app has no login for now.

When opened, the user lands directly on the **Hoy** screen.

The app must support:

* Creating routines.
* Organizing routines by days.
* Creating custom exercises.
* Starting workout sessions.
* Showing empty states when there is no data.
* Showing sample/fake data when needed to preview a complete state.
* Tracking progress in the future.
* Configuring basic local profile preferences.

The current development priority is UI fidelity, screen structure, reusable components, and clean architecture. Real persistence/backend can be added later.

---

## Main Sections

The bottom navigation must contain exactly these main sections:

1. **Hoy**
2. **Rutinas**
3. **Entrenar**
4. **Progreso**
5. **Perfil**

The center action in the bottom navigation should emphasize **Entrenar**, matching the reference style.

---

## Required Screens

Implement the following screens based on the provided design references:

### 1. Hoy — Empty State

Shown when the user has no routine configured.

Must include:

* Greeting.
* Small local profile/avatar illustration.
* Weekly streak summary with zero state.
* Main empty-state card.
* Main illustration using the provided fitness assets.
* CTA to create a routine.
* Quick actions:

  * Nueva rutina
  * Nuevo ejercicio
  * Ver progreso
* Bottom navigation.

### 2. Hoy — With Sample Routine

Shown with fictitious data to preview the real home experience.

Must include:

* Greeting.
* Weekly streak.
* Today's workout card.
* Workout title.
* Duration.
* Estimated calories.
* Exercise list with 4 sample exercises.
* CTA to start workout.
* Bottom navigation.

Use sample exercises such as:

* Sentadilla Goblet
* Flexiones
* Remo con Mancuernas
* Plancha

### 3. Rutinas — Empty State

Shown when no routines exist.

Must include:

* Page title.
* Filter pill, for example “Todas”.
* Empty-state card.
* CTA to create routine.
* Suggestion cards such as:

  * Fuerza en casa
  * Movilidad
  * Cuerpo completo
* Bottom navigation.

### 4. Entrenar — Empty State

Shown when there is no active workout selected.

Must include:

* Page title.
* Main empty-state card.
* Illustration related to play/start workout.
* CTA to choose routine.
* Secondary action to create routine.
* Last sessions empty state.
* Bottom navigation.

### 5. Progreso — Empty State

Shown before the user has training history.

Must include:

* Page title.
* Progress empty-state illustration.
* Empty metrics cards:

  * Sesiones
  * Minutos
  * Racha
* Section explaining what the user will see:

  * Constancia
  * Tiempo
  * Volumen
  * Evolución
* Bottom navigation.

### 6. Perfil

Local profile/settings screen.

Must include:

* Page title.
* Avatar illustration.
* Name placeholder or sample name.
* Objective.
* Available equipment.
* Notifications.
* Units.
* Theme.
* Quick settings:

  * Editar perfil
  * Recordatorios
  * Ayuda
* Bottom navigation.

### 7. Crear rutina — Paso 1 de 3

Basic routine information.

Must include:

* Back action.
* Title.
* Step indicator.
* Card section “Información básica”.
* Fields:

  * Nombre de la rutina
  * Objetivo
  * Nivel
  * Días por semana
  * Duración estimada
* CTA: Continuar.

### 8. Crear rutina — Paso 2 de 3

Weekly organization.

Must include:

* Back action.
* Title.
* Step indicator.
* List from Monday to Sunday.
* Each day can be Entrenamiento or Descanso.
* Suggested time selector.
* Buttons:

  * Atrás
  * Continuar.

### 9. Crear rutina — Paso 3 de 3

Add exercises and save routine.

Must include:

* Back action.
* Title.
* Step indicator.
* Search field.
* Empty added-exercises state.
* Suggested exercises.
* Rest between exercises selector.
* Buttons:

  * Atrás
  * Guardar rutina.

### 10. Biblioteca de ejercicios

Exercise library.

Must include:

* Back action.
* Title.
* Subtitle.
* Search field.
* Filter chips:

  * Todos
  * Fuerza
  * Movilidad
  * Core
* Empty personal-library state.
* CTA to create exercise.
* Suggested exercises list.
* Bottom navigation if accessed as a main flow, or back navigation if accessed as a sub-flow.

### 11. Crear ejercicio

Custom exercise creation form.

Must include:

* Back action.
* Title.
* Subtitle.
* Fields:

  * Nombre del ejercicio
  * Tipo
  * Músculo principal
  * Músculos secundarios
  * Equipo
  * Método de registro
  * Descanso recomendado
  * Añadir ilustración opcional
* CTA: Guardar ejercicio.

---

## Design System

The old dark “Kinetic Precision” design is deprecated.

Do not use dark mode for this redesign.

The new design is:

* Light mode only for now.
* Minimalist.
* Warm white background.
* Sage green primary color.
* Soft natural tones.
* Calm, clean and native-mobile oriented.
* Spacious layout.
* Rounded cards.
* Gentle shadows.
* No visual clutter.
* No realistic photography.
* No news-dashboard style.
* No heavy gradients.
* No neon colors.
* No black backgrounds.

### Visual Personality

The app should feel like:

* Calm
* Focused
* Friendly
* Premium but simple
* Personal training companion
* Native mobile app, not a web page

---

## Color Direction

Use a sage green palette inspired by the references.

Suggested tokens:

kotlin
val EthosBackground = Color(0xFFFBFCF8)
val EthosSurface = Color(0xFFFFFFFF)
val EthosSurfaceSoft = Color(0xFFF2F5ED)
val EthosPrimary = Color(0xFF4F7D52)
val EthosPrimaryDark = Color(0xFF123C2A)
val EthosPrimarySoft = Color(0xFFE7EFE2)
val EthosTextPrimary = Color(0xFF123C2A)
val EthosTextSecondary = Color(0xFF6F756C)
val EthosMuted = Color(0xFFDDE5D8)
val EthosDividerSoft = Color(0xFFE7ECE3)


Avoid pure black `#000000`.

Use dark green for main text, not black.

---

## Typography

Use clear mobile typography.

Recommended hierarchy:

* Large screen title: bold, 34sp–40sp.
* Section title: semibold, 20sp–24sp.
* Card title: semibold, 18sp–22sp.
* Body: 14sp–16sp.
* Metadata: 12sp–14sp.

The UI must be readable at a glance.

All UI text must be in Spanish.

---

## Shapes

Use soft rounded shapes:

* Main cards: 28dp–32dp.
* Secondary cards: 20dp–24dp.
* Buttons: pill shape.
* Bottom navigation: 28dp–32dp.
* Small chips: pill shape.
* Illustration cards: large rounded containers.

No sharp corners.

---

## Shadows and Separation

Do not rely on 1px borders.

Use:

* Soft tonal surface shifts.
* Very light shadows.
* Background contrast.
* Internal spacing.

Borders may be used only when very subtle and necessary, but the dominant separation style should be surface contrast.

---

## Buttons

Primary CTA:

* Large pill button.
* Sage green background.
* White text.
* Optional leading icon.
* Minimum height: 56dp.
* Should feel tappable and important.

Secondary CTA:

* Text or soft surface button.
* Sage green text.

Touch targets must be at least 44dp.

---

## Illustrations and Assets

Use the provided generated assets from the asset folder.

Important:

* Do not use realistic photos of people.
* Do not use stock photography.
* Use illustration/drawing style only.
* Keep the same visual style across the app.
* Assets should look soft, hand-drawn or watercolor-inspired.
* Preferred palette: sage green, warm white, muted beige.
* If an image appears to have a checkerboard background, verify whether it is true transparency.
* If the checkerboard is part of the image, remove the background before using it.
* Do not show checkerboard backgrounds inside the app.
* Prefer PNG/WebP assets with transparency.
* Keep assets optimized for Android.

Illustrations should be used as decorative/support elements, not as full-screen backgrounds.

---

## Component Guidelines

Create reusable composables for repeated UI patterns.

Suggested components:

* `EthosScaffold`
* `EthosBottomNav`
* `EthosPrimaryButton`
* `EthosSecondaryButton`
* `EthosCard`
* `EthosMetricCard`
* `EthosEmptyStateCard`
* `EthosSearchBar`
* `EthosFilterChip`
* `EthosStepIndicator`
* `EthosExerciseRow`
* `EthosRoutineSuggestionCard`
* `EthosQuickActionCard`
* `EthosSettingsRow`
* `EthosIllustration`

Avoid building every screen as unrelated one-off UI.

---

## Navigation

Use route definitions inside `ui/navigation/`.

Required main routes:

* `Hoy`
* `Rutinas`
* `Entrenar`
* `Progreso`
* `Perfil`

Required sub-routes:

* `CrearRutinaPaso1`
* `CrearRutinaPaso2`
* `CrearRutinaPaso3`
* `BibliotecaEjercicios`
* `CrearEjercicio`

Bottom navigation should appear on the five main sections.

Sub-flows may hide the bottom navigation if that better matches the reference screens.

---

## Data and Sample Content

Use local sample data from `config/`.

Create sample data for:

* Exercises.
* Routine.
* Workout day.
* Weekly streak.
* Progress metrics.
* Empty states.

Do not hardcode large sample data directly inside composables.

Use config/sample objects such as:

* `SampleExercises`
* `SampleRoutines`
* `SampleProgress`
* `AppDefaults`

---

## Exercise Model Requirements

The domain model should support exercise creation with:

* ID
* Name
* Category/type
* Main muscle
* Secondary muscles
* Equipment
* Movement pattern
* Register method
* Recommended rest
* Instructions
* Notes
* Optional illustration asset
* Difficulty level

Examples of categories:

* Fuerza
* Cardio
* Movilidad
* Core
* Estiramiento
* Rehabilitación / Prehab

Examples of register methods:

* Repeticiones
* Tiempo
* Distancia
* Peso + repeticiones

---

## Routine Model Requirements

The routine model should support:

* ID
* Name
* Objective
* Level
* Days per week
* Estimated duration
* Weekly schedule
* Rest days
* Workout days
* Exercise list
* Rest between exercises
* Suggested training time

---

## Implementation Rules

* Implement real Compose UI, not static screenshot backgrounds.
* Do not place reference screen images as full-screen UI.
* Use the reference images to recreate layout, spacing, colors and style.
* Use the generated assets only as illustrations/icons inside the UI.
* Keep code clean and modular.
* Remove or replace old UI that conflicts with the new design.
* Remove old dark theme assumptions.
* Keep the architecture simple and maintainable.
* Do not introduce backend, login, authentication or networking unless explicitly requested.
* Local fake/sample data is acceptable for now.

---

## Android / Compose Conventions

* Use Kotlin.
* Use Jetpack Compose.
* Use Material 3 where helpful, but override styling to match the design references.
* Prefer `Icons.Rounded`.
* Use filled icons for selected navigation items.
* Use outlined or lower-emphasis icons for unselected items.
* Use `remember` only for UI state, not domain state.
* Keep previews where useful.
* Avoid excessive animation until the core UI is correct.

---

## Animation

Animations should be subtle.

Use spring animations only where they improve polish:

* Bottom navigation selection.
* Button press feedback.
* Card entrance.
* Step indicator transitions.

Suggested spring:

* stiffness: 300
* dampingRatio: 0.8 or equivalent comfortable damping.

Do not over-animate.

---

## Acceptance Criteria

The task is complete only when:

* The app opens directly in `Hoy`.
* There is no login.
* The UI is light mode, sage green and warm white.
* The app no longer uses the old dark/neon visual style.
* Bottom navigation works between Hoy, Rutinas, Entrenar, Progreso and Perfil.
* The main screens visually match the references in `diseño final/`.
* Empty states are polished and intentional.
* There is a home screen with fictitious routine data.
* There are no visible checkerboard backgrounds in assets.
* Realistic photos are not used.
* The illustrations are integrated cleanly.
* Old UI that conflicts with the new design is removed.
* Code remains organized by the defined architecture.
* Text is in Spanish.
* The app compiles successfully.


