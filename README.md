# Day 17 · Load identities from PostgreSQL

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 4 · 3 hours · [Course guide](GUIDE.md)

How can we verify a password without storing it in clear text?

Prerequisite — the concepts from `day-16/basic-security`. By the end, demonstrate the behavior in `SecurityIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-17/database-login
git switch -c student/day-17
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

UserDetailsService locates a stored username, encoded secret, role and enabled flag. BCrypt stores a salt and cost in each hash. matches uses the stored parameters. Only the dev profile seeds demo accounts.

```mermaid
flowchart LR
Basic --> Provider --> UserDetailsService --> Members
Provider --> BCrypt
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/SecurityIT.java) before opening the implementation.

1. Compare yesterday’s in-memory service with security/SecurityConfig.java. Follow the dev seed into the members table. Read PasswordTest.
2. Pass the stored hash to the UserDetails builder unchanged. Encode only when setting a password. Test the desk login.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[DemoAccounts](src/main/java/com/example/library/config/DemoAccounts.java) → [UserRepository](src/main/java/com/example/library/user/UserRepository.java) → [SecurityConfig](src/main/java/com/example/library/security/SecurityConfig.java) → [PasswordTest](src/test/java/com/example/library/PasswordTest.java)

Compare the supplied changes with `git diff day-16/basic-security-solution day-17/database-login -- pom.xml src`.

1. Create local accounts only under dev.
2. Fetch by username and translate a missing row into UsernameNotFoundException.
3. Supply the stored credential, enabled state and role to the principal builder.
4. Verify a real authenticated POST.

**Expected result** — The valid password matches a salted hash. A different value fails.

**Experiment** — Inspect the password_hash column locally and explain why the application never sends it as JSON.

## Independent practice · 45 min

Encode the same sample twice and compare hashes. Verify both with matches. Disable a test account and check a new login.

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

**Troubleshooting** — Activate dev for the manual lab. The seed skips existing usernames so restarting does not reset a changed account.

## Review

Why does encoding an existing hash break login?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 17"
git diff HEAD day-17/database-login-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html) · Next lesson — `git switch day-18/authorization`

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
