package com.nemanjapluzarev.days

import kotlin.math.abs
import kotlin.math.sqrt

object Day06 : Day<Int, String>(6, "Obscured Airfield") {

    private data class Pos(val x: Int, val y: Int) {
        operator fun plus(o: Pos) = Pos(x + o.x, y + o.y)
        operator fun minus(o: Pos) = Pos(x - o.x, y - o.y)
        fun manhattan(o: Pos) = abs(x - o.x) + abs(y - o.y)
    }

    private val dirs = listOf(Pos(1, 0), Pos(-1, 0), Pos(0, 1), Pos(0, -1))

    override fun partOne(input: List<String>): Int {
        val adj = parse(input)
        val n = gridSize(adj)
        val cornerDist = adj.filterValues { it.size == 2 }.keys.map { bfs(adj, it) }
        return adj.keys.single { id -> cornerDist.all { it.getValue(id) == n - 1 } }
    }

    override fun partTwo(input: List<String>): String {
        val adj = parse(input)
        val target = if (2026 in adj) 2026 else 7
        val anchors = if (2026 in adj) REAL_ANCHORS else EXAMPLE_ANCHORS
        val embedded = embed(adj)
        val n = gridSize(adj)

        orientations(n).forEach { orient ->
            val grid = embedded.mapValues { (_, p) -> orient(p) }
            toWorld(grid, anchors)?.let { transform ->
                val p = transform(grid.getValue(target))
                return "${p.x},${p.y}"
            }
        }
        error("No orientation matches the anchors")
    }

    private fun parse(input: List<String>): Map<Int, Set<Int>> = buildMap<Int, MutableSet<Int>> {
        for (line in input) {
            val (id, rest) = line.split("-", limit = 2).let { it[0].toInt() to it[1] }
            for (other in rest.split(",").map(String::toInt)) {
                getOrPut(id) { mutableSetOf() }.add(other)
                getOrPut(other) { mutableSetOf() }.add(id)
            }
        }
    }

    private fun gridSize(adj: Map<Int, *>) = sqrt(adj.size.toDouble()).toInt()

    private fun bfs(adj: Map<Int, Set<Int>>, start: Int): Map<Int, Int> {
        val dist = mutableMapOf(start to 0)
        val q = ArrayDeque(listOf(start))
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            for (next in adj.getValue(cur)) {
                if (next in dist) continue
                dist[next] = dist.getValue(cur) + 1
                q.add(next)
            }
        }
        return dist
    }

    private fun embed(adj: Map<Int, Set<Int>>): Map<Int, Pos> {
        val n = gridSize(adj)
        val origin = adj.entries.first { it.value.size == 2 }.key
        val (a, b) = adj.getValue(origin).toList()
        return tryEmbed(adj, n, origin, a, b) ?: tryEmbed(adj, n, origin, b, a)
            ?: error("Cannot embed grid")
    }

    private fun tryEmbed(
        adj: Map<Int, Set<Int>>,
        n: Int,
        origin: Int,
        right: Int,
        down: Int,
    ): Map<Int, Pos>? {
        val pos = mutableMapOf(
            origin to Pos(0, 0),
            right to Pos(1, 0),
            down to Pos(0, 1),
        )
        val occupied = pos.values.toMutableSet()
        val q = ArrayDeque(pos.keys)

        while (q.isNotEmpty()) {
            val u = q.removeFirst()
            val up = pos.getValue(u)
            for (v in adj.getValue(u)) {
                if (v in pos) continue
                val placedNbs = adj.getValue(v).mapNotNull { pos[it] }
                val candidates = dirs.map { up + it }
                    .filter { it.x in 0 until n && it.y in 0 until n && it !in occupied }
                    .filter { c -> placedNbs.all { it.manhattan(c) == 1 } }
                if (candidates.size != 1) continue
                val c = candidates.single()
                pos[v] = c
                occupied += c
                q.add(v)
            }
        }
        return pos.takeIf { it.size == n * n }
    }

    private fun orientations(n: Int): List<(Pos) -> Pos> {
        val m = n - 1
        fun rot90(p: Pos) = Pos(p.y, m - p.x)
        fun rotated(p: Pos, times: Int): Pos {
            var r = p
            repeat(times) { r = rot90(r) }
            return r
        }
        return buildList {
            for (reflect in listOf(false, true)) {
                for (k in 0..3) {
                    add { p ->
                        val base = if (reflect) Pos(p.y, p.x) else p
                        rotated(base, k)
                    }
                }
            }
        }
    }

    private fun toWorld(
        grid: Map<Int, Pos>,
        anchors: List<Pair<Int, Pos>>,
    ): ((Pos) -> Pos)? {
        val g1 = grid.getValue(anchors[0].first)
        val g2 = grid.getValue(anchors[1].first)
        val w1 = anchors[0].second
        val w2 = anchors[1].second
        val dg = g2 - g1
        val dw = w2 - w1
        val denom = dg.x * dg.x + dg.y * dg.y
        if (denom == 0) return null

        val bx = (dw.x * dg.x + dw.y * dg.y)
        val by = (dw.y * dg.x - dw.x * dg.y)
        if (bx % denom != 0 || by % denom != 0) return null
        val cx = bx / denom
        val cy = by / denom

        val ax = w1.x - (cx * g1.x - cy * g1.y)
        val ay = w1.y - (cy * g1.x + cx * g1.y)
        val apply = { g: Pos -> Pos(ax + cx * g.x - cy * g.y, ay + cy * g.x + cx * g.y) }

        return apply.takeIf { anchors.all { (id, w) -> apply(grid.getValue(id)) == w } }
    }

    private val EXAMPLE_ANCHORS = listOf(1 to Pos(11, 20), 2 to Pos(10, 22), 3 to Pos(12, 20))
    private val REAL_ANCHORS = listOf(1 to Pos(47, 30), 2 to Pos(29, 59), 3 to Pos(56, 35))

    private val example = listOf(
        "7-8", "6-9,8", "1-4,6", "5-7,6,2", "9-2,4", "3-1", "8-3",
    )
    override val partOneExamples = listOf(Example(example, 6))
    override val partTwoExamples = listOf(Example(example, "12,22"))
}
