package com.nemanjapluzarev.days

object Day02 : Day<Int, Int>(2, "Fulminating Farmland") {

    private const val COLOR_WAYPOINTS = "roygbv"

    override fun partOne(input: List<String>): Int {
        val indexes = input.first().map { COLOR_WAYPOINTS.indexOf(it) }
        val path = listOf(0) + indexes
        return path
            .zipWithNext()
            .sumOf { (from, to) -> forwardStep(from, to) }
    }

    override fun partTwo(input: List<String>): Int {
        val counts = input.first()
            .groupingBy { it }
            .eachCount()
            .toMutableMap()

        var current = 0
        var total = 0

        while (counts.values.any { it > 0 }) {
            val nextChar = counts
                .filter { (_, n) -> n > 0 }
                .maxBy { (color, _) ->
                    val to = COLOR_WAYPOINTS.indexOf(color)
                    forwardStep(current, to)
                }
                .key

            val to = COLOR_WAYPOINTS.indexOf(nextChar)
            total += forwardStep(current, to)
            current = to

            counts[nextChar] = counts.getValue(nextChar) - 1
        }

        return total
    }

    private fun forwardStep(from: Int, to: Int): Int {
        val raw = (to - from).mod(COLOR_WAYPOINTS.length)
        return if (raw == 0) COLOR_WAYPOINTS.length else raw
    }

    private val examples = listOf("obbvb")
    private val examples2 = listOf("rybryb")
    override val partOneExamples = listOf(Example(examples, 16))
    override val partTwoExamples = listOf(Example(examples2, 32))
}
