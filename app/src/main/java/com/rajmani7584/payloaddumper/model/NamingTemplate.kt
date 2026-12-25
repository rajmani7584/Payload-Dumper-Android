package com.rajmani7584.payloaddumper.model

import java.time.LocalDateTime
import java.util.Locale

data class NamingResult (
    val name: String,
    val errors: List<String> = emptyList()
) {
    val isValid: Boolean
        get() = errors.isEmpty() && name.isNotBlank()
}

data class NamingContext(
    val name: String,
    val ext: String,
    val date: LocalDateTime = LocalDateTime.now(),
    val time: LocalDateTime = LocalDateTime.now(),
    val datetime: LocalDateTime = LocalDateTime.now(),
    val timestamp: Long = System.currentTimeMillis() / 1000
)

object NamingTemplate {
    private val tokenRegex = Regex("%([^%]+)%")

    private val patterns = setOf(
        "name", "ext", "fullname", "date", "time", "datetime", "year", "month", "day", "hour", "minute", "second", "timestamp"
    )

    fun validate(template: String): List<String> {
        val errors = mutableListOf<String>()

        val remaining = tokenRegex.replace(template, "")

        if ('%' in remaining) {
            errors += "Unclosed or invalid placeholder"
        }
        tokenRegex.findAll(template).forEach { match ->
            val token = match.groupValues[1]
            val parts = token.split(":", limit = 2)

            val key = parts[0]
            val argument = parts.getOrNull(1)

            if (key !in patterns) {
                errors += "Unknown variable: $key"
                return@forEach
            }
            if (argument == "") {
                errors += "Empty argument in %$token%"
                return@forEach
            }
            when (key) {
                "name", "ext" -> {
                    if (argument != null) {
                        val length = argument.toIntOrNull()
                        if (length == null || length <= 0) {
                            errors += "Invalid length modifier in %$token%"
                        }
                    }
                }
                "date", "time", "datetime" -> {
                    if (argument != null) {
                        try {
                            java.time.format.DateTimeFormatter.ofPattern(argument, Locale.ROOT)
                        } catch (e: IllegalArgumentException) {
                            errors += "Invalid date/time format in %$token%"
                        }
                    }
                }
                else -> {
                    if (argument != null) {
                        errors += "Argument not supported for $key"
                    }
                }
            }
        }
        return errors.distinct()
    }

    fun generate(template: String, context: NamingContext): NamingResult {
        val errors = validate(template)
        if (errors.isNotEmpty()) {
            return NamingResult(template, errors)
        }
        val name = tokenRegex.replace(template) { match ->
            val parts = match.groupValues[1].split(":", limit = 2)

            val key = parts[0]
            val argument = parts.getOrNull(1)

            when (key) {
                "name" -> limit(context.name, argument)
                "ext" -> limit(context.ext, argument)
                "fullname" -> if (context.ext.isNotBlank()) "${context.name}.${context.ext}" else context.name
                "date" -> argument?.let { java.time.format.DateTimeFormatter.ofPattern(it, Locale.ROOT).format(context.date) } ?: context.date.toString()
                "time" -> argument?.let { java.time.format.DateTimeFormatter.ofPattern(it, Locale.ROOT).format(context.time) } ?: context.time.toString()
                "datetime" -> argument?.let { java.time.format.DateTimeFormatter.ofPattern(it, Locale.ROOT).format(context.datetime) } ?: context.datetime.toString()
                "year" -> context.datetime.year.toString()
                "month" -> String.format(Locale.ROOT, "%02d", context.datetime.monthValue)
                "day" -> String.format(Locale.ROOT, "%02d", context.datetime.dayOfMonth)
                "hour" -> String.format(Locale.ROOT, "%02d", context.datetime.hour)
                "minute" -> String.format(Locale.ROOT, "%02d", context.datetime.minute)
                "second" -> String.format(Locale.ROOT, "%02d", context.datetime.second)
                "timestamp" -> context.timestamp.toString()
                else -> match.value
            }
        }
        return NamingResult(name.replace(Regex("[_. -]{2,}"), "_").trim('_', '.', ' ', '-'), emptyList())
    }

    fun limit(value: String, argument: String?): String {
        if (value.isEmpty()) return ""

        val length = argument?.toIntOrNull() ?: return value

        val count = value.codePointCount(0, value.length)

        val end = value.offsetByCodePoints(0, minOf(length, count))

        return value.substring(0, end)
    }
}