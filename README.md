# Day 13 · Separate JSON from the object graph

**Exercise** · Week 3 · 3 hours · [Course guide](GUIDE.md)

What would happen if every author serialized all their books recursively?

Prerequisite — the concepts from `day-12/transactions`. By the end, demonstrate the behavior in `CatalogTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-13/dto-validation
git switch -c student/day-13
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

Records define small request and response shapes. Validation checks request structure before business logic runs. Mapping inside a transaction lets Hibernate load associations before the context closes. The response contains author names and available copy IDs, without recursive links.

```mermaid
flowchart LR
JSON --> ValidatedInput --> CatalogService --> View --> JSON
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/CatalogTest.java) before opening the implementation.

1. Read Input and View. Run library.http in order using returned IDs. Try an empty authorIds array and expect 400.
2. In service/CatalogService.java include only AVAILABLE copies in the response. Follow the stream from entity to ID.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[BookController](src/main/java/com/example/library/controller/BookController.java) → [CatalogService](src/main/java/com/example/library/service/CatalogService.java) → [CatalogTest](src/test/java/com/example/library/CatalogTest.java)

Compare the supplied changes with `git diff day-12/transactions-solution day-13/dto-validation -- pom.xml src`.

1. Define request records with constraints.
2. Apply @Valid to request bodies.
3. Resolve author IDs inside the transaction.
4. Build response records containing simple values.
5. Exclude unavailable copies before collecting IDs.

**Expected result** — A book with only a borrowed copy has an empty availableCopies list.

**Experiment** — Submit a request containing an unknown field and observe the mapper configuration.

## Independent practice · 45 min

Add one available and one retired copy to the unit test. Check the exact returned IDs. Try removing an author still linked to a book.

## Verification

```sh
./mvnw "-Dtest=CatalogTest" test
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [CatalogTest](src/test/java/com/example/library/CatalogTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — An empty authors array fails validation. A nonexistent author ID passes structural validation and fails lookup.

## Review

Why keep a DTO when it repeats some entity fields?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 13"
git diff HEAD day-13/dto-validation-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html) · Next lesson — `git switch day-14/rest-errors`
