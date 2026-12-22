# Day 04 · From manual configuration to Boot

**Reference solution** · Week 1 · 3 hours · [Course guide](GUIDE.md)

Can we remove the two factory methods without losing the object graph?

Prerequisite — the concepts from `day-03/spring-core`. By the end, demonstrate the behavior in `BootTest` and explain the result.

Check out `git switch day-04/spring-boot-solution` from a clean tree. To inspect the changes without switching, run `git diff day-04/spring-boot day-04/spring-boot-solution -- src pom.xml library.http`. Windows uses `.\mvnw.cmd` instead of `./mvnw`.

## Understand the design · 30 min

SpringApplication creates the context. @SpringBootApplication combines configuration, component scanning and conditional auto-configuration. Scanning finds our service and repository under the application package. A starter supplies libraries that make certain conditions match.

```mermaid
flowchart LR
SpringApplication --> Scan --> BookService --> MemoryCatalog
YAML --> Environment
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/BootTest.java) before opening the implementation.

1. Find the starter in pom.xml. Compare LibraryApplication to yesterday and inspect the stereotypes on both components.
2. Set spring.application.name to library in src/main/resources/application.yaml. The Environment resolves the dotted key from nested YAML.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[LibraryApplication](src/main/java/com/example/library/LibraryApplication.java) → [MemoryCatalog](src/main/java/com/example/library/repository/MemoryCatalog.java) → [BookService](src/main/java/com/example/library/service/BookService.java) → [BootTest](src/test/java/com/example/library/BootTest.java)

Compare the supplied changes with `git diff day-03/spring-core-solution day-04/spring-boot -- pom.xml src`.

1. Add the base starter.
2. Replace explicit context construction with SpringApplication.run.
3. Annotate the two components with their roles.
4. Put YAML in the main resources directory.
5. Check both the resolved property and a real search.

**Expected result** — The context starts without any handwritten bean factories.

**Experiment** — Run with a command-line override for spring.application.name.

## Independent practice · 45 min

Activate dev and compare logging. Temporarily remove @Service and read the first missing dependency. Restore it and inspect the condition report with --debug.

## Verification

```sh
./mvnw "-Dtest=BootTest" test
```

Run the full build first.

```sh
./mvnw clean verify
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
The process should exit normally.

The focused check and full build must both pass. Read the assertion values in [BootTest](src/test/java/com/example/library/BootTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — Keep the application class above scanned packages. Use spaces for YAML indentation.

## Review

Why does this application exit after startup?

**Answer** — No web server or other long-running task keeps the JVM alive. The context still starts and resolves the beans.

Inspect [the change](src/main/resources/application.yaml). The relevant excerpt is shown below.

```yaml
spring:
  application:
    name: library
```

[Further reading](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html) · Next lesson — `git switch day-05/spring-web-mvc`
