# Movies API (Stage 2: PostgreSQL + JPA)

Spring Boot 4.2.0, Java 25, Maven. Data lives in PostgreSQL 18 (Docker) and survives restarts. `DataSeeder` loads demo data only when the database is empty.

## Database

```bash
docker compose up -d        # PostgreSQL 18 on localhost:5432, data in the named volume `movies-data`
docker compose ps
docker exec -it movies-postgres psql -U movies -d movies   # \dt, \d reviews
```

The app reads `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` (defaults: `jdbc:postgresql://localhost:5432/movies`, `movies`, `movies`). Hibernate creates the tables (`ddl-auto: update`, workshop only; use Flyway/Liquibase and `validate` in production).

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
| GET | `/users` | 200 | |
| GET | `/users/{id}` | 200 | 404 |
| POST | `/users` | 201 + Location | 400 (validation) |
| PUT | `/users/{id}` | 200 | 400, 404 |
| PATCH | `/users/{id}` | 200 | 400 (validation), 404 |
| DELETE | `/users/{id}` | 204 (also deletes their reviews) | 404 |
| GET | `/users/{id}/reviews` | 200 | 404 |
| GET | `/reviews?movieId=&userId=` | 200 | |
| GET | `/reviews/{id}` | 200 | 404 |
| POST | `/reviews` | 201 + Location | 400 (validation, unknown movie/user) |
| PUT | `/reviews/{id}` | 200 | 400, 404 |
| PATCH | `/reviews/{id}` | 200 | 400 (validation), 404 |
| DELETE | `/reviews/{id}` | 204 | 404 |

Responses never include user passwords.

## Validation (`@Valid`)

| Field | Rule |
|---|---|
| movie `title` | required, not blank, max 200 (PATCH: 1 to 200 if sent) |
| movie `releaseYear` | 1888 to 2100 |
| user `username` | required, 3 to 50 |
| user `email` | required, valid email, max 254 |
| user `password` | required, 8 to 100 (still stored in plain text until stage 3) |
| review `movieId`, `userId`, `grade` | required; `grade` 1 to 10 |
| review `comment` | max 1000 |

PATCH endpoints use separate `*PatchRequest` types: every field is optional, but whatever is sent must be valid.
A failed validation returns 400 with Boot's default error body; `errors` lists each failed field
(`spring.web.error.include-binding-errors: always`). An unknown `movieId`/`userId` on `POST /reviews` is a business rule and also returns 400.

Deleting a movie or user cascades to its reviews (JPA `cascade = ALL, orphanRemoval = true`); the SQL log shows each delete.
