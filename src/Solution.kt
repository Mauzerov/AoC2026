import java.io.File

abstract class Solution(
    private val inputFileName: String
) {
    val inputFile: File = File(this.fileName())

    fun <T>readLines(transform: (String) -> T): List<T> {
        return inputFile.readLines().map(transform)
    }

    fun readLines(): List<String> {
        return this.readLines { s -> s }
    }

    abstract fun solvePart1(): Int

    abstract fun solvePart2(): Int

    fun print(): Unit {
        println(this::class.simpleName)
        println(solvePart1())
        println(solvePart2())
    }

    open fun isTest(): Boolean {
        return false
    }

    fun fileName(): String {
        if (isTest())
            return this.inputFileName + "-test"
        return this.inputFileName
    }
}