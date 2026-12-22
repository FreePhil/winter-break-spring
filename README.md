# Day 18 · Enforce role and ownership

[VS Code setup and extensions](#visual-studio-code)

**Reference solution** · Week 4 · 3 hours · [Course guide](GUIDE.md)

Can a student return a classmate’s loan by guessing its ID?

Prerequisite — the concepts from `day-17/database-login`. By the end, demonstrate the behavior in `SecurityIT` and explain the result.

Check out `git switch day-18/authorization-solution` from a clean tree. To inspect the changes without switching, run `git diff day-18/authorization day-18/authorization-solution -- src pom.xml library.http`. Windows uses `.\mvnw.cmd` instead of `./mvnw`.

## Understand the design · 30 min

Authentication proves identity. Authorization checks the role for a route and the actor against the selected record. The caller supplies a copy ID. The server derives the borrower from Authentication. Staff have a separate return privilege.

```mermaid
flowchart LR
Actor --> RoleCheck --> OwnershipCheck --> Loan
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/SecurityIT.java) before opening the implementation.

1. Read the matcher order. Borrow as sam in library.http, then try returning as lee. Try listing all loans as desk.
2. Restrict GET /api/loans to librarians and administrators while keeping /me for students. Inspect giveBack for the ownership guard.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[SecurityConfig](src/main/java/com/example/library/security/SecurityConfig.java) → [LoanController](src/main/java/com/example/library/loan/LoanController.java) → [LoanService](src/main/java/com/example/library/loan/LoanService.java) → [AccountController](src/main/java/com/example/library/user/AccountController.java)

Compare the supplied changes with `git diff day-17/database-login-solution day-18/authorization -- pom.xml src`.

1. Put account management and staff-only list rules before the broader loan matcher.
2. Derive identity from Authentication.
3. Compare the actor with the persisted borrower inside the transaction.
4. Reject a mismatch before updating dates.

**Expected result** — A student gets 403 on the staff list. A librarian gets 200. A second student cannot return the loan.

**Experiment** — List two operations an admin may perform that a librarian cannot.

## Independent practice · 45 min

Write negative tests for anonymous, student and librarian access to account creation. Verify an admin can disable a student with PUT /api/users/{id}/enabled?value=false.

## Verification

```sh
./mvnw "-Dit.test=SecurityIT" verify
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [SecurityIT](src/test/java/com/example/library/SecurityIT.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — A broad matcher placed first can swallow the narrower staff rule. Use the authenticated name rather than a request username.

## Review

Why is checking only the STUDENT role insufficient?

**Answer** — Two students have the same role. A record-level comparison prevents one accessing the other’s loan.

Inspect [the change](src/main/java/com/example/library/security/SecurityConfig.java). The relevant excerpt is shown below.

```java
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/loans/*/return").hasAnyRole("STUDENT", "LIBRARIAN", "ADMIN")
                .requestMatchers(GET, "/api/loans").hasAnyRole("LIBRARIAN", "ADMIN")
                .requestMatchers("/api/loans/**").hasRole("STUDENT")
                .requestMatchers("/api/**").hasAnyRole("LIBRARIAN", "ADMIN")
```

[Further reading](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html) · Next lesson — `git switch day-19/api-workflow`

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
