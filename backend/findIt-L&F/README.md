# findIt-L&F — Backend

Spring Boot 4.1.3 / Java 17 REST API for the FindIt Lost & Found Management System.

## Package
`com.tatastrive.findit`

## Configuration
Set these environment variables before running:
- `DB_PASSWORD` — MySQL password
- `JWT_SECRET` — Base64-encoded secret for HS256 JWT signing (use a strong random secret)
- `FINDIT_ADMIN_EMAIL` — optional initial administrator email
- `FINDIT_ADMIN_PASSWORD` — optional initial administrator password
- `DB_URL` — optional, defaults to `jdbc:mysql://localhost:3306/findit_db`
- `DB_USERNAME` — optional, defaults to `root`
- `UPLOAD_DIRECTORY` — optional, defaults to `uploads`

Never commit real secrets. `application.properties` uses environment placeholders.

## Run in Eclipse
1. Import this folder as an Existing Maven Project.
2. Ensure Java 17 is selected.
3. Create the MySQL database `findit_db`.
4. Add the environment variables to the Run Configuration.
5. Run `FinditApplication.java`.

## Run from terminal
`./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

Swagger UI: http://localhost:8080/swagger-ui/index.html

## API groups
- `/api/auth` — registration and login
- `/api/categories` — categories
- `/api/items` — reports, filters, item matching and ownership
- `/api/claims` — user claims and admin review
- `/api/images` — local image uploads
- `/api/dashboard` — user dashboard metrics
- `/api/admin` and `/api/admin/dashboard` — admin user and analytics APIs

The project source has not been declared production-ready until a local Maven build, database-backed integration tests and end-to-end checks have passed.
