// Q2: GStrings, Interpolation, and Lazy Evaluation
// Run: groovy q02_gstrings.groovy

// --- Part A: single vs double quotes ---
def name = "World"
def gstr  = "Hello, $name!"      // GString — interpolation happens
def sstr  = 'Hello, $name!'      // Plain String — no interpolation

println gstr.class.simpleName    // GStringImpl
println sstr.class.simpleName    // String
println gstr                     // Hello, World!
println sstr                     // Hello, $name!

// --- Part B: expressions in GStrings ---
def a = 4
def b = 5
println "Sum of $a and $b is ${a + b}"
println "Type: ${a.class.simpleName}"

// --- Part C: eager vs lazy evaluation ---
def city = "London"
def eager = "City: $city"        // city value captured NOW
def lazy  = "City: ${-> city}"   // closure re-evaluates each time

city = "Paris"

println eager   // City: London  (captured at creation)
println lazy    // City: Paris   (closure re-evaluates)

// --- Part D: GString ≠ String in maps ---
def key = "hello"
def map = [:]
map["hello"] = 42

println map["hello"]      // 42
println map["$key"]       // null — GString key does not equal String key
println map[key]          // 42
println map["$key" as String] // 42 — explicit coercion fixes it

// --- Part E: multiline ---
def multi = """\
    Line one
    Line two
    """
println multi
