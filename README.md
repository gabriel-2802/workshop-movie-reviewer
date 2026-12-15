# Movies API (Stage 3: JWT auth, roles, ProblemDetail errors, logging, Swagger)

Spring Boot 4.2.0, Java 25, Maven. Data lives in PostgreSQL 18 (Docker) and survives restarts. `DataSeeder` loads demo data only when the database is empty.

## Database

```bash
docker compose up -d        # PostgreSQL 18 on localhost:5432, data in the named volume `movies-data`
docker compose ps
docker exec -it movies-postgres psql -U movies -d movies   # \dt, \d reviews
```

The app reads `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` (defaults: `jdbc:postgresql://localhost:5432/movies`, `movies`, `movies`). Hibernate creates the tables (`ddl-auto: update`, workshop only; use Flyway/Liquibase and `validate` in production).

**Stage 3 needs a fresh database.** `users` gains a `NOT NULL role` column and the old seeded passwords were plain text, which `ddl-auto: update` cannot fix. Run `docker compose down -v && docker compose up -d` before the first stage 3 start (this is why real projects use Flyway).

Reset the database (drops the volume, the next start re-seeds):

```bash
docker compose down -v
```

## Run

```bash
export JAVA_HOME=/home/data/cad_design/m80090/tools/amazon-corretto-25.0.4.10.1-linux-x64
export PATH=$JAVA_HOME/bin:$PATH
mvn -v                      # must report Java 25
mvn clean package           # tests use in-memory H2, Docker not needed
java -jar target/movies-0.0.1-SNAPSHOT.jar   # http://localhost:8080
```

Postman collection: `postman/movies.postman_collection.json`.

## Auth, roles and Swagger

Demo credentials (seeded, **demo only**): `alice` / `password1` (USER), `bob` / `password2` (USER), `admin` / `adminpass1` (ADMIN).

```bash
TOKEN=$(curl -s -H 'Content-Type: application/json' -d '{"username":"admin","password":"adminpass1"}' localhost:8080/auth/login | jq -r .accessToken)
curl -H "Authorization: Bearer $TOKEN" localhost:8080/auth/me
```

- Swagger UI: http://localhost:8080/swagger-ui.html (click **Authorize**, paste the `accessToken`). Raw spec: `/v3/api-docs`.
- Passwords are stored as `{bcrypt}...`. Tokens are HS256 JWTs (claims `iss`, `sub`, `iat`, `exp`, `roles`), valid 1 hour.
- Config: `JWT_SECRET` (at least 32 characters; the app refuses to start otherwise), `app.jwt.issuer`, `app.jwt.expiration`.
- Every response has an `X-Request-Id` header (a valid incoming one is reused). Errors are RFC 9457 `application/problem+json` with `status`, `detail`, `instance`, `timestamp`, `requestId`, and `errors` for validation failures.
- Logs go to the console and `logs/movies.log`, with `[requestId] [user]` on every line. Passwords, tokens and the `Authorization` header are never logged.
- **Contract change from stage 2:** `POST /reviews` no longer takes `userId`; the author is the logged-in user.
- A USER editing a review id that does not exist gets 403 (not 404), so ids are not revealed. ADMIN gets 404.

### Authorization matrix

| Endpoint | Anonymous | USER | ADMIN |
|---|---|---|---|
| `POST /auth/register`, `POST /auth/login` | yes | yes | yes |
| `GET /auth/me` | 401 | yes | yes |
| `GET /movies/**`, `GET /reviews/**` | yes | yes | yes |
| `POST/PUT/PATCH/DELETE /movies/**` | 401 | 403 | yes |
| `POST /reviews` | 401 | yes (author = you) | yes |
| `PUT/PATCH/DELETE /reviews/{id}` | 401 | own review, else 403 | any |
| `/users/**` (incl. role change via `PATCH`) | 401 | 403 | yes |
| Swagger UI, `/v3/api-docs` | yes | yes | yes |

Not covered: refresh tokens, logout/revocation, external OAuth2 login, CORS, rate limiting, Flyway.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/movies?title=` | 200 | |
| GET | `/movies/{id}` | 200 | 404 |
| POST | `/movies` | 201 + Location | 400 (validation) |
| PUT | `/movies/{id}` | 200 | 400, 404 |
| PATCH | `/movies/{id}` | 200 | 400 (validation), 404 |
| DELETE | `/movies/{id}` | 204 (also deletes its reviews) | 404 |
| GET | `/movies/{id}/reviews` | 200 | 404 |
| GET | `/movies/{id}/average-grade` | 200 (`averageGrade` omitted if no reviews) | 404 |
| POST | `/auth/register` | 201 + Location | 400, 409 |
| POST | `/auth/login` | 200 (token) | 400, 401 |
| GET | `/auth/me` | 200 | 401 |
| GET | `/users` | 200 | |
| GET | `/users/{id}` | 200 | 404 |
| POST | `/users` | 201 + Location | 400 (validation) |
| PUT | `/users/{id}` | 200 | 400, 404 |
| PATCH | `/users/{id}` | 200 | 400 (validation), 404 |
| DELETE | `/users/{id}` | 204 (also deletes their reviews) | 404 |
| GET | `/users/{id}/reviews` | 200 | 404 |
| GET | `/reviews?movieId=&userId=` | 200 | |
| GET | `/reviews/{id}` | 200 | 404 |
| POST | `/reviews` | 201 + Location | 400 (validation, unknown movie) |
| PUT | `/reviews/{id}` | 200 | 400, 404 |
| PATCH | `/reviews/{id}` | 200 | 400 (validation), 404 |
| DELETE | `/reviews/{id}` | 204 | 404 |

Responses never include user passwords. Username and email are unique (409 on conflict).

## Validation (`@Valid`)

| Field | Rule |
|---|---|
| movie `title` | required, not blank, max 200 (PATCH: 1 to 200 if sent) |
| movie `releaseYear` | 1888 to 2100 |
| user `username` | required, 3 to 50 |
| user `email` | required, valid email, max 254 |
| user `password` | required, 8 to 100 (stored as a BCrypt hash) |
| review `movieId`, `grade` | required; `grade` 1 to 10 |
| review `comment` | max 1000 |

PATCH endpoints use separate `*PatchRequest` types: every field is optional, but whatever is sent must be valid.
A failed validation returns 400 with a `ProblemDetail`; `errors` maps each failed field to its message. An unknown `movieId` on `POST /reviews` is a business rule and also returns 400.

Deleting a movie or user cascades to its reviews (JPA `cascade = ALL, orphanRemoval = true`); the SQL log shows each delete.
