# Day 03 · Let a container assemble the service

[VS Code setup and extensions](#visual-studio-code)

**Exercise** · Week 1 · 3 hours · [Course guide](GUIDE.md)

Who decides when objects are created and reused?

Prerequisite — the concepts from `day-02/dependency-injection`. By the end, demonstrate the behavior in `ContextTest` and explain the result.

1. Save any work from the previous day. From the repository root, start a personal branch for this lesson. If it already exists, switch to it directly.

```sh
git switch day-03/spring-core
git switch -c student/day-03
./mvnw -v
```

2. Read the named test and run it before editing. A failing starter is expected. Use the [setup and troubleshooting guide](GUIDE.md) if the toolchain fails. Windows users should substitute `.\mvnw.cmd` for `./mvnw`.

## Understand the design · 30 min

An ApplicationContext stores bean definitions and resolves factory method arguments by type. The default singleton scope means one managed instance per bean definition per context. Closing the context gives it a chance to call destruction callbacks.

```mermaid
flowchart LR
Context --> catalog
Context --> books --> catalog
```

## Guided build · 60 min

Production code starts in `src/main/java/com/example/library`. The tests mirror that root under `src/test/java`. Compare the new scaffolding with yesterday’s solution using Git. Read [the executable example](src/test/java/com/example/library/ContextTest.java) before opening the implementation.

1. Read the two factory methods in LibraryApplication. Circle the parameter Spring needs before it can call books.
2. Register the service factory with @Bean and let Spring supply Catalog. Retrieve the service twice from the same context.
3. Predict the observable result before you run the focused check. Use a breakpoint at the changed line and inspect the input and output. Record one observation that confirms or contradicts your prediction.


### Rebuild the feature from the previous checkpoint

The starter supplies scaffolding. Use this sequence to understand each file or reconstruct it yourself.

[LibraryApplication](src/main/java/com/example/library/LibraryApplication.java) → [ContextTest](src/test/java/com/example/library/ContextTest.java)

Compare the supplied changes with `git diff day-02/dependency-injection-solution day-03/spring-core -- pom.xml src`.

1. Replace new calls in main with an annotation-based context in try-with-resources.
2. Register the memory adapter under the interface.
3. Declare a factory that consumes that interface.
4. Request the service by class.

**Expected result** — Two lookups in one context yield the same reference.

**Experiment** — What happens if two Catalog beans qualify for the same parameter?

## Independent practice · 45 min

Temporarily add @Scope("prototype") to the service. Predict the identity assertion, run it and restore singleton scope. Compare two independently created contexts.

## Verification

```sh
./mvnw "-Dtest=ContextTest" test
```

Run the full build first.

```sh
./mvnw clean verify
./mvnw org.codehaus.mojo:exec-maven-plugin:3.6.2:java -Dexec.mainClass=com.example.library.LibraryApplication
```
The process should exit normally.

The focused check and full build must both pass. Read the assertion values in [ContextTest](src/test/java/com/example/library/ContextTest.java) and confirm the result with a second input. Spend about 30 minutes on tests and 15 on review on regular lesson days.

**Troubleshooting** — A NoSuchBeanDefinitionException names the missing type. Check the factory annotation before changing constructors.

## Review

Why can a valid Java method be invisible to Spring?

- [ ] I can explain the result in my own words.
- [ ] I added a test or demonstration beyond the supplied case.
- [ ] The full build passes and I have saved my work.

```sh
git status
git add src
git add -u
git commit -m "Complete day 03"
git diff HEAD day-03/spring-core-solution -- src pom.xml library.http
```

Stage any new source files with `git add src` before committing. Check the solution README for the review answer.

[Further reading](https://docs.spring.io/spring-framework/reference/core/beans.html) · Next lesson — `git switch day-04/spring-boot`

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
