package com.vsdroid.app.data.repository

import com.vsdroid.app.data.model.ChatMessage

/**
 * On-device assistant — runs fully inside the app, no network or API key needed.
 *
 * Handles code-related questions, general programming knowledge, syntax help,
 * and acts as a guided coding assistant.
 */
object OnDeviceAssistant {

    fun reply(systemPrompt: String, messages: List<ChatMessage>, lang: String = "en"): String {
        val lastUser = messages.lastOrNull { it.role.name == "USER" }?.content.orEmpty()
        val lower = lastUser.lowercase().trim()
        val codeBlock = extractFirstCodeBlock(lastUser)

        // Code actions (require code context or explicit ask)
        if ((lower.contains("explain") || lower.contains("what does this") || lower.contains("o que faz")) && codeBlock != null)
            return explainCode(codeBlock, lang)
        if ((lower.contains("bug") || lower.contains("erro") || lower.contains("error") || lower.contains("fix")) && codeBlock != null)
            return bugChecklist(codeBlock, lang)
        if ((lower.contains("refactor") || lower.contains("improve") || lower.contains("melhorar")) && codeBlock != null)
            return refactorTips(codeBlock, lang)
        if ((lower.contains("test") || lower.contains("unit test") || lower.contains("teste")))
            return testTips(codeBlock, lang)
        if ((lower.contains("optimiz") || lower.contains("otimiz") || lower.contains("performance") || lower.contains("slow") || lower.contains("lento")) && codeBlock != null)
            return optimizeTips(codeBlock, lang)
        if ((lower.contains("comment") || lower.contains("document") || lower.contains("comentar")))
            return commentTips(codeBlock, lang)

        // Syntax / how-to help
        if (lower.contains("syntax") || lower.contains("sintaxe") || lower.contains("how to write") || lower.contains("como escrever"))
            return syntaxHelp(lower, lang)
        if (lower.contains("what is") || lower.contains("o que é") || lower.contains("what's the difference") || lower.contains("qual a diferença"))
            return conceptAnswer(lower, lang)

        // General coding knowledge
        return generalKnowledge(lower, lastUser, lang)
    }

    private fun t(en: String, pt: String, lang: String): String = if (lang == "pt") pt else en

    // ── GENERAL KNOWLEDGE ────────────────────────────────────────────────────

