# 06 - React Context (Auth & Theme State) — Practice

Source: [06 - React Context (Auth & Theme State)](../notes/06-context.md)

## Practice Exercises

1. **Basic — Theme toggle context.** Create a `ThemeContext` with `theme` (`"light"|"dark"`) and `toggle`. Provide it at the root and consume it in a `Toolbar` to switch class names and button label.
   Expected: Clicking toggle updates every consuming component; no prop drilling through intermediate components.

2. **Intermediate — Auth context hook.** Implement `AuthProvider` exposing `{ user, login, logout }` and a `useAuth()` hook that throws if used outside the provider. Show the user's name and a Logout button in `Navbar` when logged in.
   Expected: Logging in updates the navbar immediately; logging out clears the user; misuse outside provider throws a clear error.

3. **Challenge — Combined providers with memoized value.** Build an app wrapped in `AuthProvider` and `ThemeProvider` (extract `AppProviders`). Memoize each provider's value with `useMemo` and protect a `/profile` route so it reads the user from context.
   Expected: Profile shows the authenticated user; unauthenticated access is blocked; provider values keep stable references when unrelated state doesn't change.
