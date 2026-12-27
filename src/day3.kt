import kotlin.getValue

object Day3Solution: Solution<Int>("input/day3") {
    val forest by lazy { readLines() }

    data class Corner(
        val y: Int,
        val x: Int,
        val above: List<Corner> = listOf(),
        val beside: List<Corner> = listOf()
    ) {
        override fun equals(other: Any?): Boolean {
            return other is Corner && other.x == this.x && other.y == this.y
        }

        override fun hashCode(): Int {
            var result = y
            result = 731 * result + x
            return result
        }
    }

    val corners by lazy {
        val above = MutableList(forest.size) { mutableListOf<Corner>() }

        forest.flatMapIndexed { i, string ->
            val beside = mutableListOf<Corner>()

            string.mapIndexed inner@{ j, ch ->
                if (ch != '#') return@inner null

                val corner = Corner(i, j, above[i].toList(), beside.toList())

                return@inner corner.also {
                    above[i].add(it)
                    beside.add(it)
                }
            }.filterNotNull()
        }
    }

    private fun isSquare(
        row: Int, col: Int,
        rowOffset: Int, colOffset: Int = 0
    ): Boolean {
        var (x, y) = Pair(col, row)
        var (dx, dy) = Pair(colOffset, rowOffset)

        try {
            repeat(3) {
                x += dx; y += dy
                if (forest[y][x] != '#')
                    return false
                // Rotate direction: (dx, dy) -> (-dy, dx)
                with(Pair(dx, dy)) {
                    dx = -second
                    dy = first
                }
            }
        } catch (_: IndexOutOfBoundsException) {
            return false
        }
        return true
    }

    private fun solve(previousProvider: (Corner) -> List<Corner>): Int {
        return corners.sumOf { corner ->
            previousProvider(corner).map {
                Pair(it.y - corner.y, it.x - corner.x) // offset
            }.let { ranges ->
                countSquares(corner.y, corner.x, ranges)
            }
        }
    }

    private fun countSquares(row: Int, col: Int, ranges: Iterable<Pair<Int, Int>>): Int {
        return ranges.filter { (dx, dy) ->
            this.isSquare(row, col, dx, dy)
        }.size
    }

    override fun solvePart1(): Int {
        return solve { it.beside }
    }

    override fun solvePart2(): Int {
        return solve { corner ->
            corners.filter { it.x <= corner.x && it.y < corner.y }
        }
    }

}