    private fun generalKnowledge(lower: String, original: String, lang: String): String {
        // --- Popular programming languages ---
        if (lower.containsAny("most used", "most popular", "best language", "top language",
                "mais usado", "mais popular", "melhor linguagem", "linguagem mais")) {
            return """
**Most Used Programming Languages (2024-2025)**

According to TIOBE Index and GitHub surveys:

1. **Python** — Most popular overall. Dominates AI/ML, data science, scripting, and web backends.
2. **JavaScript** — #1 for web dev. Runs in every browser and on servers via Node.js.
3. **Java** — Top in enterprise backends, Android (legacy), and large-scale systems.
4. **TypeScript** — JavaScript with static types. Rapidly growing in web and backend.
5. **C/C++** — Systems programming, gaming engines, embedded, performance-critical code.
6. **C#** — Microsoft .NET ecosystem, game dev (Unity), enterprise Windows apps.
7. **Kotlin** — Modern Android development, JVM backend.
8. **Go** — Cloud-native services, high-performance microservices, CLI tools.
9. **Rust** — Systems programming with memory safety, WebAssembly, OS development.
10. **PHP** — Still powers ~77% of websites (WordPress, Laravel).

**For beginners**: Python is the best starting point — clean syntax and huge community.
**For jobs**: JavaScript/TypeScript (#1 demand), Java, Python, C#.
**For mobile**: Kotlin (Android), Swift (iOS).
""".trimIndent()
        }

        // --- What language to learn ---
        if (lower.containsAny("should i learn", "what language", "qual linguagem", "devo aprender", "start with", "começar")) {
            return """
**Which language should you learn?**

It depends on your goal:

| Goal | Recommended Language |
|------|---------------------|
| AI / Data Science | **Python** |
| Web Front-end | **HTML + CSS + JavaScript** |
| Web Back-end | **Node.js, Python, Java, C#** |
| Android apps | **Kotlin** |
| iOS apps | **Swift** |
| Games | **C# (Unity), C++ (Unreal)** |
| Systems/embedded | **C, C++, Rust** |
| Cloud / DevOps | **Go, Python, Bash** |
| General purpose | **Python** (easy) or **Java** (strict) |

**Beginner tip**: Start with **Python**. It has the cleanest syntax, biggest community, and opens doors in almost every area.
""".trimIndent()
        }

        // --- OOP ---
        if (lower.containsAny("oop", "object oriented", "orientada a objetos", "class", "inheritance", "herança")) {
            return """
**Object-Oriented Programming (OOP)**

The four pillars:

1. **Encapsulation** — Bundle data + methods in a class; hide internal state.
   ```kotlin
   class BankAccount(private var balance: Double) {
       fun deposit(amount: Double) { balance += amount }
       fun getBalance() = balance
   }
   ```

2. **Inheritance** — A class reuses/extends another class.
   ```kotlin
   open class Animal(val name: String) { open fun speak() = "..." }
   class Dog(name: String) : Animal(name) { override fun speak() = "Woof!" }
   ```

3. **Polymorphism** — One interface, many implementations.

4. **Abstraction** — Expose only what the caller needs; hide complexity.

OOP languages: Java, Kotlin, Python, C++, C#, Swift.
""".trimIndent()
        }

        // --- Algorithms ---
        if (lower.containsAny("algorithm", "algoritmo", "sorting", "ordenação", "big o", "complexity", "complexidade")) {
            return """
**Common Algorithms & Complexity**

**Sorting**
| Algorithm | Best | Average | Worst | Stable |
|-----------|------|---------|-------|--------|
| Bubble Sort | O(n) | O(n²) | O(n²) | ✅ |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | ✅ |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | ❌ |
| Heap Sort | O(n log n) | O(n log n) | O(n log n) | ❌ |

**Search**
- **Linear search**: O(n)
- **Binary search**: O(log n) — requires sorted input

**Big O common cases**
- O(1) — constant (array access, hashmap lookup)
- O(log n) — binary search, tree ops
- O(n) — single loop
- O(n log n) — efficient sorts
- O(n²) — nested loops
- O(2ⁿ) — exponential (naive recursion, combinatorics)

Prefer O(n log n) or better for large datasets.
""".trimIndent()
        }

        // --- Git ---
        if (lower.containsAny("git", "github", "commit", "branch", "merge", "pull request", "rebase")) {
            return """
**Git Essentials**

```bash
git init                        # New repo
git clone <url>                 # Clone remote

git status                      # Check changes
git add .                       # Stage all
git commit -m "message"         # Commit

git branch <name>               # Create branch
git checkout <name>             # Switch branch
git checkout -b <name>          # Create + switch

git pull origin main            # Pull latest
git push origin <branch>        # Push changes

git merge <branch>              # Merge into current
git rebase main                 # Rebase onto main

git log --oneline               # Compact history
git diff                        # Show unstaged changes

git stash                       # Save temp work
git stash pop                   # Restore stash
```

**Good commit practice**: small, atomic commits with present-tense verbs: `"Fix null pointer in login"`, not `"changes"`.
""".trimIndent()
        }

        // ---  API / REST ---
        if (lower.containsAny("rest", "api", "http", "endpoint", "json", "request", "response")) {
            return """
**REST API Basics**

HTTP methods:
- `GET` — Read data (no body)
- `POST` — Create resource (body = data)
- `PUT` — Replace resource
- `PATCH` — Partial update
- `DELETE` — Remove resource

Status codes:
- `200 OK` — Success
- `201 Created` — Resource created
- `400 Bad Request` — Invalid input
- `401 Unauthorized` — Auth required
- `403 Forbidden` — Auth failed
- `404 Not Found` — Resource doesn't exist
- `500 Internal Server Error` — Server crash

**Good API design**:
- Use nouns, not verbs: `/users/42` not `/getUser?id=42`
- Return consistent JSON: `{ "data": {...}, "error": null }`
- Version your API: `/v1/users`
- Always validate input server-side
""".trimIndent()
        }

        // --- Database / SQL ---
        if (lower.containsAny("sql", "database", "query", "select", "table", "join", "base de dados")) {
            return """
**SQL Quick Reference**

```sql
-- Create table
CREATE TABLE users (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    age  INTEGER
);

-- Insert
INSERT INTO users (name, age) VALUES ('Alice', 30);

-- Query
SELECT * FROM users WHERE age > 18 ORDER BY name;

-- Update
UPDATE users SET age = 31 WHERE id = 1;

-- Delete
DELETE FROM users WHERE id = 1;

-- Join
SELECT u.name, o.total
FROM users u
INNER JOIN orders o ON u.id = o.user_id;

-- Aggregate
SELECT COUNT(*), AVG(age), MAX(age) FROM users;
```

**JOIN types**:
- `INNER JOIN` — only matching rows
- `LEFT JOIN` — all left rows + matching right
- `RIGHT JOIN` — all right rows + matching left
- `FULL OUTER JOIN` — all rows from both
""".trimIndent()
        }

        // --- Python specific ---
        if (lower.containsAny("python", "pip", "numpy", "pandas", "flask", "django", "list comprehension")) {
            return """
**Python Quick Reference**

```python
# Variables & types
x = 10; s = "hello"; lst = [1,2,3]; d = {"a": 1}

# Functions
def greet(name: str) -> str:
    return f"Hello, {name}!"

# List comprehension
squares = [x**2 for x in range(10) if x % 2 == 0]

# Lambda
add = lambda a, b: a + b

# Classes
class Animal:
    def __init__(self, name: str):
        self.name = name
    def speak(self) -> str:
        return "..."

# File I/O
with open("file.txt", "r") as f:
    content = f.read()

# Error handling
try:
    result = 1 / 0
except ZeroDivisionError as e:
    print(f"Error: {e}")

# Popular libraries
# pip install numpy pandas matplotlib requests flask
import requests
r = requests.get("https://api.example.com/data")
data = r.json()
```
""".trimIndent()
        }

        // --- JavaScript / TypeScript ---
        if (lower.containsAny("javascript", "typescript", "js", "ts", "node", "react", "async", "promise", "callback")) {
            return """
**JavaScript / TypeScript Quick Reference**

```javascript
// Variables
const x = 10;       // immutable binding
let y = "hello";    // mutable

// Arrow functions
const add = (a, b) => a + b;

// Destructuring
const { name, age } = user;
const [first, ...rest] = arr;

// Async/Await
async function fetchData(url) {
    try {
        const res = await fetch(url);
        const data = await res.json();
        return data;
    } catch (err) {
        console.error(err);
    }
}

// Spread
const merged = { ...obj1, ...obj2 };
const copy = [...arr1, ...arr2];

// Optional chaining
const city = user?.address?.city ?? "Unknown";

// Array methods
const doubled = arr.map(x => x * 2);
const evens   = arr.filter(x => x % 2 === 0);
const sum     = arr.reduce((acc, x) => acc + x, 0);
```

**TypeScript** adds static types:
```typescript
interface User { name: string; age: number }
function greet(user: User): string {
    return `Hello, ${'$'}{user.name}`;
}
```
""".trimIndent()
        }

        // --- Kotlin / Android ---
        if (lower.containsAny("kotlin", "android", "compose", "jetpack", "coroutine", "flow", "viewmodel")) {
            return """
**Kotlin Quick Reference**

```kotlin
// Nullability
val name: String? = null
val length = name?.length ?: 0   // Safe call + Elvis

// Data class
data class User(val id: Int, val name: String)

// Smart cast
if (obj is String) println(obj.length)

// Extension function
fun String.titleCase() = split(" ")
    .joinToString(" ") { it.replaceFirstChar(Char::uppercase) }

// Coroutines
viewModelScope.launch {
    val data = withContext(Dispatchers.IO) { fetchFromNetwork() }
    _uiState.value = data
}

// Collections
val squares = (1..10).map { it * it }
val evens   = numbers.filter { it % 2 == 0 }

// Scope functions
user?.let { u -> println(u.name) }
val result = buildString { append("Hello"); append("!") }
```

**Jetpack Compose** (Android UI):
```kotlin
@Composable
fun Greeting(name: String) {
    Text(text = "Hello, ${'$'}name!", style = MaterialTheme.typography.bodyLarge)
}
```
""".trimIndent()
        }

        // --- Debugging tips ---
        if (lower.containsAny("debug", "depurar", "breakpoint", "stack trace", "null pointer", "crash")) {
            return """
**Debugging Guide**

**General process**:
1. Read the error message and **stack trace** top-to-bottom
2. Find the first line in *your* code (skip library frames)
3. Check input values before the crash line with logs/breakpoint
4. Reproduce with the smallest possible input
5. Fix, verify, add a test to prevent regression

**Common errors & causes**:
| Error | Cause |
|-------|-------|
| NullPointerException | Variable is null when accessed |
| IndexOutOfBounds | Accessing array/list beyond its size |
| ClassCastException | Casting to wrong type |
| StackOverflowError | Infinite recursion |
| ConcurrentModification | Modifying collection while iterating |

**Good practices**:
- Add `Log.d("TAG", "value=${'$'}var")` or `println()` at key points
- Use `try-catch` at system boundaries to show meaningful errors
- Read error messages carefully — they tell you exactly what went wrong
- Google the exact error message in quotes
""".trimIndent()
        }

        // --- Data structures ---
        if (lower.containsAny("data structure", "estrutura de dados", "list", "array", "map", "set", "stack", "queue", "linked list", "tree")) {
            return """
**Data Structures Overview**

| Structure | Access | Insert | Delete | Use case |
|-----------|--------|--------|--------|----------|
| Array | O(1) | O(n) | O(n) | Random access, fixed size |
| Linked List | O(n) | O(1) | O(1) | Frequent insert/delete |
| Stack | O(1) top | O(1) | O(1) | Undo, expression parsing |
| Queue | O(1) front | O(1) | O(1) | BFS, task scheduling |
| HashMap | O(1) avg | O(1) avg | O(1) avg | Key-value lookup |
| HashSet | O(1) avg | O(1) avg | O(1) avg | Uniqueness, membership |
| Binary Tree | O(log n) | O(log n) | O(log n) | Sorted data, search |
| Priority Queue | O(log n) | O(log n) | O(log n) | Scheduling, Dijkstra |

**When to use what**:
- Need fast lookup by key? → `HashMap`
- Need unique items? → `HashSet`
- Need ordered/sorted data? → `TreeMap` / sorted list
- Need LIFO (last-in first-out)? → `Stack`
- Need FIFO (first-in first-out)? → `Queue`
""".trimIndent()
        }

        // --- Design patterns ---
        if (lower.containsAny("design pattern", "padrão de design", "singleton", "factory", "observer", "mvvm", "mvc", "repository pattern")) {
            return """
**Common Design Patterns**

**Creational**
- **Singleton** — Only one instance exists (e.g., database connection)
- **Factory** — Create objects without specifying exact class
- **Builder** — Step-by-step object construction (`AlertDialog.Builder`)

**Structural**
- **Repository** — Abstracts data access; hides whether data comes from network/DB/cache
- **Adapter** — Converts one interface to another
- **Decorator** — Adds behavior without changing class

**Behavioral**
- **Observer** — Notify listeners when state changes (Kotlin `Flow`, LiveData)
- **Strategy** — Swap algorithms at runtime
- **Command** — Encapsulate actions as objects (undo/redo)

**Architectural**
- **MVVM** (Model-View-ViewModel) — Android standard; ViewModel holds UI state, View observes
- **MVC** — Web standard; Controller processes requests
- **Clean Architecture** — Separate domain, data, and presentation layers
""".trimIndent()
        }

        // Fallback — helpful redirect
        return buildString {
            appendLine(t("**On-device AI** - I can answer programming questions without internet.", "**IA local** - Posso responder perguntas de programacao sem internet.", lang))
            appendLine()
            appendLine(t("I understand topics like:", "Eu entendo topicos como:", lang))
            appendLine(t("- Most popular languages, which to learn", "- Linguagens mais populares e qual aprender", lang))
            appendLine("- Python, JavaScript, TypeScript, Kotlin, Java, C++")
            appendLine(t("- OOP, algorithms, data structures, design patterns", "- POO, algoritmos, estruturas de dados, design patterns", lang))
            appendLine("- REST APIs, SQL, Git")
            appendLine(t("- Debugging, code explanation, bug finding, refactoring", "- Debug, explicacao de codigo, encontrar bugs, refatoracao", lang))
            appendLine()
            appendLine(t("To get code-specific help, include your code in a fenced block:", "Para ajuda especifica de codigo, inclui o codigo num bloco:", lang))
            appendLine("```python")
            appendLine("# your code here")
            appendLine("```")
            appendLine()
            appendLine(t("Then ask: *explain this*, *find bugs*, *refactor*, *optimize*, etc.", "Depois pede: *explica isto*, *encontra bugs*, *refatora*, *otimiza*, etc.", lang))
            appendLine()
            appendLine(t("**For better AI responses**: configure an API key in Settings -> AI Assistant (supports OpenAI, Groq, local Ollama).", "**Para respostas melhores da IA**: configura uma API key em Settings -> AI Assistant (suporta OpenAI, Groq, Ollama local).", lang))
        }
    }

