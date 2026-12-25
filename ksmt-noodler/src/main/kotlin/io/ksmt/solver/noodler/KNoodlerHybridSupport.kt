package io.ksmt.solver.noodler

import io.ksmt.expr.KExpr
import io.ksmt.solver.KSolverUnsupportedFeatureException
import io.ksmt.solver.noodler.hybrid.HybridSyntax
import io.ksmt.sort.KBoolSort

/**
 * Tells whether [KNoodlerHybridSolver] accepts the syntax of [assertions]: null if it does, otherwise the
 * reason it does not. No solver is created.
 */
fun checkNoodlerHybridSupport(assertions: List<KExpr<KBoolSort>>): String? = try {
    val seen = hashSetOf<KExpr<*>>()
    val pending = ArrayDeque<KExpr<*>>()
    pending.addAll(assertions)
    while (pending.isNotEmpty()) {
        val expression = pending.removeLast()
        if (seen.add(expression)) pending.addAll(HybridSyntax.dependencies(expression))
    }
    null
} catch (ex: KSolverUnsupportedFeatureException) {
    ex.message ?: "unsupported expression"
}
