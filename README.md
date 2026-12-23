# Spring Boot Library Academy

Build a library REST API in **20 three-hour labs**. Begin with plain Java 25, assemble a Spring context, then use Spring Boot 4.2.1 to manage web, database and security concerns. Students can borrow and renew actual copies while staff maintain a shared catalog.

**Start here** · This branch contains the course map. Each row below names two local Git branches. The first includes scaffolding and an intentionally failing acceptance check. The second gives the reference implementation and review answer. Each exercise is based on the previous solution. Use your own branches to preserve attempts.

## Prepare your machine

1. Install a full JDK 25. Set JAVA_HOME to that JDK. Run `java -version`, `javac -version` and `git --version`. After switching to a lesson, open the folder containing `pom.xml` in VS Code or IntelliJ IDEA and select JDK 25.
2. Start with a clean Git working tree. Commit your attempts on personal branches. Every new lab contains the previous solution or its working parts adapted to today’s design. You can start a new day without merging yesterday’s work.
3. Use the checked-in Maven Wrapper. On Windows PowerShell use `.\mvnw.cmd` wherever this guide shows `./mvnw`. The first run needs internet access. The wrapper installs Maven 3.9.12 automatically.
4. From day 6, start Docker Desktop in Linux container mode or Docker Engine with Compose. Check `docker info` and `docker compose version`. Tests use temporary PostgreSQL containers. Manual work uses a dedicated Compose service on 127.0.0.1 port 55432.
5. This is a local teaching environment. Keep the database URL and credentials dedicated to this course. Days 7–9 create and drop tables. Never point them at another database. Stop the application before changing branches. From day 10, Flyway manages the schema. If you skipped a clean shutdown, stop the old Compose project and use a new project name, for example `docker compose -p library10 up -d --wait`. Use that same project name for subsequent Compose commands.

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

## Your first build

```sh
git switch day-01/maven-basics
git switch -c student/day-01
./mvnw -v
./mvnw test
```

The first run should report a title with unwanted spaces. Open README.md on that branch, find TODO in Book.java, fix it and run `./mvnw clean verify`. Save changes with `git add src` and `git commit -m "Complete day 01"`. Compare with `git diff HEAD day-01/maven-basics-solution -- src`. Use `git show day-01/maven-basics-solution:README.md` to read the answer without switching.

## Create a project with Spring Initializr

