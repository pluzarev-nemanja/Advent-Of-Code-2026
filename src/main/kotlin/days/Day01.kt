package com.nemanjapluzarev.days

object Day01 : Day<Int, Int>(1, "Dusty Shed") {

    override fun partOne(input: List<String>): Int =
        input.groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key.toInt() }
            .fold(1) { acc, n -> acc * n }

    override fun partTwo(input: List<String>): Int =
        input.groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .takeLast(3)
            .map { it.key.toInt() }
            .fold(1) { acc, n -> acc * n }


    private val examples = listOf(
        "57",
        "57",
        "55",
        "57",
        "76",
        "78",
        "57",
        "45",
        "43",
        "78",
        "43",
        "76",
        "43",
        "78",
        "57",
        "45",
        "57",
        "76",
        "43",
        "43",
        "76",
    )
    override val partOneExamples = listOf(Example(examples, 186276))
    override val partTwoExamples = listOf(Example(examples, 193050))
}