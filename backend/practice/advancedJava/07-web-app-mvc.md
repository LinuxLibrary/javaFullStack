# 07 - Web Application Architecture & MVC — Practice

Source: [07 - Web Application Architecture & MVC](../../advancedJava/notes/07-web-app-mvc.md)

## Practice Exercises

1. **Basic — List controller.** In `UserServlet#doGet`, set `req.setAttribute("users", service.findAll())` and forward to `/WEB-INF/views/users.jsp`. Expected: `/users` renders the list; the JSP is not directly reachable.
2. **Intermediate — Post/Redirect/Get.** `POST /users` saves then `sendRedirect` to `GET /users`. Expected: refreshing the result page does not create a duplicate user.
3. **Challenge — Clean layering.** Move SQL out of the servlet into `UserService` + `UserRepository`; the service must not accept `HttpServletRequest`. Expected: a unit test calls `service.findAll()` with a fake repository and passes without a container.
