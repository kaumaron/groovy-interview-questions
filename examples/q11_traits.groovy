// Q11: Traits
// Run: groovy q11_traits.groovy

// --- Basic trait definition ---
trait Auditable {
    String createdBy
    Date   createdAt = new Date()

    def audit() { "Created by $createdBy at $createdAt" }
}

trait Serializable {
    def toJson() {
        def props = this.class.declaredFields
                        .findAll { !it.synthetic }
                        .collectEntries { f ->
                            f.accessible = true
                            [f.name, f.get(this)]
                        }
        groovy.json.JsonOutput.toJson(props)
    }
}

class Order implements Auditable, Serializable {
    int    id
    String item
    double amount
}

def o = new Order(id: 1, item: "Widget", amount: 49.99, createdBy: "alice")
println o.audit()
println o instanceof Auditable     // true
println o instanceof Serializable  // true

// --- Trait method conflict resolution: last trait wins ---
trait A {
    String hello() { "Hello from A" }
}

trait B {
    String hello() { "Hello from B" }
}

class C implements A, B {}   // B is listed last -> B.hello() wins
println new C().hello()       // Hello from B

class D implements A, B {
    @Override String hello() { A.super.hello() + " + " + B.super.hello() }
}
println new D().hello()       // Hello from A + Hello from B

// --- Traits can have abstract methods ---
trait Validator {
    abstract boolean isValid()

    def validate() {
        if (!isValid()) throw new IllegalStateException("Validation failed")
        println "Valid!"
    }
}

class Email implements Validator {
    String address
    @Override boolean isValid() { address?.contains('@') }
}

new Email(address: "user@example.com").validate()   // Valid!

try {
    new Email(address: "bad-email").validate()
} catch (IllegalStateException e) {
    println e.message   // Validation failed
}

// --- Runtime trait composition ---
trait Flyable {
    def fly() { "I can fly!" }
}

class Dog {}

def superDog = new Dog() as Flyable
println superDog.fly()                // I can fly!
println (superDog instanceof Flyable) // true
