package com.nemanjapluzarev.days

object Day11 : Day<Long, Long>(11, "Sprawling Warehouse") {

    private const val ITEM_NUMBER = 2026L

    private sealed interface Update {
        data class Add(val delta: Long) : Update
        data class Reflect(val pivot: Long) : Update

        operator fun invoke(acc: Long): Long = when (this) {
            is Add -> acc + delta
            is Reflect -> pivot - acc
        }

        fun inverse(range: LongRange): LongRange = when (this) {
            is Add -> (range.first - delta)..(range.last - delta)
            is Reflect -> (pivot - range.last)..(pivot - range.first)
        }
    }

    private sealed interface Guard {
        data class LessThan(val bound: Long) : Guard
        data class GreaterThan(val bound: Long) : Guard

        fun holds(acc: Long): Boolean = when (this) {
            is LessThan -> acc < bound
            is GreaterThan -> acc > bound
        }

        val whenTrue: LongRange
            get() = when (this) {
                is LessThan -> Long.MIN_VALUE..<bound
                is GreaterThan -> (bound + 1)..Long.MAX_VALUE
            }

        val whenFalse: LongRange
            get() = when (this) {
                is LessThan -> bound..Long.MAX_VALUE
                is GreaterThan -> Long.MIN_VALUE..bound
            }
    }

    private data class Instruction(val update: Update, val guard: Guard? = null) {
        fun apply(acc: Long): Long =
            if (guard == null || guard.holds(acc)) update(acc) else acc

        /** Possible accumulator values before this instruction, given values after it. */
        fun preimages(after: LongRange): List<LongRange> = when (guard) {
            null -> listOf(update.inverse(after))
            else -> listOfNotNull(
                after.intersect(guard.whenFalse),
                update.inverse(after).intersect(guard.whenTrue),
            )
        }
    }

    private val INSTRUCTION = Regex(
        """^acc = (?:acc \+ (-?\d+)|(-?\d+) - acc)(?: if acc ([<>]) (-?\d+))?$"""
    )

    override fun partOne(input: List<String>): Long =
        input.toProgram().fold(ITEM_NUMBER) { acc, instruction -> instruction.apply(acc) }

    override fun partTwo(input: List<String>): Long =
        input.toProgram()
            .asReversed()
            .fold(listOf(ITEM_NUMBER..ITEM_NUMBER)) { ranges, instruction ->
                ranges.flatMap { instruction.preimages(it) }.merged()
            }
            .sumOf { it.size() }

    private fun List<String>.toProgram(): List<Instruction> = map { it.parseInstruction() }

    private fun String.parseInstruction(): Instruction {
        val match = INSTRUCTION.matchEntire(this)
            ?: error("Unrecognized instruction: $this")
        val (addX, reflectX, cmp, bound) = match.destructured

        val update = when {
            addX.isNotEmpty() -> Update.Add(addX.toLong())
            reflectX.isNotEmpty() -> Update.Reflect(reflectX.toLong())
            else -> error("No update in: $this")
        }
        val guard = when (cmp) {
            "<" -> Guard.LessThan(bound.toLong())
            ">" -> Guard.GreaterThan(bound.toLong())
            else -> null
        }
        return Instruction(update, guard)
    }

    private fun LongRange.intersect(other: LongRange): LongRange? {
        val start = maxOf(first, other.first)
        val end = minOf(last, other.last)
        return if (start <= end) start..end else null
    }

    private fun LongRange.size(): Long = last - first + 1

    private fun List<LongRange>.merged(): List<LongRange> {
        if (isEmpty()) return emptyList()
        return sortedBy { it.first }.fold(mutableListOf()) { acc, range ->
            val previous = acc.lastOrNull()
            if (previous != null && range.first <= previous.last + 1) {
                acc[acc.lastIndex] = previous.first..maxOf(previous.last, range.last)
            } else {
                acc += range
            }
            acc
        }
    }

    private val example = """
        acc = acc + 48 if acc < 460
        acc = 1538 - acc
        acc = 2109 - acc if acc > 1055
        acc = acc + 513
        acc = acc + -8 if acc > 1554
        acc = 3937 - acc
        acc = 4773 - acc if acc > 2385
        acc = acc + 1 if acc > 2380
        acc = 4765 - acc if acc < 2382
        acc = acc + -1 if acc < 2384
        acc = 4769 - acc if acc < 2385
        acc = acc + -359
    """.trimIndent().lines()

    override val partOneExamples: List<Example<Long>> = listOf(Example(example, 3545L))
    override val partTwoExamples: List<Example<Long>> = listOf(Example(example, 40L))
}
