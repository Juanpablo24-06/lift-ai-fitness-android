package com.juan.lift.data

fun countLabel(count: Int, singular: String, plural: String): String =
    "$count ${if (count == 1) singular else plural}"

/** The summary card and its shared detail must render exactly the same date string. */
fun progressCardDate(value: String): String {
    val date = runCatching { java.time.LocalDate.parse(value) }.getOrNull() ?: return value
    return date.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.forLanguageTag("es-ES")))
        .replaceFirstChar { it.uppercase() }
}
