object Day6Solution : Solution<Int>("input/day6") {

    val connections by lazy {
        mutableMapOf<Int, MutableSet<Int>>().also { connection ->
            readLines().map {
                it.split('-').let { (from, to) ->
                    (listOf(from) + to.split(',')).map(String::toInt)
                }
            }.forEach {
                val from = it.first()
                val to = it.drop(1)

                to.forEach { element ->
                    connection.getOrPut(from) { mutableSetOf() }.add(element)
                    connection.getOrPut(element) { mutableSetOf() }.add(from)
                }
            }
        }.toList()
    }

    private val groups = connections.groupBy { it.second.size }
    private val corners = groups[2]!!
    private val edges = groups[3]!!
    private val centers = groups[4]!!
    val size = (edges.size / 4) + 2

    private val grid = MutableList(size) { MutableList(size) { 0 } }.also {
        fillGridEdges(it, edges, corners, centers)
    }

    private fun fillGridEdges(
        grid: MutableList<MutableList<Int>>,
        edges: List<Pair<Int, Set<Int>>>,
        corners: List<Pair<Int, Set<Int>>>,
        centers: List<Pair<Int, Set<Int>>>
    ) {
        val edges = edges.toMutableList()
        val corners = corners.toMutableList()
        val centers = centers.toMutableList()
        val size = grid.size

        fun fillCorner(i: Int, j: Int, itemPool: MutableList<Pair<Int, Set<Int>>>) {
            val neighbours = listOf(i to j - 1, i to j + 1, i + 1 to j, i - 1 to j).filter { (ix, jx) ->
                jx in grid.indices && ix in grid[jx].indices && grid[jx][ix] != 0
            }.map { (i, j) ->
                grid[j][i]
            }
            grid[j][i] = itemPool.first { neighbours.isEmpty() || neighbours.all { n -> n in it.second } } .also {
                itemPool.remove(it)
            }.first
        }

        fun fillEdge(ix: Iterable<Int>, jx: Iterable<Int>, horizontal: Int = 0, vertical: Int = 0) {
            for (j in jx) {
                for (i in ix) {
                    val prev = grid[j - vertical][i - horizontal]
                    val option = edges.first {
                        prev in it.second // prev points to option
                    }
                    grid[j][i] = option.first
                    edges.remove(option)
                }
            }
        }

        // Top Edge
        fillCorner(0, 0, corners)
        fillEdge(1 ..< size - 1, 0..0, horizontal = 1)
        // Right Edge
        fillCorner(size - 1, 0, corners)
        fillEdge(size - 1..size - 1, 1 ..< size - 1, vertical = 1)
        // Left Edge
        fillCorner(size - 1, size - 1, corners)
        fillEdge(0..0, 1 ..< size - 1, vertical = 1)
        // Bottom Edge
        fillCorner(0, size - 1, corners)
        fillEdge(1 ..< size - 1, size - 1..size - 1, horizontal = 1)

        // Fill the Rest
        for (j in 1 ..< size - 1) {
            for (i in 1..<size - 1) {
                fillCorner(i, j, centers)
            }
        }
    }

    override fun solvePart1(): Int {
        assert(size * size == connections.size)
        return grid[size / 2][size / 2]
    }

    private fun idLocations(): List<Pair<Int, Int>>{
        if (isTest())
            return listOf(11 to 20, 10 to 22, 12 to 20)
        return listOf(47 to 30, 29 to 59, 56 to 35)
    }

    @OptIn(ExperimentalStdlibApi::class)
    override fun solvePart2(): Int {
        val idLocation = idLocations()
        val searchIndex = if (isTest()) 7 else 2026

        val indexes = listOf(1, 2, 3, searchIndex).map { index ->
            grid.withIndex()
                .first { (_, it) -> index in it }
                .let { (idx, it) -> idx to it.indexOf(index) }
        }.toMutableList()

        repeat(2) {
            repeat(4) {
                idLocation.zip(indexes).map { (exp, cur) ->
                    (exp.first - cur.first) to (exp.second - cur.second)
                }.takeIf { diffs -> diffs.allEqual() }?.first()?.let { (ax, bx) ->
                    return indexes.last().let { (a, b) -> (a + ax) * 1000 + (b + bx) }
                }
                indexes.forEachIndexed { idx, (j, i) ->
                    indexes[idx] = (size - i - 1) to j
                }
            }
            indexes.forEachIndexed { idx, (j, i) ->
                indexes[idx] = j to (size - i - 1)
            }
        }
        return -1
    }

}