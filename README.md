# Day 02 · Replace a hard-coded dependency

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 1 · 3 hours · [Course guide](GUIDE.md)

How can a test search books that are absent from the sample catalog?

Prerequisite — the concepts from `day-01/maven-basics`. By the end, demonstrate the behavior in `BookServiceTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-02/dependency-injection
git switch -c student/day-02
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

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

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 02"
git diff HEAD day-02/dependency-injection-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html) · Next lesson — `git switch day-03/spring-core`

## Visual Studio Code

Install [VS Code](https://code.visualstudio.com/download). Open **Extensions** with Ctrl+Shift+X (Cmd+Shift+X on macOS). Start with the Java pack. Add the other extensions as you reach the relevant lessons.

| Extension | When to install | What you can do |
|---|---|---|
| [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) | Day 1 | Import Maven projects, debug Java and run JUnit tests. |
| [Spring Boot Extension Pack](https://marketplace.visualstudio.com/items?itemName=vmware.vscode-boot-dev-pack) | Day 4 | Navigate Spring beans and launch apps from the Boot dashboard. |
| [REST Client](https://marketplace.visualstudio.com/items?itemName=humao.rest-client) | Day 5 | Send requests from `library.http` and inspect responses. |
| [Container Tools](https://marketplace.visualstudio.com/items?itemName=ms-azuretools.vscode-containers) | Optional from day 6 | Inspect the database container and its logs. Docker must also be running. |
| [YAML](https://marketplace.visualstudio.com/items?itemName=redhat.vscode-yaml) | Optional from day 4 | Check indentation and syntax in `application.yaml`. |
| [PostgreSQL](https://marketplace.visualstudio.com/items?itemName=ms-ossdata.vscode-pgsql) | Optional from day 6 | Explore tables and run SQL against the local development database. |
| [GitLens](https://marketplace.visualstudio.com/items?itemName=eamodio.gitlens) | Optional | Compare your changes with a solution branch and explore commit history. |

1. Switch to a lesson branch before opening the project. The `main` branch contains the course guide. Each lesson contains its own `pom.xml`.
2. Choose **File → Open Folder** and select the folder containing `pom.xml`, or run `code .` from that folder. Allow the Java extension to import the project. If VS Code asks to synchronize Maven changes after a branch switch, accept.
3. In the Command Palette, run **Java: Configure Java Runtime** and check that the project uses JDK 25. In **Terminal → New Terminal**, run `.\mvnw.cmd -v` on Windows or `./mvnw -v` on macOS and Linux. Confirm that Maven also reports Java 25.
4. Use the **Testing** view to run or debug individual JUnit tests. For the complete build, run `.\mvnw.cmd clean verify` or `./mvnw clean verify` in the terminal. Start Docker first from day 6 onward.
5. From day 5, start the server as described in the lesson. Open `library.http` and click **Send Request** above a request. Run requests in order and substitute the IDs returned by the server.
