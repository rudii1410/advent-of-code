package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import kotlin.collections.map
import kotlin.math.ceil
import kotlin.math.sqrt

private data class Data(val seed: String, val start: Long, val length: Int)

private fun List<String>.prepare(): Data {
    return Data(
        seed = this[0].split(": ").last(),
        start = this[1].split(": ").last().toLong(),
        length = this[2].split(": ").last().toInt()
    )
}

private fun findPrevPos(idx: Long, seedLength: Int): Long {
    if (idx <= seedLength) return idx

    val step = ceil(((-1 + sqrt(1.toDouble() + (8 * (idx - seedLength)))) / 2)).toLong()
    val pos = idx - ((((step - 1) * step) / 2) + seedLength)

    return findPrevPos(step + (step - pos), seedLength)
}

private fun Data.solve(): String {
    return (start ..< (start + length))
        .map {
            val idx = findPrevPos(it, seed.length).toInt() - 1
            seed[idx]
        }
        .joinToString("")
}

private fun part01(input: List<String>): String {
    return input.prepare().solve()
}

private fun part02(input: List<String>): String {
    return input.prepare()
        .let { it.copy(start = 100000000000000 + it.start) }
        .solve()
}

fun main() {
    Runner.get(::part01)
        .test("day08_test.in", "dceacbed")
        .run("day08.in")

    Runner.get(::part02)
        .test("day08_test.in", "edebcaac")
        .run("day08.in")
}
