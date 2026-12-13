# 06 - JDBC Advanced

## Overview
JDBC (Java Database Connectivity) is the standard API for talking to relational
databases from Java. The basics — `DriverManager`, `Connection`,
`PreparedStatement`, `ResultSet` — are the foundation. This note covers the
production-grade concerns: connection pooling, transactions and isolation
levels, batch processing, generated keys, row mapping, and avoiding SQL
injection and resource leaks.

## Why it matters
- JDBC underpins JPA/Hibernate and Spring `JdbcTemplate` — understanding it
  explains ORM behavior.
- Pooling, transactions, and batching are the difference between a toy and a
  real backend.
- SQL injection is one of the top web vulnerabilities; JDBC usage decides.

---

## The JDBC lifecycle
```mermaid
flowchart LR
    Pool["DataSource / Pool"] --> Conn["Connection"]
    Conn --> PS["PreparedStatement"]
    PS --> RS["ResultSet"]
    RS --> Map["map rows → objects"]
    Map --> Close["close (return to pool)"]
    Conn -.begin/commit/rollback.- Tx["Transaction"]
```

```java
try (Connection c = dataSource.getConnection();
     PreparedStatement ps = c.prepareStatement(
         "SELECT id, name FROM users WHERE active = ?")) {
    ps.setBoolean(1, true);
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            long id = rs.getLong("id");
            String name = rs.getString("name");
        }
    }
}
```

---

## Connection pooling
Opening a physical connection per request is expensive. Use a pool:
- **HikariCP** (default in Spring Boot) — fast, reliable.
- **Apache DBCP**, **C3P0** (legacy).

```java
HikariConfig cfg = new HikariConfig();
cfg.setJdbcUrl("jdbc:mysql://localhost:3306/shop");
cfg.setUsername("app");
cfg.setPassword(System.getenv("DB_PASSWORD"));
cfg.setMaximumPoolSize(10);
cfg.setConnectionTimeout(30_000);

DataSource ds = new HikariDataSource(cfg);
```
```mermaid
flowchart TD
    App["App threads"] -->|borrow| Pool["Connection pool"]
    Pool -->|reuse| DB["Database"]
    App -->|close → return| Pool
```
- `Connection.close()` **returns to the pool**, doesn't close the socket.
- Set pool size relative to DB capacity and request concurrency.
- Never store a shared `Connection` in a field (thread-safety, leaks).

---

## Transactions & ACID
```java
Connection c = ds.getConnection();
try {
    c.setAutoCommit(false);
    try (PreparedStatement debit = c.prepareStatement(
             "UPDATE accounts SET bal = bal - ? WHERE id = ?");
         PreparedStatement credit = c.prepareStatement(
             "UPDATE accounts SET bal = bal + ? WHERE id = ?")) {
        debit.setBigDecimal(1, amount);
        debit.setLong(2, from);
        debit.executeUpdate();

        credit.setBigDecimal(1, amount);
        credit.setLong(2, to);
        credit.executeUpdate();
    }
    c.commit();
} catch (SQLException e) {
    c.rollback();
    throw e;
} finally {
    c.setAutoCommit(true);
    c.close();
}
```
- `setAutoCommit(false)` starts a transaction; `commit()`/`rollback()` ends it.
- Keep transactions **short**; never hold one across user think-time.
- Use `Savepoint` for partial rollback.

### Isolation levels
| Level | Dirty read | Non-repeatable | Phantom |
|-------|-----------|----------------|---------|
| `READ_UNCOMMITTED` | yes | yes | yes |
| `READ_COMMITTED` | no | yes | yes |
| `REPEATABLE_READ` | no | no | yes* |
| `SERIALIZABLE` | no | no | no |

```java
c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
```
Higher isolation = more locking/contention. `READ_COMMITTED` is the common
default; choose based on consistency needs.

---

## PreparedStatement vs Statement
**Always** use `PreparedStatement` with `?` placeholders:

```java
// VULNERABLE — SQL injection
String sql = "SELECT * FROM users WHERE name = '" + name + "'";

// SAFE — parameterized
PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE name = ?");
ps.setString(1, name);
```
```mermaid
flowchart LR
    User["user input: ' OR '1'='1"] --> Concat["String concat → SQL injection"]
    User --> Param["PreparedStatement ? → treated as data"]
```

