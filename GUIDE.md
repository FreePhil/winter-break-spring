## Prepare your machine

1. Install a full JDK 25. Set JAVA_HOME to that JDK. Run `java -version`, `javac -version` and `git --version`. After switching to a lesson, open the folder containing `pom.xml` in VS Code or IntelliJ IDEA and select JDK 25.
2. Start with a clean Git working tree. Commit your attempts on personal branches. Every new lab contains the previous solution or its working parts adapted to today’s design. You can start a new day without merging yesterday’s work.
3. Use the checked-in Maven Wrapper. On Windows PowerShell use `.\mvnw.cmd` wherever this guide shows `./mvnw`. The first run needs internet access. The wrapper installs Maven 3.9.12 automatically.
4. From day 6, start Docker Desktop in Linux container mode or Docker Engine with Compose. Check `docker info` and `docker compose version`. Tests use temporary PostgreSQL containers. Manual work uses a dedicated Compose service on 127.0.0.1 port 55432.
5. This is a local teaching environment. Keep the database URL and credentials dedicated to this course. Days 7–9 create and drop tables. Never point them at another database. Stop the application before changing branches. From day 10, Flyway manages the schema. If you skipped a clean shutdown, stop the old Compose project and use a new project name, for example `docker compose -p library10 up -d --wait`. Use that same project name for subsequent Compose commands.

## Run, inspect and recover

| Symptom | First check |
|---|---|
| No POM on main | Switch to a day branch and open the project root again. |
| Unsupported release | Compare the JVM in `./mvnw -v` with JAVA_HOME and the JDK selected in your editor. |
| Permission denied on mvnw | Run `chmod +x mvnw` on Unix. |
| Container won't start | Verify Docker is running, Linux images are enabled and the PostgreSQL and Ryuk images can be pulled. |
| Port already allocated | Stop the other course instance. Verify the 55432 mapping and use `docker compose ps`. |
| Test looks stale | Run `./mvnw clean verify`. Inspect target/surefire-reports and target/failsafe-reports for the first cause. |
| HTTP failure | Compare method, path, IDs, active profile, authorization and X-Library with library.http. |
| Changed a migration too late | Use a new disposable course database for a lab reset. Preserve migrations already applied outside the lab. |

## Glossary

| Term | Meaning |
|---|---|
| Bean | Object whose lifecycle is managed by Spring. |
| IoC and DI | The container assembles objects and supplies dependencies, usually through constructors. |
| MVC | A controller handles a request and exposes a model. This course serializes data to JSON. |
| DTO | Data transfer object that defines an input or output contract. |
| JPA | Standard Java API for mapping and managing persistent objects. Hibernate implements it here. |
| Transaction | Changes that commit together or roll back together. |
| Test double | A substitute such as a stub or mock that isolates a collaborator. |
| Slice test | A test that loads selected Spring components, for example MVC or JPA. |
| Authentication | Identifying the caller. |
| Authorization | Deciding whether the caller can perform a particular action. |

## Data model

```mermaid
erDiagram
  BOOK ||--|{ BOOK_AUTHOR : credits
  AUTHOR ||--o{ BOOK_AUTHOR : writes
  BOOK ||--o{ BOOK_COPY : owns
  BOOK_COPY ||--o{ LOAN : records
  MEMBER ||--o{ LOAN : borrows
```

A title needs an author. ISBN and barcode are unique. Retiring an available copy preserves history. A linked author cannot be deleted. A student can have five open loans for different books. Each starts with fourteen days. Disabled accounts, overdue borrowers and unavailable copies cannot start loans. Late returns are allowed once. History is retained.

From day 18, anonymous visitors can search and view books. Students borrow, see their history and return their own loans. Librarians and admins manage inventory, see all loans and process returns. Only admins manage accounts. Use the dev profile locally with sam or lee (students), desk (librarian) and admin (administrator). Each uses the classroom password `demo`. Day 16 provides only desk. Do not deploy the lab credentials. HTTP Basic requires HTTPS outside local experiments.

## Optional investigations

Measure the query count when listing twenty books. Compare a batch fetch with a projection. Explain why joining two collections complicates paging. Repeat the borrowing race with a different transaction isolation level and inspect the first conflicting SQL statement. Add a reservation queue as a separate project after the course.
