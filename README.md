# Day 06 · Two databases with different jobs

**Exercise** · Week 2 · 3 hours · [Course guide](GUIDE.md)

How do we keep tests away from a developer’s records?

Prerequisite — the concepts from `day-05/spring-web-mvc`. By the end, demonstrate the behavior in `PostgresIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-06/postgres-containers
git switch -c student/day-06
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

Compose publishes a fixed loopback port for manual work. Testcontainers starts another server on a dynamically assigned port. DynamicPropertySource overrides the three connection properties before Boot builds its DataSource. The shared container lives for the test JVM.

```mermaid
flowchart LR
App --> Compose --> DevDB
PostgresIT --> Testcontainers --> TemporaryDB
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/PostgresIT.java) before opening the implementation.

1. Read compose.yaml. Start Compose and run docker compose exec db psql -U library -c "select current_database()". Expect library.
2. Open src/test/java/com/example/library/Database.java. Register db::getJdbcUrl under spring.datasource.url alongside the username and password. Inspect the JDBC URL in the verify log.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Database](src/test/java/com/example/library/Database.java) → [PostgresIT](src/test/java/com/example/library/PostgresIT.java)

Compare the supplied changes with `git diff day-05/spring-web-mvc-solution day-06/postgres-containers -- pom.xml src`.

1. Add JDBC, the runtime PostgreSQL driver and the test-scoped PostgreSQL module.
2. Define one static container for the suite.
3. Supply connection values before context startup.
4. Inject JdbcTemplate and query the current database name.

**Expected result** — The returned database name matches the container configuration even if Compose is stopped.

**Experiment** — Find the host port in the test log and compare it with the Compose port.

## Independent practice · 45 min

Stop the Compose service with docker compose stop db. Run verify again with Docker still running. Explain why the catalog still uses memory today.

## Verification

```sh
./mvnw "-Dit.test=PostgresIT" verify
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [PostgresIT](src/test/java/com/example/library/PostgresIT.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — A Docker connection error occurs before JDBC. Check docker info and Linux container mode first.

## Review

Why avoid localhost:55432 in an integration test?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 06"
git diff HEAD day-06/postgres-containers-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://java.testcontainers.org/) · Next lesson — `git switch day-07/jpa-basics`
