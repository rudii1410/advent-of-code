package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner

private fun String.solve(): Int {
    val sequence = "roygbv"
    return mapIndexed { idx, target ->
        val current = if (idx == 0) 'r' else this[idx - 1]
        val diff = sequence.indexOf(target) - sequence.indexOf(current)

        if (diff > 0) diff else 6 + diff
    }.sum()
}

private fun String.rearrange(): String {
    val priority = "rvbgyo"
    return toList()
        .sortedBy { priority.indexOf(it) }
        .joinToString(separator = "")
}

private fun part01(input: String): Int {
    return input.solve()
}

private fun part02(input: String): Int {
    return input.rearrange().solve()
}

fun main() {
    Runner.get(::part01)
        .test("day02_test.in", 11)
        .test("day02_test1.in", 30)
        .test("day02_test2.in", 35)
        .run("day02.in")

    Runner.get(::part02)
        .test("day02_test3.in", 33)
        .test("day02_test4.in", 103)
        .run("day02.in")
}