    private fun syntaxHelp(lower: String, lang: String): String {
        return when {
            lower.containsAny("python for", "for loop python", "loop python") -> """
**Python — for loop**
```python
for item in collection:
    print(item)

for i in range(10):          # 0-9
    print(i)

for i, val in enumerate(lst):
    print(f"{i}: {val}")

# List comprehension (compact)
squares = [x**2 for x in range(10)]
```""".trimIndent()

            lower.containsAny("python class", "class python") -> """
**Python — class**
```python
class Animal:
    def __init__(self, name: str, sound: str):
        self.name = name
        self.sound = sound

    def speak(self) -> str:
        return f"{self.name} says {self.sound}!"

    def __repr__(self) -> str:
        return f"Animal({self.name!r})"

class Dog(Animal):
    def __init__(self, name: str):
        super().__init__(name, "Woof")

dog = Dog("Rex")
print(dog.speak())  # Rex says Woof!
```""".trimIndent()

            lower.containsAny("kotlin class", "kotlin data class") -> """
**Kotlin — class & data class**
```kotlin
// Regular class
class Person(val name: String, var age: Int) {
    fun greet() = "Hi, I'm ${'$'}name"
}

// Data class — auto equals/hashCode/copy/toString
data class Point(val x: Int, val y: Int)

val p1 = Point(1, 2)
val p2 = p1.copy(y = 10)
```""".trimIndent()

            lower.containsAny("javascript function", "js function", "arrow function") -> """
**JavaScript — functions**
```javascript
// Named function (hoisted)
function add(a, b) { return a + b; }

// Arrow function
const multiply = (a, b) => a * b;

// Default parameters
const greet = (name = "World") => `Hello, ${'$'}{name}!`;

// Rest parameters
const sum = (...nums) => nums.reduce((a, b) => a + b, 0);

// Async function
const fetchUser = async (id) => {
    const res = await fetch(`/users/${'$'}{id}`);
    return res.json();
};
```""".trimIndent()

            else -> if (lang == "pt") """
**Ajuda de sintaxe** - se mais especifico! Exemplos:
- "sintaxe for loop em Python"
- "como escrever uma classe em Kotlin"
- "sintaxe de arrow function em JavaScript"
- "sintaxe de JOIN em SQL"
- "como escrever async/await em JavaScript"
""".trimIndent() else """
**Syntax help** - be more specific! Examples:
- "Python for loop syntax"
- "how to write a class in Kotlin"
- "JavaScript arrow function syntax"
- "SQL JOIN syntax"
- "how to write async/await in JavaScript"
""".trimIndent()
        }
    }

