# Day 20 · Independent assessment · renew a loan

**Exercise** · Week 4 · 3 hours · [Course guide](GUIDE.md)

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
1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-20/final-challenge
git switch -c student/day-20
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

Read [the supplied HTTP contract](src/test/java/com/example/library/WorkflowIT.java). Start from the working day 19 feature set. The new contract is expected to fail until you implement the endpoint.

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

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 20"
git diff HEAD day-20/final-challenge-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-boot/reference/testing/index.html) · Return to `git switch main` after saving your work.
