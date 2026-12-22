# Day 19 · Verify a complete workflow over HTTP

**Exercise** · Week 4 · 3 hours · [Course guide](GUIDE.md)

What can a real port reveal that a mock cannot?

Prerequisite — the concepts from `day-18/authorization`. By the end, demonstrate the behavior in `WorkflowIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-19/api-workflow
git switch -c student/day-19
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

A random port starts the embedded server. Java HttpClient crosses the network boundary. The test uses generated keys from JSON so database sequences need no reset. JaCoCo instruments classes and records executed branches. Coverage can reveal gaps but cannot judge assertion quality.

```mermaid
flowchart LR
HttpClient --> Server --> Security --> MVC --> PostgreSQL
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/WorkflowIT.java) before opening the implementation.

1. Trace lifecycle in src/test/java/com/example/library/WorkflowIT.java. Compare it with the MockMvc security test. Find the code that selects the active borrower.
2. Complete the missing real HTTP request to return the loan as sam. Keep the negative check for lee and the second return. Run verify.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[WorkflowIT](src/test/java/com/example/library/WorkflowIT.java) → [SecurityIT](src/test/java/com/example/library/SecurityIT.java)

Compare the supplied changes with `git diff day-18/authorization-solution day-19/api-workflow -- pom.xml src`.

1. Start the random-port server and dev accounts in the test context.
2. Send HTTP requests for an author, a book and a copy in sequence.
3. Use their returned identifiers.
4. Borrow, deny a second user, return as owner and verify history.

**Expected result** — A return by lee fails with 403. A return by sam succeeds exactly once. Repeating it yields 409.

**Experiment** — Change one expected status deliberately and inspect how the method and path help diagnose the failure.

## Independent practice · 45 min

Open target/site/jacoco/index.html. Identify one untested policy branch. Add a focused assertion, rebuild and compare coverage. Explain why a false assertion must still fail at 100 percent coverage.

## Verification

```sh
./mvnw "-Dit.test=WorkflowIT" verify
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

The focused check and full build must both pass. Read the assertion values in [WorkflowIT](src/test/java/com/example/library/WorkflowIT.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — Use the injected random port. A hard-coded 8080 might silently hit a developer’s application.

## Review

Why avoid assuming the first generated ID equals one?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 19"
git diff HEAD day-19/api-workflow-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://www.jacoco.org/jacoco/trunk/doc/maven.html) · Next lesson — `git switch day-20/final-challenge`