    private fun conceptAnswer(lower: String, lang: String): String {
        return when {
            lower.containsAny("val var kotlin", "val vs var", "val and var") -> """
**Kotlin: `val` vs `var`**

- `val` — **immutable** reference (like Java `final`). The reference can't be reassigned, but the object it points to may still be mutable.
- `var` — **mutable** reference. Can be reassigned.

```kotlin
val name = "Alice"     // immutable — name = "Bob" would fail
var age = 30           // mutable
age = 31               // ✅ OK

val list = mutableListOf(1, 2, 3)
list.add(4)            // ✅ OK — list content is mutable
// list = mutableListOf() // ❌ fails — reference is val
```

**Best practice**: use `val` by default; only use `var` when you truly need to reassign.
""".trimIndent()

            lower.containsAny("class interface abstract", "abstract class vs interface", "class vs interface") -> """
**Abstract class vs Interface**

| | Abstract class | Interface |
|--|----------------|-----------|
| State (fields) | ✅ Can have | ❌ No (or default only) |
| Constructors | ✅ Yes | ❌ No |
| Multiple inheritance | ❌ One only | ✅ Many |
| Default methods | ✅ Yes | ✅ Yes (in modern languages) |
| Use case | Shared base behavior | Define a contract/capability |

**Rule of thumb**: if it IS-A relationship → abstract class. If it CAN-DO → interface.
```kotlin
abstract class Shape { abstract fun area(): Double }
interface Drawable { fun draw() }

class Circle(val r: Double) : Shape(), Drawable {
    override fun area() = Math.PI * r * r
    override fun draw() { /* render */ }
}
```""".trimIndent()

            lower.containsAny("stack heap memory", "stack vs heap") -> """
**Stack vs Heap Memory**

| | Stack | Heap |
|--|-------|------|
| Size | Small (1-8 MB) | Large (limited by RAM) |
| Allocation | Automatic (LIFO) | Manual / GC |
| Speed | Very fast | Slower |
| Lifetime | Function scope | Until freed / GC collected |
| Stores | Local vars, function calls | Objects, dynamic data |
| Error | StackOverflowError | OutOfMemoryError |

**Stack**: function call frames, local primitive variables.
**Heap**: objects (`new Object()`), arrays, anything that outlives a function call.

In Kotlin/Java: primitives in local vars → stack; objects → heap; the *reference* lives on the stack.
""".trimIndent()

            lower.containsAny("mutable immutable", "mutable vs immutable") -> """
**Mutable vs Immutable**

- **Immutable** — object state cannot change after creation. Thread-safe, easier to reason about.
- **Mutable** — state can change in place. More efficient for frequent updates.

```kotlin
// Immutable
val list = listOf(1, 2, 3)      // can't add/remove
val map  = mapOf("a" to 1)

// Mutable
val mList = mutableListOf(1, 2, 3)
mList.add(4)                     // OK
```

**Best practices**:
- Prefer immutable by default
- Pass immutable types across API boundaries
- Use mutable only in local computation or state holders (ViewModel)
""".trimIndent()

            else -> generalKnowledge(lower, lower, lang)
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it, ignoreCase = true) }

