# EduStack Spring Backend

This `server1/` folder is a Spring Boot migration scaffold for the existing Node/Express backend in `server/`.

The React frontend can keep using the same `VITE_BACKEND_URL`; point it to this server when ready:

```env
VITE_BACKEND_URL=http://localhost:8080
```

## Run

Use Java 17:

```powershell
cd server1
mvn spring-boot:run
```

If Maven uses Java 8 on your machine, set `JAVA_HOME` to your Java 17 installation before running Maven.

For educator approval emails, configure the admin recipient and SMTP credentials. Gmail requires an app password:

```env
ADMIN_EMAIL=you@example.com
ADMIN_PASS=your_gmail_app_password
```

You can also use provider-specific SMTP settings with `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, and `MAIL_PASSWORD`.

## Current Coverage

- `/api/course/*`
- `/api/user/*`
- `/api/educator/*`
- `/api/admin/*`
- `/api/ai/*`
- `/clerk`
- `/stripe`

The scaffold mirrors the old JSON response shape: `{ "success": true }` or `{ "success": false, "message": "..." }`.

## Follow-Up Work

- Replace lightweight JWT claim parsing with verified Clerk JWKS validation.
- Connect admin approve/ban actions to Clerk metadata updates.
- Replace mock AI output with Gemini API calls.
- Implement real YouTube duration lookup.
- Add integration tests against the existing frontend API contract.
