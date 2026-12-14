package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import kotlin.text.split

private enum class OpKind {
    BACKSPACE,
    OCTAL,
    TRANSFORM,
    DIVIDE,
    MULTIPLY,
    APPEND
}

private data class Instruction(
    val kind: OpKind,
    val operand: Int = 0,
    val from: Char = '0',
    val to: Char = '0',
) {
    fun apply(value: Int): Int? {
        return when (kind) {
            OpKind.BACKSPACE -> value / 10
            OpKind.OCTAL -> value.toString(8).toInt()
            OpKind.TRANSFORM -> {
                value.toString()
                    .takeIf { it.contains(from) }
                    ?.replace(from, to)
                    ?.toInt()
            }
            OpKind.DIVIDE -> value / operand
            OpKind.MULTIPLY -> value * operand
            OpKind.APPEND -> (value * 10) + operand
        }
    }
}

private fun String.prepare(): List<Instruction> =
    trim().split(Regex("\\s+"))
        .map { token ->
            val op = token.removePrefix("[").removeSuffix("]")
            when {
                op == "bksp" -> Instruction(OpKind.BACKSPACE)
                op == "oct" -> Instruction(OpKind.OCTAL)
                op.startsWith("*") -> Instruction(OpKind.MULTIPLY, operand = op.last().digitToInt())
                op.startsWith("/") -> Instruction(OpKind.DIVIDE, operand = op.last().digitToInt())
                "->" in op -> Instruction(kind = OpKind.TRANSFORM, from = op.first(), to = op.last())
                else -> Instruction(kind = OpKind.APPEND, operand = op.toInt())
            }
        }

private fun part01(input: String): Int {
    val ops = input.prepare()
    val queue = ArrayDeque<Pair<Int, Int>>()
        .also { it.add(0 to 0) }
    val positiveResults = mutableSetOf<Int>()

    while (queue.isNotEmpty()) {
        val (value, depth) = queue.removeFirst()
        if (depth > 2) continue

        for (op in ops) {
            val result = op.apply(value)
                ?.takeIf { !positiveResults.contains(it) }
                ?: continue

            queue.add(result to depth + 1)
            positiveResults.add(result)
        }
    }

    return positiveResults.sum()
}

private fun part02(input: String): Int {
    val ops = input.prepare()
    val queue = ArrayDeque<Int>().also { it.add(0) }
    val positiveResults = mutableSetOf<Int>()

    while (queue.isNotEmpty()) {
        val value = queue.removeFirst()

        for (op in ops) {
            val result = op.apply(value)
                ?.takeIf { it in 0..9999 }
                ?.takeIf { !positiveResults.contains(it) }
                ?: continue

            queue.add(result)
            positiveResults.add(result)
        }
    }

    return positiveResults.sum()
}

fun main() {
    Runner.get(::part01)
        .test("day05_test.in", 4268)
        .run("day05.in")

    Runner.get(::part02)
        .test("day05_test.in", 35332647)
        .run("day05.in")
}
