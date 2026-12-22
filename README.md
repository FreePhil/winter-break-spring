# Day 15 · Refactor without changing behavior

[VS Code setup and extensions](#visual-studio-code)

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
2. Move CatalogService.java into the book folder in VS Code Explorer or use IntelliJ Refactor → Move. Check that the package declaration is com.example.library.book. Update production and test imports. Restore the package assertion in the supplied architecture check by making the move.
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
