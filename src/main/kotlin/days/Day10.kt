package com.nemanjapluzarev.days

import java.util.PriorityQueue

object Day10 : Day<Long, Long>(10, "Icy Expanse") {

    private data class Pos(val r: Int, val c: Int) {
        operator fun plus(o: Pos) = Pos(r + o.r, c + o.c)
    }

    private val dirs = listOf(
        Pos(-1, 0), Pos(1, 0), Pos(0, -1), Pos(0, 1),
    )

    override fun partOne(input: List<String>): Long =
        input.regions()
            .map { regionInstructions(it) }
            .fold(1L, Long::times)

    override fun partTwo(input: List<String>): Long =
        input.regions()
            .map { broadcastInstructions(it).toLong() }
            .fold(1L, Long::times)

    /** Split blank-line-separated regions into grids. */
    private fun List<String>.regions(): List<List<String>> =
        joinToString("\n")
            .trim()
            .split("\n\n")
            .map { it.lines() }

    /** Sum of shortest @ → S paths in one region. */
    private fun regionInstructions(grid: List<String>): Long =
        grid.positionsOf('@')
            .sumOf { start -> shortestToShelter(grid, start).toLong() }


    private fun broadcastInstructions(grid: List<String>): Int {
        val height = grid.size
        val width = grid.first().length

        fun inBounds(p: Pos) = p.r in 0 until height && p.c in 0 until width
        fun cell(p: Pos) = grid[p.r][p.c]
        fun isOpen(p: Pos) = inBounds(p) && cell(p) != '#'

        fun move(pos: Pos, dir: Pos): Pos {
            val next = pos + dir
            return if (isOpen(next)) next else pos
        }

        val bots = grid.positionsOf('@')
        val shelters = bots.map { bot -> shelterFor(grid, bot) }
        val distanceMaps = shelters.map { shelter -> distancesFrom(grid, shelter) }

        fun heuristic(state: List<Pos>): Int =
            state.indices.maxOf { i -> distanceMaps[i].getValue(state[i]) }

        if (bots == shelters) return 0

        data class Node(val f: Int, val g: Int, val state: List<Pos>)

        val bestG = mutableMapOf(bots to 0)
        val heap = PriorityQueue(compareBy<Node> { it.f }.thenBy { it.g })
        heap += Node(heuristic(bots), 0, bots)

        while (heap.isNotEmpty()) {
            val (f, g, state) = heap.poll()
            if (g != bestG[state]) continue
            if (state == shelters) return g

            for (dir in dirs) {
                val next = state.map { move(it, dir) }
                val ng = g + 1
                if (ng >= (bestG[next] ?: Int.MAX_VALUE)) continue
                bestG[next] = ng
                heap += Node(ng + heuristic(next), ng, next)
            }
        }
        error("No broadcast sequence for region")
    }

    /** BFS distances from [origin] to every reachable open cell. */
    private fun distancesFrom(grid: List<String>, origin: Pos): Map<Pos, Int> {
        val height = grid.size
        val width = grid.first().length
        fun inBounds(p: Pos) = p.r in 0 until height && p.c in 0 until width
        fun cell(p: Pos) = grid[p.r][p.c]

        val dist = mutableMapOf(origin to 0)
        val queue = ArrayDeque(listOf(origin))
        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            for (dir in dirs) {
                val next = pos + dir
                if (inBounds(next) && cell(next) != '#' && next !in dist) {
                    dist[next] = dist.getValue(pos) + 1
                    queue += next
                }
            }
        }
        return dist
    }

    /** Unique shelter in the connected component of [start]. */
    private fun shelterFor(grid: List<String>, start: Pos): Pos {
        val height = grid.size
        val width = grid.first().length
        fun inBounds(p: Pos) = p.r in 0 until height && p.c in 0 until width
        fun cell(p: Pos) = grid[p.r][p.c]

        val visited = mutableSetOf(start)
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            if (cell(pos) == 'S') return pos
            for (dir in dirs) {
                val next = pos + dir
                if (inBounds(next) && cell(next) != '#' && visited.add(next)) {
                    queue += next
                }
            }
        }
        error("No shelter reachable from $start")
    }

    private fun List<String>.positionsOf(char: Char): List<Pos> =
        flatMapIndexed { r, row ->
            row.mapIndexedNotNull { c, ch ->
                if (ch == char) Pos(r, c) else null
            }
        }

    /** BFS: first time we reach any 'S' is the minimum move count. */
    private fun shortestToShelter(grid: List<String>, start: Pos): Int {
        val height = grid.size
        val width = grid.first().length

        fun inBounds(p: Pos) = p.r in 0 until height && p.c in 0 until width
        fun cell(p: Pos) = grid[p.r][p.c]
        fun neighbors(p: Pos) = dirs.map { p + it }
            .filter { inBounds(it) && cell(it) != '#' }

        val visited = mutableSetOf(start)
        val queue = ArrayDeque(listOf(start to 0))

        while (queue.isNotEmpty()) {
            val (pos, dist) = queue.removeFirst()
            if (cell(pos) == 'S') return dist

            neighbors(pos)
                .filter { it !in visited }
                .forEach { next ->
                    visited += next
                    queue += next to dist + 1
                }
        }
        error("No shelter reachable from $start")
    }

    private val example = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################

        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################

        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
    """.trimIndent().lines()

    override val partOneExamples: List<Example<Long>> = listOf(Example(example, 48384))
    override val partTwoExamples: List<Example<Long>> = listOf(Example(example, 11424))
}