**Optional Day 4 lab** · [Spring Initializr](https://start.spring.io/) generates a starter project from a few choices. The lesson branches already contain everything you need for the course. Extract this practice project **outside the course repository** so you can compare the two projects side by side.

### 1. Choose the project settings

Open [start.spring.io](https://start.spring.io/) and enter the following values.

| Field | Value |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | `4.2.1` |
| Group | `com.example` |
| Artifact and Name | `library` for both |
| Description | Spring Boot Library Academy |
| Package name | `com.example.library` |
| Packaging | Jar |
| Configuration | YAML |
| Java | 25 |

Leave **Dependencies** empty for Day 4. Initializr includes the core Spring Boot starter and test starter automatically. If the site no longer lists 4.2.1, use the existing `day-04/spring-boot` branch for the exact course version.

### 2. Generate and inspect the project

1. Click **Generate** and extract `library.zip` into a separate practice folder.
2. In VS Code, choose **File → Open Folder** and open the extracted `library` folder containing `pom.xml`. Wait for the Maven import to finish.
3. Open `pom.xml`. Find the Spring Boot parent version and the `java.version` property. The separate `0.0.1-SNAPSHOT` version identifies your own application.
4. Find `LibraryApplication.java` under `src/main/java/com/example/library`. Its `main` method starts Spring. Open `src/main/resources/application.yaml` to see the application name, then find `LibraryApplicationTests.java` under `src/test/java`.

### 3. Test and run the starter

Open **Terminal → New Terminal** in the generated project. On Windows PowerShell, run these commands.

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use `./mvnw test` and `./mvnw spring-boot:run`.

Look for `BUILD SUCCESS` after the test and `Started LibraryApplication` during startup. The Day 4 application exits normally because it has no web server.

### 4. Try the Day 5 variation

Return to Initializr, keep the same settings and choose **Add Dependencies → Spring Web**. Generate a second project and extract it into a different folder. Compare the two POMs and look for `spring-boot-starter-webmvc`. Run the second project with the same commands. The embedded server now keeps the application running. A 404 at `http://localhost:8080/` is expected until you add a controller for that path.

Stop the server with Ctrl+C and reopen the course repository to continue the lessons. For a worked example, see Spring’s [Building an Application with Spring Boot](https://spring.io/guides/gs/spring-boot/) guide.

## Run the finished application

After saving any work, use the commands below to explore the complete solution. Skip this until after day 20 if you prefer to avoid spoilers.

```sh
git switch day-20/final-challenge-solution
```

Run the full build first. For manual requests start the development database. Integration tests run independently of Compose.

```sh
./mvnw clean verify
docker compose up -d --wait
java -jar target/library-1.0.0.jar --spring.profiles.active=dev --server.address=127.0.0.1
```
Open library.http and execute the requests in order. Substitute actual IDs from the responses. Stop the server with Ctrl+C. Run `docker compose stop db` after the lab.

In PowerShell the full verification command is `.\mvnw.cmd clean verify`. Unit and MVC slice tests run during `test` using Surefire. Failsafe executes *IT classes during `verify`. See `target/site/jacoco/index.html` for coverage. [Guide, glossary, permissions and optional extensions](GUIDE.md).

## Learning log

Use `git switch <branch>` with a branch name below. Use `git branch --list` to inspect all 41 branches. Copy this checklist into your notes. Budget 30 minutes for concepts, 60 for guided work, 45 for exercises, 30 for testing and 15 for review. The independent assessment has its own schedule.

### Week 1 · Java and Spring

- [ ] A book with a valid title — `day-01/maven-basics` · `day-01/maven-basics-solution`
- [ ] Replace a hard-coded dependency — `day-02/dependency-injection` · `day-02/dependency-injection-solution`
- [ ] Let a container assemble the service — `day-03/spring-core` · `day-03/spring-core-solution`
- [ ] From manual configuration to Boot — `day-04/spring-boot` · `day-04/spring-boot-solution`
- [ ] Follow a GET request — `day-05/spring-web-mvc` · `day-05/spring-web-mvc-solution`

### Week 2 · PostgreSQL and JPA

- [ ] Two databases with different jobs — `day-06/postgres-containers` · `day-06/postgres-containers-solution`
- [ ] Persist a title and search it — `day-07/jpa-basics` · `day-07/jpa-basics-solution`
- [ ] Map shared authors and physical copies — `day-08/book-authors` · `day-08/book-authors-solution`
- [ ] Turn a relationship into a loan — `day-09/loan-history` · `day-09/loan-history-solution`
- [ ] Version the schema — `day-10/flyway` · `day-10/flyway-solution`

### Week 3 · Business rules and design

- [ ] Build a policy one failing test at a time — `day-11/borrowing-tdd` · `day-11/borrowing-tdd-solution`
- [ ] Protect the last available copy — `day-12/transactions` · `day-12/transactions-solution`
- [ ] Separate JSON from the object graph — `day-13/dto-validation` · `day-13/dto-validation-solution`
- [ ] Make failures useful to clients — `day-14/rest-errors` · `day-14/rest-errors-solution`
- [ ] Refactor without changing behavior — `day-15/feature-packages` · `day-15/feature-packages-solution`

### Week 4 · Security and assessment

- [ ] Authenticate an HTTP request — `day-16/basic-security` · `day-16/basic-security-solution`
- [ ] Load identities from PostgreSQL — `day-17/database-login` · `day-17/database-login-solution`
- [ ] Enforce role and ownership — `day-18/authorization` · `day-18/authorization-solution`
- [ ] Verify a complete workflow over HTTP — `day-19/api-workflow` · `day-19/api-workflow-solution`
- [ ] Independent assessment · renew a loan — `day-20/final-challenge` · `day-20/final-challenge-solution`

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

## Give the course to a student

A Git bundle keeps the exercise and solution branches together. In a clean instructor repository with only these 41 local branches, run `git bundle create Library-Academy.bundle HEAD --branches`. A zip of main contains just the course guide.

To open the supplied bundle in a new folder, run the following from its containing directory.

```sh
git clone -b main Library-Academy.bundle library-course
cd library-course
git branch -r
git switch day-01/maven-basics
git switch -c student/day-01
```

Cloning creates remote-tracking branches. Git can create a local branch automatically on the first switch. For a comparison before switching to a solution, prefix its name with `origin/`, for example `git diff HEAD origin/day-01/maven-basics-solution -- src`. To work offline without a remote prefix, create local copies of the remaining day branches. On PowerShell, run this once immediately after cloning, before switching to a lesson.

```powershell
git for-each-ref --format="%(refname:short)" refs/remotes/origin/day-*/* | ForEach-Object {
    git branch --track ($_.Substring(7)) $_
}
```

On macOS or Linux with a POSIX shell, use the equivalent loop.

```sh
git for-each-ref --format='%(refname:short)' 'refs/remotes/origin/day-*/*' | while read -r ref
do
    git branch --track "${ref#origin/}" "$ref"
done
```

