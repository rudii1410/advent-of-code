package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner

private fun String.solve(): Int {
    val chars = toSet().filter { c -> c != '?' }
    return when {
        chars.isEmpty() -> 1
        chars.size == 1 -> 1
        else -> {
            for (i in chars.size until length) {
                val groups = MutableList(i) { mutableSetOf<Char>() }
                for (j in indices) {
                    groups[j % i].add(this[j])
                }
                val isValid = groups.all {
                    when (it.size) {
                        1 -> true
                        2 if it.contains('?') -> true
                        else -> false
                    }
                }
                if (isValid) return groups.size
            }
            length
        }
    }
}

private fun part01(input: List<String>): Int {
    return input.sumOf { line -> line.solve() }
}

private fun part02(input: List<String>): Int {
    return input.joinToString("").solve()
}

fun main() {
    Runner.get(::part01)
        .test("day04_test.in", 16)
        .run("day04.in")

    Runner.get(::part02)
        .test("day04_test1.in", 16)
        .run("day04.in")
}
