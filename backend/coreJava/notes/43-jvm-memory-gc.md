# 43 - JVM Architecture, Memory Model & Garbage Collection

## Overview
The JVM executes Java bytecode. Understanding its architecture — class loader,
runtime data areas, execution engine, and garbage collector — explains
performance, memory leaks, and `OutOfMemoryError`s.

## Why it matters
- Diagnose `OutOfMemoryError`, stack overflows, and GC pauses.
- Tune heap sizes and choose collectors.
- Explain how Java achieves "write once, run anywhere".

## Diagram — JVM architecture
```mermaid
flowchart TD
    Src["*.java"] -->|javac| BC["*.class (bytecode)"]
    BC --> CL["ClassLoader subsystem"]
    CL --> RT["Runtime Data Areas"]
    subgraph RT
        Heap["Heap"]
        Stack["JVM Stacks (per thread)"]
        Meta["Metaspace (class metadata)"]
        PC["PC Registers"]
        Native["Native Method Stack"]
    end
    RT --> EE["Execution Engine"]
    EE --> Interp["Interpreter"]
    EE --> JIT["JIT Compiler"]
    EE --> GC["Garbage Collector"]
```

## Class loading
1. **Loading** — read the `.class` file.
2. **Linking** — verify, prepare, resolve.
3. **Initialization** — run static initializers.

Loader hierarchy (parent delegation):
```mermaid
flowchart TD
    Boot["Bootstrap ClassLoader (rt / java.base)"] --> Ext["Platform ClassLoader"]
    Ext --> App["Application ClassLoader (classpath)"]
    App --> Custom["Custom ClassLoaders"]
```

## Runtime data areas
| Area | Shared? | Contents |
|------|---------|----------|
| Heap | Yes | Objects, arrays |
| Metaspace | Yes | Class metadata (native memory) |
| JVM Stack | Per thread | Frames: locals, operand stack |
| PC Register | Per thread | Current instruction |
| Native Stack | Per thread | Native method frames |

## Heap layout (generations)
```mermaid
flowchart LR
    subgraph Heap
        Young["Young Generation<br/>Eden + Survivor S0/S1"] --> Old["Old Generation (Tenured)"]
    end
    Young -.->|"minor GC"| Young
    Old -.->|"major/full GC"| Old
```

- **Minor GC** — collects Young (short-lived objects die young).
- **Major/Full GC** — collects Old (expensive).
- Objects surviving several minor GCs get promoted to Old.

## Object lifecycle
```mermaid
flowchart LR
    New["new"] --> Eden
    Eden -->|survives minor GC| S0
    S0 -->|survives| S1
    S1 -->|survives| S0
    S0 -->|promotion| Old
    Old -->|unreachable| Collected
```

## Garbage collection
- GC finds objects **unreachable** from GC roots (locals, static fields,
  threads, JNI references) and reclaims them.
- Algorithms: mark-sweep, mark-compact, copying (Young gen).

### Collectors
| Collector | Best for |
|-----------|----------|
| Serial | Small apps / single core |
| Parallel | Throughput on multi-core |
| G1 (default, Java 9+) | Balanced, predictable pauses |
| ZGC | Very large heaps, low pause |
| Shenandoah | Low pause |

## Common JVM flags
```bash
-Xms512m            # initial heap
-Xmx2g              # max heap
-XX:+UseG1GC        # choose G1
-XX:MaxGCPauseMillis=200
-XX:+HeapDumpOnOutOfMemoryError
-Xss1m              # thread stack size
```

## Memory errors
| Error | Cause |
|-------|-------|
| `OutOfMemoryError: Java heap space` | Heap exhausted (leak / too small) |
| `OutOfMemoryError: Metaspace` | Too many classes (dynamic proxies) |
| `StackOverflowError` | Deep/infinite recursion |
| `GC overhead limit exceeded` | GC thrashing |

## JIT compilation
- Hot methods are compiled to native code (C1 client, C2 server).
- **Tiered compilation** mixes quick C1 and optimizing C2.
- Escape analysis can allocate objects on the stack.

## Common Pitfalls
- Setting `-Xmx` equal to `-Xms`-unaware container limits (containers need
  `-XX:MaxRAMPercentage`).
- Keeping references in static collections → memory leaks.
- Ignoring `OutOfMemoryError` heap dumps.
- Over-tuning without measuring.

## Revision Points
1. JVM = class loader + runtime data areas + execution engine.
2. Heap is shared; stacks are per thread; Metaspace holds class metadata.
3. Young/Old generations; minor vs full GC.
4. GC roots determine reachability.
5. G1 is the default collector (Java 9+).

## Practice Exercises

1. **Basic — Which area holds what?** For `new int[1000]` created inside a method call, state where the array and the local reference live. Expected: `array → heap (shared)`, `local frame → JVM stack (per thread)`.
2. **Intermediate — Name the flags.** Give the flag that dumps the heap on failure and the one that sets the maximum heap. Expected: `-XX:+HeapDumpOnOutOfMemoryError` and `-Xmx`.
3. **Challenge — Pick a collector.** Choose a collector for a 32 GB heap needing sub-10 ms pauses, and one for a small single-core CLI tool. Expected: `ZGC` (large heap, low pause) and `Serial` (small/single-core).
