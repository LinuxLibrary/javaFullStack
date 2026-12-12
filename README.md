# Java Full Stack Notes

Comprehensive, in-depth notes for a Java Full Stack curriculum — from Core Java
through Advanced Java, databases, Spring/Spring Boot, DevSecOps, and the
frontend (HTML, CSS, JavaScript, Bootstrap, React). Diagrams use
[Mermaid](https://mermaid.js.org/) and render on GitHub.

> Each note includes concepts, diagrams, examples, pitfalls, and revision
> points. Use the **knowledge graph** below to navigate, then expand a branch to
> drill into a course and open the individual topics.

---

## 🗺️ Knowledge Graph

The whole curriculum as a graph: **domains → courses**. Click a branch in the
**Browse** section below to drill down into topics.

```mermaid
graph TD
    classDef root fill:#0b3d91,color:#fff,stroke:#0b3d91,stroke-width:2px;
    classDef domain fill:#1f6feb,color:#fff,stroke:#0b3d91;
    classDef course fill:#dbeafe,color:#0b3d91,stroke:#93c5fd;

    ROOT["Java Full Stack"]:::root

    ROOT --> BACKEND["Backend"]:::domain
    ROOT --> FRONTEND["Frontend"]:::domain
    ROOT --> REACT["React"]:::domain
    ROOT --> DEVSECOPS["DevSecOps"]:::domain

    BACKEND --> CJ["Core Java<br/>49 notes"]:::course
    BACKEND --> AJ["Advanced Java<br/>9 notes"]:::course
    BACKEND --> DB["Database / SQL<br/>9 notes"]:::course
    BACKEND --> SP["Spring &amp; Spring Boot<br/>18 notes"]:::course

    FRONTEND --> HTML["HTML<br/>6 notes"]:::course
    FRONTEND --> CSS["CSS<br/>7 notes"]:::course
    FRONTEND --> JS["JavaScript<br/>15 notes"]:::course
    FRONTEND --> BS["Bootstrap<br/>4 notes"]:::course

    REACT --> R1["Fundamentals &amp; Hooks<br/>01–03"]:::course
    REACT --> R2["Routing, APIs &amp; State<br/>04–07"]:::course
    REACT --> R3["Performance &amp; Patterns<br/>08–12"]:::course

    DEVSECOPS --> GIT["Git &amp; Docker<br/>01–02"]:::course
    DEVSECOPS --> CICD["CI/CD &amp; Kubernetes<br/>03–04"]:::course
    DEVSECOPS --> LINUX["Linux &amp; Security<br/>05–06"]:::course
    DEVSECOPS --> IAC["IaC &amp; Observability<br/>07–09"]:::course
```

| Domain | Courses | Total |
|--------|---------|-------|
| 🖥️ Backend | Core Java, Advanced Java, Database, Spring | 85 |
| 🎨 Frontend | HTML, CSS, JavaScript, Bootstrap | 32 |
| ⚛️ React | 12 notes | 12 |
| 🔐 DevSecOps | 9 notes | 9 |

---

## 🧭 Browse the Notes

> **Usage:** click a domain to reveal its courses; each course is an indented
> card — click it to reveal its topics, then click a topic to open the note.

<details>
<summary><strong>🖥️ Backend</strong> — Core Java · Advanced Java · Database · Spring</summary>

> <details>
> <summary><strong>☕ Core Java</strong> — 49 notes · <code>backend/coreJava/notes/</code></summary>
>
> > <details>
> > <summary><strong>Fundamentals</strong></summary>
> >
> > - [01 - Input (Scanner)](backend/coreJava/notes/01-input-scanner.md)
> > - [02 - Basic Arithmetic & Console I/O](backend/coreJava/notes/02-basic-arithmetic.md)
> > - [03 - Random Numbers & Interactive Prompts](backend/coreJava/notes/03-random-and-interaction.md)
> > - [04 - Conditionals (if / else)](backend/coreJava/notes/04-conditionals-if-else.md)
> > - [05 - Conditional Practice (Calculator, Eligibility)](backend/coreJava/notes/05-conditional-practice.md)
> > - [06 - Bitwise Arithmetic (Two's Complement)](backend/coreJava/notes/06-bitwise-arithmetic.md)
> > - [07 - Random OTP Generation](backend/coreJava/notes/07-random-otp.md)
> > - [08 - Nested Conditionals (Leap Year, Day Mapping)](backend/coreJava/notes/08-nested-conditionals.md)
> > - [09 - `switch` Statements & Basic Loops](backend/coreJava/notes/09-switch-while.md)
> > - [10 - `while` Loop Game Logic](backend/coreJava/notes/10-while-loop-game.md)
> > - [11 - `for` Loops & Numeric Patterns](backend/coreJava/notes/11-for-loop-patterns.md)
> > - [12 - `break` / `continue` / Labels & Basic Methods](backend/coreJava/notes/12-break-continue-methods.md)
> > - [13 - Methods & Return Types](backend/coreJava/notes/13-methods-return-types.md)
> > - [14 - Pattern Printing (Nested Loops)](backend/coreJava/notes/14-pattern-printing.md)
> > - [15 - Object Methods & Menu-driven Programs](backend/coreJava/notes/15-object-methods-menu.md)
> > - [16 - Arrays (Single-dimensional)](backend/coreJava/notes/16-arrays-basics.md)
> > - [17 - Advanced Arrays (2D, Jagged, Varargs)](backend/coreJava/notes/17-advanced-arrays.md)
> > - [18 - Tic Tac Toe (Game Loop & Win Detection)](backend/coreJava/notes/18-tic-tac-toe.md)
> >
> > </details>
>
> > <details>
> > <summary><strong>Object-Oriented & Core Libraries</strong></summary>
> >
> > - [19 - Packages & Access Modifiers](backend/coreJava/notes/19-packages-modifiers.md)
> > - [20 - Object-Oriented Programming (Encapsulation, Inheritance)](backend/coreJava/notes/20-oop.md)
> > - [21 - Strings (Immutability & String Pool)](backend/coreJava/notes/21-strings.md)
> > - [22 - StringBuilder and StringBuffer](backend/coreJava/notes/22-stringbuilder-stringbuffer.md)
> > - [23 - Exception Handling](backend/coreJava/notes/23-exception-handling.md)
> > - [24 - Collections Framework (Overview)](backend/coreJava/notes/24-collections-framework.md)
> > - [25 - List, ArrayList and LinkedList](backend/coreJava/notes/25-list-arraylist-linkedlist.md)
> > - [26 - Set, HashSet, LinkedHashSet and TreeSet](backend/coreJava/notes/26-set-hashset-treeset.md)
> > - [27 - Map, HashMap and TreeMap](backend/coreJava/notes/27-map-hashmap-treemap.md)
> > - [28 - Generics](backend/coreJava/notes/28-generics.md)
> > - [29 - Abstraction, Interfaces and Abstract Classes](backend/coreJava/notes/29-abstraction-interfaces.md)
> > - [30 - Polymorphism (Compile-time & Runtime)](backend/coreJava/notes/30-polymorphism.md)
> > - [31 - Inner Classes and Nested Types](backend/coreJava/notes/31-inner-classes.md)
> > - [32 - The Object Class (equals, hashCode, toString, clone)](backend/coreJava/notes/32-object-class-methods.md)
> > - [33 - Wrapper Classes, Autoboxing & Enums](backend/coreJava/notes/33-wrapper-autoboxing-enums.md)
> > - [34 - Java I/O (Streams, Files, Readers/Writers)](backend/coreJava/notes/34-java-io.md)
> > - [35 - Serialization](backend/coreJava/notes/35-serialization.md)
> >
> > </details>
>
> > <details>
> > <summary><strong>Concurrency, Functional & JVM</strong></summary>
> >
> > - [36 - Multithreading](backend/coreJava/notes/36-multithreading.md)
> > - [37 - Concurrency Utilities (java.util.concurrent)](backend/coreJava/notes/37-concurrency-utils.md)
> > - [38 - Lambda Expressions & Functional Interfaces](backend/coreJava/notes/38-lambda-functional-interface.md)
> > - [39 - Streams API](backend/coreJava/notes/39-streams-api.md)
> > - [40 - Date and Time API (java.time)](backend/coreJava/notes/40-date-time-api.md)
> > - [41 - JDBC Basics (Core Java View)](backend/coreJava/notes/41-jdbc-basics.md)
> > - [42 - Optional, Regular Expressions & Miscellaneous APIs](backend/coreJava/notes/42-optional-regex.md)
> > - [43 - JVM Architecture, Memory Model & Garbage Collection](backend/coreJava/notes/43-jvm-memory-gc.md)
> > - [44 - SOLID Principles](backend/coreJava/notes/44-solid-principles.md)
> > - [45 - Design Patterns](backend/coreJava/notes/45-design-patterns.md)
> >
> > </details>
>
> > <details>
> > <summary><strong>Modern Java & Advanced Topics</strong></summary>
> >
> > - [46 - Modern Java Features (8 → 21)](backend/coreJava/notes/46-modern-java-features.md)
> > - [47 - Records & Sealed Types](backend/coreJava/notes/47-records-sealed-types.md)
> > - [48 - Reflection & Annotations](backend/coreJava/notes/48-reflection-annotations.md)
> > - [49 - NIO, Files & Networking](backend/coreJava/notes/49-nio-files-networking.md)
> >
> > </details>
>
> </details>

> <details>
> <summary><strong>🌐 Advanced Java</strong> — 9 notes · <code>backend/advancedJava/notes/</code></summary>
>
> - [01 - Servlets (Web Fundamentals)](backend/advancedJava/notes/01-servlets.md)
> - [02 - JSP, JSTL and Expression Language](backend/advancedJava/notes/02-jsp-jstl.md)
> - [03 - Filters, Listeners & Web Security Basics](backend/advancedJava/notes/03-filters-listeners-security.md)
> - [04 - Maven Build Tool](backend/advancedJava/notes/04-maven.md)
> - [05 - JUnit, Testing & Logging](backend/advancedJava/notes/05-junit-testing-logging.md)
> - [06 - JDBC Advanced (Pooling, Transactions, Batching)](backend/advancedJava/notes/06-jdbc-advanced.md)
> - [07 - Web Application Architecture & MVC](backend/advancedJava/notes/07-web-app-mvc.md)
> - [08 - JSON Processing (Jackson & friends)](backend/advancedJava/notes/08-json-processing.md)
> - [09 - Gradle Build Tool](backend/advancedJava/notes/09-gradle-build-tool.md)
>
> </details>

> <details>
> <summary><strong>🗄️ Database / SQL</strong> — 9 notes · <code>backend/database/notes/</code></summary>
>
> - [01 - SQL Foundations (DDL, DML, DQL, DCL)](backend/database/notes/01-sql-foundations.md)
> - [02 - Joins and Relationships](backend/database/notes/02-joins-relationships.md)
> - [03 - Normalization & Database Design](backend/database/notes/03-normalization-design.md)
> - [04 - Indexes, Transactions and Concurrency](backend/database/notes/04-indexes-transactions.md)
> - [05 - Advanced SQL (Subqueries, Views, Stored Procedures, Window Functions)](backend/database/notes/05-advanced-sql.md)
> - [06 - NoSQL & Database Selection](backend/database/notes/06-nosql-selection.md)
> - [07 - SQL Functions & NULL Handling](backend/database/notes/07-sql-functions-null-handling.md)
> - [08 - MySQL Specifics](backend/database/notes/08-mysql-specifics.md)
> - [09 - Query Performance, Migrations & Data Modeling](backend/database/notes/09-performance-migrations-modeling.md)
>
> </details>

> <details>
> <summary><strong>🍃 Spring &amp; Spring Boot</strong> — 18 notes · <code>backend/spring/notes/</code></summary>
>
> > <details>
> > <summary><strong>Core & Web</strong></summary>
> >
> > - [01 - Spring Core: IoC Container & Dependency Injection](backend/spring/notes/01-spring-core-ioc-di.md)
> > - [02 - Spring Bean Scopes & Configuration](backend/spring/notes/02-bean-scopes-config.md)
> > - [03 - Spring Boot: Auto-configuration & Starters](backend/spring/notes/03-spring-boot-intro.md)
> > - [04 - Building REST APIs with Spring Boot](backend/spring/notes/04-rest-api.md)
> > - [05 - Spring Data JPA & Hibernate](backend/spring/notes/05-spring-data-jpa.md)
> > - [06 - Validation & Global Exception Handling](backend/spring/notes/06-validation-exception-handling.md)
> > - [09 - Spring MVC & Thymeleaf](backend/spring/notes/09-spring-mvc-thymeleaf.md)
> > - [10 - Spring AOP (Aspect-Oriented Programming)](backend/spring/notes/10-spring-aop.md)
> >
> > </details>
>
> > <details>
> > <summary><strong>Security & Architecture</strong></summary>
> >
> > - [07 - Spring Security (Authentication & Authorization)](backend/spring/notes/07-spring-security.md)
> > - [08 - JWT Authentication (Stateless API Security)](backend/spring/notes/08-jwt-authentication.md)
> > - [11 - Microservices with Spring Boot & Spring Cloud](backend/spring/notes/11-microservices.md)
> > - [12 - Configuration, Profiles, Caching & Scheduling](backend/spring/notes/12-config-caching-scheduling.md)
> >
> > </details>
>
> > <details>
> > <summary><strong>Quality & Operations</strong></summary>
> >
> > - [13 - Testing Spring Boot Applications](backend/spring/notes/13-testing.md)
> > - [14 - Actuator, Observability & Production Readiness](backend/spring/notes/14-actuator-observability.md)
> > - [15 - Deploying Spring Boot (Docker, CI/CD, Cloud)](backend/spring/notes/15-deployment.md)
> >
> > </details>
>
> > <details>
> > <summary><strong>Reactive, Boilerplate Reduction & Batch</strong></summary>
> >
> > - [16 - WebClient & Reactive Programming (WebFlux)](backend/spring/notes/16-webclient-webflux.md)
> > - [17 - Reducing Boilerplate: Lombok & MapStruct](backend/spring/notes/17-lombok-mapstruct.md)
> > - [18 - Spring Batch & Application Events](backend/spring/notes/18-spring-batch-events.md)
> >
> > </details>
>
> </details>

</details>

<details>
<summary><strong>🎨 Frontend</strong> — HTML · CSS · JavaScript · Bootstrap</summary>

> <details>
> <summary><strong>📄 HTML</strong> — 6 notes · <code>frontend/html/Notes/</code></summary>
>
> - [01 - HTML Intro](frontend/html/Notes/01-Intro.md)
> - [02 - HTML Elements, Forms & HTML5](frontend/html/Notes/02-html-elements-forms.md)
> - [03 - Images, Media & Graphics](frontend/html/Notes/03-images-media-graphics.md)
> - [04 - Forms & Validation](frontend/html/Notes/04-forms-validation.md)
> - [05 - Semantics & Accessibility](frontend/html/Notes/05-semantics-accessibility.md)
> - [06 - HTML5 APIs & Modern HTML](frontend/html/Notes/06-html5-apis-modern.md)
>
> </details>

> <details>
> <summary><strong>🎨 CSS</strong> — 7 notes · <code>frontend/css/notes/</code></summary>
>
> - [01 - CSS Basics](frontend/css/notes/01-css-basics.md)
> - [02 - CSS Layout & Positioning](frontend/css/notes/02-css-layout.md)
> - [03 - CSS3 Features](frontend/css/notes/03-css3.md)
> - [04 - Responsive Design: Flexbox, Grid & Media Queries](frontend/css/notes/04-responsive-flexbox-grid.md)
> - [05 - Cascade, Specificity & The Box Model](frontend/css/notes/05-cascade-specificity-boxmodel.md)
> - [06 - Transitions, Transforms & Animations](frontend/css/notes/06-transitions-transforms-animations.md)
> - [07 - Custom Properties, Functions & Modern CSS](frontend/css/notes/07-variables-functions-modern-css.md)
>
> </details>

> <details>
> <summary><strong>🟨 JavaScript</strong> — 15 notes · <code>frontend/javascript/notes/</code></summary>
>
> - [01 - JavaScript Basics](frontend/javascript/notes/01-javascript-basics.md)
> - [02 - JavaScript Data Structures (Objects & Arrays)](frontend/javascript/notes/02-javascript-data.md)
> - [03 - JavaScript Control Flow & Functions](frontend/javascript/notes/03-javascript-control.md)
> - [04 - ECMAScript (ES) Overview](frontend/javascript/notes/04-javascript-ecmascript.md)
> - [05 - JavaScript Functions](frontend/javascript/notes/05-javascript-functions.md)
> - [06 - JavaScript Built-ins & Methods](frontend/javascript/notes/06-javascript-builtins.md)
> - [07 - Arrays of Objects](frontend/javascript/notes/07-array-of-objects.md)
> - [08 - Spread & Destructuring](frontend/javascript/notes/08-spread-destructuring.md)
> - [09 - DOM Manipulation & Events](frontend/javascript/notes/09-dom-events.md)
> - [10 - Asynchronous JavaScript (Promises, async/await, fetch)](frontend/javascript/notes/10-async-fetch.md)
> - [11 - Scope, Hoisting & Closures](frontend/javascript/notes/11-scope-closures.md)
> - [12 - Objects, Prototypes & Classes](frontend/javascript/notes/12-objects-prototypes-classes.md)
> - [13 - Modules (ESM & CommonJS)](frontend/javascript/notes/13-modules.md)
> - [14 - Error Handling & Debugging](frontend/javascript/notes/14-error-handling.md)
> - [15 - Browser Storage & Cookies](frontend/javascript/notes/15-storage-cookies.md)
>
> </details>

> <details>
> <summary><strong>🅱️ Bootstrap</strong> — 4 notes · <code>frontend/bootstrap/notes/</code></summary>
>
> - [01 - Bootstrap Framework](frontend/bootstrap/notes/01-bootstrap.md)
> - [02 - Bootstrap Grid & Layout](frontend/bootstrap/notes/02-grid-layout.md)
> - [03 - Bootstrap Components](frontend/bootstrap/notes/03-components.md)
> - [04 - Bootstrap Utilities & Customization](frontend/bootstrap/notes/04-utilities-customization.md)
>
> </details>

</details>

<details>
<summary><strong>⚛️ React</strong> — Fundamentals · State · Routing · Performance · Patterns</summary>

> <details>
> <summary><strong>Fundamentals &amp; Hooks</strong> — notes 01–03</summary>
>
> - [01 - React Introduction, JSX & Setup](react/notes/01-react-intro-jsx.md)
> - [02 - State, useState & Component Lifecycle](react/notes/02-state-usestate.md)
> - [03 - Hooks (useEffect, useRef, useContext, useReducer)](react/notes/03-hooks.md)
>
> </details>

> <details>
> <summary><strong>Routing, APIs &amp; State</strong> — notes 04–07</summary>
>
> - [04 - React Router (Nested & Dynamic Routes)](react/notes/04-react-router.md)
> - [05 - CRUD with APIs (Fetch, Axios, Loading & Errors)](react/notes/05-crud-api.md)
> - [06 - React Context (Auth & Theme State)](react/notes/06-context.md)
> - [07 - Redux & Redux Toolkit](react/notes/07-redux.md)
>
> </details>

> <details>
> <summary><strong>Performance, Structure &amp; Patterns</strong> — notes 08–12</summary>
>
> - [08 - Memoization & Lazy Loading (Performance)](react/notes/08-memoization-lazyloading.md)
> - [09 - Custom Hooks & Project Structure](react/notes/09-custom-hooks-structure.md)
> - [10 - Forms in React](react/notes/10-forms.md)
> - [11 - Testing React Applications](react/notes/11-testing.md)
> - [12 - React Patterns & Project Structure](react/notes/12-patterns-project.md)
>
> </details>

</details>

<details>
<summary><strong>🔐 DevSecOps</strong> — Git · Docker · CI/CD · Kubernetes · IaC · Observability</summary>

> <details>
> <summary><strong>Version Control &amp; Containers</strong> — notes 01–02</summary>
>
> - [01 - Git & Version Control](devsecops/notes/01-git.md)
> - [02 - Docker (Containers & Images)](devsecops/notes/02-docker.md)
>
> </details>

> <details>
> <summary><strong>CI/CD &amp; Orchestration</strong> — notes 03–04</summary>
>
> - [03 - CI/CD with Jenkins & GitHub Actions](devsecops/notes/03-ci-cd.md)
> - [04 - Kubernetes Fundamentals](devsecops/notes/04-kubernetes.md)
>
> </details>

> <details>
> <summary><strong>Linux &amp; Security</strong> — notes 05–06</summary>
>
> - [05 - Linux Essentials for Developers](devsecops/notes/05-linux-essentials.md)
> - [06 - DevSecOps (Shift-Left Security)](devsecops/notes/06-devsecops.md)
>
> </details>

> <details>
> <summary><strong>Infrastructure as Code &amp; Observability</strong> — notes 07–09</summary>
>
> - [07 - Infrastructure as Code with Terraform](devsecops/notes/07-terraform-iac.md)
> - [08 - Configuration Management with Ansible](devsecops/notes/08-ansible-config-management.md)
> - [09 - Monitoring, Logging & Observability](devsecops/notes/09-monitoring-logging-observability.md)
>
> </details>

</details>

---

## How diagrams render
All `mermaid` code blocks render automatically on GitHub. To preview locally,
use a Markdown viewer with Mermaid support (e.g., VS Code Markdown Preview
Mermaid).

> **Note:** GitHub renders Markdown statically, so the "graph" is a Mermaid
> diagram and the drill-down uses native collapsible sections (no JavaScript).
> On a self-hosted docs site you could replace these with a fully interactive
> graph, but this version works directly in the GitHub README.

## License
For personal learning use.
