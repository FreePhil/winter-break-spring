# Day 11 · Build a policy one failing test at a time

**Exercise** · Week 3 · 3 hours · [Course guide](GUIDE.md)

When does a deadline become overdue?

Prerequisite — the concepts from `day-10/flyway`. By the end, demonstrate the behavior in `RulesTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-11/borrowing-tdd
git switch -c student/day-11
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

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

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 11"
git diff HEAD day-11/borrowing-tdd-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-boot/reference/features/external-config.html) · Next lesson — `git switch day-12/transactions`
