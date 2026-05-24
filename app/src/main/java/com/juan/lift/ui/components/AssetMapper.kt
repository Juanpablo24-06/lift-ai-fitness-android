package com.juan.lift.ui.components

import com.juan.lift.R
import com.juan.lift.data.AvatarChoice

fun liftIllustrationRes(name: String): Int = when (name) {
    "lift_exercise_sentadilla_silla" -> R.drawable.lift_exercise_sentadilla_silla
    "lift_exercise_sentadilla_goblet" -> R.drawable.lift_exercise_sentadilla_goblet
    "lift_exercise_remo_una_mano_mancuerna" -> R.drawable.lift_exercise_remo_una_mano_mancuerna
    "lift_exercise_remo_inclinado_mancuernas" -> R.drawable.lift_exercise_remo_inclinado_mancuernas
    "lift_exercise_flexiones_pared" -> R.drawable.lift_exercise_flexiones_pared
    "lift_exercise_flexiones_inclinadas" -> R.drawable.lift_exercise_flexiones_inclinadas
    "lift_exercise_puente_gluteos" -> R.drawable.lift_exercise_puente_gluteos
    "lift_exercise_puente_gluteo_una_pierna" -> R.drawable.lift_exercise_puente_gluteo_una_pierna
    "lift_exercise_peso_muerto_rumano_mancuernas" -> R.drawable.lift_exercise_peso_muerto_rumano_mancuernas
    "lift_exercise_curl_biceps_mancuernas" -> R.drawable.lift_exercise_curl_biceps_mancuernas
    "lift_exercise_elevacion_lateral_hombro" -> R.drawable.lift_exercise_elevacion_lateral_hombro
    "lift_exercise_plancha_antebrazos" -> R.drawable.lift_exercise_plancha_antebrazos
    "lift_exercise_plancha_lateral_rodillas" -> R.drawable.lift_exercise_plancha_lateral_rodillas
    "lift_exercise_bird_dog" -> R.drawable.lift_exercise_bird_dog
    "lift_exercise_dead_bug" -> R.drawable.lift_exercise_dead_bug
    "lift_exercise_wall_slides" -> R.drawable.lift_exercise_wall_slides
    "lift_exercise_apertura_toracica_suelo" -> R.drawable.lift_exercise_apertura_toracica_suelo
    "lift_exercise_elevacion_lateral_pierna_tumbado" -> R.drawable.lift_exercise_elevacion_lateral_pierna_tumbado
    "lift_exercise_abduccion_cadera_tobillera" -> R.drawable.lift_exercise_abduccion_cadera_tobillera
    "lift_exercise_elevacion_talones_pie" -> R.drawable.lift_exercise_elevacion_talones_pie
    "lift_exercise_goblet_squat" -> R.drawable.lift_exercise_goblet_squat
    "lift_exercise_push_up" -> R.drawable.lift_exercise_push_up
    "lift_exercise_dumbbell_row" -> R.drawable.lift_exercise_dumbbell_row
    "lift_exercise_plank" -> R.drawable.lift_exercise_plank
    "lift_exercise_chair_squat" -> R.drawable.lift_exercise_chair_squat
    "lift_exercise_glute_bridge" -> R.drawable.lift_exercise_glute_bridge
    "lift_exercise_wall_slide" -> R.drawable.lift_exercise_wall_slide
    "lift_plant" -> R.drawable.lift_plant
    "lift_kettlebell_dumbbell" -> R.drawable.lift_kettlebell_dumbbell
    "lift_dumbbells_pair" -> R.drawable.lift_dumbbells_pair
    "lift_dumbbell_single" -> R.drawable.lift_dumbbell_single
    else -> R.drawable.lift_dumbbell_single
}

