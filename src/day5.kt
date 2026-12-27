object Day5Solution: Solution<Int>("input/day5") {
    private val instructions by lazy {
        readLines().first().split(" ").map { it.drop(1).dropLast(1) }
    }

    private data class Calculator(val display: Int) {
        constructor(value: String) : this(value.toInt())

        companion object {
            fun of(value: String) = Calculator(value)
            fun of(display: Int) = Calculator(display)
        }

        fun append(value: String) = of("$display$value")

        fun multiply(value: String) = of(display * value.toInt())

        fun divide(value: String) = of(display / value.toInt())

        fun replace(from: String, to: String) = of(display.toString().replace(from, to))

        fun oct() = of(display.toString(radix = 8))

        fun backspace() = divide("10")

        fun invoke(i: String): Calculator {
            return when {
                "oct" == i -> oct()
                "bksp" == i -> backspace()
                "->" in i -> i.split("->", limit = 2).let { (a, b) -> replace(a, b) }
                "/" in i -> divide(i.drop(1))
                "*" in i -> multiply(i.drop(1))
                else -> append(i)
            }.let {
                if (it.display.toString().length > 4) this else it
            }
        }
    }

    private fun solve(iterations: Int? = null): Int {
        val possibleOutputs = mutableSetOf(Calculator(0))
        var iteration = 0

        while (iterations?.let { iteration < it} ?: true) {
            val size = possibleOutputs.size
            for (output in possibleOutputs.toSet()) {
                instructions.forEach {
                    possibleOutputs.add(output.invoke(it))
                }
            }
            if (size == possibleOutputs.size)
                break
            iteration++
        }
        return possibleOutputs.sumOf { it.display }
    }

    override fun solvePart1(): Int {
        return solve(3)
    }

    override fun solvePart2(): Int {
        return solve()
    }

}