    // ── CODE ANALYSIS ─────────────────────────────────────────────────────────

    private fun extractFirstCodeBlock(text: String): String? {
        val start = text.indexOf("```")
        if (start < 0) return null
        val end = text.indexOf("```", start + 3)
        if (end < 0) return null

        val raw = text.substring(start + 3, end).trim()
        val lines = raw.lines()
        if (lines.isEmpty()) return null

        val maybeLang = lines.first().trim()
        val body = if (maybeLang.matches(Regex("[a-zA-Z0-9_+-]{1,20}"))) {
            lines.drop(1).joinToString("\n")
        } else {
            raw
        }
        return body.trim().ifBlank { null }
    }

    private fun explainCode(code: String, lang: String): String {
        val lineCount = code.lines().size
        val hasLoop = code.contains("for(") || code.contains("for ") || code.contains("while")
        val hasCondition = code.contains("if") || code.contains("when") || code.contains("switch")
        val hasFunction = code.contains("fun ") || code.contains("def ") || code.contains("function ") || code.contains("class ")
        val hasReturn = code.contains("return ")
        val hasAsync = code.contains("async") || code.contains("suspend")
        val hasLambda = code.contains("->") || code.contains("=>") || code.contains("lambda")

        return buildString {
            appendLine(t("**Code Analysis**", "**Analise do Codigo**", lang))
            appendLine()
            appendLine(t("Structure ($lineCount lines):", "Estrutura ($lineCount linhas):", lang))
            if (hasFunction) appendLine(t("- Defines or uses a function/class", "- Define ou usa funcao/classe", lang))
            if (hasLoop) appendLine(t("- Contains iteration (loop)", "- Contem iteracao (loop)", lang))
            if (hasCondition) appendLine(t("- Contains decision logic (conditionals)", "- Contem logica de decisao (condicionais)", lang))
            if (hasReturn) appendLine(t("- Returns a computed result", "- Retorna um resultado calculado", lang))
            if (hasAsync) appendLine(t("- Runs asynchronous/concurrent operations", "- Executa operacoes assincronas/concorrrentes", lang))
            if (hasLambda) appendLine(t("- Uses lambda/anonymous functions", "- Usa funcoes lambda/anonimas", lang))
            appendLine()
            appendLine(t("**Logic flow**: reads inputs -> applies conditional/looping logic -> produces output.", "**Fluxo logico**: le entradas -> aplica logica condicional/de repeticao -> produz saida.", lang))
            appendLine()
            appendLine(t("For deeper analysis (step-by-step line explanation), configure an AI API in Settings -> AI Assistant.", "Para uma analise detalhada (linha a linha), configura uma API de IA em Settings -> AI Assistant.", lang))
        }
    }

