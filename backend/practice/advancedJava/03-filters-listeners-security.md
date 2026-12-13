# 03 - Filters, Listeners & Web Security Basics — Practice

Source: [03 - Filters, Listeners & Web Security Basics](../../advancedJava/notes/03-filters-listeners-security.md)

## Practice Exercises

1. **Basic — UTF-8 encoding filter.** In `doFilter`, call `req.setCharacterEncoding("UTF-8")`, set the response charset, then `chain.doFilter`. Expected: `name=José` arrives intact.
2. **Intermediate — Auth filter.** Permit `/login` and `/static/*`; otherwise redirect to `/login` when the session has no `user`. Expected: `/orders` while logged out → `302 /login`.
3. **Challenge — Headers + lifecycle.** Add a filter setting `X-Frame-Options: DENY` and `X-Content-Type-Options: nosniff`, plus a `ServletContextListener` that opens a pool on start and closes it on stop. Expected: headers present; pool shut down on undeploy.
