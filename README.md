# Day 16 · Authenticate an HTTP request

**Exercise** · Week 4 · 3 hours · [Course guide](GUIDE.md)

What happens before DispatcherServlet sees a protected request?

Prerequisite — the concepts from `day-15/feature-packages`. By the end, demonstrate the behavior in `SecurityIT` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-16/basic-security
git switch -c student/day-16
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

Security filters read the Basic credentials, invoke an authentication provider and place the result in a security context. The first matching authorization rule wins. Reads of the public catalog stay open. The teaching API requires X-Library on writes without a CSRF token and allows no cross-origin clients.

```mermaid
flowchart LR
HTTP --> Filters --> Authentication --> Authorization --> MVC
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/SecurityIT.java) before opening the implementation.

1. Use the dev profile on localhost. Compare a public GET with a POST carrying X-Library but no credentials. Inspect WWW-Authenticate.
2. In security/SecurityConfig.java allow anonymous GET requests for the book collection and details. Keep other routes authenticated. Use desk and demo for this local lab.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[SecurityConfig](src/main/java/com/example/library/security/SecurityConfig.java) → [SecurityIT](src/test/java/com/example/library/SecurityIT.java)

Compare the supplied changes with `git diff day-15/feature-packages-solution day-16/basic-security -- pom.xml src`.

1. Provide a password encoder and a classroom user.
2. Define a filter chain that permits catalog reads before the authenticated fallback.
3. Enable HTTP Basic.
4. Send the lab header for writes and compare anonymous and credentialed requests.

**Expected result** — Anonymous search succeeds. Anonymous author creation gets 401 with the lab header. The desk account can create an author.

**Experiment** — Inspect the authentication challenge header with curl -i.

## Independent practice · 45 min

Test a wrong password and a missing custom header separately. Observe 401 versus 403. Do not enable permissive CORS with this header-based design.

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

**Troubleshooting** — A missing CSRF token or X-Library header can cause a 403 before a credential check.

## Review

Does Basic encrypt the password?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 16"
git diff HEAD day-16/basic-security-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/basic.html) · Next lesson — `git switch day-17/database-login`
