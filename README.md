# Day 07 · Persist a title and search it

**Exercise** · Week 2 · 3 hours · [Course guide](GUIDE.md)

Who writes the SQL when the repository has no implementation class?

Prerequisite — the concepts from `day-06/postgres-containers`. By the end, demonstrate the behavior in `MappingIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-07/jpa-basics
git switch -c student/day-07
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

JPA describes mappings. Hibernate tracks managed entities in a persistence context and issues SQL. Spring Data creates a proxy that parses repository method names. An identity column supplies an ID on insert. The web endpoint now reads PostgreSQL, so an empty catalog is expected.

```mermaid
flowchart LR
Controller --> RepositoryProxy --> Hibernate --> PostgreSQL
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/MappingIT.java) before opening the implementation.

1. Read entity/Book.java and identify the generated key and unique ISBN. Locate the search call in MappingIT.
2. Restore case-insensitive containment in repository/BookRepository.java. If you change the method name, update the controller and test as well. Look for the generated where clause.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Book](src/main/java/com/example/library/entity/Book.java) → [BookRepository](src/main/java/com/example/library/repository/BookRepository.java) → [BookController](src/main/java/com/example/library/controller/BookController.java) → [MappingIT](src/test/java/com/example/library/MappingIT.java)

Compare the supplied changes with `git diff day-06/postgres-containers-solution day-07/jpa-basics -- pom.xml src`.

1. Replace the memory catalog with a JPA entity and generated Long ID.
2. Extend JpaRepository.
3. Save a known title, search by a partial title, then wire the controller to return just the titles.
4. Configure the slice to keep the PostgreSQL connection.

**Expected result** — A partial uppercase query finds a mixed-case title.

**Experiment** — Run docker compose exec db psql -U library -c "select * from books" during manual startup. Why are test rows absent?

## Independent practice · 45 min

Add an update followed by flush and clear. Reload by id, assert the new title, then delete and check findById. Compare results with a managed object read before clear.

## Verification

```sh
./mvnw "-Dit.test=MappingIT" verify
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [MappingIT](src/test/java/com/example/library/MappingIT.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — create-drop is for the disposable course database only. Stopping the app drops its tables.

## Review

Why can checking a field immediately after assignment mislead us?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 07"
git diff HEAD day-07/jpa-basics-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) · Next lesson — `git switch day-08/book-authors`
