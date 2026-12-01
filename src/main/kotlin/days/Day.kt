package com.nemanjapluzarev.days

import com.nemanjapluzarev.input.InputReader

/**
 * One Advent of Code puzzle day.
 *
 * [partOne]/[partTwo] run against the real puzzle input.
 * The overloads that take [input] are what each day implements,
 * and are also used for example-driven tests.
 */
abstract class Day<Part1, Part2>(
    val number: Int,
    val title: String,
) {
    private val input by lazy { InputReader.readAsList(number) }

    /** Solve part 1 with this day's puzzle input. */
    fun partOne(): Part1 = partOne(input)
    /** Solve part 2 with this day's puzzle input. */
    fun partTwo(): Part2 = partTwo(input)

    /** Solve part 1 for the given input lines (puzzle or example). */
    abstract fun partOne(input: List<String>): Part1
    /** Solve part 2 for the given input lines (puzzle or example). */
    abstract fun partTwo(input: List<String>): Part2

    abstract val partOneExamples: List<Example<Part1>>
    abstract val partTwoExamples: List<Example<Part2>>
}

data class Example<R>(val input: List<String>, val expected: R)