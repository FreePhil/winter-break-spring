# Day 14 · Make failures useful to clients

**Exercise** · Week 3 · 3 hours · [Course guide](GUIDE.md)

How can a client distinguish a missing resource from a business conflict?

Prerequisite — the concepts from `day-13/dto-validation`. By the end, demonstrate the behavior in `ErrorsTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-14/rest-errors
git switch -c student/day-14
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

Advice translates exceptions across controllers. ProblemDetail provides a stable status and detail without exposing a database stack trace. A sorted page bounds each response and fixes ordering for a stable catalog.

```mermaid
flowchart LR
Request --> Controller --> Service
Service --> Advice --> ProblemDetail
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/ErrorsTest.java) before opening the implementation.

1. Find the advice in exception/Errors.java. Compare an unknown book with a duplicate ISBN. Inspect both HTTP status and JSON.
2. Map a missing record to 404 and a violated business rule to 409. Read the PageRequest in CatalogService. Try /api/books?page=0 and page=-1.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Errors](src/main/java/com/example/library/exception/Errors.java) → [BookController](src/main/java/com/example/library/controller/BookController.java) → [CatalogService](src/main/java/com/example/library/service/CatalogService.java) → [ErrorsTest](src/test/java/com/example/library/ErrorsTest.java)

Compare the supplied changes with `git diff day-13/dto-validation-solution day-14/rest-errors -- pom.xml src`.

1. Separate missing, denied and conflicting operations in controller advice.
2. Return a ProblemDetail for each.
3. Apply a nonnegative page parameter.
4. Create a sorted PageRequest before invoking the repository.

**Expected result** — A missing title by ID returns 404. A conflict returns 409. Both have a detail field.

**Experiment** — Compare the response body for a missing book with the one for a malformed request.

## Independent practice · 45 min

Add an assertion that a constraint error hides SQL. Create 21 titles and check page boundaries at 0 and 1. Observe the stable ID order.

## Verification

```sh
./mvnw "-Dtest=ErrorsTest" test
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [ErrorsTest](src/test/java/com/example/library/ErrorsTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — Page numbering starts at zero. Avoid returning raw exception messages from a database driver.

## Review

Why does an empty search return 200 while a missing ID returns 404?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 14"
git diff HEAD day-14/rest-errors-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html) · Next lesson — `git switch day-15/feature-packages`
