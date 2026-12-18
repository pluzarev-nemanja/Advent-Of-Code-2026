package com.nemanjapluzarev.days

import java.util.PriorityQueue

object Day12 : Day<Long, Long>(12, "Unfathomable Workshop") {

    private const val EXPANSIONS = 8
    /** One lift per expansion, plus the final mundane deployment. */
    private const val LIFTS = EXPANSIONS + 1

    private enum class Door(val dr: Int, val dc: Int) {
        N(-1, 0), E(0, 1), S(1, 0), W(0, -1);

        val opposite: Door get() = entries[(ordinal + 2) % 4]

        fun positionIn(n: Int): Pos {
            val mid = n / 2
            return when (this) {
                N -> Pos(0, mid)
                E -> Pos(mid, n - 1)
                S -> Pos(n - 1, mid)
                W -> Pos(mid, 0)
            }
        }
    }

    private data class Pos(val r: Int, val c: Int) {
        operator fun plus(o: Pos) = Pos(r + o.r, c + o.c)
        fun step(door: Door) = Pos(r + door.dr, c + door.dc)
    }

    private data class Room(
        val name: Char,
        val template: List<String>,
        val floor: List<String>,
    ) {
        val size: Int get() = floor.size
    }

    /**
     * Shortest paths between the four middle doors.
     * Indexed as `from.ordinal * 4 + to.ordinal`; `-1` means unreachable.
     */
    @JvmInline
    private value class DoorTable(private val dist: LongArray) {
        fun distance(from: Door, to: Door): Long? {
            if (from == to) return 0L
            val d = dist[from.ordinal * 4 + to.ordinal]
            return d.takeIf { it >= 0 }
        }

        fun edgesFrom(from: Door): Sequence<Pair<Door, Long>> =
            Door.entries.asSequence().mapNotNull { to ->
                distance(from, to)?.takeIf { to != from }?.let { to to it }
            }

        companion object {
            fun of(distances: Map<Pair<Door, Door>, Long>): DoorTable {
                val dist = LongArray(16) { -1L }
                for ((pair, cost) in distances) {
                    dist[pair.first.ordinal * 4 + pair.second.ordinal] = cost
                }
                return DoorTable(dist)
            }

            fun fromFloor(floor: List<String>): DoorTable {
                val n = floor.size
                val doors = Door.entries.associateWith { it.positionIn(n) }
                require(doors.values.all { (r, c) -> floor[r][c] == '.' })

                val distances = buildMap {
                    for ((fromDoor, fromPos) in doors) {
                        val reach = floor.bfs(fromPos, goals = doors.values - fromPos)
                        for ((toDoor, toPos) in doors) {
                            if (fromDoor != toDoor) {
                                reach[toPos]?.let { put(fromDoor to toDoor, it) }
                            }
                        }
                    }
                }
                return of(distances)
            }
        }
    }

    override fun partOne(input: List<String>): Long {
        val rooms = input.parseRooms()
        val tables = (1..LIFTS).fold(rooms.mundaneTables()) { current, _ ->
            rooms.mapValues { (_, room) -> room.lift(current) }
        }
        return tables.getValue('T').distance(Door.W, Door.E)
            ?: error("No west→east path through room T")
    }

    override fun partTwo(input: List<String>): Long {
        TODO("Day 12 part 2 is the all-stars epilogue, not a puzzle")
    }

    private fun Map<Char, Room>.mundaneTables(): Map<Char, DoorTable> =
        mapValues { (_, room) -> DoorTable.fromFloor(room.floor) }

