object Day2Solution: Solution<Int>("input/day2") {

    private const val SEQUENCE = "roygbv"
    private val program by lazy {
        listOf(0) + readLines().first().map { SEQUENCE.indexOf(it) }
    }

    fun calculateDistance(path: List<Int>): Int {
        return path.zipWithNext { location, waypoint ->
            if (location == waypoint) return@zipWithNext SEQUENCE.length
            Math.floorMod((waypoint - location), SEQUENCE.length)
        }.sum()
    }

    override fun solvePart1(): Int {
        return calculateDistance(program)
    }

    override fun solvePart2(): Int {
        return calculateDistance(program.sortedDescending())
    }

}