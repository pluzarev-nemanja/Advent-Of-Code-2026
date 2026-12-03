package com.nemanjapluzarev.days

object Day03 : Day<Int, Int>(3, "Foggy Forest") {

    override fun partOne(input: List<String>): Int {
        val hashes = extractTreePairs(input)
        return countAxisAlignedSquares(hashes)
    }

    override fun partTwo(input: List<String>): Int {
        val hashes = extractTreePairs(input)
        return countRotatedSquares(hashes)
    }

    private fun extractTreePairs(input: List<String>): Set<Pair<Int, Int>> = buildSet {
        for (y in input.indices) {
            for (x in input[y].indices) {
                if (input[y][x] == '#') add(x to y)
            }
        }
    }

    private fun countAxisAlignedSquares(hashes: Set<Pair<Int, Int>>): Int =
        hashes.sumOf { (x1, y1) ->
            hashes.count { (x2, y2) ->
                x1 < x2 &&
                    y1 < y2 &&
                    (x2 - x1) == (y2 - y1) &&
                    (x2 to y1) in hashes &&
                    (x1 to y2) in hashes
            }
        }

    private fun countRotatedSquares(hashes: Set<Pair<Int, Int>>): Int {
        val squares = mutableSetOf<Set<Pair<Int, Int>>>()
        val points = hashes.toList()

        for (i in points.indices) {
            for (j in i + 1 until points.size) {
                val a = points[i]
                val b = points[j]
                val dx = b.first - a.first
                val dy = b.second - a.second

                // 90° rotations of (dx, dy)
                val perps = listOf(-dy to dx, dy to -dx)

                for ((px, py) in perps) {
                    val c = (a.first + px) to (a.second + py)
                    val d = (b.first + px) to (b.second + py)
                    if (c in hashes && d in hashes) {
                        squares += setOf(a, b, c, d)
                    }
                }
            }
        }

        return squares.size
    }

    private val example = listOf(
        "#...#..",
        ".......",
        "..#...#",
        ".......",
        "#...#..",
        ".......",
        "..#...#",
    )
    private val example2 = listOf(
        "#..#..#",
        ".......",
        ".......",
        "#..#..#",
        ".......",
        ".......",
        "#..#..#",
    )
    override val partOneExamples: List<Example<Int>> = listOf(Example(example, 2))
    override val partTwoExamples: List<Example<Int>> = listOf(Example(example2, 6))
}