# 40 - Date and Time API (java.time)

## Overview
Java 8 introduced `java.time` (JSR-310), an immutable, thread-safe replacement
for the legacy `Date`/`Calendar`. It models dates, times, durations, instants,
zones, and periods with a clean API.

## Why it matters
- `Date`/`Calendar` are mutable and not thread-safe.
- Modern APIs are clear and less error-prone.
- Everything from scheduling to timestamps uses `java.time`.

## Diagram — java.time types
```mermaid
flowchart TD
    Time["java.time"] --> D[LocalDate]
    Time --> T[LocalTime]
    Time --> DT[LocalDateTime]
    Time --> ZDT[ZonedDateTime]
    Time --> I[Instant]
    Time --> Dur[Duration]
    Time --> Per[Period]
    Time --> Zone[ZoneId / ZoneOffset]
```

## Core types
| Type | Description |
|------|-------------|
| `LocalDate` | Date (year-month-day) |
| `LocalTime` | Time (hour-minute-second) |
| `LocalDateTime` | Date + time, no zone |
| `ZonedDateTime` | Date + time + zone |
| `Instant` | Epoch timestamp (UTC) |
| `Duration` | Time-based amount (seconds/nanos) |
| `Period` | Date-based amount (years/months/days) |
| `ZoneId` | Time zone rules |

## Creating values
```java
LocalDate today = LocalDate.now();
LocalDate birth = LocalDate.of(1999, Month.MAY, 20);
LocalTime now = LocalTime.now();
LocalDateTime dt = LocalDateTime.of(2026, 12, 12, 10, 30);
Instant instant = Instant.now();
```

## Manipulation (immutable → returns new)
```java
LocalDate nextWeek = today.plusWeeks(1);
LocalDate prevMonth = today.minusMonths(1);
LocalDateTime later = dt.plusHours(2).plusMinutes(15);
```
All types are immutable; methods return new instances.

## Formatting & parsing
```java
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

String text = dt.format(fmt);
LocalDateTime parsed = LocalDateTime.parse("12-12-2026 10:30", fmt);

DateTimeFormatter iso = DateTimeFormatter.ISO_LOCAL_DATE;
String isoStr = today.format(iso);
```

## Duration vs Period
```java
Duration d = Duration.between(start, end);   // time-based
System.out.println(d.toMinutes());

Period p = Period.between(birth, today);     // date-based
System.out.println(p.getYears() + " years");
```

## Zones & UTC
```java
ZoneId india = ZoneId.of("Asia/Kolkata");
ZonedDateTime ist = ZonedDateTime.now(india);

Instant now = Instant.now();                     // UTC
ZonedDateTime utc = now.atZone(ZoneOffset.UTC);

// Convert between zones
ZonedDateTime ny = ist.withZoneSameInstant(ZoneId.of("America/New_York"));
```

## Comparisons
```java
today.isBefore(other);
today.isAfter(other);
today.isEqual(other);
ChronoUnit.DAYS.between(start, end);
```

## Adjusters & temporal queries
```java
LocalDate firstOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
LocalDate nextMonday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
LocalDate lastDay = today.with(TemporalAdjusters.lastDayOfMonth());
```

## Legacy interop
```java
// java.util.Date → Instant
Instant i = oldDate.toInstant();
// Instant → Date
Date d = Date.from(i);
// LocalDateTime → Date (needs zone)
Date date = Date.from(dt.atZone(ZoneId.systemDefault()).toInstant());
```

## Common Pitfalls
- Using `LocalDateTime` for cross-zone instants (use `Instant`/`ZonedDateTime`).
- Forgetting immutability (`today.plusDays(1)` result ignored).
- `Duration` vs `Period` confusion.
- Using `new SimpleDateFormat` (not thread-safe) instead of
  `DateTimeFormatter`.
- Assuming default zone; be explicit in servers.

## Revision Points
1. `java.time` is immutable and thread-safe.
2. `LocalDate`/`LocalTime`/`LocalDateTime` have no zone.
3. `Instant` = UTC timeline; `ZonedDateTime` = zone-aware.
4. `Duration` (time) vs `Period` (date).
5. Format with `DateTimeFormatter`.

## Practice Exercises

1. **Basic — Format a date.** Format `LocalDate.of(2026, 12, 12)` with `DateTimeFormatter.ofPattern("dd-MM-yyyy")`. Expected output: `12-12-2026`.
2. **Intermediate — Duration between times.** Compute `Duration.between(LocalTime.of(9, 0), LocalTime.of(17, 30))` and print `toMinutes()`. Expected: `510`.
3. **Challenge — Age and adjuster.** Use `Period.between(LocalDate.of(1999, 5, 20), LocalDate.of(2026, 5, 20))` for years, then `TemporalAdjusters.firstDayOfMonth()`. Expected: `27 years` and `2026-05-01`.
