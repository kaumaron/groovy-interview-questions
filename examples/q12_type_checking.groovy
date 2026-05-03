// Q12: Dynamic vs Static Typing — def, @TypeChecked, @CompileStatic
// Run: groovy q12_type_checking.groovy

import groovy.transform.TypeChecked
import groovy.transform.CompileStatic

// --- Dynamic (default Groovy) ---
// Types resolved at runtime via MOP (Meta-Object Protocol)
def dynamicAdd(a, b) { a + b }

println dynamicAdd(1, 2)          // 3  (Integer + Integer)
println dynamicAdd("foo", "bar")  // foobar (String + String)
println dynamicAdd([1], [2])      // [1, 2]  (List + List — works!)

// Duck typing: if it walks like a duck...
def printLength(obj) { println obj.length() }
printLength("hello")    // 5  (String.length)
printLength([1,2,3])    // but List has no length() — throws MissingMethodException at RUNTIME

// --- @TypeChecked: compile-time type checking, still uses MOP ---
@TypeChecked
class TypedCalculator {
    int add(int a, int b) { a + b }

    // The following would fail to COMPILE with @TypeChecked:
    // def broken() { "hello" + 42.unknown() }

    String describe(int n) { "Value is $n" }
}

def tc = new TypedCalculator()
println tc.add(3, 4)       // 7
println tc.describe(99)    // Value is 99

// --- @CompileStatic: like @TypeChecked but also bypasses MOP for performance ---
// Method calls are resolved at compile time (invokedynamic / direct bytecode)
// Cannot use dynamic features like methodMissing inside a @CompileStatic class

@CompileStatic
class FastMath {
    static long factorial(int n) {
        if (n <= 1) return 1L
        return n * factorial(n - 1)
    }

    static double hypotenuse(double a, double b) {
        Math.sqrt(a * a + b * b)
    }
}

println FastMath.factorial(10)          // 3628800
println FastMath.hypotenuse(3.0, 4.0)  // 5.0

// --- Performance comparison note (conceptual) ---
// Dynamic Groovy:    method lookup via MetaClass at every call (~10x overhead vs Java)
// @TypeChecked:      type-safe but still uses some MOP infrastructure
// @CompileStatic:    near-Java performance; direct bytecode dispatch

// --- When NOT to use @CompileStatic ---
// 1. Classes using methodMissing / propertyMissing (metaprogramming)
// 2. DSLs relying on closure delegation resolution at runtime
// 3. Code using 'use()' categories
// Mixed approach: annotate hot-path methods only, leave DSL classes dynamic

// --- Practical tip: mixing in a class ---
class HybridService {
    def dynamicHelper(String name) { "hello $name" }   // dynamic

    @CompileStatic
    long computeHash(String s) {                        // static
        s.chars().asLongStream().sum()
    }
}

def svc = new HybridService()
println svc.dynamicHelper("world")
println svc.computeHash("abc")
