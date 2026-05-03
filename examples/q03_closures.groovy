// Q3: Closures
// Run: groovy q03_closures.groovy

// --- Part A: implicit 'it' vs explicit parameter ---
def double1 = { it * 2 }
def double2 = { x -> x * 2 }

println double1(5)   // 10
println double2(5)   // 10

println double1.maximumNumberOfParameters  // 1
println double2.maximumNumberOfParameters  // 1

// --- Part B: multi-parameter ---
def add = { a, b -> a + b }
println add(3, 4)                          // 7
println add.maximumNumberOfParameters      // 2

// --- Part C: closures capture their enclosing scope ---
def counter = 0
def increment = { counter++ }
increment(); increment(); increment()
println counter   // 3  (counter is shared, not copied)

// --- Part D: currying ---
def multiply = { a, b -> a * b }
def triple   = multiply.curry(3)
def quadruple = multiply.rcurry(4)    // binds the RIGHT parameter

println triple(5)       // 15
println quadruple(5)    // 20  (5 * 4)

// --- Part E: owner vs delegate vs this ---
class Foo {
    def value = "Foo"
    def getClosure() {
        return {
            println "this    = ${this.class.simpleName}"    // Foo
            println "owner   = ${owner.class.simpleName}"   // Foo (the enclosing class)
            println "delegate = ${delegate.class.simpleName}" // Foo (default = owner)
        }
    }
}

new Foo().getClosure().call()

// --- Part F: changing delegate (how builders work) ---
class Config {
    int timeout = 30
    String host = "localhost"
}

def cfg = new Config()
def configure = {
    timeout = 60
    host = "prod.example.com"
}
configure.delegate = cfg
configure.resolveStrategy = Closure.DELEGATE_FIRST
configure()

println cfg.timeout   // 60
println cfg.host      // prod.example.com
