// Q9: Closure Delegation and the Builder Pattern
// Run: groovy q09_closure_delegation.groovy

// Closure.resolveStrategy controls where property/method lookups go:
//   OWNER_FIRST   (default) — try owner then delegate
//   DELEGATE_FIRST         — try delegate then owner
//   OWNER_ONLY
//   DELEGATE_ONLY

// --- Simple builder using delegation ---
class ServerConfig {
    String  host     = "localhost"
    int     port     = 8080
    boolean ssl      = false
    List<String> allowedIps = []

    def ip(String addr) { allowedIps << addr }

    @Override String toString() {
        "ServerConfig[host=$host, port=$port, ssl=$ssl, allowed=$allowedIps]"
    }
}

def server(Closure c) {
    def cfg = new ServerConfig()
    c.delegate        = cfg
    c.resolveStrategy = Closure.DELEGATE_FIRST
    c()
    return cfg
}

def cfg = server {
    host = "api.example.com"
    port = 443
    ssl  = true
    ip "10.0.0.1"
    ip "10.0.0.2"
}
println cfg

// --- Nested builders ---
class Pipeline {
    String  name
    List steps = []
    def step(String s) { steps << s }
    @Override String toString() { "Pipeline[$name: $steps]" }
}

class CI {
    List<Pipeline> pipelines = []

    def pipeline(String name, Closure c) {
        def p = new Pipeline(name: name)
        c.delegate = p
        c.resolveStrategy = Closure.DELEGATE_FIRST
        c()
        pipelines << p
    }
    @Override String toString() { "CI$pipelines" }
}

def ci = new CI()
ci.pipeline("build") {
    step "compile"
    step "test"
}
ci.pipeline("deploy") {
    step "package"
    step "push"
    step "restart"
}
println ci

// --- Demonstrating OWNER_FIRST vs DELEGATE_FIRST conflict ---
class Target {
    String value = "delegate"
}

class Owner {
    String value = "owner"

    def runWithOwnerFirst() {
        def c = { println value }                          // default OWNER_FIRST
        c.delegate = new Target()
        c()
    }

    def runWithDelegateFirst() {
        def c = {
            delegate.resolveStrategy = Closure.DELEGATE_FIRST
            println value
        }
        c.delegate = new Target()
        c()
    }
}

def o = new Owner()
o.runWithOwnerFirst()     // owner    (default: owner wins)
o.runWithDelegateFirst()  // delegate
