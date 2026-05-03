# Groovy Interview Questions

**Generation prompt:**

> Create a decent set of interview questions for the programming language groovy with an answer key and push that to a new repo

---

## Contents

| File | Description |
|---|---|
| `questions.md` | 12 questions (Easy → Hard) + 3 discussion questions |
| `answer_key.md` | Detailed answers with runnable code and explanations |
| `examples/` | Standalone `.groovy` scripts — one per question topic |

## Setup

**Install Groovy** (pick one):
```bash
brew install groovy          # macOS Homebrew
sdk install groovy           # SDKMAN (any OS)
```

**Or use the online console:** https://groovyconsole.appspot.com

**Run any example:**
```bash
groovy examples/q01_groovy_truth.groovy
```

## Topics Covered

| # | Topic | Difficulty |
|---|---|---|
| Q1  | Groovy Truth — truthiness rules for all types | Easy |
| Q2  | GStrings — interpolation, eager vs lazy, map key gotcha | Easy/Medium |
| Q3  | Closures — `it`, currying, owner/delegate/this | Medium |
| Q4  | Null Safety — `?.`, `?:`, and the Elvis trap on 0/false | Easy |
| Q5  | Collection Pipeline — `collect`, `findAll`, `inject`, `groupBy`, `*`. | Medium |
| Q6  | Spread Operator & Ranges — `*args`, `..`, `..<`, `step` | Easy/Medium |
| Q7  | Regular Expressions — `=~` vs `==~`, capture groups, `findAll` trap | Medium |
| Q8  | AST Transformations — `@Canonical`, `@Immutable`, `@Builder`, `@Delegate` | Medium |
| Q9  | Closure Delegation — builder pattern, `resolveStrategy`, nested DSLs | Hard |
| Q10 | Metaprogramming — `methodMissing`, `ExpandoMetaClass`, Categories | Hard |
| Q11 | Traits — composition, conflict resolution, runtime traits | Medium |
| Q12 | Type Checking — `def` vs `@TypeChecked` vs `@CompileStatic` | Medium/Hard |
