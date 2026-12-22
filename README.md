# Day 09 · Turn a relationship into a loan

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