    private fun bugChecklist(code: String?, lang: String): String {
        val points = if (lang == "pt") mutableListOf(
            "Verifica entrada nula/vazia antes de usar.",
            "Confirma limites de indices em arrays/listas (sem off-by-one).",
            "Garante que todos os caminhos retornam valor (sem `return` em falta).",
            "Confirma condicoes de termino dos loops.",
            "Verifica overflow de inteiros em numeros grandes.",
            "Valida entradas externas (utilizador, API).",
            "Garante fecho de recursos (ficheiros, ligacoes).",
        ) else mutableListOf(
            "Check null/empty input before using it.",
            "Verify array/list index bounds (no off-by-one errors).",
            "Ensure all code paths return a value (no missing `return`).",
            "Confirm loop termination conditions are correct.",
            "Check for integer overflow on large numbers.",
            "Validate external inputs (user input, API responses).",
            "Ensure resources (files, connections) are closed after use.",
        )
        if (!code.isNullOrBlank()) {
            if (code.contains("print(")) points.add(t("Verify debug prints aren't masking logic errors.", "Confirma se prints de debug nao estao a mascarar erros logicos.", lang))
            if (code.contains("/")) points.add(t("Guard against division by zero.", "Protege contra divisao por zero.", lang))
            if (code.contains("null") || code.contains("?.")) points.add(t("Handle null cases explicitly.", "Trata casos null explicitamente.", lang))
            if (code.contains("catch") && code.contains("{}")) points.add(t("Empty catch blocks swallow errors silently - log or rethrow.", "Blocos catch vazios escondem erros - regista ou relanca.", lang))
        }
        return buildString {
            appendLine(t("**Bug Checklist**", "**Checklist de Bugs**", lang))
            appendLine()
            points.forEach { appendLine("- $it") }
            appendLine()
            appendLine(t("To get specific bug detection, configure an AI API in Settings.", "Para deteccao especifica de bugs, configura uma API de IA em Settings.", lang))
        }
    }