Benefits: prevents injection, enables plan caching, handles type conversion.

### Batch inserts
```java
try (PreparedStatement ps = c.prepareStatement(
        "INSERT INTO logs(msg, ts) VALUES (?, ?)")) {
    for (var log : logs) {
        ps.setString(1, log.msg());
        ps.setTimestamp(2, Timestamp.from(log.ts()));
        ps.addBatch();
    }
    ps.executeBatch();
}
```
Batching reduces round-trips dramatically (10–100×) for bulk writes.

### Generated keys
```java
PreparedStatement ps = c.prepareStatement(
    "INSERT INTO users(name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
ps.setString(1, "Alice");
ps.executeUpdate();
try (ResultSet keys = ps.getGeneratedKeys()) {
    if (keys.next()) long id = keys.getLong(1);
}
```

---

## Reading results
```java
while (rs.next()) {
    int id = rs.getInt("id");             // by column label
    String name = rs.getString(2);        // by index (1-based)
    Timestamp ts = rs.getTimestamp("created_at");
    BigDecimal amount = rs.getBigDecimal("amount");
    if (rs.wasNull()) { /* handle SQL NULL */ }
}
```
- Column indexes are **1-based**.
- `getObject(col, LocalDate.class)` maps to modern types (JDBC 4.2).
- Always check `rs.wasNull()` for primitive getters when NULL is possible.

### Mapping rows to objects
```java
List<User> users = new ArrayList<>();
while (rs.next()) {
    users.add(new User(rs.getLong("id"), rs.getString("name")));
}
```
Frameworks (JPA, Spring `JdbcTemplate`, MyBatis) automate this mapping.

---

## `JdbcTemplate` (Spring) — less boilerplate
```java
List<User> users = jdbc.query(
    "SELECT id, name FROM users WHERE active = ?",
    (rs, rowNum) -> new User(rs.getLong("id"), rs.getString("name")),
    true);

int updated = jdbc.update("UPDATE users SET name = ? WHERE id = ?", name, id);
```
It handles connections, statements, exception translation, and cleanup.

---

## Error handling & SQLException
```java
catch (SQLException e) {
    System.err.println("State: " + e.getSQLState());
    System.err.println("Code:  " + e.getErrorCode());
    // e.getNextException() for chained errors
}
```
- `getSQLState()` — 5-char standard code (e.g. `23000` integrity constraint).
- `getErrorCode()` — vendor-specific.
- Constraint violations, deadlocks, timeouts should be handled distinctly.

---

## Common Pitfalls
- String-concatenated SQL → SQL injection.
- Leaking connections/statements/result sets (use try-with-resources).
- Holding a transaction open during network/UI calls.
- Not setting a query timeout / pool max wait.
- Assuming `ResultSet.next()` starts on the first row (it starts before).
- Wrong isolation for the consistency requirement.
- Fetching entire tables instead of paginating (`LIMIT`/`OFFSET`).
- Forgetting `commit`/`rollback` with `autoCommit=false`.

## Revision Points
1. Use a `DataSource` pool (HikariCP); `close()` returns to the pool.
2. `PreparedStatement` prevents SQL injection and enables plan caching.
3. Transactions: `setAutoCommit(false)` → `commit`/`rollback`.
4. Isolation trades consistency for concurrency; know the anomaly table.
5. Batch operations reduce round-trips; `RETURN_GENERATED_KEYS` retrieves ids.
6. Close resources with try-with-resources; keep transactions short.

## Practice Exercises

1. **Basic — Parameterized lookup.** Query `SELECT id, name FROM users WHERE active = ?` with `ps.setBoolean(1, true)`. Expected: only active users, and input `' OR '1'='1` is treated as data.
2. **Intermediate — Atomic transfer.** With `setAutoCommit(false)`, debit and credit accounts, then `commit()`; on insufficient balance `rollback()`. Expected: balances unchanged after a failed transfer.
3. **Challenge — Bulk insert with keys.** Batch-insert 1000 rows into `logs` and read `getGeneratedKeys()`. Expected: ids `1..1000` returned with one `executeBatch()` round-trip.
