package com.nemanjapluzarev.days

import kotlin.math.abs
import kotlin.math.roundToInt

private sealed interface Rule {
    val name: String

    data class At(override val name: String, val x: Int, val y: Int) : Rule
    data class Offset(override val name: String, val dx: Int, val dy: Int, val from: String) : Rule
    data class Between(override val name: String, val a: String, val b: String) : Rule
}

object Day07 : Day<Pair<Int, Int>, Pair<Int, Int>>(7, "Lava Flows") {

    const val EMERGENCY_ITEM = "SHOVEL"
    const val BARREL_OF_QUANTUM_UNCERTAINTY = "X"

    override fun partOne(input: List<String>): Pair<Int, Int> {
        val rulesByName = input.map { it.parseInstructions() }.associateBy { it.name }
        return resolve(EMERGENCY_ITEM, rulesByName)
    }

    override fun partTwo(input: List<String>): Pair<Int, Int> {
        val rules = input.map { it.parseInstructions() }
        return solveLinear(rules = rules)
    }

    private data class Equation(
        val coeffs: Map<String, Double>,
        val x: Double = 0.0,
        val y: Double = 0.0,
    ) {
        fun normalized(pivot: String): Equation {
            val scale = coeffs.getValue(pivot)
            return Equation(coeffs.mapValues { (_, v) -> v / scale }, x / scale, y / scale)
        }

        fun eliminate(pivot: String, pivotEq: Equation): Equation {
            val factor = coeffs[pivot] ?: return this
            val merged = (coeffs.keys + pivotEq.coeffs.keys)
                .associateWith { k -> (coeffs[k] ?: 0.0) - factor * (pivotEq.coeffs[k] ?: 0.0) }
                .filterValues { abs(it) > 1e-9 }
            return Equation(merged, x - factor * pivotEq.x, y - factor * pivotEq.y)
        }
    }

    private fun Rule.toEquation(): Equation = when (this) {
        is Rule.At -> Equation(mapOf(name to 1.0), x.toDouble(), y.toDouble())
        is Rule.Offset -> Equation(
            buildMap {
                put(name, 1.0)
                merge(from, -1.0, Double::plus)
            },
            dx.toDouble(),
            dy.toDouble(),
        )
        is Rule.Between -> Equation(
            buildMap {
                put(name, 2.0)
                merge(a, -1.0, Double::plus)
                merge(b, -1.0, Double::plus)
            },
        )
    }

    private fun solveLinear(target: String = BARREL_OF_QUANTUM_UNCERTAINTY, rules: List<Rule>): Pair<Int, Int> {
        var remaining = rules.map { it.toEquation() }

        while (remaining.isNotEmpty()) {
            val eq = remaining.first()
            remaining = remaining.drop(1)
            if (eq.coeffs.isEmpty()) continue

            if (eq.coeffs.keys == setOf(target)) {
                val c = eq.coeffs.getValue(target)
                return (eq.x / c).roundToInt() to (eq.y / c).roundToInt()
            }

            val pivot = eq.coeffs.keys.filter { it != target }.maxBy { abs(eq.coeffs.getValue(it)) }
            val pivotEq = eq.normalized(pivot)
            remaining = remaining.map { it.eliminate(pivot, pivotEq) }
        }
        error("Could not solve for $target")
    }

    private fun resolve(
        name: String,
        rulesByName: Map<String, Rule>,
        memo: MutableMap<String, Pair<Int, Int>> = mutableMapOf(),
    ): Pair<Int, Int> = memo.getOrPut(name) {
        when (val rule = rulesByName.getValue(name)) {
            is Rule.At -> rule.x to rule.y
            is Rule.Offset -> {
                val (x, y) = resolve(rule.from, rulesByName, memo)
                (x + rule.dx) to (y + rule.dy)
            }

            is Rule.Between -> {
                val (ax, ay) = resolve(rule.a, rulesByName, memo)
                val (bx, by) = resolve(rule.b, rulesByName, memo)
                ((ax + bx) / 2) to ((ay + by) / 2)
            }
        }
    }

    private fun String.parseInstructions(): Rule {
        val tokens = split(" ", ",")
        return when (tokens[2]) {
            "at" -> Rule.At(tokens[0], tokens[3].toInt(), tokens[4].toInt())
            "between" -> Rule.Between(tokens[0], tokens[3], tokens[5])
            else -> Rule.Offset(tokens[0], tokens[2].toInt(), tokens[3].toInt(), tokens[5])
        }
    }

    private val example =
        """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """.trimIndent().lines()

    override val partOneExamples: List<Example<Pair<Int, Int>>> = listOf(Example(example, 10185 to 13797))
    override val partTwoExamples: List<Example<Pair<Int, Int>>> = emptyList()
}