# Groovy Interview Questions
### Senior Developer / Data Engineer

**Setup:** Install Groovy (`brew install groovy` or via [SDKMAN](https://sdkman.io/): `sdk install groovy`), then run any example file:
```
groovy examples/q01_groovy_truth.groovy
```
Or use the online console at **groovyconsole.appspot.com**.

Difficulty: `[E]` Easy · `[M]` Medium · `[H]` Hard

---

## Q1 — Groovy Truth `[E]`
**File:** `examples/q01_groovy_truth.groovy`

Predict the output of each line — `TRUTHY` or `FALSY` — and explain the rule:

```groovy
def check = { label, val -> println "${val ? 'TRUTHY' : 'FALSY'}" }

check(0)
check(1)
check(-1)
check('')
check('0')
check(' ')
check([])
check([0])
check(null)
check(new Object())
```

1. What general rule does Groovy use to evaluate truthiness?
2. How does Groovy truth differ from Java boolean evaluation?
3. Name two cases where Groovy truth behavior could introduce a subtle bug when porting Java code.

---

## Q2 — GStrings and Lazy Evaluation `[E/M]`
**File:** `examples/q02_gstrings.groovy`

```groovy
def name = "World"
def eager = "Hello, $name"
def lazy  = "Hello, ${-> name}"

name = "Universe"

println eager    // A
println lazy     // B
```

1. What does `A` print? What does `B` print? Why are they different?
2. What is the runtime type of `eager`? How does it differ from a Java `String`?
3. Consider this code:
   ```groovy
   def cache = [:]
   def key = "myKey"
   cache["$key"] = "value"
   println cache["myKey"]   // what prints?
   ```
   What is the output and why? How do you fix it?
4. What does `'single quoted $name'` produce vs `"double quoted $name"`?

---

## Q3 — Closures `[M]`
**File:** `examples/q03_closures.groovy`

```groovy
def counter = 0
def inc = { counter++ }

3.times { inc() }
println counter
```

1. What does this print? What does it demonstrate about closures?
2. Explain `it`. When is it available? What is `maximumNumberOfParameters` for a closure that uses `it`?
3. What is the difference between `owner`, `delegate`, and `this` inside a closure?
4. What does `curry()` do? Rewrite the following using curry so that `triple` multiplies by 3:
   ```groovy
   def multiply = { a, b -> a * b }
   def triple   = // your answer
   println triple(7)   // should print 21
   ```
5. What is `Closure.DELEGATE_FIRST` and when would you set it?

---

## Q4 — Null Safety `[E]`
**File:** `examples/q04_null_safety.groovy`

```groovy
class User {
    String name
    Address address
}
class Address { String city }

def bob = new User(name: "Bob")

println bob?.address?.city
println bob?.address?.city ?: "Unknown"
```

1. What does each line print? What exception would equivalent Java code throw?
2. Why might the following be a bug for numeric or boolean fields?
   ```groovy
   def score = 0
   println score ?: "no score"
   ```
   What is the correct way to write a null-check only guard?
3. Given `def users = [alice, null, bob]`, write a one-liner using `?.` and `?:` to collect each user's city, substituting `"N/A"` for missing values.

---

## Q5 — Collection Pipeline `[M]`
**File:** `examples/q05_collections.groovy`

Given:
```groovy
def people = [
    [name: "Alice", age: 32, dept: "Eng"],
    [name: "Bob",   age: 27, dept: "Eng"],
    [name: "Carol", age: 45, dept: "HR"],
    [name: "Dave",  age: 27, dept: "HR"],
]
```

Write Groovy one-liners (using pipeline methods) to:

1. Return the names of everyone in the `"Eng"` department.
2. Return `true` if any person is older than 40.
3. Return a map of `dept → average age` (round to nearest int).
4. Return the total age of all people under 30.
5. Return a list of name strings, sorted and uppercased.
6. What is the difference between `collect` and `collectEntries`? When do you need `collectEntries`?
7. What does the spread-dot operator `*.` do? Rewrite `people.collect { it.name }` using it.

---

## Q6 — Spread Operator and Ranges `[E/M]`
**File:** `examples/q06_spread_ranges.groovy`

```groovy
def add = { a, b, c -> a + b + c }
def nums = [1, 2, 3]
println add(*nums)
```

1. What is `*nums` doing here? What would happen without the `*`?
2. What is the difference between `(1..5)` and `(1..<5)`? What does `(5..1)` produce?
3. Write an expression using a range and `.step()` to produce `[0, 5, 10, 15, 20]`.
4. How can you use a range in a `switch` statement? Write a classifier that maps an integer score to `"F"`, `"C"`, `"B"`, `"A"` using ranges.
5. How do you spread-merge two maps, with the second overriding keys from the first?

---

## Q7 — Regular Expressions `[M]`
**File:** `examples/q07_regex.groovy`

```groovy
def text = "Order #42 placed on 2024-01-15"

def a = text =~ /\d+/
def b = text ==~ /\d+/
def c = text ==~ /.*/
```

1. What are the types of `a`, `b`, and `c`? What is the value of each?
2. Explain the difference between `=~` (find) and `==~` (match). When would each return `true` vs `false`?
3. Write a Groovy expression to extract **all** numbers from `text` as a list. Expected: `["42", "2024", "01", "15"]`.
4. Write a one-liner to replace every 4-digit number in `text` with `"YYYY"`.
5. Given `"2024-01-15" =~ /(\d{4})-(\d{2})-(\d{2})/`, how do you access the year, month, and day capture groups?
6. A colleague writes: `text.findAll { it ==~ /\d+/ }`. It returns single characters, not numbers. What's wrong and how do you fix it?

---

## Q8 — AST Transformations `[M]`
**File:** `examples/q08_ast_transforms.groovy`

```groovy
import groovy.transform.*

@Canonical
class Point {
    int x, y
}

def p1 = new Point(1, 2)
def p2 = new Point(1, 2)
```

1. `@Canonical` is a composed annotation. What three other annotations does it combine, and what does each provide?
2. What does `p1 == p2` return? Would the same be true for a plain Groovy class with no annotations? Why?
3. Describe `@Immutable`. What does it enforce, and what extra method does it generate beyond `@Canonical`?
4. You have a class with 10 constructor parameters. Which AST annotation helps most, and why is it better than a constructor with default values in this scenario?
5. You want to log an object but must **never** include its `password` field in `toString()`. Which annotation and attribute achieve this?
6. `@Delegate` — what does it do? Show a sketch of how you would use it to add logging around an existing `FileWriter` without subclassing it.

---

## Q9 — Closure Delegation and Builders `[H]`
**File:** `examples/q09_closure_delegation.groovy`

```groovy
class ServerConfig {
    String host = "localhost"
    int    port = 8080
}

def server(Closure c) {
    def cfg = new ServerConfig()
    c.delegate        = cfg
    c.resolveStrategy = Closure.DELEGATE_FIRST
    c()
    cfg
}

def cfg = server {
    host = "prod.example.com"
    port = 443
}
```

1. How does `host = "prod.example.com"` inside the closure end up setting `cfg.host`? Walk through the resolution steps.
2. What would happen if `resolveStrategy` were left at the default (`OWNER_FIRST`) and the calling code happened to have a local variable also named `host`?
3. The `Closure` class has three scope-related properties: `this`, `owner`, and `delegate`. Define each one and explain how they differ.
4. Implement a small `pipeline { stage("build") { ... } }` builder using this pattern. The outer `pipeline` closure should accept a name and a body; `stage` should collect stage names into a list on the pipeline object.
5. Groovy's built-in `MarkupBuilder` and `JsonBuilder` both use this delegation pattern. What would break if `resolveStrategy` were `DELEGATE_ONLY`?

---

## Q10 — Metaprogramming `[H]`
**File:** `examples/q10_metaprogramming.groovy`

```groovy
class DynamicFinder {
    def methodMissing(String name, args) {
        if (name.startsWith("findBy"))
            return "Querying by ${name.replace('findBy','')} = ${args[0]}"
        throw new MissingMethodException(name, this.class, args)
    }
}

def df = new DynamicFinder()
println df.findByName("Alice")
println df.findByAge(30)
```

1. What do the two `println` calls output?
2. `methodMissing` vs `ExpandoMetaClass` — when would you use each? What is the key operational difference?
3. What is `propertyMissing`? Write a class `DynamicBean` where any property get/set is stored in an internal `Map`.
4. What is a Groovy Category? How does `use(MyCategory) { ... }` differ from adding a method via `ExpandoMetaClass`? Which is safer in a multi-threaded environment?
5. After `String.metaClass.shout = { -> delegate.toUpperCase() + "!" }`, does `"hello".shout()` work in a new thread? Explain.
6. What does `respondsTo` do and when is it more useful than a simple `try/catch`?

---

## Q11 — Traits `[M]`
**File:** `examples/q11_traits.groovy`

```groovy
trait A { String hello() { "A" } }
trait B { String hello() { "B" } }

class C implements A, B {}
println new C().hello()
```

1. What does this print? What rule determines the winner when two traits define the same method?
2. How do you explicitly call `A`'s version of `hello()` from inside `C`?
3. What can a Groovy `trait` do that a Java `interface` (even with default methods) cannot?
4. What is runtime trait composition (`as Trait`)? Give a realistic use case.
5. How do traits differ from `@Mixin` (which is deprecated)? Why were traits introduced?

---

## Q12 — `@TypeChecked` vs `@CompileStatic` vs Dynamic `[M/H]`
**File:** `examples/q12_type_checking.groovy`

```groovy
def add(a, b) { a + b }

println add(1, 2)         // int addition
println add("x", "y")     // string concat
println add([1], [2])     // list concat
```

1. This method works for three different types without overloads. What Groovy feature makes this possible, and what is the runtime cost?
2. What does `@TypeChecked` change? What can it **not** catch that a statically typed language would catch?
3. What additional guarantee does `@CompileStatic` provide beyond `@TypeChecked`? What dynamic Groovy features become unavailable?
4. You have a performance-critical data transformation loop and a DSL builder class in the same project. How would you selectively apply `@CompileStatic` without breaking the DSL?
5. A `@CompileStatic` method calls a method defined via `ExpandoMetaClass`. What happens at compile time? At runtime?

---

## Discussion Questions

**D1 — Groovy vs Java**
You have a Java developer joining your team who will write Groovy. List five things that will surprise them (positive or negative) in their first week.

**D2 — Practical use cases**
For each scenario, explain whether you'd use dynamic Groovy, `@TypeChecked`, or `@CompileStatic`, and why:
- A Jenkins Shared Library pipeline DSL
- A high-throughput data processing job (millions of rows)
- A unit test written with Spock
- A configuration file DSL loaded at startup

**D3 — Groovy truth bugs**
Describe a real-world data pipeline bug that could be introduced by relying on Groovy truth when processing fields that may be `0`, `""`, or `false` as valid values.
