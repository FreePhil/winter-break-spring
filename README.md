# Day 07 · Persist a title and search it

[VS Code setup and extensions](#visual-studio-code)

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
