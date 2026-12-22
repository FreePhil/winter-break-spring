# Day 09 · Turn a relationship into a loan

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 2 · 3 hours · [Course guide](GUIDE.md)

Where should borrowing dates live if the same student borrows the same copy twice?

Prerequisite — the concepts from `day-08/book-authors`. By the end, demonstrate the behavior in `MappingIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-09/loan-history
git switch -c student/day-09
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

A direct join cannot conveniently represent two separate events with independent dates. Loan has its own ID, two many-to-one associations and a nullable returnedAt. A return closes an event. History keeps both rows.

```mermaid
flowchart LR
User --> Loan --> BookCopy --> Book
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/MappingIT.java) before opening the implementation.

1. Trace member_id and copy_id from entity/Loan.java. Read the two query names in LoanRepository and predict which rows each returns.
2. Map the member through @ManyToOne(optional = false) with @JoinColumn. Run preservesHistory and explain the difference between a history query and an active query.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[User](src/main/java/com/example/library/entity/User.java) → [Loan](src/main/java/com/example/library/entity/Loan.java) → [LoanRepository](src/main/java/com/example/library/repository/LoanRepository.java) → [MappingIT](src/test/java/com/example/library/MappingIT.java)

Compare the supplied changes with `git diff day-08/book-authors-solution day-09/loan-history -- pom.xml src`.

1. Store credentials and role on a member row.
2. Map a new loan to an existing member and copy.
3. Calculate the due date from a supplied date.
4. Define separate repository methods for active loans and history.

**Expected result** — After return, the history contains one loan and the active result is empty.

**Experiment** — Add a second copy of the same book and verify the copy IDs differ.

## Independent practice · 45 min

Insert a second loan after return. Assert two historical rows and exactly one active row. Add another borrower to ensure the first query cannot leak records.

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

**Troubleshooting** — A returned loan stays in the database. Filter by returnedAtIsNull rather than deleting it.

## Review

Why avoid a unique key on just member_id and copy_id?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 09"
git diff HEAD day-09/loan-history-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) · Next lesson — `git switch day-10/flyway`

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
