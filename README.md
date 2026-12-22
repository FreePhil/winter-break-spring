# Day 12 · Protect the last available copy

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 3 · 3 hours · [Course guide](GUIDE.md)

What if both borrowers read AVAILABLE before either writes?

Prerequisite — the concepts from `day-11/borrowing-tdd`. By the end, demonstrate the behavior in `LoanIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-12/transactions
git switch -c student/day-12
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

A Spring proxy opens a transaction around a public service call. A row lock serializes conflicting readers until commit. Locking the member first protects the loan limit and locking the copy next protects inventory. An unchecked exception rolls back the unit of work.

```mermaid
flowchart LR
Borrow --> MemberLock --> CopyLock --> Check --> Commit
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/LoanIT.java) before opening the implementation.

1. Trace the two worker threads and their gate. Locate findLockedByUsername and findLockedById. Compare the SQL with yesterday’s selects.
2. In service/LoanService.java mark the copy BORROWED in the transaction before persisting the loan. Run both integration tests.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[UserRepository](src/main/java/com/example/library/repository/UserRepository.java) → [BookCopyRepository](src/main/java/com/example/library/repository/BookCopyRepository.java) → [LoanService](src/main/java/com/example/library/service/LoanService.java) → [LoanIT](src/test/java/com/example/library/LoanIT.java)

Compare the supplied changes with `git diff day-11/borrowing-tdd-solution day-12/transactions -- pom.xml src`.

1. Add database locks to the two lookup methods.
2. Call them inside one transaction in a consistent order.
3. Keep policy checks before writes.
4. Make a two-thread test wait at a gate so either borrower might win.

**Expected result** — One worker succeeds and one reports Unavailable. A separate forced exception restores both tables.

**Experiment** — Run the race three times. Assert the number of winners rather than a specific username.

## Independent practice · 45 min

Force a failure after the insert inside the outer transaction. Query the loan and inventory in a fresh transaction. Explain why the unique index is a second line of defense.

## Verification

```sh
./mvnw "-Dit.test=LoanIT" verify
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [LoanIT](src/test/java/com/example/library/LoanIT.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — Never make the race test itself transactional. Worker threads cannot see uncommitted setup data.

## Review

Why is a Java synchronized block insufficient across two servers?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 12"
git diff HEAD day-12/transactions-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-framework/reference/data-access/transaction.html) · Next lesson — `git switch day-13/dto-validation`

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
