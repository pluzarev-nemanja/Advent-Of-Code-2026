package com.nemanjapluzarev.days

object Day05 : Day<Long, Long>(5, "Rhythmic Factory") {

    override fun partOne(input: List<String>): Long {
        val buttons = input.first().split(" ").map { it.parseButton() }
        val reachable = mutableSetOf(0L)

        repeat(3) {
            val snapshot = reachable.toSet()
            for (value in snapshot) {
                for (function in buttons) {
                    reachable += function(value)
                }
            }
        }

        return reachable.sum()
    }

    override fun partTwo(input: List<String>): Long {
        val buttons = input.first().split(" ").map { it.parseButton() }
        val reachable = mutableSetOf(0L)
        var changed = true

        while (changed) {
            changed = false
            val snapshot = reachable.toSet()
            for (value in snapshot) {
                for (function in buttons) {
                    val next = safe(value, function)
                    if (reachable.add(next)) changed = true
                }
            }
        }

        return reachable.sum()
    }

    private fun safe(value: Long, function: (Long) -> Long): Long {
        val newValue = function(value)
        return if (newValue in 0..9999) newValue else value
    }

    private fun String.parseButton(): (Long) -> Long {
        val body = removeSurrounding("[", "]")
        return when {
            body == "oct" -> { n -> n.toString(radix = 8).toLong() }

            body == "bksp" -> { n -> if (n < 10L) 0L else n / 10L }

            body.startsWith("*") -> { n ->
                n * body.drop(1).toLong()
            }

            body.startsWith("/") -> { n ->
                n / body.drop(1).toLong()
            }

            "->" in body -> { n ->
                val parts = body.split("->")
                n.toString().replace(parts[0], parts[1]).toLong()
            }

            else -> { n ->
                if (n == 0L) body.toLong()
                else (n.toString() + body).toLong()
            }
        }
    }

    private val example = listOf("[9] [*9] [/2] [1->9] [oct] [bksp]")
    override val partOneExamples: List<Example<Long>> = listOf(Example(example, 4268))
    override val partTwoExamples: List<Example<Long>> = listOf(Example(example, 35332647))
}