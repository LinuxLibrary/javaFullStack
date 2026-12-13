# 41 - JDBC Basics (Core Java View)

## Overview
JDBC (Java Database Connectivity) is the standard API for connecting Java
applications to relational databases. It defines interfaces (`Connection`,
`Statement`, `PreparedStatement`, `ResultSet`) implemented by database drivers.

## Why it matters
- Every Spring Data/JPA layer ultimately uses JDBC.
- Understanding JDBC clarifies connection pooling, transactions, and SQL
  injection.
- Interviewers often ask about `PreparedStatement` vs `Statement`.

## Diagram — JDBC architecture
```mermaid
flowchart LR
    App["Java Application"] --> API["JDBC API (java.sql)"]
    API --> DM["DriverManager / DataSource"]
    DM --> Driver["JDBC Driver"]
    Driver --> DB[("Database")]
```

## Steps to use JDBC
1. Load the driver (optional in modern JDBC via SPI).
2. Obtain a `Connection`.
3. Create a `Statement`/`PreparedStatement`.
4. Execute the query.
5. Process the `ResultSet`.
6. Close resources (try-with-resources).

```java
String url = "jdbc:mysql://localhost:3306/shop";
try (Connection conn = DriverManager.getConnection(url, "root", "pass");
     PreparedStatement ps = conn.prepareStatement(
         "SELECT id, name FROM product WHERE price > ?")) {

    ps.setDouble(1, 100.0);

    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            System.out.println(id + " - " + name);
        }
    }
}
```

## Statement vs PreparedStatement
| Aspect | Statement | PreparedStatement |
|--------|-----------|-------------------|
| SQL injection | Vulnerable | Safe (parameterized) |
| Performance | Parsed each time | Precompiled/cached |
| Readability | StringBuilder mess | Clean placeholders |
| Binary data | Awkward | `setBinaryStream` |

**Always prefer `PreparedStatement`.**

## CRUD
```java
// Insert
try (PreparedStatement ps = conn.prepareStatement(
        "INSERT INTO product(name, price) VALUES (?, ?)")) {
    ps.setString(1, "Keyboard");
    ps.setDouble(2, 49.99);
    int rows = ps.executeUpdate();
}

// Update
// "UPDATE product SET price=? WHERE id=?"

// Delete
// "DELETE FROM product WHERE id=?"
```

## Batch processing
```java
try (PreparedStatement ps = conn.prepareStatement(
        "INSERT INTO product(name, price) VALUES (?, ?)")) {
    for (Product p : products) {
        ps.setString(1, p.name());
        ps.setDouble(2, p.price());
        ps.addBatch();
    }
    ps.executeBatch();
}
```

## Transactions
```java
try (Connection conn = dataSource.getConnection()) {
    conn.setAutoCommit(false);
    try {
        // multiple updates
        conn.commit();
    } catch (SQLException e) {
        conn.rollback();
        throw e;
    }
}
```

## Diagram — Transaction lifecycle
```mermaid
stateDiagram-v2
    [*] --> AutoCommit
    AutoCommit --> Transaction: setAutoCommit(false)
    Transaction --> Committed: commit()
    Transaction --> RolledBack: rollback()
    Committed --> AutoCommit
    RolledBack --> AutoCommit
```

## DataSource & connection pooling
```java
DataSource ds = new HikariDataSource(config);
try (Connection conn = ds.getConnection()) { /* ... */ }
```
- `DataSource` is preferred over `DriverManager` in applications.
- Pools (HikariCP, DBCP) reuse connections → huge performance gains.
- Always return connections to the pool (try-with-resources).

## JDBC driver types (historical)
1. JDBC-ODBC bridge (removed).
2. Native-API driver.
3. Network-protocol driver.
4. **Thin driver** (pure Java) — most common today.

## Common Pitfalls
- String-concatenated SQL → SQL injection.
- Not closing connections → pool exhaustion.
- Using `Statement` for user input.
- Forgetting `conn.setAutoCommit(false)` for multi-step transactions.
- Assuming `ResultSet` is scrollable (default is forward-only).

## Revision Points
1. JDBC = standard SQL API: Connection → Statement → ResultSet.
2. Use `PreparedStatement` always.
3. Transactions: autoCommit false → commit/rollback.
4. `DataSource` + pool in production.
5. try-with-resources everywhere.

## Practice Exercises

1. **Basic — Parameterized query.** With `PreparedStatement"SELECT id, name FROM product WHERE price > ?"`, bind `100.0` and print `id - name` per row. Expected for two matches: `1 - Laptop` then `3 - Monitor`.
2. **Intermediate — Transaction commit/rollback.** Set `autoCommit(false)`, run two `executeUpdate()` inserts, `commit()` on success, `rollback()` if any returns 0. Expected: both rows present on success, none on failure.
3. **Challenge — Batch insert.** Loop products with `setString`/`setDouble`, `addBatch()`, then `executeBatch()`. Expected: returned `int[]` length equals products inserted, e.g. `inserted 3 rows`.

```java
int[] counts = ps.executeBatch();   // e.g. [1, 1, 1]
```
