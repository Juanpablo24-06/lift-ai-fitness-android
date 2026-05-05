package com.example.app_de_ejercicios.ui.screens.profile

import com.example.app_de_ejercicios.types.Equipment
import java.time.DayOfWeek

fun activeDaysSummary(days: List<DayOfWeek>): String {
    if (days.isEmpty()) {
        return "Sin días activos"
    }

    val orderedDays = DayOfWeek.entries.filter { it in days }
    return if (orderedDays.size <= 3) {
        orderedDays.joinToString(" · ", transform = ::dayShortLabel)
    } else {
        "${orderedDays.size} días por semana"
    }
}

fun equipmentSummary(equipment: List<Equipment>): String {
    if (equipment.isEmpty()) {
        return "Sin equipo"
    }

    if (equipment.size == 1) {
        return equipment.first().displayName
    }

    return "${equipment.first().displayName} y ${equipment.size - 1} más"
}

fun dayShortLabel(day: DayOfWeek): String {
    return when (day) {
        DayOfWeek.MONDAY -> "Lun"
        DayOfWeek.TUESDAY -> "Mar"
        DayOfWeek.WEDNESDAY -> "Mié"
        DayOfWeek.THURSDAY -> "Jue"
        DayOfWeek.FRIDAY -> "Vie"
        DayOfWeek.SATURDAY -> "Sáb"
        DayOfWeek.SUNDAY -> "Dom"
    }
}
