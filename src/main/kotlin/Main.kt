package com.nemanjapluzarev

import com.nemanjapluzarev.days.Day
import com.nemanjapluzarev.days.Day01
import com.nemanjapluzarev.days.Day02
import com.nemanjapluzarev.days.Day03
import com.nemanjapluzarev.days.Day04

private val days: List<Day<*, *>> = listOf(
    Day01,
    Day02,
    Day03,
    Day04,
)

fun main(args: Array<String>) {
    if (args.isNotEmpty()) {
        val number = args.first().toInt()
        val day = days.find { it.number == number }
            ?: error("Day $number not found")
        printDay(day)
    } else {
        days.forEach(::printDay)
    }
}
private fun printDay(day: Day<*, *>) {
    val header = "=== Day ${day.number.toString().padStart(2, '0')}: ${day.title} ==="
    println(header)
    println("|> Part 1: ${day.partOne()}")
    println("|> Part 2: ${day.partTwo()}")
    println("=".repeat(header.length))
    println()
}