package com.example.app_de_ejercicios.ui.components

import com.example.app_de_ejercicios.R
import com.example.app_de_ejercicios.data.AvatarChoice

fun ethosIllustrationRes(name: String): Int = when (name) {
    "ethos_exercise_sentadilla_silla" -> R.drawable.ethos_exercise_sentadilla_silla
    "ethos_exercise_sentadilla_goblet" -> R.drawable.ethos_exercise_sentadilla_goblet
    "ethos_exercise_remo_una_mano_mancuerna" -> R.drawable.ethos_exercise_remo_una_mano_mancuerna
    "ethos_exercise_remo_inclinado_mancuernas" -> R.drawable.ethos_exercise_remo_inclinado_mancuernas
    "ethos_exercise_flexiones_pared" -> R.drawable.ethos_exercise_flexiones_pared
    "ethos_exercise_flexiones_inclinadas" -> R.drawable.ethos_exercise_flexiones_inclinadas
    "ethos_exercise_puente_gluteos" -> R.drawable.ethos_exercise_puente_gluteos
    "ethos_exercise_puente_gluteo_una_pierna" -> R.drawable.ethos_exercise_puente_gluteo_una_pierna
    "ethos_exercise_peso_muerto_rumano_mancuernas" -> R.drawable.ethos_exercise_peso_muerto_rumano_mancuernas
    "ethos_exercise_curl_biceps_mancuernas" -> R.drawable.ethos_exercise_curl_biceps_mancuernas
    "ethos_exercise_elevacion_lateral_hombro" -> R.drawable.ethos_exercise_elevacion_lateral_hombro
    "ethos_exercise_plancha_antebrazos" -> R.drawable.ethos_exercise_plancha_antebrazos
    "ethos_exercise_plancha_lateral_rodillas" -> R.drawable.ethos_exercise_plancha_lateral_rodillas
    "ethos_exercise_bird_dog" -> R.drawable.ethos_exercise_bird_dog
    "ethos_exercise_dead_bug" -> R.drawable.ethos_exercise_dead_bug
    "ethos_exercise_wall_slides" -> R.drawable.ethos_exercise_wall_slides
    "ethos_exercise_apertura_toracica_suelo" -> R.drawable.ethos_exercise_apertura_toracica_suelo
    "ethos_exercise_elevacion_lateral_pierna_tumbado" -> R.drawable.ethos_exercise_elevacion_lateral_pierna_tumbado
    "ethos_exercise_abduccion_cadera_tobillera" -> R.drawable.ethos_exercise_abduccion_cadera_tobillera
    "ethos_exercise_elevacion_talones_pie" -> R.drawable.ethos_exercise_elevacion_talones_pie
    "ethos_exercise_goblet_squat" -> R.drawable.ethos_exercise_goblet_squat
    "ethos_exercise_push_up" -> R.drawable.ethos_exercise_push_up
    "ethos_exercise_dumbbell_row" -> R.drawable.ethos_exercise_dumbbell_row
    "ethos_exercise_plank" -> R.drawable.ethos_exercise_plank
    "ethos_exercise_chair_squat" -> R.drawable.ethos_exercise_chair_squat
    "ethos_exercise_glute_bridge" -> R.drawable.ethos_exercise_glute_bridge
    "ethos_exercise_wall_slide" -> R.drawable.ethos_exercise_wall_slide
    "ethos_plant" -> R.drawable.ethos_plant
    "ethos_kettlebell_dumbbell" -> R.drawable.ethos_kettlebell_dumbbell
    "ethos_dumbbells_pair" -> R.drawable.ethos_dumbbells_pair
    "ethos_dumbbell_single" -> R.drawable.ethos_dumbbell_single
    else -> R.drawable.ethos_dumbbell_single
}

fun hasEthosIllustration(name: String): Boolean = name in setOf(
    "ethos_exercise_sentadilla_silla",
    "ethos_exercise_sentadilla_goblet",
    "ethos_exercise_remo_una_mano_mancuerna",
    "ethos_exercise_remo_inclinado_mancuernas",
    "ethos_exercise_flexiones_pared",
    "ethos_exercise_flexiones_inclinadas",
    "ethos_exercise_puente_gluteos",
    "ethos_exercise_puente_gluteo_una_pierna",
    "ethos_exercise_peso_muerto_rumano_mancuernas",
    "ethos_exercise_curl_biceps_mancuernas",
    "ethos_exercise_elevacion_lateral_hombro",
    "ethos_exercise_plancha_antebrazos",
    "ethos_exercise_plancha_lateral_rodillas",
    "ethos_exercise_bird_dog",
    "ethos_exercise_dead_bug",
    "ethos_exercise_wall_slides",
    "ethos_exercise_apertura_toracica_suelo",
    "ethos_exercise_elevacion_lateral_pierna_tumbado",
    "ethos_exercise_abduccion_cadera_tobillera",
    "ethos_exercise_elevacion_talones_pie",
    "ethos_exercise_goblet_squat",
    "ethos_exercise_push_up",
    "ethos_exercise_dumbbell_row",
    "ethos_exercise_plank",
    "ethos_exercise_chair_squat",
    "ethos_exercise_glute_bridge",
    "ethos_exercise_wall_slide",
)

fun avatarRes(choice: AvatarChoice): Int = when (choice) {
    AvatarChoice.MAN -> R.drawable.ethos_avatar_profile
    AvatarChoice.WOMAN -> R.drawable.ethos_avatar_profile
    AvatarChoice.NEUTRAL -> R.drawable.ethos_avatar_profile
}
