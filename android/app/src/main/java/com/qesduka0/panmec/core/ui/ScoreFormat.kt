package com.qesduka0.panmec.core.ui

fun formatScore(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    var counter = 0
    for (position in digits.length - 1 downTo 0) {
        builder.append(digits[position])
        counter++
        if (counter % 3 == 0 && position > 0) builder.append(',')
    }
    return builder.reverse().toString()
}