    private fun refactorTips(code: String?, lang: String): String {
        return buildString {
            appendLine(t("**Refactoring Tips**", "**Dicas de Refatoracao**", lang))
            appendLine()
            (if (lang == "pt") listOf(
                "Extrai logica repetida para funcoes pequenas e nomeadas.",
                "Usa nomes descritivos para variaveis/funcoes (evita `x`, `tmp`, `data`).",
                "Mantem funcoes com objetivo unico e menos de 20-30 linhas.",
                "Substitui `if` aninhados por guard clauses (`return` cedo).",
                "Separa I/O da logica de negocio - funcoes puras sao testaveis.",
                "Usa data classes/records para contentores simples.",
                "Evita numeros magicos - extrai como constantes nomeadas.",
                "Remove codigo morto e variaveis nao usadas.",
            ) else listOf(
                "Extract repeated logic into small, named functions.",
                "Use descriptive variable/function names (avoid `x`, `tmp`, `data`).",
                "Keep functions single-purpose and under 20-30 lines.",
                "Replace nested `if`s with guard clauses (early `return`).",
                "Separate I/O from business logic - pure functions are testable.",
                "Use data classes/records for simple data containers.",
                "Avoid magic numbers - extract them as named constants.",
                "Remove dead code and unused variables.",
            )).forEach { appendLine("- $it") }
        }
    }

