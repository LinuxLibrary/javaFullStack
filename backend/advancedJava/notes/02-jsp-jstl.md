# 02 - JSP, JSTL and Expression Language

## Overview
**JSP (JavaServer Pages)** is a server-side templating technology that lets you
embed Java in HTML. At runtime the container translates a `.jsp` into a servlet.
**JSTL** and **EL** reduce scriptlet Java code and encourage a clean MVC view.

## Why it matters
- Many legacy Java web apps use JSP.
- Understanding JSP → servlet translation clarifies view rendering.
- MVC frameworks (Spring MVC, Thymeleaf) follow the same server-side rendering
  idea.

## Diagram — JSP to servlet lifecycle
```mermaid
flowchart LR
    JSP["index.jsp"] -->|translation| Servlet[".java servlet"]
    Servlet -->|compile| Class[".class"]
    Class -->|container| HTML["HTML response"]
    HTML --> Browser
```

## JSP directives
```jsp
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="header.jsp" %>
```

## Scriptlets (legacy — avoid)
```jsp
<% List<String> names = (List<String>) request.getAttribute("names"); %>
<% for (String n : names) { %>
    <li><%= n %></li>
<% } %>
```
Scriptlets mix logic and view → hard to maintain. Prefer EL + JSTL.

## Expression Language (EL)
```jsp
<p>Hello ${user.name}</p>
<p>Total: ${cart.total}</p>
<p>${empty cart ? 'Empty' : 'Has items'}</p>
```
- `$ { }` accesses attributes via getters (JavaBeans).
- Operators: `eq`, `ne`, `lt`, `gt`, `and`, `or`, `not`, `empty`, ternary.
- Implicit objects: `pageScope`, `requestScope`, `sessionScope`,
  `applicationScope`, `param`, `paramValues`, `header`, `cookie`.

## JSTL core tags
```jsp
<c:forEach var="p" items="${products}">
    <tr>
        <td>${p.name}</td>
        <td>${p.price}</td>
    </tr>
</c:forEach>

<c:if test="${not empty user}">
    <p>Welcome ${user.name}</p>
</c:if>

<c:choose>
    <c:when test="${role eq 'ADMIN'}">Admin panel</c:when>
    <c:otherwise>User panel</c:otherwise>
</c:choose>
```
Requires the JSTL dependency.

## Common JSP implicit objects
| Object | Type | Purpose |
|--------|------|---------|
| `request` | `HttpServletRequest` | Request data |
| `response` | `HttpServletResponse` | Response |
| `session` | `HttpSession` | Session |
| `application` | `ServletContext` | App-wide |
| `out` | `JspWriter` | Output |
| `pageContext` | `PageContext` | All scopes |
| `exception` | `Throwable` | Error page |

## Model–View–Controller with JSP
```mermaid
flowchart LR
    Browser -->|request| Controller[Servlet/Controller]
    Controller --> Model[Model / Service / DAO]
    Model --> Controller
    Controller -->|setAttribute + forward| View[JSP]
    View -->|HTML| Browser
```

```java
// Controller
List<Product> products = service.findAll();
request.setAttribute("products", products);
request.getRequestDispatcher("/WEB-INF/views/products.jsp")
       .forward(request, response);
```

## JSP vs Thymeleaf (modern)
| Feature | JSP | Thymeleaf |
|---------|-----|-----------|
| Runs standalone | Needs container | Template engine in Spring |
| Syntax | EL/JSTL/scriptlets | `th:*` attributes |
| Testable as HTML | No | Yes |
| Status | Legacy | Modern Spring default |

## Common Pitfalls
- Business logic in JSP (should be in controllers/services).
- Using scriptlets instead of JSTL.
- Forgetting `isELIgnored="false"`.
- Putting JSPs outside `WEB-INF` (direct access bypasses controllers).
- Not escaping output → XSS. Use `<c:out value="${...}"/>` or
  `fn:escapeXml`.

## Revision Points
1. JSP compiles into a servlet behind the scenes.
2. Prefer EL + JSTL over scriptlets.
3. JSPs belong under `WEB-INF/views` to enforce controller access.
4. EL uses getters and implicit scope objects.
5. JSP is legacy; Thymeleaf is the modern choice.

## Practice Exercises

1. **Basic — Product table with JSTL.** Iterate `${products}` with `<c:forEach>` and print each `${p.name}` / `${p.price}` in a `<tr>`. Expected: one row per product, e.g. `Widget | 9.99`.
2. **Intermediate — Role-based panel.** Use `<c:choose>` to render "Admin panel" when `${role eq 'ADMIN'}`, else "User panel". Expected: role `ADMIN` → Admin panel.
3. **Challenge — Escape reflected input.** Replace a scriptlet loop with EL/JSTL and render `?q=` via `<c:out value="${param.q}"/>`. Expected: `q=<script>` shows literal text, not an executed script.
