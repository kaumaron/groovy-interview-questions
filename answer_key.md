# Answer Key — Groovy Interview Questions
### (Keep this file separate from the candidate packet)

---

## Q1 — Groovy Truth

**Outputs:**

| Expression | Result | Reason |
|---|---|---|
| `0` | FALSY | Zero is falsy |
| `1` | TRUTHY | Non-zero number |
| `-1` | TRUTHY | Non-zero number |
| `''` | FALSY | Empty string |
| `'0'` | TRUTHY | Non-empty string (unlike Python!) |
| `' '` | TRUTHY | Non-empty (whitespace counts) |
| `[]` | FALSY | Empty collection |
| `[0]` | TRUTHY | Non-empty collection |
| `null` | FALSY | Null reference |
| `new Object()` | TRUTHY | Any non-null object |

**1. Rule:** Groovy evaluates truthiness by type:
- `Number`: false if zero, true otherwise
- `String`/`GString`: false if empty (`""`), true otherwise
- `Collection`/`Map`: false if empty, true otherwise
- `Object`: false if `null`, true otherwise (unless class overrides `asBoolean()`)
- `Matcher`: true if at least one match found

**2. Java difference:** Java only allows actual `boolean` (or `Boolean`) in conditionals. Groovy applies `asBoolean()` to any object via the MOP.

**3. Subtle bugs:**
- `score ?: "N/A"` returns `"N/A"` when `score == 0`, even if `0` is a valid score
- `if (items)` fails when `items` is an empty list that should still be processed differently from null

---

## Q2 — GStrings and Lazy Evaluation

**1. Outputs:**
- `A` → `"Hello, World"` — the GString captured the value of `name` at creation time
- `B` → `"Hello, Universe"` — `${-> name}` is a closure that re-evaluates the binding each time the GString is converted to a String

The difference is that `$name` stores the value, while `${-> name}` stores a closure that reads the current value on demand.

**2. Runtime type of `eager`:** `org.codehaus.groovy.runtime.GStringImpl` — a subclass of `groovy.lang.GString`, **not** `java.lang.String`. It is converted to a `String` lazily when needed (e.g., printed, concatenated). This matters for map keys (see Q2.3).

**3. Map key output:**
```groovy
println cache["myKey"]   // null
```
`"$key"` is a `GString`, not a `String`. Map key lookup uses `equals()`, and `GString("myKey") != String("myKey")` because they are different types. Fixes:
```groovy
cache["$key" as String] = "value"   // coerce to String on insert
// or
cache[key.toString()]   = "value"
```

**4.** `'single quoted $name'` → literal string `$name` (no interpolation). `"double quoted $name"` → GString with `name` substituted.

---

## Q3 — Closures

**1.** Prints `3`. Closures capture a **reference** to enclosing variables (not a copy), so `counter++` mutates the original `counter` each time.

**2.** `it` is the implicit single parameter when no explicit parameter list is declared. A closure using `it` has `maximumNumberOfParameters == 1`.

**3.**
- `this` — the enclosing class instance (same as Java `this`)
- `owner` — the direct enclosing object (class or outer closure)
- `delegate` — the object used for method/property resolution; defaults to `owner` but can be overridden

`this` and `owner` are read-only. `delegate` is writable — this is how builders work.

**4. Curry:**
```groovy
def multiply = { a, b -> a * b }
def triple   = multiply.curry(3)    // binds first arg to 3
println triple(7)   // 21
```

`rcurry(n)` binds the **right** (last) argument instead.

**5.** `Closure.DELEGATE_FIRST` means: when resolving a property or method name inside the closure, check `delegate` before `owner`. This is set in DSL builders so that bare names like `host = "..."` resolve to properties on the delegate object rather than the calling scope.

---

## Q4 — Null Safety

**1.**
```
null                 // bob?.address is null; chain short-circuits to null
Unknown              // null ?: "Unknown" returns the right-hand side
```
Equivalent Java code throws `NullPointerException` on `bob.getAddress().getCity()`.

**2. Bug with numeric/boolean fields:**
```groovy
def score = 0
println score ?: "no score"   // prints "no score" — WRONG if 0 is a valid score
```
`?:` uses Groovy truth, so `0`, `""`, and `false` all evaluate as "falsy" and trigger the default. Correct null-only guard:
```groovy
println score != null ? score : "no score"
// or in Groovy 3+:
println score ??= "no score"   // not standard — just use explicit != null
```