fun liftIllustrationThumbRes(name: String): Int = when (name) {
    "lift_exercise_sentadilla_silla" -> R.drawable.thumb_lift_exercise_sentadilla_silla
    "lift_exercise_sentadilla_goblet" -> R.drawable.thumb_lift_exercise_sentadilla_goblet
    "lift_exercise_remo_una_mano_mancuerna" -> R.drawable.thumb_lift_exercise_remo_una_mano_mancuerna
    "lift_exercise_remo_inclinado_mancuernas" -> R.drawable.thumb_lift_exercise_remo_inclinado_mancuernas
    "lift_exercise_flexiones_pared" -> R.drawable.thumb_lift_exercise_flexiones_pared
    "lift_exercise_flexiones_inclinadas" -> R.drawable.thumb_lift_exercise_flexiones_inclinadas
    "lift_exercise_puente_gluteos" -> R.drawable.thumb_lift_exercise_puente_gluteos
    "lift_exercise_puente_gluteo_una_pierna" -> R.drawable.thumb_lift_exercise_puente_gluteo_una_pierna
    "lift_exercise_peso_muerto_rumano_mancuernas" -> R.drawable.thumb_lift_exercise_peso_muerto_rumano_mancuernas
    "lift_exercise_curl_biceps_mancuernas" -> R.drawable.thumb_lift_exercise_curl_biceps_mancuernas
    "lift_exercise_elevacion_lateral_hombro" -> R.drawable.thumb_lift_exercise_elevacion_lateral_hombro
    "lift_exercise_plancha_antebrazos" -> R.drawable.thumb_lift_exercise_plancha_antebrazos
    "lift_exercise_plancha_lateral_rodillas" -> R.drawable.thumb_lift_exercise_plancha_lateral_rodillas
    "lift_exercise_bird_dog" -> R.drawable.thumb_lift_exercise_bird_dog
    "lift_exercise_dead_bug" -> R.drawable.thumb_lift_exercise_dead_bug
    "lift_exercise_wall_slides" -> R.drawable.thumb_lift_exercise_wall_slides
    "lift_exercise_apertura_toracica_suelo" -> R.drawable.thumb_lift_exercise_apertura_toracica_suelo
    "lift_exercise_elevacion_lateral_pierna_tumbado" -> R.drawable.thumb_lift_exercise_elevacion_lateral_pierna_tumbado
    "lift_exercise_abduccion_cadera_tobillera" -> R.drawable.thumb_lift_exercise_abduccion_cadera_tobillera
    "lift_exercise_elevacion_talones_pie" -> R.drawable.thumb_lift_exercise_elevacion_talones_pie
    "lift_exercise_goblet_squat" -> R.drawable.thumb_lift_exercise_goblet_squat
    "lift_exercise_push_up" -> R.drawable.thumb_lift_exercise_push_up
    "lift_exercise_dumbbell_row" -> R.drawable.thumb_lift_exercise_dumbbell_row
    "lift_exercise_plank" -> R.drawable.thumb_lift_exercise_plank
    "lift_exercise_chair_squat" -> R.drawable.thumb_lift_exercise_chair_squat
    "lift_exercise_glute_bridge" -> R.drawable.thumb_lift_exercise_glute_bridge
    "lift_exercise_wall_slide" -> R.drawable.thumb_lift_exercise_wall_slide
    "lift_plant" -> R.drawable.thumb_lift_plant
    "lift_kettlebell_dumbbell" -> R.drawable.thumb_lift_kettlebell_dumbbell
    "lift_dumbbells_pair" -> R.drawable.thumb_lift_dumbbells_pair
    "lift_dumbbell_single" -> R.drawable.thumb_lift_dumbbell_single
    else -> R.drawable.thumb_lift_dumbbell_single
}

fun hasLiftIllustration(name: String): Boolean = name in setOf(
    "lift_exercise_sentadilla_silla",
    "lift_exercise_sentadilla_goblet",
    "lift_exercise_remo_una_mano_mancuerna",
    "lift_exercise_remo_inclinado_mancuernas",
    "lift_exercise_flexiones_pared",
    "lift_exercise_flexiones_inclinadas",
    "lift_exercise_puente_gluteos",
    "lift_exercise_puente_gluteo_una_pierna",
    "lift_exercise_peso_muerto_rumano_mancuernas",
    "lift_exercise_curl_biceps_mancuernas",
    "lift_exercise_elevacion_lateral_hombro",
    "lift_exercise_plancha_antebrazos",
    "lift_exercise_plancha_lateral_rodillas",
    "lift_exercise_bird_dog",
    "lift_exercise_dead_bug",
    "lift_exercise_wall_slides",
    "lift_exercise_apertura_toracica_suelo",
    "lift_exercise_elevacion_lateral_pierna_tumbado",
    "lift_exercise_abduccion_cadera_tobillera",
    "lift_exercise_elevacion_talones_pie",
    "lift_exercise_goblet_squat",
    "lift_exercise_push_up",
    "lift_exercise_dumbbell_row",
    "lift_exercise_plank",
    "lift_exercise_chair_squat",
    "lift_exercise_glute_bridge",
    "lift_exercise_wall_slide",
)

fun avatarRes(choice: AvatarChoice): Int = when (choice) {
    AvatarChoice.MAN -> R.drawable.lift_avatar_profile
    AvatarChoice.WOMAN -> R.drawable.lift_avatar_profile
    AvatarChoice.NEUTRAL -> R.drawable.lift_avatar_profile
}
