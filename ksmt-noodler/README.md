# KSMT Noodler

Automata-based string solving for KSMT. This is our own Kotlin implementation; it is separate from
the official Z3-Noodler solver.

The module has two solvers. Both implement `KSolver`, so they are used like any other KSMT solver:
assert ordinary KSMT formulas, check, read the model.

| Solver | Works on top of | What it does |
| --- | --- | --- |
| `KNoodlerHybridSolver(ctx, backend)` | a solver without strings | Reasons about strings with automata and gives the backend Boolean, integer and bit-vector constraints only |
| `KNoodlerSolver(ctx, solver)` | a solver with strings | Passes every assertion on as it is and adds what the automata derive about the string variables |

## KNoodlerHybridSolver

```kotlin
KContext().use { ctx ->
    KNoodlerHybridSolver(ctx, KNoodlerBackend.YICES).use { solver ->
        val text = ctx.mkConst("text", ctx.stringSort)
        solver.assert(ctx.mkEq(text, ctx.mkStringLiteral("hello")))
        check(solver.check() == KSolverStatus.SAT)
        println(solver.model().eval(text))
    }
}
```

The second argument is the backend: `KNoodlerBackend.Z3`, `CVC5` or `YICES`, or a
`KNoodlerBackendFactory` for any other solver of quantifier-free linear integer arithmetic and
bit-vectors. The constructor of a solver is such a factory: `KNoodlerHybridSolver(ctx, ::KZ3Solver)`.

The solver accepts Boolean structure, string variables and literals, concatenation, string `ite`,
equality and disequality, membership in a ground regular expression, integer constraints on lengths,
and bit-vector operations with their conversion to integers. `checkNoodlerHybridSupport(assertions)`
tells whether a formula is inside this syntax.

It is sound and incomplete. SAT comes with a model that was checked against every assertion, and
UNSAT is a proof. Unsupported syntax, an exhausted resource limit or a search that stops making
progress gives UNKNOWN, never UNSAT. Word equations with length constraints are not decided in
general.

Some contradictions are found before any backend solver is created. Otherwise every check creates
its backend solvers and closes them before it returns. A model contains the declarations of the
asserted formulas only.

- [API and lifecycle](docs/hybrid-api.md)
- [Configuration](docs/hybrid-configuration.md)
- [Bit-vector encoding of characters and automaton states](docs/bit-vector-encoding.md)
- [Formulas that mix strings and bit-vectors](docs/mixed-bitvectors.md)
- [UNSAT without a backend solver](docs/solver-free-preflight.md)
- [Several backends in a KSMT portfolio](docs/hybrid-portfolio.md)
- [Runnable examples](../examples/README.md)

## KNoodlerSolver

```kotlin
KContext().use { ctx ->
    KNoodlerSolver(ctx, KZ3Solver(ctx)).use { solver ->
        val x = ctx.mkConst("x", ctx.stringSort)
        val y = ctx.mkConst("y", ctx.stringSort)
        solver.assert(ctx.mkEq(x, y))
        solver.assert(ctx.mkStringInRegex(x, ctx.mkStringToRegex(ctx.mkStringLiteral("ab"))))
        check(solver.check() == KSolverStatus.SAT)
        println(solver.model().eval(y))
    }
}
```

The base solver decides every check and supplies the model. Before a check, `KNoodlerSolver`
propagates the regular languages of the string variables through the asserted word equations and
adds the result to that check: regular constraints the variables must satisfy, and length
constraints for words that are powers of one common word. Everything it adds follows from the
assertions, so it cannot change an answer. What the propagation does not understand is left to the
base solver. Unsat cores are not supported.

## Tests

```
./gradlew :ksmt-noodler:test
```
