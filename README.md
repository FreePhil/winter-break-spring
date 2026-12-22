# Day 02 · Replace a hard-coded dependency

**Reference solution** · Week 1 · 3 hours · [Course guide](GUIDE.md)

How can a test search books that are absent from the sample catalog?

Prerequisite — the concepts from `day-01/maven-basics`. By the end, demonstrate the behavior in `BookServiceTest` and explain the result.

Check out `git switch day-02/dependency-injection-solution` from a clean tree. To inspect the changes without switching, run `git diff day-02/dependency-injection day-02/dependency-injection-solution -- src pom.xml library.http`. Windows uses `.\mvnw.cmd` instead of `./mvnw`.

## Understand the design · 30 min

A service that constructs its own repository chooses both the search algorithm and storage. An interface separates these responsibilities. Constructor injection lets the caller select the implementation and keeps the field final. This is dependency inversion in practice.

```mermaid
flowchart LR
Main --> BookService --> Catalog
MemoryCatalog -. implements .-> Catalog
Mock -. implements .-> Catalog
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/BookServiceTest.java) before opening the implementation.

1. Compare yesterday’s service with repository/Catalog.java. Find the only method that the search needs.
2. Pass the constructor argument into the field in service/BookService.java. Follow the production wiring in LibraryApplication and compare it with mock and when in the test.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Catalog](src/main/java/com/example/library/repository/Catalog.java) → [MemoryCatalog](src/main/java/com/example/library/repository/MemoryCatalog.java) → [BookService](src/main/java/com/example/library/service/BookService.java) → [LibraryApplication](src/main/java/com/example/library/LibraryApplication.java)

Compare the supplied changes with `git diff day-01/maven-basics-solution day-02/dependency-injection -- pom.xml src`.

1. Extract all() into a one-method interface.
2. Make the memory adapter implement it.
3. Move object construction into main.
4. Supply a different catalog in the test and verify the interaction.

**Expected result** — A test-only title can be found even though it never appears in MemoryCatalog.

**Experiment** — Try an empty repository with () -> List.of().

## Independent practice · 45 min

Stub an empty catalog, then two matching titles. Verify that one search consults the catalog once. Try replacing the mock with a lambda.

## Verification

```sh
./mvnw "-Dtest=BookServiceTest" test
```

Run the full build first.

```sh
./mvnw clean verify
java -cp target/classes com.example.library.LibraryApplication
```
The process should exit normally.

The focused check and full build must both pass. Read the assertion values in [BookServiceTest](src/test/java/com/example/library/BookServiceTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — Creating a new MemoryCatalog inside the service bypasses the stub and breaks the test.

## Review

Does constructor injection require Spring?

**Answer** — No. Ordinary Java supplies the argument here. Spring can automate the same wiring later.

Inspect [the change](src/main/java/com/example/library/service/BookService.java). The relevant excerpt is shown below.

```java

    public BookService(Catalog catalog) {
        this.catalog = catalog;
    }

```

[Further reading](https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html) · Next lesson — `git switch day-03/spring-core`
