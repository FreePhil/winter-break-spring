# Day 11 · Build a policy one failing test at a time

[VS Code setup and extensions](#visual-studio-code)

**Reference solution** · Week 3 · 3 hours · [Course guide](GUIDE.md)

When does a deadline become overdue?

Prerequisite — the concepts from `day-10/flyway`. By the end, demonstrate the behavior in `RulesTest` and explain the result.

Check out `git switch day-11/borrowing-tdd-solution` from a clean tree. To inspect the changes without switching, run `git diff day-11/borrowing-tdd day-11/borrowing-tdd-solution -- src pom.xml library.http`. Windows uses `.\mvnw.cmd` instead of `./mvnw`.

## Understand the design · 30 min

Start red with an example, make the smallest change that passes, then refactor while green. A policy can take the current date as data. The service supplies it through Clock. Boot binds kebab-case YAML keys to the Rules record.

```mermaid
flowchart LR
YAML --> Rules
Clock --> LoanService --> Rules
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/RulesTest.java) before opening the implementation.

1. Read enforcesLimit before opening Rules. Predict the result at exactly five active loans. Run that test alone.
2. Correct the boundary in service/Rules.java. Inspect how the service loads active loans, checks the policy and sets a fourteen-day deadline.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Rules](src/main/java/com/example/library/service/Rules.java) → [RulesTest](src/test/java/com/example/library/RulesTest.java) → [TimeConfig](src/main/java/com/example/library/config/TimeConfig.java) → [LoanService](src/main/java/com/example/library/service/LoanService.java)

Compare the supplied changes with `git diff day-10/flyway-solution day-11/borrowing-tdd -- pom.xml src`.

1. Start with the test, writing an example for an empty active list.
2. Create a small immutable rules object.
3. Inject the clock and rules into the service.
4. Load the borrower and copy, validate before mutation, then create the loan.

**Expected result** — An active student with no loans can borrow. Five open loans block another.

**Experiment** — Move a date across midnight by changing a test input without changing your computer clock.

## Independent practice · 45 min

Write a failing case for a disabled borrower, duplicate title or unavailable copy using a new fixture. Test four loans versus five and the due date versus the next day. Change the configured limit in a second policy.

## Verification

```sh
./mvnw "-Dtest=RulesTest" test
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [RulesTest](src/test/java/com/example/library/RulesTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — Use different book IDs when testing the limit so the duplicate rule cannot mask a broken comparison.

## Review

Why pass today as an argument?

**Answer** — A fixed input removes clock and time-zone variation and makes a month boundary repeatable.

Inspect [the change](src/main/java/com/example/library/service/Rules.java). The relevant excerpt is shown below.

```java
        if (!member.enabled || !"STUDENT".equals(member.role)) throw new IllegalStateException("Inactive or invalid borrower");
        if (copy.state != BookCopy.State.AVAILABLE) throw new IllegalStateException("Unavailable");
        if (active.size() >= maxActiveLoans) throw new IllegalStateException("Limit reached");
        for (Loan loan : active) {
            if (loan.copy.book.id.equals(copy.book.id)) throw new IllegalStateException("Already borrowed");
```

[Further reading](https://docs.spring.io/spring-boot/reference/features/external-config.html) · Next lesson — `git switch day-12/transactions`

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