    private fun testTips(code: String?, lang: String): String {
        return buildString {
            appendLine(t("**Testing Advice**", "**Dicas de Testes**", lang))
            appendLine()
            (if (lang == "pt") listOf(
                "Escreve primeiro um teste de caminho feliz (entrada normal).",
                "Adiciona casos limite: vazio, null, zero, valores muito grandes.",
                "Adiciona teste de entrada invalida para validar tratamento de erro.",
                "Valida output/estado exato, nao apenas 'sem crash'.",
                "Usa nomes descritivos: `givenEmptyList_whenAdding_thenSizeIsOne`.",
                "Mantem testes independentes - sem estado mutavel partilhado.",
                "Procura testes unitarios rapidos; usa mocks para dependencias externas.",
            ) else listOf(
                "Write one happy-path (normal input) test first.",
                "Add edge cases: empty input, null, zero, very large values.",
                "Add an invalid-input test to verify error handling.",
                "Assert exact output/state, not just 'no crash'.",
                "Use descriptive test names: `givenEmptyList_whenAdding_thenSizeIsOne`.",
                "Keep tests independent - no shared mutable state between tests.",
                "Aim for fast unit tests; use mocks for external dependencies.",
            )).forEach { appendLine("- $it") }
        }
    }

    private fun optimizeTips(code: String?, lang: String): String {
        return buildString {
            appendLine(t("**Performance Optimization**", "**Otimizacao de Performance**", lang))
            appendLine()
            (if (lang == "pt") listOf(
                "Mede primeiro - nao otimizes sem profiling.",
                "Move trabalho invariante para fora dos loops.",
                "Prefere algoritmos O(log n) ou O(n) em vez de O(n²).",
                "Usa HashMaps/Sets para pesquisa O(1) em vez de varrimento linear.",
                "Faz cache de calculos caros (memoization).",
                "Evita criar objetos desnecessarios em caminhos quentes.",
                "Usa avaliacao lazy quando possivel.",
                "Para I/O: prefere async/non-blocking para evitar bloqueio de threads.",
            ) else listOf(
                "Measure first - don't optimize what you haven't profiled.",
                "Move invariant work outside of loops.",
                "Prefer O(log n) or O(n) algorithms over O(n²) nested loops.",
                "Use HashMaps/Sets for O(1) lookups instead of linear scans.",
                "Cache expensive computations (memoization).",
                "Avoid creating unnecessary objects in hot paths.",
                "Use lazy evaluation where possible.",
                "For I/O: prefer async/non-blocking to avoid thread blocking.",
            )).forEach { appendLine("- $it") }
        }
    }

    private fun commentTips(code: String?, lang: String): String {
        return buildString {
            appendLine(t("**Documentation Tips**", "**Dicas de Documentacao**", lang))
            appendLine()
            (if (lang == "pt") listOf(
                "Comenta o *porquê*, nao o *que* - o codigo mostra o que, comentarios explicam intencao.",
                "Adiciona comentarios antes de logica complexa ou nao obvia.",
                "Documenta objetivo da funcao, parametros e retorno (KDoc/JSDoc).",
                "Descreve suposicoes, invariantes e casos limite.",
                "Mantem comentarios atualizados - comentarios desatualizados sao piores que nenhum.",
                "Usa nomes autoexplicativos para reduzir comentarios.",
            ) else listOf(
                "Comment *why*, not *what* - code shows what, comments explain intent.",
                "Add comments before non-obvious or complex logic.",
                "Document function purpose, parameters, and return value (KDoc/JSDoc).",
                "Describe assumptions, invariants, and edge cases.",
                "Keep comments updated - stale comments are worse than none.",
                "Use self-documenting names to reduce need for comments.",
            )).forEach { appendLine("- $it") }
            appendLine()
            appendLine(t("Example (Kotlin KDoc):", "Exemplo (Kotlin KDoc):", lang))
            appendLine("```kotlin")
            appendLine("/**")
            appendLine(" * Calculates compound interest.")
            appendLine(" * @param principal  Initial amount (must be > 0)")
            appendLine(" * @param rate       Annual interest rate as decimal (e.g., 0.05 for 5%)")
            appendLine(" * @param years      Number of years")
            appendLine(" * @return           Final amount after compound interest")
            appendLine(" */")
            appendLine("fun compoundInterest(principal: Double, rate: Double, years: Int): Double {")
            appendLine("    return principal * (1 + rate).pow(years)")
            appendLine("}")
            appendLine("```")
        }
    }
}
