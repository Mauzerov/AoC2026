import kotlin.getValue

object Day3Solution: Solution("input/day3") {
    val forest by lazy { readLines() }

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

    private fun solve(counter: (row: Int, col: Int) -> Int) : Int {
        return forest.flatMapIndexed { row, string ->
            string.mapIndexed inner@{ col, ch ->
                if (ch == '#') counter(row, col) else 0
            }
        }.sum()
    }

    private fun countSquares(row: Int, col: Int, dxRange: IntRange, dyRange: IntRange): Int {
        return dyRange.flatMap { dy ->
            dxRange.filter { dx ->
                this.isSquare(row, col, dx, dy)
            }
        }.size
    }

    override fun solvePart1(): Int {
        return solve { row, col ->
            countSquares(row, col, 0..0, 1 ..< forest.size - col)
        }
    }

    override fun solvePart2(): Int {
        return solve { row, col ->
            countSquares(row, col, 0..< forest.size - row, 1 ..< forest.size - col)
        }
    }

}