**3. One-liner:**
```groovy
def cities = users.collect { it?.address?.city ?: "N/A" }
```

---

## Q5 — Collection Pipeline

```groovy
def people = [
    [name: "Alice", age: 32, dept: "Eng"],
    [name: "Bob",   age: 27, dept: "Eng"],
    [name: "Carol", age: 45, dept: "HR"],
    [name: "Dave",  age: 27, dept: "HR"],
]
```

**1.** Names in Eng:
```groovy
people.findAll { it.dept == "Eng" }.collect { it.name }   // [Alice, Bob]
```

**2.** Any over 40:
```groovy
people.any { it.age > 40 }   // true
```

**3.** Dept → average age:
```groovy
people.groupBy { it.dept }
      .collectEntries { dept, members ->
          [dept, (members.sum { it.age } / members.size()).round()]
      }
// [Eng:30, HR:36]
```

**4.** Total age under 30:
```groovy
people.findAll { it.age < 30 }.inject(0) { sum, p -> sum + p.age }   // 54
```

**5.** Sorted uppercase names:
```groovy
people*.name.sort().collect { it.toUpperCase() }   // [ALICE, BOB, CAROL, DAVE]
```

**6.** `collect` returns a `List` of transformed elements. `collectEntries` returns a `Map` built from `[key, value]` pairs returned by the closure. Use `collectEntries` when transforming a collection into a map.

**7.** `*.` (spread-dot) applies a method to every element:
```groovy
people*.name    // equivalent to people.collect { it.name }
```

---

## Q6 — Spread Operator and Ranges

**1.** `*nums` unpacks the list into individual positional arguments — equivalent to `add(1, 2, 3)`. Without `*`, Groovy passes the list as the first argument, causing a `MissingMethodException` (wrong arity) or wrong behavior.

**2.**
- `(1..5)` → `[1, 2, 3, 4, 5]` (inclusive both ends)
- `(1..<5)` → `[1, 2, 3, 4]` (exclusive upper bound)
- `(5..1)` → `[5, 4, 3, 2, 1]` (descending)

**3.**
```groovy
(0..20).step(5)   // [0, 5, 10, 15, 20]
```

**4.**
```groovy
def grade = { score ->
    switch(score) {
        case  (0..<60):  return "F"
        case (60..<70):  return "C"
        case (70..<90):  return "B"
        case (90..100):  return "A"
        default:         return "Invalid"
    }
}
```

**5.**
```groovy
def merged = [*:defaults, *:overrides]   // overrides wins on duplicate keys
```

---

## Q7 — Regular Expressions

**1.**
- `a` — `java.util.regex.Matcher`; truthy (at least one number found)
- `b` — `false` (Boolean); `==~` requires the **entire** string to match `/\d+/` — it does not
- `c` — `true`; `.*` matches any string including empty

**2.** `=~` is a **find**: creates a `Matcher`; truthy if ≥1 match anywhere in the string. `==~` is a **full match**: returns a `Boolean`; true only if the entire input string matches the pattern.

**3. Extract all numbers:**
```groovy
(text =~ /\d+/).collect { it }   // ["42", "2024", "01", "15"]
```

**4. Replace 4-digit numbers:**
```groovy
text.replaceAll(/\b\d{4}\b/, "YYYY")
```

**5. Capture groups:**
```groovy
def m = "2024-01-15" =~ /(\d{4})-(\d{2})-(\d{2})/
// m[0]    → ["2024-01-15", "2024", "01", "15"]  (full match + groups)
// m[0][1] → "2024"  (year)
// m[0][2] → "01"    (month)
// m[0][3] → "15"    (day)
```

**6.** `text.findAll { it ==~ /\d+/ }` iterates the **characters** of the string (a `String` is `Iterable<String>` of single-char strings in Groovy), testing each character against the pattern. Fix:
```groovy
(text =~ /\d+/).collect { it }            // matcher-based, correct
// or
text.split(' ').findAll { it ==~ /\d+/ }  // split first if tokens are space-delimited
```

---

## Q8 — AST Transformations

**1. `@Canonical` combines:**
- `@ToString` — generates `toString()` with class name and field values
- `@EqualsAndHashCode` — generates `equals()` and `hashCode()` based on fields
- `@TupleConstructor` — generates positional constructors and named-arg constructors

