package io.ksmt.solver.noodler

import io.ksmt.KContext
import io.ksmt.solver.KSolver
import io.ksmt.solver.cvc5.KCvc5Solver
import io.ksmt.solver.yices.KYicesSolver
import io.ksmt.solver.z3.KZ3Solver

/**
 * Creates the solvers [KNoodlerHybridSolver] works on. The constructor of a solver is such a factory:
 * `KNoodlerHybridSolver(ctx, ::KZ3Solver)`.
 *
 * Every call must return a new solver that nothing else uses: the hybrid solver asks for two per check and
 * closes both, also when the check is interrupted or fails. The solver must support quantifier-free Boolean
 * and linear integer constraints, and bit-vectors when the asserted formulas or the chosen
 * [KNoodlerEncodingTarget] use them. It does not have to support strings.
 */
fun interface KNoodlerBackendFactory {
    fun create(ctx: KContext): KSolver<*>
}

/** The backends of [KNoodlerHybridSolver] that come with the module. */
enum class KNoodlerBackend : KNoodlerBackendFactory {
    Z3 {
        override fun create(ctx: KContext): KSolver<*> = KZ3Solver(ctx)
    },
    CVC5 {
        override fun create(ctx: KContext): KSolver<*> = KCvc5Solver(ctx)
    },
    YICES {
        override fun create(ctx: KContext): KSolver<*> = KYicesSolver(ctx)
    },
}
