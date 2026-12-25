package io.ksmt.solver.noodler

import io.ksmt.KContext

/**
 * [KNoodlerHybridSolver] on Z3. KSMT's solver runner and portfolio create a solver from its class, so each
 * built-in backend has a class with the one-argument constructor they need.
 */
class KNoodlerHybridZ3Solver(ctx: KContext) : KNoodlerHybridSolver(ctx, KNoodlerBackend.Z3)

/** [KNoodlerHybridSolver] on cvc5; see [KNoodlerHybridZ3Solver]. */
class KNoodlerHybridCvc5Solver(ctx: KContext) : KNoodlerHybridSolver(ctx, KNoodlerBackend.CVC5)

/** [KNoodlerHybridSolver] on Yices; see [KNoodlerHybridZ3Solver]. */
class KNoodlerHybridYicesSolver(ctx: KContext) : KNoodlerHybridSolver(ctx, KNoodlerBackend.YICES)
