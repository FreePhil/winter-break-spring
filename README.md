# Day 05 · Follow a GET request

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 1 · 3 hours · [Course guide](GUIDE.md)

How does a URL become a Java method argument and then JSON?

Prerequisite — the concepts from `day-04/spring-boot`. By the end, demonstrate the behavior in `WebTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-05/spring-web-mvc
git switch -c student/day-05
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

DispatcherServlet locates a handler using path and HTTP method. Argument resolvers bind q. A REST controller returns a value that a message converter serializes. MockMvc exercises this pipeline without opening a TCP port.

```mermaid
flowchart LR
GET --> DispatcherServlet --> BookController --> BookService --> JSON
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/WebTest.java) before opening the implementation.

1. Open library.http and identify path, query and method. Start the web application and compare /api/books with /api/books?q=du.
2. In controller/BookController.java forward q to the service. An omitted parameter should search for an empty string.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[BookController](src/main/java/com/example/library/controller/BookController.java) → [BookService](src/main/java/com/example/library/service/BookService.java) → [WebTest](src/test/java/com/example/library/WebTest.java)

Compare the supplied changes with `git diff day-04/spring-boot-solution day-05/spring-web-mvc -- pom.xml src`.

1. Add the MVC starter and its test starter.
2. Declare a REST controller at /api/books.
3. Inject the search service, bind an optional query parameter and expose the result as a JSON list.
4. Import collaborators into the slice.

**Expected result** — GET /api/books?q=du returns one JSON object inside an array.

**Experiment** — Repeat the search with mixed case and assert the first title.

## Independent practice · 45 min

Add MockMvc checks for an absent q and an unmatched title. Compare an empty JSON array with a 404 from a misspelled route.

## Verification

```sh
./mvnw "-Dtest=WebTest" test
```

Run the full build first.

```sh
./mvnw clean verify
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C.

The focused check and full build must both pass. Read the assertion values in [WebTest](src/test/java/com/example/library/WebTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — A 404 signals route selection. A 200 with two titles suggests that the filter was lost.

## Review

Why import two beans in a controller slice?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 05"
git diff HEAD day-05/spring-web-mvc-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-framework/reference/web/webmvc.html) · Next lesson — `git switch day-06/postgres-containers`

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
