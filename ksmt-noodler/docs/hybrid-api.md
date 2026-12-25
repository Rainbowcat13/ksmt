# KNoodlerHybridSolver: API and lifecycle

`KNoodlerHybridSolver(ctx, backend)` is a `KSolver` for formulas with strings on top of a solver
that does not support strings. It accepts ordinary KSMT assertions. `KNoodlerSolver` is the other
solver of the module, for a base solver that supports strings itself.

```kotlin
KContext().use { ctx ->
    KNoodlerHybridSolver(ctx, KNoodlerBackend.Z3).use { solver ->
        val x = ctx.mkConst("x", ctx.stringSort)
        solver.assert(ctx.mkEq(x, ctx.mkStringLiteral("hello")))
        check(solver.check() == KSolverStatus.SAT)
        println(solver.model().eval(x))
    }
}
```

## Backend

The second argument chooses the backend. `KNoodlerBackend.Z3`, `CVC5` and `YICES` run the same
algorithm on different solvers. Any other solver is passed as a `KNoodlerBackendFactory`; the
constructor of a solver is one.

```kotlin
KNoodlerHybridSolver(ctx, ::KZ3Solver)
KNoodlerHybridSolver(ctx, KNoodlerBackendFactory { MySolver(it, myOptions) })
```

A factory must return a new solver on every call, used by nothing else, that supports the generated
Boolean, integer and bit-vector constraints. The hybrid solver closes every solver the factory gave
it and never closes the caller's `KContext`. A solver that the caller keeps using is not a valid
result.

`KNoodlerHybridZ3Solver(ctx)`, `KNoodlerHybridCvc5Solver(ctx)` and `KNoodlerHybridYicesSolver(ctx)`
are the same solver as classes with a one-argument constructor, which
[KSMT's runner and portfolio](hybrid-portfolio.md) need.

## Configuration

Configure before the first check; a check that returns UNKNOWN or finishes without the backend
counts as well. The options of the hybrid solver are listed in [Configuration](hybrid-configuration.md).
Every other option goes to the backend and is applied to both of its solvers in a check. The backend
rejects the options it does not know.

## Checks

The solver keeps assertions and scopes itself. Each check creates two solvers of the backend, one
that searches for the Boolean structure and the lengths of the strings and one that finds their
characters, and closes both before it returns, also when the check fails. They build expressions in
the caller's `KContext`, but their native contexts and assertion stacks are separate. Nothing
learned in one check is kept for the next.

`interrupt` cancels the preprocessing in progress and interrupts the backend check that is running.
The backend solvers are used one at a time on the checking thread. Close the solver after the
checking thread has returned.

## Answers

The algorithm is sound and incomplete.

- **SAT.** The model was rebuilt for the asserted formulas and validated against every assertion
  and assumption. It is detached and contains the declarations of the input only: no generated
  length, character, automaton-state or Boolean symbols.
- **UNSAT.** The unbounded abstraction of the formulas is inconsistent. A candidate that fails at
  fixed lengths excludes that candidate only. The unsat core lists the tracked assertions and the
  assumptions of the check; it is valid relative to the untracked assertions and is not minimal.
- **UNKNOWN.** Unsupported syntax, an exhausted resource limit, or a bounded search that found
  nothing. `reasonOfUnknown()` says which.
