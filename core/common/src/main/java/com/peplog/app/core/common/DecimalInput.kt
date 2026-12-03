package com.peplog.app.core.common

/** Parses a single plain decimal with either keyboard separator; grouping is not supported. */
fun String.toUserDecimalOrNull(): Double? {
    val value = trim()
    if (!PLAIN_DECIMAL.matches(value)) return null
    return value.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
}

private val PLAIN_DECIMAL = Regex("[+-]?(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)")
