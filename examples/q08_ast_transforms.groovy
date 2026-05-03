// Q8: AST Transformations
// Run: groovy q08_ast_transforms.groovy

import groovy.transform.*

// --- @Canonical: @ToString + @EqualsAndHashCode + @TupleConstructor ---
@Canonical
class Point {
    int x
    int y
}

def p1 = new Point(1, 2)
def p2 = new Point(1, 2)
def p3 = new Point(3, 4)

println p1           // Point(1, 2)   — from @ToString
println p1 == p2     // true          — from @EqualsAndHashCode
println p1 == p3     // false
println p1.hashCode() == p2.hashCode()  // true

// --- @Immutable: makes the class deeply immutable ---
@Immutable
class Color {
    int r, g, b
}

def red = new Color(255, 0, 0)
println red

try {
    red.r = 100   // throws ReadOnlyPropertyException
} catch (ReadOnlyPropertyException e) {
    println "Cannot mutate @Immutable: ${e.message}"
}

// @Immutable also generates equals, hashCode, toString, and a copy method
def lightRed = red.copyWith(r: 200)
println lightRed    // Color(200, 0, 0)

// --- @Builder ---
@Builder
class Config {
    String host
    int    port
    boolean ssl
}

def cfg = Config.builder()
               .host("api.example.com")
               .port(443)
               .ssl(true)
               .build()
println cfg.host   // api.example.com
println cfg.ssl    // true

// --- @Delegate ---
class Printer {
    def print(String msg) { println "PRINT: $msg" }
    def println(String msg) { println "PRINTLN: $msg" }
}

class LoggingPrinter {
    @Delegate Printer printer = new Printer()
    def log(String msg) { print("[LOG] $msg") }
}

def lp = new LoggingPrinter()
lp.log("hello")      // delegates log -> print -> Printer.print

// --- @ToString options ---
@ToString(includeNames = true, excludes = ['password'])
class Credentials {
    String username
    String password
    String role
}

def creds = new Credentials(username: "admin", password: "s3cr3t", role: "ADMIN")
println creds    // Credentials(username:admin, role:ADMIN)  — password excluded
