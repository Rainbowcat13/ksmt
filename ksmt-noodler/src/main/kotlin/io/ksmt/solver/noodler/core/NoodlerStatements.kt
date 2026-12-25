package io.ksmt.solver.noodler.core

import io.ksmt.expr.KAndExpr
import io.ksmt.expr.KConst
import io.ksmt.expr.KDistinctExpr
import io.ksmt.expr.KEqExpr
import io.ksmt.expr.KExpr
import io.ksmt.expr.KNotExpr
import io.ksmt.expr.KStringConcatExpr
import io.ksmt.expr.KStringInRegexExpr
import io.ksmt.expr.KStringLiteralExpr
import io.ksmt.sort.KBoolSort
import io.ksmt.sort.KStringSort

internal fun KExpr<KBoolSort>.toNoodlerStatementOrNull(checkpoint: () -> Unit = {}): KExpr<*>? = when (this) {
    is KStringInRegexExpr -> asNoodlerRegexConstraintOrNull()
    is KNotExpr -> complementedRegexConstraintOrNull() ?: negatedStringEquationOrNull(checkpoint)

    is KEqExpr<*> -> {
        if (lhs.isSupportedStringTerm(checkpoint) && rhs.isSupportedStringTerm(checkpoint)) {
            this
        } else {
            null
        }
    }

    is KDistinctExpr<*> -> if (args.firstOrNull()?.sort is KStringSort &&
        args.all { it.isSupportedStringTerm(checkpoint) }
    ) this else null

    else -> null
}

internal fun extractNoodlerStatements(
    assertions: List<KExpr<KBoolSort>>,
    checkpoint: () -> Unit = {},
): List<KExpr<*>> {
    val result = linkedSetOf<KExpr<*>>()
    val visited = hashSetOf<KExpr<*>>()
    val pending = ArrayDeque<KExpr<KBoolSort>>()
    pending.addAll(assertions)

    while (pending.isNotEmpty()) {
        checkpoint()
        val current = pending.removeLast()
        if (!visited.add(current)) continue
        val supported = current.toNoodlerStatementOrNull(checkpoint)
        if (supported != null) {
            result.add(supported)
        } else if (current is KAndExpr) {
            pending.addAll(current.args)
        }
    }

    return result.toList()
}

private fun KStringInRegexExpr.asNoodlerRegexConstraintOrNull(): KStringInRegexExpr? {
    val variable = arg0 as? KConst<*>
    return if (variable != null && variable.sort is KStringSort) {
        this
    } else {
        null
    }
}

private fun KNotExpr.complementedRegexConstraintOrNull(): KStringInRegexExpr? {
    val regexConstraint = arg as? KStringInRegexExpr ?: return null
    val supported = regexConstraint.asNoodlerRegexConstraintOrNull() ?: return null
    val complementedRegex = supported.ctx.mkRegexComplementNoSimplify(supported.arg1)
    return supported.ctx.mkStringInRegexNoSimplify(supported.arg0, complementedRegex)
}

private fun KNotExpr.negatedStringEquationOrNull(checkpoint: () -> Unit): KNotExpr? {
    val equation = arg as? KEqExpr<*> ?: return null
    return if (equation.lhs.isSupportedStringTerm(checkpoint) &&
        equation.rhs.isSupportedStringTerm(checkpoint)
    ) this else null
}

private fun KExpr<*>.isSupportedStringTerm(checkpoint: () -> Unit = {}): Boolean {
    val pending = ArrayDeque<KExpr<*>>()
    val visited = hashSetOf<KExpr<*>>()
    pending.add(this)
    while (pending.isNotEmpty()) {
        checkpoint()
        val current = pending.removeLast()
        if (!visited.add(current)) continue
        when (current) {
            is KStringConcatExpr -> {
                pending.add(current.arg0)
                pending.add(current.arg1)
            }
            is KConst<*> -> if (current.sort !is KStringSort) return false
            is KStringLiteralExpr -> Unit
            else -> return false
        }
    }
    return true
}
