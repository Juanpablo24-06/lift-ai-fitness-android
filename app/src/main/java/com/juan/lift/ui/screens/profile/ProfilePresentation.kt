package com.juan.lift.ui.screens.profile

import com.juan.lift.types.Equipment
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

fun profileEquipmentSummary(equipment: Set<String>): String {
    val ordered = equipment.filter { it.isNotBlank() }.sorted()
    return when {
        ordered.isEmpty() -> "Sin equipo seleccionado"
        ordered.size == 1 -> ordered.first()
        else -> "${ordered.first()} y ${ordered.size - 1} más"
    }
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
