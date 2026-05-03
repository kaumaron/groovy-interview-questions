// Q1: Groovy Truth
// Run: groovy q01_groovy_truth.groovy

def check = { label, val -> println "$label (${val.inspect()}) => ${val ? 'TRUTHY' : 'FALSY'}" }

// Numbers
check("0",          0)
check("1",          1)
check("-1",        -1)

// Strings
check("''",         '')
check("'0'",       '0')
check("' '",       ' ')

// Collections
check("[]",         [])
check("[0]",       [0])
check("[null]", [null])

// Maps
check("[:]",       [:])
check("[a:1]",  [a:1])

// Null and special
check("null",    null)

// Objects — any non-null object is truthy
class Box { int value }
check("new Box(value:0)", new Box(value: 0))   // truthy — non-null object

// Regex matcher — truthy if at least one match
def m = "hello" =~ /e/
check("'hello' =~ /e/", m)

def m2 = "hello" =~ /z/
check("'hello' =~ /z/", m2)
