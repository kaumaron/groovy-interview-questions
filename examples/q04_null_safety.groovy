// Q4: Null Safety — Safe Navigation (?.) and Elvis (?:)
// Run: groovy q04_null_safety.groovy

class Address {
    String city
    String zip
}

class User {
    String name
    Address address
}

def alice = new User(name: "Alice", address: new Address(city: "NYC", zip: "10001"))
def bob   = new User(name: "Bob")   // address is null

// --- Safe navigation operator (?.) ---
println alice?.address?.city   // NYC
println bob?.address?.city     // null  (no NullPointerException)
println bob?.address?.city?.toUpperCase()   // null (chain short-circuits)

// --- Elvis operator (?:) ---
println bob?.address?.city ?: "Unknown"    // Unknown
println alice?.address?.city ?: "Unknown"  // NYC

// --- Elvis vs ternary comparison ---
def score = 0
println score ? score : "no score"    // "no score" (0 is falsy!)
println score != null ? score : "no score"  // 0  (explicit null check)
println score ?: "no score"           // "no score" (0 is falsy — same as ternary)

// This is a common gotcha: Elvis uses Groovy truth, not just null check
// Use explicit null check when 0/empty-string are meaningful values

// --- Null-safe method call chains ---
def users = [alice, bob, null]
def cities = users.collect { it?.address?.city ?: "N/A" }
println cities    // [NYC, N/A, N/A]

// --- Safe index operator ---
def list = null
println list?.getAt(0)   // null, no NPE