**2.** `p1 == p2` → `true`. In Groovy, `==` calls `equals()`. `@Canonical` generates a field-based `equals()`. A plain Groovy class without annotations inherits `Object.equals()` (identity check), so two separate instances with the same field values would be `false`.

**3. `@Immutable`:**
- Makes all fields `final`
- Throws `ReadOnlyPropertyException` on any attempted mutation
- Defensively copies mutable types (Lists, Maps) on construction
- Generates `equals`, `hashCode`, `toString` (like `@Canonical`)
- Generates a `copyWith(Map changes)` method for creating modified copies

**4.** `@Builder` — generates a fluent builder so callers don't need to remember parameter order or use a long constructor. Better than default-value constructors because: each parameter is named at the call site, optional parameters are explicit, and the builder can validate combinations before constructing.

**5.**
```groovy
@ToString(excludes = ['password'], includeNames = true)
class Credentials { ... }
```

**6. `@Delegate` sketch:**
```groovy
class LoggingWriter {
    @Delegate FileWriter writer

    LoggingWriter(String path) { writer = new FileWriter(path) }

    @Override void write(String s) {
        println "Writing: $s"
        writer.write(s)
    }
}
```
All `FileWriter` methods are available on `LoggingWriter` without subclassing. Only the methods you override are intercepted.

---

## Q9 — Closure Delegation and Builders

**1. Resolution walkthrough:**
1. Closure executes; sees bare assignment `host = "prod.example.com"`
2. `resolveStrategy = DELEGATE_FIRST` → check `delegate` first
3. `delegate` is the `ServerConfig` instance
4. `ServerConfig` has a `host` property → `cfg.host = "prod.example.com"` ✓

**2.** With `OWNER_FIRST`, if the calling scope has `def host = "something"`, that local variable wins and `cfg.host` is never set. The DSL silently does nothing to the config object — a hard-to-spot bug.

**3.**
- `this` — the enclosing class where the closure was **defined** (fixed at compile time)
- `owner` — the direct enclosing object: either the class or the outer closure (fixed at compile time)
- `delegate` — mutable; the target for unresolved property/method lookups (can be reassigned at runtime)

**4. Pipeline builder:**
```groovy
class Stage { String name }
class Pipeline {
    String       name
    List<Stage>  stages = []
    def stage(String n) { stages << new Stage(name: n) }
}

def pipeline(String name, Closure body) {
    def p = new Pipeline(name: name)
    body.delegate        = p
    body.resolveStrategy = Closure.DELEGATE_FIRST
    body()
    p
}

def p = pipeline("CI") {
    stage "compile"
    stage "test"
    stage "deploy"
}
println p.stages*.name   // [compile, test, deploy]
```

**5.** `DELEGATE_ONLY` would make any reference to the enclosing class's own methods or properties fail with `MissingMethodException`. Code like calling a helper defined in the builder's own class would break.

---

## Q10 — Metaprogramming

**1. Outputs:**
```
Querying by Name = Alice
Querying by Age = 30
```

**2.** `methodMissing` / `propertyMissing` — instance-level; runs at call time; requires changing the class source. `ExpandoMetaClass` — adds methods to an existing class (including JDK classes) without modifying source; changes are global to that class for the JVM session.

Use `methodMissing` for: dynamic method patterns in your own class (e.g., `findBy*`).
Use `ExpandoMetaClass` for: adding methods to classes you don't own.

**3. `DynamicBean`:**
```groovy
class DynamicBean {
    private Map store = [:]
    def propertyMissing(String name)        { store[name] }
    def propertyMissing(String name, value) { store[name] = value }
}
```

**4. Category vs ExpandoMetaClass:**
- `use(Category) { ... }` — methods only visible within the block; thread-local scope; safe for concurrent code
- `ExpandoMetaClass` — global; persists for the lifetime of the MetaClass; affects all threads

For multi-threaded environments, prefer Categories or Traits. `ExpandoMetaClass` modifications are not thread-safe during the modification itself.

**5.** Yes, `"hello".shout()` works in a new thread. `ExpandoMetaClass` changes are global to the class's `MetaClass`, which is shared across all threads. The risk is that modifications are not atomic — modifying while another thread calls the method can cause issues.

