# Day 01 · A book with a valid title

**Exercise** · Week 1 · 3 hours · [Course guide](GUIDE.md)

How can two classmates run the same tests without installing Maven globally?

Prerequisite — basic Java, OOP and SQL. By the end, demonstrate the behavior in `BookTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-01/maven-basics
git switch -c student/day-01
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

The wrapper selects Maven. The POM selects dependencies and the Java release. Maven compiles production classes before test classes. A record’s compact constructor can reject invalid input before the generated fields are assigned.

```mermaid
flowchart LR
LibraryApplication --> BookService --> MemoryCatalog --> Book
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/BookTest.java) before opening the implementation.

1. Open pom.xml and locate java.version and the test dependency. Run the failing test and read the expected and actual values.
2. In entity/Book.java reject null or blank input with IllegalArgumentException. Strip surrounding whitespace before the constructor finishes.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Build the first program

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Book](src/main/java/com/example/library/entity/Book.java) → [MemoryCatalog](src/main/java/com/example/library/repository/MemoryCatalog.java) → [BookService](src/main/java/com/example/library/service/BookService.java) → [LibraryApplication](src/main/java/com/example/library/LibraryApplication.java)

1. Create the record with a title component.
2. Build two examples in an immutable list.
3. Stream that list and filter titles by a lowercase query.
4. Call the search from main and print the result.

**Expected result** — Dune appears when you search for du. Emma does not.

**Experiment** — Change the query to an empty string and predict the list size.

## Independent practice · 45 min

Run LibraryApplication and trace the two sample titles through the stream. Add a test for null and another for a title containing an internal space.

## Verification

```sh
./mvnw "-Dtest=BookTest" test
```

Run the full build first.

```sh
./mvnw clean verify
java -cp target/classes com.example.library.LibraryApplication
```
The process should exit normally.

The focused check and full build must both pass. Read the assertion values in [BookTest](src/test/java/com/example/library/BookTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — A null check must run before isBlank. Short-circuit OR prevents a null dereference.

## Review

Why use strip instead of removing every space?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 01"
git diff HEAD day-01/maven-basics-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html) · Next lesson — `git switch day-02/dependency-injection`
