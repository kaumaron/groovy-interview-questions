// Q5: Collection Pipeline Methods
// Run: groovy q05_collections.groovy

def nums = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]

// --- collect (map) ---
def squares = nums.collect { it * it }
println "squares:   $squares"

// --- findAll (filter) ---
def evens = nums.findAll { it % 2 == 0 }
println "evens:     $evens"

// --- find (first match) ---
def firstOver5 = nums.find { it > 5 }
println "firstOver5: $firstOver5"

// --- inject (reduce / fold) ---
def sum  = nums.inject(0) { acc, n -> acc + n }
def product = nums.inject(1) { acc, n -> acc * n }
println "sum:       $sum"
println "product:   $product"

// --- groupBy ---
def grouped = nums.groupBy { it % 3 }
println "groupBy %3: $grouped"

// --- any / every ---
println "any > 9?   ${nums.any  { it > 9  }}"   // true
println "every > 0? ${nums.every{ it > 0  }}"   // true
println "every odd? ${nums.every{ it % 2 }}"    // false

// --- flatten ---
def nested = [[1, 2], [3, [4, 5]], 6]
println "flatten:   ${nested.flatten()}"

// --- unique / sort ---
def messy = [3, 1, 4, 1, 5, 9, 2, 6, 5]
println "unique:    ${messy.unique()}"
println "sorted:    ${messy.sort()}"        // NOTE: sort() mutates in-place!

// --- take / drop / with ---
println "take(3):   ${nums.take(3)}"
println "drop(7):   ${nums.drop(7)}"
println "takeWhile: ${nums.takeWhile { it < 5 }}"

// --- Maps ---
def people = [alice: 30, bob: 25, carol: 35]

def over28 = people.findAll { k, v -> v > 28 }
println "over 28:   $over28"

def ages   = people.collectEntries { k, v -> [k, v + 1] }
println "next year: $ages"

// --- Spread dot operator (*.) ---
def words = ["hello", "world", "groovy"]
println words*.toUpperCase()    // [HELLO, WORLD, GROOVY]
println words*.length()         // [5, 5, 6]
