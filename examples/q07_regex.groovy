// Q7: Regular Expressions
// Run: groovy q07_regex.groovy

// --- Three regex operators ---
// ~'pattern'   → compile a Pattern
// =~            → find  (Matcher; truthy if ≥1 match)
// ==~           → match (boolean; true only if ENTIRE string matches)

def text = "The order #ORD-2024-001 was shipped on 2024-03-15"

// --- =~ (find) ---
def finder = text =~ /\d{4}-\d{2}-\d{2}/
println finder.class.simpleName    // Matcher
println finder ? "found date" : "no date"    // found date
println finder[0]                  // 2024-03-15 (first match)

// Find all matches
def allDates = (text =~ /\d{4}-\d{2}-\d{2}/).collect { it }
println allDates                   // [2024-03-15]  (only one date here)

// --- ==~ (full match) ---
println "2024-03-15" ==~ /\d{4}-\d{2}-\d{2}/   // true  (whole string matches)
println "today is 2024-03-15" ==~ /\d{4}-\d{2}-\d{2}/  // false (extra chars)

// --- Capture groups ---
def dateLine = "Shipped: 2024-03-15"
def m = dateLine =~ /(\d{4})-(\d{2})-(\d{2})/
if (m) {
    println "Full match: ${m[0][0]}"   // 2024-03-15
    println "Year:       ${m[0][1]}"   // 2024
    println "Month:      ${m[0][2]}"   // 03
    println "Day:        ${m[0][3]}"   // 15
}

// --- replaceAll with closure ---
def masked = "Call 555-1234 or 555-5678 for help"
def result = masked.replaceAll(/\d{3}-\d{4}/) { match -> "***-****" }
println result    // Call ***-**** or ***-**** for help

// --- Compiled pattern (~) for reuse ---
def emailPattern = ~/^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$/
println ("user@example.com" ==~ emailPattern)     // true
println ("not-an-email"     ==~ emailPattern)     // false

// --- String.find and String.findAll ---
def words = "one two three four five"
println words.findAll { it ==~ /\w{4}/ }   // [t, w, o, ...]  -- iterates chars!

// Correct approach — split first, then filter
println words.split(' ').findAll { it ==~ /\w{4}/ }  // [four, five]

// Or use the Matcher form
println (words =~ /\b\w{4}\b/).collect { it }   // [four, five]
