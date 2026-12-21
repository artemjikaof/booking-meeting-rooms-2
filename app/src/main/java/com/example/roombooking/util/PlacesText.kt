package com.example.roombooking.util

/** «1 место», «2 места», «5 мест» — число с правильным склонением. */
fun placesText(count: Int): String {
    val n = Math.abs(count)
    val word = when {
        n % 100 in 11..14 -> "мест"
        n % 10 == 1 -> "место"
        n % 10 in 2..4 -> "места"
        else -> "мест"
    }
    return "$count $word"
}