**6.** `respondsTo` checks whether an object can respond to a method call (including dynamic methods) without invoking it. More useful than `try/catch` when: checking before a call is cheaper than handling the exception, or in a loop where you want to avoid exception overhead.

---

## Q11 — Traits

**1.** Prints `"B"`. Rule: **last declared trait wins** when multiple traits define the same method. `C implements A, B` → B is last → `B.hello()` is called.

**2. Explicit super call:**
```groovy
class D implements A, B {
    @Override String hello() { A.super.hello() }  // explicitly calls A's version
}
```

**3.** Groovy traits can:
- Have concrete method implementations (Java 8 default methods can too)
- Have **instance fields** (stateful traits) — Java interfaces cannot have instance state
- Use `@TypeChecked` or `@CompileStatic`
- Be composed at runtime (`obj as Trait`)

**4. Runtime trait composition:**
```groovy
def superDog = new Dog() as Flyable
```
Creates a proxy that adds `Flyable` behavior to an existing instance without changing its class. Use case: adding mock behavior to a test double, feature-flagging capabilities at runtime.

**5.** `@Mixin` was a runtime-only, error-prone mechanism that polluted the metaclass globally. Traits are a compile-time, statically-checked, IDE-friendly first-class language feature. `@Mixin` was deprecated in Groovy 2.3 when traits were introduced and removed in Groovy 3.

---

## Q12 — Type Checking

**1.** Groovy's **Meta-Object Protocol (MOP)** — every method call goes through `MetaClass.invokeMethod()` at runtime, which looks up the implementation dynamically. Cost: each call involves metaclass lookup (~5–10× overhead vs direct Java dispatch). For tight loops over millions of records this is significant.

**2. `@TypeChecked`:**
- Catches: type mismatches, undefined methods on known types, wrong argument types
- Cannot catch: calls via `def` variables (type unknown at compile time), dynamic methods added via `ExpandoMetaClass` or `methodMissing`, methods resolved through delegation

**3. `@CompileStatic` adds:**
- Bypasses the MOP entirely — method calls become direct `invokevirtual` / `invokestatic` bytecode
- Performance approaches Java
- Unavailable: `methodMissing`, `propertyMissing`, `ExpandoMetaClass` additions, `use()` categories, dynamic dispatch through `def` variables

**4. Selective application:**
```groovy
class DataPipeline {
    // DSL config method — stays dynamic for delegation to work
    def configure(Closure c) { ... }

    @CompileStatic
    void processRows(List<Map> rows) {   // hot path — compiled static
        rows.each { row ->
            // type-safe operations here
        }
    }
}
```

**5.** At compile time: `@CompileStatic` will **reject** the call if the method is not visible as a declared method on the type. The code won't compile. Workaround: cast to `def` or use `@TypeChecked` instead of `@CompileStatic`.

---

## Discussion Answers

**D1 — Surprises for a Java developer:**
1. `==` calls `equals()`, not reference equality (use `is()` for identity) ✓ pleasant
2. Semicolons and `return` are optional ✓ pleasant
3. `null` is returned for missing map keys (not `NullPointerException`) — pleasant until it silently propagates
4. Groovy truth — `0`, `""`, `[]` are all falsy; can introduce bugs in numeric/boolean logic
5. `String` + `GString` key mismatch in maps — confusing at first

**D2 — When to use each mode:**

| Scenario | Recommendation | Reason |
|---|---|---|
| Jenkins Shared Library DSL | Dynamic | Closure delegation, `methodMissing` patterns everywhere |
| High-throughput data processing | `@CompileStatic` | Near-Java performance; types are known |
| Spock unit test | Dynamic (default) | Spock's `Mock()`, `where:` blocks use dynamic Groovy magic |
| Startup config DSL | Dynamic | User-written closures with delegation |

**D3 — Groovy truth data pipeline bug:**
Classic case: processing a feed where `quantity = 0` is a valid value meaning "item removed from order."

```groovy
def processItem(Map item) {
    def qty = item.quantity
    if (qty) {    // BUG: qty=0 is falsy, so zero-quantity items are silently skipped
        insertLineItem(item)
    }
}
```
Zero-quantity removal records are silently dropped. The fix:
```groovy
if (qty != null) { insertLineItem(item) }
```
This class of bug is especially dangerous because it passes all non-zero tests and the data simply disappears without an error.
