package com.nemanjapluzarev.days

object Day09 : Day<Long, Long>(9, "Peaceful Parlor") {

    // U R D L
    private val delta = listOf(-1 to 0, 0 to 1, 1 to 0, 0 to -1)
    private fun opp(d: Int) = d xor 2

    private val cost = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)
    private val link = mapOf(
        '|' to setOf(0, 2), '-' to setOf(1, 3),
        'F' to setOf(1, 2), '7' to setOf(2, 3),
        'L' to setOf(0, 1), 'J' to setOf(0, 3),
    )
    private val shapes = cost.keys

    override fun partOne(input: List<String>) = solve(input, cutLoops = false)
    override fun partTwo(input: List<String>) = solve(input, cutLoops = true)

    private fun solve(grid: List<String>, cutLoops: Boolean): Long {
        val opts = grid.map { row ->
            row.map {
                when (it) {
                    '#' -> mutableSetOf()
                    '.' -> shapes.toMutableSet()
                    else -> mutableSetOf(it)
                }
            }.toMutableList()
        }

        fun on(r: Int, c: Int) = r in grid.indices && c in grid[0].indices && grid[r][c] != '#'
        fun go(r: Int, c: Int, d: Int) = delta[d].let { (dr, dc) -> r + dr to c + dc }
            .takeIf { (nr, nc) -> on(nr, nc) }
        fun joins(ch: Char, d: Int) = d in (link[ch] ?: emptySet())

        fun nbr(r: Int, c: Int, d: Int): Set<Char> =
            go(r, c, d)?.let { (nr, nc) -> opts[nr][nc] } ?: emptySet()

        fun local(ch: Char, r: Int, c: Int) = (0..3).all { d ->
            val n = nbr(r, c, d)
            val can = n.any { joins(it, opp(d)) }
            val must = n.isNotEmpty() && n.all { joins(it, opp(d)) }
            if (joins(ch, d)) can else !must
        }

        fun far(r: Int, c: Int, back: Int): Pair<Int, Int> {
            var (cr, cc, from) = Triple(r, c, back)
            while (true) {
                val out = (0..3).first { it != from && joins(opts[cr][cc].single(), it) }
                val (nr, nc) = go(cr, cc, out)!!
                cr = nr; cc = nc; from = opp(out)
                if (opts[cr][cc].size != 1) return cr to cc
            }
        }

        fun early(r: Int, c: Int): Set<Int> {
            val ends = (0..3).mapNotNull { d ->
                val (nr, nc) = go(r, c, d) ?: return@mapNotNull null
                val ch = opts[nr][nc].singleOrNull() ?: return@mapNotNull null
                if (!joins(ch, opp(d))) null else far(nr, nc, opp(d))
            }
            return (0..3).filter { go(r, c, it) in ends }.toSet()
        }

        do {
            var changed = false
            for (r in grid.indices) for (c in grid[r].indices) {
                if (grid[r][c] == '#') continue
                var next = opts[r][c].filter { local(it, r, c) }
                if (cutLoops && next.size > 1) {
                    val ban = early(r, c)
                    next = next.filter { ch -> ban.none { joins(ch, it) } }
                }
                if (next.toSet() != opts[r][c]) {
                    opts[r][c] = next.toMutableSet()
                    changed = true
                }
            }
        } while (changed)

        return opts.withIndex().sumOf { (r, row) ->
            row.withIndex().sumOf { (c, s) ->
                s.singleOrNull()?.let { cost.getValue(it) * (1L + r + 1000L * c) } ?: 0L
            }
        }
    }

    private val ex1 = """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
    """.trimIndent().lines()

    private val ex2 = """
        F-7
        |#|
        L-J
    """.trimIndent().lines()

    private val ex3 = """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
    """.trimIndent().lines()

    override val partOneExamples = listOf(
        Example(ex1, 290521L),
        Example(ex2, 50104L),
        Example(ex3, 1853455L),
    )
    override val partTwoExamples = listOf(
        Example(ex1, 662985L),
        Example(ex3, 2663193L),
    )
}
