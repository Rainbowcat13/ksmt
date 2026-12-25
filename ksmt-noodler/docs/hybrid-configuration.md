# Configuration of KNoodlerHybridSolver

The backend is chosen in the constructor. Everything else is configured before the first check;
assertions may already have been made.

```kotlin
KNoodlerHybridSolver(ctx, KNoodlerBackend.Z3).use { solver ->
    solver.configure {
        encodingTarget = KNoodlerEncodingTarget.BV
    }
    solver.assert(ctx.mkEq(ctx.mkStringLen(x), ctx.mkIntNum(3)))
    solver.check()
}
```

The options are copied when `configure` returns and applied to each new solver of the backend.

| Option | Default | Meaning |
| --- | --- | --- |
| `encodingTarget` | `INT` | Sort of the generated character and automaton-state terms, see below |
| `maxIdleRounds` | 2 | Consecutive rounds of the search that may learn nothing new before the check answers UNKNOWN |
| `maxCharacterPositions` | 100 000 | Character positions one candidate may have in total |
| `maxEncodingConstraints` | 1 000 000 | Primitive constraints in the exact encoding of one candidate |
| `maxMembershipPruningUnits` | 250 000 | Optional work spent on planning the transitions of one membership |
| `maxPreprocessingUnits` | 1 000 000 | Syntax, term-expansion and model-validation work of one check |
| `maxAutomataStates`, `maxAutomataStorage` | 100 000, 1 000 000 | Size of the automata that are built |
| `optionalPreprocessing` | off | Let the preparation of necessary conditions be skipped when its own allowance runs out |
| `smallFirstSearch` | off | Search under increasing bounds on the total length first |
| `adaptiveLengthProjection` | on | Derive length bounds and congruences from the automata, with a sound fallback |
| `automataWitnessSearch` | on | Try to build a model from the automata before encoding characters for the backend |
| `periodicLengthReasoning` | on | Derive length equalities for words that are powers of one common word |

A limit never changes what a formula means. A check that exhausts one answers `UNKNOWN`, and a
failure at a bounded length does not establish `UNSAT`.

## Encoding target

`INT`, the default, generates mathematical integer terms. `BV` generates bit-vectors for the values
of characters and for the identifiers of automaton states when the solver looks for the characters
of strings of fixed lengths. Characters cover all values from 0 through `0x2FFFF`; states get a
width that is sufficient for their automaton. String lengths, the integers of the asserted formulas
and the search for the Boolean structure and the lengths stay unbounded integers. The setting does
not reinterpret bit-vectors of the asserted formulas and does not turn integer arithmetic into
wrapping arithmetic. See [Finite-domain bit-vector realization](bit-vector-encoding.md).

## Generic parameters

The same options are available through the generic methods of `KSolverConfiguration` under the names
`noodler.<option>`, for example `setStringParameter("noodler.encodingTarget", "BV")`. KSMT's solver
runner uses these names to pass options to a worker process. A parameter with any other name goes to
the backend through the same generic method, and the backend rejects it if it does not know it.
