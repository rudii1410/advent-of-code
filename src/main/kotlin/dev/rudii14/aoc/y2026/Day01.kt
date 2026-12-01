package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner

private fun List<String>.solve(cmp: (Int, Int) -> Int): Int {
    return groupingBy { it }
        .eachCount()
        .asSequence()
        .sortedWith { l, r -> cmp(l.value, r.value) }
        .take(3)
        .map { it.key.toInt() }
        .fold(1) { acc, i -> acc * i }
}

private fun part01(input: List<String>): Int {
    return input.solve { l, r -> r.compareTo(l) }
}

private fun part02(input: List<String>): Int {
    return input.solve { l, r -> l.compareTo(r) }
}

fun main() {
    Runner.get(::part01)
        .test("day01_test.in", 186276)
        .run("day01.in")

    Runner.get(::part02)
        .test("day01_test.in", 193050)
        .run("day01.in")
}
