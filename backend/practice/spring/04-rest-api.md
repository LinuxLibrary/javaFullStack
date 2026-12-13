# 04 - Building REST APIs with Spring Boot — Practice

Source: [04 - Building REST APIs with Spring Boot](../../spring/notes/04-rest-api.md)

## Practice Exercises

1. **Basic — Create a GET endpoint.** Build `GET /api/books/{id}` that returns a `BookResponse(id, title)` for an in-memory book (`id=1`, title `"Dune"`).
   ```http
   GET /api/books/1
   ```
   Expected output: `200 OK` with `{"id":1,"title":"Dune"}`.

2. **Intermediate — POST with validation and 201.** Add `POST /api/books` accepting `BookRequest(@NotBlank String title, @Positive BigDecimal price)`. Return `201 Created` with the saved DTO.
   ```bash
   curl -X POST localhost:8080/api/books -H 'Content-Type: application/json' \
     -d '{"title":"Dune","price":499.0}'
   ```
   Expected: `201` with the created book; a blank title returns `400 Bad Request`.

3. **Challenge — Paginated resource API.** Implement `GET /api/books?page=0&size=2&sort=title` returning a `Page<BookResponse>` from a service. Also support `DELETE /api/books/{id}` returning `204 No Content`. Expected: page metadata (`totalElements`, `content` size 2) and `204` on delete.
