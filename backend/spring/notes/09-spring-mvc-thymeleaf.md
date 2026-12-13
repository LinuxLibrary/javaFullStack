# 09 - Spring MVC & Thymeleaf

## Overview
Spring MVC is a web framework built on the **Model-View-Controller** pattern.
`DispatcherServlet` routes requests to controllers, which populate a model and
return a view (often Thymeleaf templates). REST controllers are a specialization
that return data instead of views.

## Diagram — Request flow in Spring MVC
```mermaid
sequenceDiagram
    participant C as Client
    participant DS as DispatcherServlet
    participant HM as HandlerMapping
    participant Ctrl as Controller
    participant VR as ViewResolver
    participant V as Thymeleaf
    C->>DS: GET /products
    DS->>HM: which handler?
    HM-->>DS: ProductController.list
    DS->>Ctrl: invoke
    Ctrl-->>DS: ModelAndView
    DS->>VR: resolve view
    VR->>V: render HTML
    V-->>C: HTML response
```

## Controllers
```java
@Controller
@RequestMapping("/products")
public class ProductViewController {

    private final ProductService service;
    public ProductViewController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", service.findAll());
        return "products/list";   // templates/products/list.html
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", service.findById(id));
        return "products/detail";
    }
}
```

## Thymeleaf essentials
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<body>
  <h1 th:text="${product.name}">Name</h1>

  <ul>
    <li th:each="p : ${products}"
        th:text="${p.name} + ' - ' + ${p.price}"></li>
  </ul>

  <a th:href="@{/products/{id}(id=${product.id})}">View</a>

  <form th:action="@{/products}" th:object="${form}" method="post">
    <input th:field="*{name}" />
    <span th:if="${#fields.hasErrors('name')}"
          th:errors="*{name}">error</span>
    <button type="submit">Save</button>
  </form>
</body>
</html>
```

## Thymeleaf syntax
| Syntax | Purpose |
|--------|---------|
| `th:text` | Text content (escaped) |
| `th:utext` | Unescaped HTML (careful: XSS) |
| `th:each` | Loop |
| `th:if` / `th:unless` | Conditionals |
| `th:href` / `th:action` | URL building |
| `th:field` | Form binding |
| `th:object` | Form backing object |
| `@{...}` | Context-aware URL |
| `${...}` | Variable expression |

## Form handling
```java
@GetMapping("/new")
public String createForm(Model model) {
    model.addAttribute("form", new ProductForm());
    return "products/form";
}

@PostMapping
public String create(@Valid @ModelAttribute("form") ProductForm form,
                     BindingResult result, RedirectAttributes ra) {
    if (result.hasErrors()) return "products/form";
    service.create(form);
    ra.addFlashAttribute("message", "Product created");
    return "redirect:/products";
}
```

## Layouts and fragments
```html
<!-- fragments/layout.html -->
<html xmlns:th="http://www.thymeleaf.org">
<body>
  <nav th:fragment="navbar">...</nav>
  <div th:replace="~{fragments/layout :: navbar}"></div>
</body>
</html>
```

## Static resources
- `src/main/resources/static/` → served at `/`
- `src/main/resources/templates/` → Thymeleaf views
- `src/main/resources/public/` → also served

## Error pages
- `templates/error/404.html`, `500.html` are auto-detected.
- Customize with a `@ControllerAdvice` + `ErrorController`.

## MVC vs REST
| Aspect | MVC (Thymeleaf) | REST (`@RestController`) |
|--------|-----------------|--------------------------|
| Response | HTML view | JSON/XML |
| Controller | `@Controller` | `@RestController` |
| State | Server-rendered | Stateless |
| Frontend | Coupled templates | Separate SPA |

## Common Pitfalls
- Using `th:utext` with user input → XSS.
- Forgetting `@ModelAttribute` name matching.
- Business logic in controllers (move to services).
- Missing `BindingResult` immediately after the validated parameter.
- Not using `redirect:` after POST (double submission).

## Revision Points
1. `DispatcherServlet` is the front controller.
2. `@Controller` returns view names; `@RestController` returns data.
3. Thymeleaf uses `th:*` attributes and escaped `th:text`.
4. Forms bind via `@ModelAttribute` + `th:field`.
5. Redirect after POST to prevent resubmission.

## Practice Exercises

1. **Basic — Render a list view.** Create a `@Controller` `GET /products` that adds `List.of(new Product("Pen", 10))` to the model and returns `products/list`. Render names with Thymeleaf.
   ```html
   <li th:each="p : ${products}" th:text="${p.name}">name</li>
   ```
   Expected output: browser shows `Pen` in the list.

2. **Intermediate — Form binding and validation.** Build `GET /products/new` (form) and `POST /products` that binds `@Valid @ModelAttribute("form") ProductForm`, checks `BindingResult`, and redirects on success. Expected: blank name re-renders form with field error; valid submit redirects to `/products`.

3. **Challenge — Detail page with fragments.** Add `GET /products/{id}` rendering `products/detail` using a shared navbar fragment (`th:replace`). Link from the list via `th:href="@{/products/{id}(id=${p.id})}"`. Expected: clicking a product shows its detail page with the shared navbar; unknown id shows a 404 error page.
