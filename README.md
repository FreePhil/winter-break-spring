# Day 10 · Version the schema

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 2 · 3 hours · [Course guide](GUIDE.md)

How can a second developer create exactly the same constraints?

Prerequisite — the concepts from `day-09/loan-history`. By the end, demonstrate the behavior in `MappingIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-10/flyway
git switch -c student/day-10
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

Flyway records applied versions and checksums. Parents precede foreign keys. Hibernate validates its mappings after migration. A partial unique index protects active copies while permitting many historical loans. Validation alone does not test every constraint.

```mermaid
flowchart LR
SQL --> Flyway --> PostgreSQL --> Validation
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/MappingIT.java) before opening the implementation.

1. Stop yesterday’s app cleanly. Use a fresh Compose project if old tables remain. Read V1 through V6 in src/main/resources/db/migration.
2. Restore uniqueness on ISBN in V2 before the first development migration. Use verify against a fresh container. The duplicate insert must fail at flush.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[MappingIT](src/test/java/com/example/library/MappingIT.java)

Compare the supplied changes with `git diff day-09/loan-history-solution day-10/flyway -- pom.xml src`.

1. Compare the six scripts with the mappings.
2. Create parent tables first, followed by the join, inventory, accounts and loans.
3. Set ddl-auto to validate.
4. Start from an empty database and check Flyway version order.
5. Force a duplicate insert with saveAndFlush.

**Expected result** — The first ISBN saves successfully. PostgreSQL rejects the second. The expected exception makes the test pass.

**Experiment** — Read the predicate of the active_copy index. Which loan rows occupy that index?

## Independent practice · 45 min

Start the application twice. Inspect flyway_schema_history with psql. In a scratch branch add a migration for an index on title and verify that existing scripts remain unchanged.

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

**Troubleshooting** — An existing nonempty schema without Flyway history often belongs to the create-drop lab. Use a fresh course database, never erase unrelated data.

## Review

Why never rewrite a migration already applied to a shared server?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 10"
git diff HEAD day-10/flyway-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://www.postgresql.org/docs/current/indexes-partial.html) · Next lesson — `git switch day-11/borrowing-tdd`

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