    private fun Room.lift(childTables: Map<Char, DoorTable>): DoorTable {
        val n = size
        val nodeCount = n * n * 4
        fun nodeId(r: Int, c: Int, door: Door) = (r * n + c) * 4 + door.ordinal

        // Build the adjacency list once; all four Dijkstra runs reuse it.
        val adj = Array(nodeCount) { emptyList<Pair<Int, Long>>() }
        for (r in 0 until n) {
            for (c in 0 until n) {
                val table = childTables.getValue(template[r][c])
                for (door in Door.entries) {
                    val from = nodeId(r, c, door)
                    val edges = buildList {
                        for ((to, cost) in table.edgesFrom(door)) {
                            add(nodeId(r, c, to) to cost)
                        }
                        val nr = r + door.dr
                        val nc = c + door.dc
                        if (nr in 0 until n && nc in 0 until n) {
                            add(nodeId(nr, nc, door.opposite) to 1L)
                        }
                    }
                    adj[from] = edges
                }
            }
        }

        val distances = buildMap {
            for (start in Door.entries) {
                val (sr, sc) = start.positionIn(n)
                val reach = dijkstra(nodeId(sr, sc, start), adj)
                for (end in Door.entries) {
                    if (start == end) continue
                    val (er, ec) = end.positionIn(n)
                    reach[nodeId(er, ec, end)]?.let { put(start to end, it) }
                }
            }
        }
        return DoorTable.of(distances)
    }

    private fun dijkstra(start: Int, adj: Array<List<Pair<Int, Long>>>): Map<Int, Long> {
        val best = mutableMapOf(start to 0L)
        val queue = PriorityQueue(compareBy<Pair<Long, Int>> { it.first })
        queue += 0L to start
        while (queue.isNotEmpty()) {
            val (cost, node) = queue.poll()
            if (cost > best.getValue(node)) continue
            for ((next, step) in adj[node]) {
                val total = cost + step
                if (total < best.getOrDefault(next, Long.MAX_VALUE)) {
                    best[next] = total
                    queue += total to next
                }
            }
        }
        return best
    }

    /** BFS that can stop early once every [goals] cell is reached. */
    private fun List<String>.bfs(start: Pos, goals: Collection<Pos>): Map<Pos, Long> {
        val remaining = goals.toMutableSet()
        val dist = mutableMapOf(start to 0L)
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty() && remaining.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (cur in remaining) remaining -= cur
            val base = dist.getValue(cur)
            for (door in Door.entries) {
                val next = cur.step(door)
                if (next in dist) continue
                if (next.r !in indices || next.c !in this[next.r].indices) continue
                if (this[next.r][next.c] != '.') continue
                dist[next] = base + 1
                queue += next
            }
        }
        return dist
    }

    private fun List<String>.parseRooms(): Map<Char, Room> =
        joinToString("\n")
            .trim()
            .split(Regex("""\n(?=Room ")"""))
            .associate { block ->
                val lines = block.trim().lines()
                val name = lines.first().substringAfter('"').substringBefore('"').single()
                val body = lines.drop(2)
                val splitAt = body.indexOfFirst { it.isBlank() }
                require(splitAt > 0) { "Room $name missing template/floor split" }
                val template = body.take(splitAt)
                val floor = body.drop(splitAt + 1).filter { it.isNotBlank() }
                require(template.size == floor.size && template.all { it.length == template.size }) {
                    "Room $name is not square"
                }
                name to Room(name, template, floor)
            }

    private val example = """
        Room "T":

        92tt9
        2929t
        TTt2T
        ttt29
        99t9t

        ##.##
        ##..#
        ..#..
        #...#
        ##.##


        Room "t":

        t9tt9
        9t2tt
        t9t9t
        tt22t
        9tt29

        ##.##
        ##..#
        ..#..
        #..##
        ##.##


        Room "9":

        92229
        ttt9t
        t2ttt
        t9t29
        9tt9t

        ##.##
        ###.#
        ..#..
        #.###
        ##.##


        Room "2":

        92299
        222t2
        222t2
        9t222
        29229

        ##.##
        #..##
        ..#..
        ##..#
        ##.##
    """.trimIndent().lines()

    override val partOneExamples: List<Example<Long>> = listOf(Example(example, 19_472_200L))
    override val partTwoExamples: List<Example<Long>> = emptyList()
}
