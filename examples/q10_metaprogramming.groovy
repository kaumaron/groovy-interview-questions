// Q10: Metaprogramming
// Run: groovy q10_metaprogramming.groovy

// --- methodMissing: intercept calls to undefined methods ---
class FluentQuery {
    private Map conditions = [:]

    def methodMissing(String name, args) {
        if (name.startsWith("findBy")) {
            def field = name.replace("findBy", "").uncapitalize()
            conditions[field] = args[0]
            return this   // allow chaining
        }
        throw new MissingMethodException(name, this.class, args)
    }

    @Override String toString() { "SELECT * WHERE $conditions" }
}

def q = new FluentQuery()
println q.findByName("Alice").findByStatus("active")
// SELECT * WHERE [name:Alice, status:active]

// --- propertyMissing: intercept access to undefined properties ---
class DynamicMap {
    private Map store = [:]

    def propertyMissing(String name)              { store[name] }
    def propertyMissing(String name, value)       { store[name] = value }
}

def dm = new DynamicMap()
dm.color = "blue"
dm.size  = 42
println dm.color   // blue
println dm.size    // 42
println dm.shape   // null (missing but handled gracefully)

// --- ExpandoMetaClass: add methods to existing classes at runtime ---
String.metaClass.shout = { -> delegate.toUpperCase() + "!!!" }

println "hello".shout()     // HELLO!!!
println "groovy".shout()    // GROOVY!!!

// Add to a specific instance only (via Expando)
def obj = new Expando()
obj.name     = "Agent"
obj.greet    = { "I am $name" }
println obj.greet()         // I am Agent

// --- Categories: scope-limited method additions ---
class StringExtensions {
    static String palindrome(String s) { s + s.reverse() }
    static int wordCount(String s)     { s.split(/\s+/).length }
}

use(StringExtensions) {
    println "race".palindrome()          // racecar
    println "hello world foo".wordCount() // 3
}

// Outside the 'use' block the methods are gone:
try {
    "race".palindrome()
} catch (MissingMethodException e) {
    println "Method gone outside 'use' block: ${e.method}"
}

// --- @Mixin (deprecated in Groovy 3, prefer Traits) ---
// Shown for legacy awareness only

// --- respondsTo / hasProperty guards ---
class Printer {
    def print(String msg) { println msg }
}

def p = new Printer()
println p.metaClass.respondsTo(p, "print")   // [print(String)]
println p.metaClass.respondsTo(p, "fax")     // []  (empty)
