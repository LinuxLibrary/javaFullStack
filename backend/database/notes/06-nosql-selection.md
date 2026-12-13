# 06 - NoSQL & Database Selection

## Overview
NoSQL databases trade relational guarantees for scalability and flexible
schemas. Major categories: **document**, **key-value**, **column-family**, and
**graph**. Choosing SQL vs NoSQL depends on access patterns and consistency
needs.

## Why it matters
- Modern systems mix SQL and NoSQL.
- Interviewers ask when to use which.
- Understanding CAP helps reason about distributed trade-offs.

## Diagram — Database categories
```mermaid
flowchart TD
    DB[Databases] --> Relational["Relational (SQL)<br/>MySQL, PostgreSQL"]
    DB --> NoSQL["NoSQL"]
    NoSQL --> Doc["Document<br/>MongoDB"]
    NoSQL --> KV["Key-Value<br/>Redis, DynamoDB"]
    NoSQL --> Col["Column-family<br/>Cassandra, HBase"]
    NoSQL --> Graph["Graph<br/>Neo4j"]
```

## SQL vs NoSQL
| Aspect | SQL | NoSQL |
|--------|-----|-------|
| Schema | Fixed, strict | Flexible |
| Joins | Native | Limited / app-side |
| Transactions | Strong ACID | Often eventual |
| Scaling | Vertical-first | Horizontal-first |
| Use case | Structured, relational | Large-scale, evolving |

## Document stores (MongoDB)
```json
{
  "_id": "u1",
  "name": "Arjun",
  "orders": [
    { "id": "o1", "total": 99.5 },
    { "id": "o2", "total": 20.0 }
  ]
}
```
- Data stored as JSON-like documents.
- Embed related data for read locality; reference when shared.
- Good for catalogs, content, user profiles.

## Key-value stores (Redis)
- Extremely fast in-memory access.
- Data structures: strings, lists, sets, sorted sets, hashes.
- Use cases: caching, sessions, rate limiting, leaderboards, queues.

```bash
SET user:1 "{...}"
GET user:1
EXPIRE user:1 3600
INCR page:views
```

## Column-family (Cassandra)
- Wide rows, high write throughput, distributed by partition key.
- Great for time-series, IoT, logs at massive scale.
- Query by partition key; design tables around queries.

## Graph (Neo4j)
- Nodes + relationships with properties.
- Excellent for social networks, recommendations, fraud detection.
- Cypher query language.

```cypher
MATCH (a:Person {name:'Arjun'})-[:KNOWS]->(b:Person)
RETURN b.name;
```

## CAP theorem
```mermaid
flowchart TD
    CAP[CAP] --> C[Consistency]
    CAP --> A[Availability]
    CAP --> P[Partition tolerance]
    note["Distributed systems must choose:<br/>CP or AP under a partition"]
```
- **CP**: consistent but may be unavailable (e.g., HBase).
- **AP**: available but may be stale (e.g., Cassandra, DynamoDB).
- Most distributed systems must tolerate partitions.

## BASE vs ACID
- **BASE**: Basically Available, Soft state, Eventually consistent.
- A pragmatic alternative for NoSQL systems.

## Polyglot persistence
Use the right store for each job:
```mermaid
flowchart LR
    App --> SQL["PostgreSQL - orders/payments"]
    App --> Cache["Redis - sessions/cache"]
    App --> Search["Elasticsearch - search"]
    App --> Graph["Neo4j - recommendations"]
```

## Common Pitfalls
- Choosing NoSQL "because scale" without a scaling problem.
- Ignoring query patterns when modeling documents.
- Assuming NoSQL is always faster.
- Missing transactions for money-related data.
- Underestimating operational complexity of distributed stores.

## Revision Points
1. SQL = ACID + joins + schema; NoSQL = flexible + scalable.
2. Document (MongoDB), KV (Redis), column (Cassandra), graph (Neo4j).
3. CAP: pick CP or AP under partition.
4. Design NoSQL around access patterns.
5. Polyglot persistence matches stores to workloads.

## Practice Exercises

1. **Basic — Cache a session in Redis.** `SET user:1 '{"name":"Arjun"}'`, `EXPIRE user:1 3600`, then `GET user:1`. Expected: the JSON string is returned and `TTL user:1` is near `3600`.
2. **Intermediate — Query embedded orders.** In MongoDB, store orders inside a user document and run `db.users.find({"orders.total": {$gt: 50}})`. Expected: only users having an order over `50`.
3. **Challenge — Polyglot choice.** Map sessions→Redis, orders/payments→PostgreSQL, recommendations→Neo4j, and justify each by access pattern and consistency need. Expected: a one-line rationale per store (TTL cache, ACID, graph traversal).
