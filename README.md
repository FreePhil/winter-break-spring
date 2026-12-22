# Day 13 · Separate JSON from the object graph

[VS Code setup and extensions](#visual-studio-code)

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
