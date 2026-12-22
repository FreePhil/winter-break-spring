# Day 20 · Independent assessment · renew a loan

**Reference solution** · Week 4 · 3 hours · [Course guide](GUIDE.md)

Can you deliver an entire change from a business requirement?

Prerequisite — the concepts from `day-19/api-workflow`. By the end, demonstrate the behavior in `WorkflowIT` and explain the result.

## Assessment • 100 points

Implement `POST /api/loans/{id}/renew`. Only the active student who owns an open, unexpired loan may renew it. Extend the original deadline once by seven days, configurable in YAML. A loan due today qualifies. Preserve borrowing history. Reject another borrower and staff with 403, missing records with 404 and repeated, late or closed renewals with 409. Return the updated loan as JSON on success. An unauthenticated request with the lab header must receive 401.

| Evidence | Points |
|---|---:|
| Correct dates, one renewal and eligibility rules | 25 |
| Unit tests including edge dates | 20 |
| PostgreSQL integration checks for persistence and rejection | 15 |
| Endpoint and executable HTTP examples | 10 |
| Upgrade an existing database without losing rows | 10 |
| Role and ownership checks | 10 |
| Readability, configuration and explanation | 10 |

Use the supplied WorkflowIT as a minimum contract. Add your own tests. Submit your branch with the migration, YAML, code, tests and library.http. Budget 20 minutes for design, 90 for implementation, 50 for verification and 20 for a demonstration.
Check out `git switch day-20/final-challenge-solution` from a clean tree. To inspect the changes without switching, run `git diff day-20/final-challenge day-20/final-challenge-solution -- src pom.xml library.http`. Windows uses `.\mvnw.cmd` instead of `./mvnw`.

## Understand the design · 30 min

A renewal preserves the original borrowing event. An eligible student extends the existing deadline once. The limit must hold even when two requests arrive close together. Treat the API contract and grading criteria below as the specification.

```mermaid
flowchart LR
Student --> Renewal --> Loan --> History
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/WorkflowIT.java) before opening the implementation.

1. Read the assessment and inspect the previous implementation. Choose your own design and write down its invariants.
2. Implement the change independently. No guided code is provided today.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[Loan](src/main/java/com/example/library/loan/Loan.java) → [Rules](src/main/java/com/example/library/loan/Rules.java) → [LoanService](src/main/java/com/example/library/loan/LoanService.java) → [LoanController](src/main/java/com/example/library/loan/LoanController.java) → [WorkflowIT](src/test/java/com/example/library/WorkflowIT.java)

Compare the supplied changes with `git diff day-19/api-workflow-solution day-20/final-challenge -- pom.xml src`.

1. Read the migration and policy before tracing the HTTP handler.
2. The service loads a locked row and enforces ownership.
3. The policy updates the counter and deadline together.
4. The HTTP test verifies the saved state with a second request.

**Expected result** — The first successful renewal adds exactly seven days to the old deadline and a second attempt receives 409.

**Experiment** — Extend the test so a loan due today qualifies and one due yesterday fails.

## Independent practice · 45 min

Demonstrate an allowed renewal and at least three denied cases. Explain your concurrency choice and give another student reproducible HTTP examples.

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

**Troubleshooting** — Use a deterministic date in policy tests. Include the due date itself as a boundary.

## Review

Why extend the old due date rather than today?

**Answer** — An early renewal should retain every remaining day. The new date equals the previous deadline plus the configured extension.

The service locks the selected loan before checking its owner. Rules.renew changes the managed row, and the transaction commits the counter with the new deadline. V7 gives existing rows zero renewals. The workflow checks access before and after the first successful request.

[Further reading](https://docs.spring.io/spring-boot/reference/testing/index.html) · Return to `git switch main` after saving your work.
