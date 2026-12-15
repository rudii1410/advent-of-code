package dev.rudii14.aoc.y2026

import dev.rudii14.aoc.util.Runner
import org.apache.commons.math3.optim.linear.LinearConstraint
import org.apache.commons.math3.optim.linear.LinearConstraintSet
import org.apache.commons.math3.optim.linear.LinearObjectiveFunction
import org.apache.commons.math3.optim.linear.NonNegativeConstraint
import org.apache.commons.math3.optim.linear.Relationship
import org.apache.commons.math3.optim.linear.SimplexSolver
import org.apache.commons.math3.optim.nonlinear.scalar.GoalType

private enum class Pattern(val p: Regex) {
    Exact("(\\S+) is at ([+-]?\\d+),([+-]?\\d+)".toRegex()),
    Delta("(\\S+) is ([+-]?\\d+),([+-]?\\d+) from (\\S+)".toRegex()),
    Between("(\\S+) is between (\\S+) and (\\S+)".toRegex())
}

private fun String.toXY(): Pair<String, String> = "${this}_x" to "${this}_y"

private fun List<String>.prepare(): Pair<Set<String>, List<Pair<Map<String, Double>, Double>>> {
    val variables = mutableSetOf<String>()
    val constraints = mutableListOf<Pair<Map<String, Double>, Double>>()

    this.forEach { line ->
        Pattern.Exact.p
            .find(line)
            ?.groupValues
            ?.let {
                val xy = it[1].toXY()
                variables += xy.toList()
                constraints.add(mapOf(xy.first to 1.0) to it[2].toDouble())
                constraints.add(mapOf(xy.second to 1.0) to it[3].toDouble())
            }

        Pattern.Between.p
            .find(line)
            ?.groupValues
            ?.let {
                val xy1 = it[1].toXY()
                val xy2 = it[2].toXY()
                val xy3 = it[3].toXY()

                variables += (xy1.toList() + xy2.toList() + xy3.toList())

                val cX = mapOf(
                    xy1.first to 2.0,
                    xy2.first to -1.0,
                    xy3.first to -1.0,
                )
                constraints.add(cX to 0.0)
                val cY = mapOf(
                    xy1.second to 2.0,
                    xy2.second to -1.0,
                    xy3.second to -1.0,
                )
                constraints.add(cY to 0.0)
            }

        Pattern.Delta.p
            .find(line)
            ?.groupValues
            ?.let {
                val xy1 = it[1].toXY()
                val xy4 = it[4].toXY()

                variables += (xy1.toList() + xy4.toList())

                val cX = mapOf(
                    xy1.first to 1.0,
                    xy4.first to -1.0,
                )
                constraints.add(cX to it[2].toDouble())
                val cY = mapOf(
                    xy1.second to 1.0,
                    xy4.second to -1.0,
                )
                constraints.add(cY to it[3].toDouble())
            }
    }

    return variables to constraints
}

private fun Pair<Map<String, Double>, Double>.convert(
    variables: Set<String>
): LinearConstraint {
    val coeff = DoubleArray(variables.size) { 0.0 }
    first.forEach { (k, v) -> coeff[variables.indexOf(k)] = v }
    return LinearConstraint(coeff, Relationship.EQ, second)
}

private fun List<String>.solve(key: String): String {
    val (variables, mapped) = prepare()
    val constraints = mapped.map { m -> m.convert(variables) }
    val objectiveFunctions = LinearObjectiveFunction(
        DoubleArray(variables.size) { 0.0 },
        0.0
    )

    val simplexSolver = SimplexSolver()
    val solution = simplexSolver.optimize(
        objectiveFunctions,
        LinearConstraintSet(constraints),
        GoalType.MINIMIZE,
        NonNegativeConstraint(false)
    )
    val (x, y) = key.toXY()
        .let { variables.indexOf(it.first) to variables.indexOf(it.second) }
        .let { solution.point[it.first] to solution.point[it.second] }
    return "${x.toInt()},${y.toInt()}"
}

private fun part01(input: List<String>): String {
    return input.solve("SHOVEL")
}

private fun part02(input: List<String>): String {
    return input.solve("X")
}

fun main() {
    Runner.get(::part01)
        .test("day07_test.in", "10185,13797")
        .run("day07.in")

    Runner.get(::part02)
        .run("day07.in")
}
