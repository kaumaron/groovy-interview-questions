// Q6: Spread Operator and Ranges
// Run: groovy q06_spread_ranges.groovy

// --- Spread operator (*) — unpacks a list into positional args ---
def add3 = { a, b, c -> a + b + c }
def args  = [10, 20, 30]

println add3(*args)       // 60  — same as add3(10, 20, 30)

// --- Spread in list literals ---
def first  = [1, 2, 3]
def second = [4, 5, 6]
def merged = [*first, *second]
println merged            // [1, 2, 3, 4, 5, 6]

// --- Spread with maps ---
def defaults = [timeout: 30, retries: 3]
def overrides = [*:defaults, timeout: 60]   // merges; timeout overridden
println overrides         // [timeout:60, retries:3]

// --- Inclusive range (..) ---
def r1 = (1..5)
println r1.toList()       // [1, 2, 3, 4, 5]
println r1.contains(5)    // true
println r1.size()         // 5

// --- Exclusive range (..<) ---
def r2 = (1..<5)
println r2.toList()       // [1, 2, 3, 4]  — 5 excluded
println r2.contains(5)    // false

// --- Reverse range ---
def r3 = (5..1)
println r3.toList()       // [5, 4, 3, 2, 1]

// --- Character ranges ---
def letters = ('a'..'e').toList()
println letters           // [a, b, c, d, e]

// --- Ranges in switch ---
def classify = { n ->
    switch (n) {
        case (1..5):   return "low"
        case (6..8):   return "medium"
        case (9..10):  return "high"
        default:       return "out of range"
    }
}
println classify(3)       // low
println classify(7)       // medium
println classify(10)      // high
println classify(11)      // out of range

// --- Ranges in for loop ---
(1..3).each { println "Iteration $it" }

// --- Step ---
println (0..10).step(2).toList()   // [0, 2, 4, 6, 8, 10]  (step is a method, not operator)
