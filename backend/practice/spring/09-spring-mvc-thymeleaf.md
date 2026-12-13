# 09 - Spring MVC & Thymeleaf — Practice

Source: [09 - Spring MVC & Thymeleaf](../../spring/notes/09-spring-mvc-thymeleaf.md)

## Practice Exercises

1. **Basic — Render a list view.** Create a `@Controller` `GET /products` that adds `List.of(new Product("Pen", 10))` to the model and returns `products/list`. Render names with Thymeleaf.
   ```html
   <li th:each="p : ${products}" th:text="${p.name}">name</li>
   ```
   Expected output: browser shows `Pen` in the list.

2. **Intermediate — Form binding and validation.** Build `GET /products/new` (form) and `POST /products` that binds `@Valid @ModelAttribute("form") ProductForm`, checks `BindingResult`, and redirects on success. Expected: blank name re-renders form with field error; valid submit redirects to `/products`.

3. **Challenge — Detail page with fragments.** Add `GET /products/{id}` rendering `products/detail` using a shared navbar fragment (`th:replace`). Link from the list via `th:href="@{/products/{id}(id=${p.id})}"`. Expected: clicking a product shows its detail page with the shared navbar; unknown id shows a 404 error page.
