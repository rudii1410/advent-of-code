package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import dev.rudii14.aoc.util.sum
import java.math.BigInteger

private data class Ops(
    val left: BigInteger? = null,
    val operator: Char,
    val right: BigInteger? = null,

    val comparator: Char? = null,
    val cmpConstant: BigInteger? = null,
) {
    private fun normalizeOperator(): BigInteger {
        return if (operator == '-') MINUS_ONE else BigInteger.ONE
    }

    fun hasCondition(): Boolean {
        return comparator != null && cmpConstant != null
    }

    fun condition(acc: BigInteger): Boolean? {
        if (comparator == null) return null
        return if (comparator == '<') acc < cmpConstant else acc > cmpConstant
    }

    fun calculate(acc: BigInteger): BigInteger {
        val aLeft = left ?: acc
        val aRight = right ?: (acc * normalizeOperator())
        val isValid = condition(acc) ?: true

        return if (isValid) aLeft + aRight else acc
    }

    fun calculateInverse(result: BigInteger): BigInteger {
        return if (left != null) {
            (result + (left * MINUS_ONE)) * normalizeOperator()
        } else {
            result + (right!! * MINUS_ONE)
        }
    }

    companion object {
        val MINUS_ONE = (-1).toBigInteger()
    }
}

private fun String.prepare(): Ops {
    return "acc = (.+) ([+-]) (.+?)(?: if acc ([<>]) (.+))?$"
        .toRegex()
        .find(this)!!
        .groupValues
        .let { group ->
            val operator = group[4]
                .takeIf { it != "" }
                ?.single()
                ?.takeIf { it == '<' || it == '>' }

            Ops(
                left = group[1].takeIf { it != "acc" }?.let { BigInteger(it) },
                operator = group[2].single(),
                right = group[3].takeIf { it != "acc" }?.let { BigInteger(it) },
                comparator = operator,
                cmpConstant = group[5].takeIf { operator != null }?.let { BigInteger(it) }
            )
        }
}

private fun List<Ops>.calculate(value: BigInteger): BigInteger {
    return fold(value) { acc, op -> op.calculate(acc) }
}

private fun part01(input: List<String>): BigInteger {
    return input.map { it.prepare() }
        .calculate(2026.toBigInteger())
}

private fun part02(input: List<String>): BigInteger {
    return input.reversed()
        .fold(listOf(2026.toBigInteger() to 2026.toBigInteger())) { intervals, line ->
            val prepared = line.prepare()

            val tmp = intervals
                .map { i ->
                    val a = minOf(prepared.calculateInverse(i.first), prepared.calculateInverse(i.second))
                    val b = maxOf(prepared.calculateInverse(i.first), prepared.calculateInverse(i.second))

                    return@map if (!prepared.hasCondition()) listOf(Pair(a, b))
                    else {
                        if (prepared.comparator == '<') {
                            val tmpEnd = minOf(b, prepared.cmpConstant!! - BigInteger.ONE)
                            val skipped = maxOf(i.first, prepared.cmpConstant)
                            buildList {
                                if (prepared.condition(a) == true && a <= tmpEnd) add(Pair(a, tmpEnd))
                                if (skipped <= i.second) add(Pair(skipped, i.second))
                            }
                        } else {
                            val tmpStart = maxOf(a, prepared.cmpConstant!! + BigInteger.ONE)
                            val skipped = minOf(i.second, prepared.cmpConstant)
                            buildList {
                                if (prepared.condition(b) == true && tmpStart <= b) add(Pair(tmpStart, b))
                                if (skipped >= i.first) add(Pair(i.first, skipped))
                            }
                        }
                    }
                }
                .reduce { acc, pairs ->  acc + pairs }
                .also {
                    if (it.isEmpty()) return@fold intervals
                    if (it.size == 1) return@fold it
                }
                .sortedBy { it.first }

            val merged = mutableListOf<Pair<BigInteger, BigInteger>>()
            var current = tmp.first()
            for (next in tmp.drop(1)) {
                if (next.first <= current.second + BigInteger.ONE) {
                    current = current.first to maxOf(current.second, next.second)
                } else {
                    merged.add(current)
                    current = next
                }
            }
            merged.add(current)
            merged
        }
        .map { it.second - it.first + BigInteger.ONE }
        .sum()
}

fun main() {
    Runner.get(::part01)
        .test("day11_test.in", 3545.toBigInteger())
        .run("day11.in")

    Runner.get(::part02)
        .test("day11_test.in", 40.toBigInteger())
        .run("day11.in")
}
