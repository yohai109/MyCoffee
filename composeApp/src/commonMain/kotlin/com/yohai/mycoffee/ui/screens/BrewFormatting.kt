package com.yohai.mycoffee.ui.screens

import com.yohai.mycoffee.database.BrewMethod

internal fun formatBrewDisplayWeight(grams: Double, useGrams: Boolean): String = "${formatDisplayMeasurement(grams, useGrams)}${if (useGrams) "g" else "oz"}"

fun formatBrewMethod(method: BrewMethod): String = method.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }

fun formatBrewTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return if (minutes > 0) "${minutes}m ${secs}s" else "${secs}s"
}

fun isValidBrewTime(minutes: Int, seconds: Int): Boolean = minutes >= 0 && seconds in 0..59 && minutes * 60 + seconds > 0
