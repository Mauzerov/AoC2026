object Day2Solution: Solution("input/day2") {

    private val sequence = "roygbv"
    private val program by lazy {
        listOf(0) + readLines().first().map { sequence.indexOf(it) }
    }

    fun calculateDistance(path: List<Int>): Int {
        return path.zipWithNext { location, waypoint ->
            if (location == waypoint) return@zipWithNext sequence.length
            Math.floorMod((waypoint - location), sequence.length)
        }.sum()
    }

    override fun solvePart1(): Int {
        return calculateDistance(program)
    }

    override fun solvePart2(): Int {
        return calculateDistance(program.sortedDescending())
    }

}