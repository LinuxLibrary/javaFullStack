# 02 - JSP, JSTL and Expression Language — Practice

Source: [02 - JSP, JSTL and Expression Language](../../advancedJava/notes/02-jsp-jstl.md)

## Practice Exercises

1. **Basic — Product table with JSTL.** Iterate `${products}` with `<c:forEach>` and print each `${p.name}` / `${p.price}` in a `<tr>`. Expected: one row per product, e.g. `Widget | 9.99`.
2. **Intermediate — Role-based panel.** Use `<c:choose>` to render "Admin panel" when `${role eq 'ADMIN'}`, else "User panel". Expected: role `ADMIN` → Admin panel.
3. **Challenge — Escape reflected input.** Replace a scriptlet loop with EL/JSTL and render `?q=` via `<c:out value="${param.q}"/>`. Expected: `q=<script>` shows literal text, not an executed script.
