# Cardisk for Java (Quarkus)

Annotation-driven USSD framework for Quarkus.  
The Java port of [cardisk.wolke.host](https://cardisk.wolke.host).

---

## Quickstart

```java
@Cardisk
public class BankingApp {

    @Inject AccountService accounts;

    @Screen("/")
    public Menu home() {
        return Menu.of("Banking")
            .option("Balance",  "/balance")
            .option("Transfer", "/transfer");
    }

    @Screen("/balance")
    public EndScreen balance(CardiskContext ctx) {
        return EndScreen.of("Balance: MZN " + accounts.getBalance(ctx.msisdn));
    }

    @Screen("/transfer")
    public InputScreen transfer() {
        return InputScreen.of("Enter amount:", "/transfer/confirm");
    }

    @Screen("/transfer/confirm")
    public EndScreen confirm(CardiskContext ctx) {
        return EndScreen.of("Transferred MZN " + ctx.input + " successfully.");
    }
}
```

That's your entire application.

---

## Project Structure

```
cardisk/
├── cardisk-core/          ← The reusable framework (ship as a library)
│   └── io.wolke.cardisk
│       ├── annotation/
│       │   ├── @Cardisk        marks a class as a USSD app
│       │   └── @Screen         marks a method as a route handler
│       ├── model/
│       │   ├── Menu            numbered menu, session continues
│       │   ├── InputScreen     text prompt, waits for input
│       │   └── EndScreen       final message, session ends
│       ├── context/
│       │   └── CardiskContext  request context injected into handlers
│       ├── session/
│       │   ├── SessionData     internal session state
│       │   └── SessionStore    in-memory store (replaceable with Redis)
│       ├── xml/
│       │   ├── UssdRequest     incoming XML model
│       │   └── UssdResponse    outgoing XML model
│       └── engine/
│           ├── CardiskEngine      scans beans, routes, invokes handlers
│           └── CardiskEntrypoint  POST /ussd endpoint + Prometheus metrics
│
└── cardisk-sample/        ← Example banking app
    └── io.wolke.sample
        ├── BankingApp.java      the entire USSD app
        └── AccountService.java  mock business logic
```

---

## Annotations

### `@Cardisk`
Marks a class as a USSD application. Automatically an `@ApplicationScoped` CDI bean.

### `@Screen(path)`
Marks a method as the handler for a route. Path must start with `/`.
Use `"/"` for the entry point (called on every new session).

---

## Return Types

| Type | Session | Description |
|------|---------|-------------|
| `Menu` | continues | Numbered list; user types 1, 2… to navigate |
| `InputScreen` | continues | Prompt; user's typed value in `ctx.input` next step |
| `EndScreen` | **ends** | Final message; session is destroyed |

---

## CardiskContext

Optional parameter on any `@Screen` method:

```java
@Screen("/confirm")
public EndScreen confirm(CardiskContext ctx) {
    ctx.msisdn    // subscriber phone number
    ctx.sessionId // gateway session ID
    ctx.input     // what the user typed
    ctx.session   // Map<String,String> persisted for this session
}
```

---

## Passing data between screens

```java
@Screen("/transfer")
public InputScreen transfer() {
    return InputScreen.of("Enter recipient:", "/transfer/amount");
}

@Screen("/transfer/amount")
public InputScreen amount(CardiskContext ctx) {
    ctx.session.put("to", ctx.input);           // save for next step
    return InputScreen.of("Enter amount:", "/transfer/confirm");
}

@Screen("/transfer/confirm")
public EndScreen confirm(CardiskContext ctx) {
    String to     = ctx.session.get("to");
    String amount = ctx.input;
    return EndScreen.of("Sent " + amount + " to " + to);
}
```

---

## XML Protocol

**Endpoint:** `POST /ussd`  
**Content-Type:** `application/xml`

```xml
<!-- Request -->
<ussd>
  <type>1</type>                   <!-- 1=new session, 2=continue -->
  <msisdn>258840000001</msisdn>
  <sessionid>abc-123</sessionid>
  <msg></msg>
</ussd>

<!-- Response (session continues) -->
<ussd><type>2</type><msg>Main Menu&#10;1. Balance</msg></ussd>

<!-- Response (session ends) -->
<ussd><type>3</type><msg>Balance: MZN 1500.00</msg></ussd>
```

---

## Run

```bash
# Build framework
mvn install -pl cardisk-core

# Run sample app (dev mode with hot reload)
mvn quarkus:dev -pl cardisk-sample

# Test
mvn test -pl cardisk-sample
```

## Test with cURL

```bash
# New session
curl -X POST http://localhost:8080/ussd \
  -H "Content-Type: application/xml" \
  -d '<ussd><type>1</type><msisdn>258840000001</msisdn><sessionid>s1</sessionid><msg></msg></ussd>'

# Select option 1
curl -X POST http://localhost:8080/ussd \
  -H "Content-Type: application/xml" \
  -d '<ussd><type>2</type><msisdn>258840000001</msisdn><sessionid>s1</sessionid><msg>1</msg></ussd>'
```

---

## Metrics

Prometheus at `GET /metrics`:

| Metric | Description |
|--------|-------------|
| `cardisk_requests_total` | Total requests tagged by type |
| `cardisk_request_duration` | Processing time |
| `cardisk_sessions_active` | Active sessions gauge |

---

## Replace SessionStore with Redis

```java
@Alternative @Priority(1) @ApplicationScoped
public class RedisSessionStore extends SessionStore {
    @Inject RedisDataSource redis;

    @Override
    public SessionData getOrCreate(String sessionId, String msisdn) {
        // Redis implementation
    }
}
```
