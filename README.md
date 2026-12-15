# Movies API (Stage 1: in-memory)

Spring Boot 4.2.0, Java 25, Maven. Data lives in `ConcurrentHashMap`s and resets on restart (demo data is loaded by `DataSeeder`).

## Run

```bash
export JAVA_HOME=/home/data/cad_design/m80090/tools/amazon-corretto-25.0.4.10.1-linux-x64
export PATH=$JAVA_HOME/bin:$PATH
mvn -v                      # must report Java 25
mvn clean package
java -jar target/movies-0.0.1-SNAPSHOT.jar   # http://localhost:8080
```

Postman collection: `postman/movies.postman_collection.json`.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/movies?title=` | 200 | |
| GET | `/movies/{id}` | 200 | 404 |
| POST | `/movies` | 201 + Location | 400 (no title) |
| PUT | `/movies/{id}` | 200 | 400, 404 |
| PATCH | `/movies/{id}` | 200 | 404 |
| DELETE | `/movies/{id}` | 204 (also deletes its reviews) | 404 |
| GET | `/movies/{id}/reviews` | 200 | 404 |
| GET | `/movies/{id}/average-grade` | 200 (`averageGrade` omitted if no reviews) | 404 |
| GET | `/users` | 200 | |
| GET | `/users/{id}` | 200 | 404 |
| POST | `/users` | 201 + Location | 400 (username/email/password missing) |
| PUT | `/users/{id}` | 200 | 400, 404 |
| PATCH | `/users/{id}` | 200 | 404 |
| DELETE | `/users/{id}` | 204 (also deletes their reviews) | 404 |
| GET | `/users/{id}/reviews` | 200 | 404 |
| GET | `/reviews?movieId=&userId=` | 200 | |
| GET | `/reviews/{id}` | 200 | 404 |
| POST | `/reviews` | 201 + Location | 400 (missing fields, grade not 1–10, unknown movie/user) |
| PUT | `/reviews/{id}` | 200 | 400, 404 |
| PATCH | `/reviews/{id}` | 200 | 400 (grade), 404 |
| DELETE | `/reviews/{id}` | 204 | 404 |

Responses never include user passwords.
