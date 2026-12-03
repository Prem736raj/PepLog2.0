package com.peplog.app.core.common

private const val POUNDS_PER_KILOGRAM = 2.20462262185

fun kilogramsFromWeight(value: Double, pounds: Boolean): Double =
    if (pounds) value / POUNDS_PER_KILOGRAM else value

fun weightFromKilograms(value: Double, pounds: Boolean): Double =
    if (pounds) value * POUNDS_PER_KILOGRAM else value
