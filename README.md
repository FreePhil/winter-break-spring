# Day 15 · Refactor without changing behavior

**Exercise** · Week 3 · 3 hours · [Course guide](GUIDE.md)

What files change together when a new lending rule arrives?

Prerequisite — the concepts from `day-14/rest-errors`. By the end, demonstrate the behavior in `CatalogTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-15/feature-packages
git switch -c student/day-15
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

Layer folders group technical roles. Feature folders keep a feature’s controller, service, model and repository close together. Java package boundaries affect imports and visibility. The application root still surrounds all scanned components.

```mermaid
flowchart LR
LibraryApplication --> book
LibraryApplication --> loan
loan --> inventory --> book
loan --> user
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/CatalogTest.java) before opening the implementation.

1. Use git diff HEAD~1 HEAD --stat to see the move. Run yesterday’s tests before editing. Look for the final service left in the old package.
2. Use IntelliJ Refactor → Move to place CatalogService in com.example.library.book. Update production and test imports. Restore the package assertion in the supplied architecture check by making the move.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[BookController](src/main/java/com/example/library/book/BookController.java) → [CatalogService](src/main/java/com/example/library/service/CatalogService.java) → [BookRepository](src/main/java/com/example/library/book/BookRepository.java) → [CatalogTest](src/test/java/com/example/library/CatalogTest.java)

Compare the supplied changes with `git diff day-14/rest-errors-solution day-15/feature-packages -- pom.xml src`.

1. List all references to the catalog service.
2. Move the implementation with IDE refactoring.
3. Compare package and import changes in git diff.
4. Rerun both mapping and API checks.
5. Do not change the public endpoints.

**Expected result** — The package check and the original response mapping assertion both pass.

**Experiment** — List the features that still depend on UserRepository.

## Independent practice · 45 min

Trace one dependency across features. Which public types could become package-private? Compare the HTTP response before and after moving code.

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

**Troubleshooting** — A file move without a package declaration change leaves the old fully qualified class name.

## Review

Why keep LibraryApplication above every feature?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 15"
git diff HEAD day-15/feature-packages-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html) · Next lesson — `git switch day-16/basic-security`
