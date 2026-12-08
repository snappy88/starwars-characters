# Star Wars Characters

A Java Swing desktop app for browsing and searching Star Wars characters. Open a character card to see its attributes, then open linked fields to view their details inline.

## Prerequisites

- A Java 17 JDK available on `PATH` or through `JAVA_HOME`.
- A graphical desktop session to launch the app.
- Network access for the Gradle wrapper and dependencies on the first build. The wrapper is included in the repository.

Run the commands below from the repository root.

## Run the application

On macOS, Linux, or WSL with graphical app support:

```bash
bash ./gradlew bootRun
```

On Windows PowerShell:

```powershell
.\gradlew.bat bootRun
```

The app first requests character data from `http://swapi/api/person`. The hostname `swapi` must be reachable from the environment running the app to use that service. If the local request fails, the app can fall back to `https://swapi.dev/api/people/`. If the character data cannot be loaded, the app shows an error dialog.

## Run the tests

On macOS, Linux, or WSL:

```bash
bash ./gradlew test
```

On Windows PowerShell:

```powershell
.\gradlew.bat test
```

The test task runs the JUnit tests and Cucumber scenarios. The HTTP tests use local fixtures, so a running SWAPI service and a graphical desktop session are unnecessary.

To run the tests and enforce the configured JaCoCo coverage threshold, replace `test` with `check` in the command for your platform.

- Test report: [build/reports/tests/test/index.html](build/reports/tests/test/index.html)
- Coverage report: [build/reports/jacoco/test/html/index.html](build/reports/jacoco/test/html/index.html)


##  Any assumptions you made.
* Functionality over UX based off requested time spent
* Only a desktop app is sufficient

## A brief description of your technical approach and overall architecture.
* I am most familiar with Java
* Code was developed using BDD and TDD
* Use SOLID design principles
* Write small stories that provide value, yet are a thin vertical slice
* Sacrifice using the correct tool (React or similar) for the job in replace of knowledge and comfortable use of language.

## Important architectural decisions, tradeoffs, and alternatives you considered.
* An easier approach would have been with React (or other UI language), but I don't have experience with.
* Do the best I could with Java Swing which is clunky at best.
* I wanted to use a Java backend to interface with the swapi api with a React UI. This was too complex for a simple, short time period.

## Technical risks or limitations you identified.
* Java Swing can be cumbersome to work with regarding UIs
* UX wasn't given much effort based of the time given. I would prefer working software (providing value), over a good user experience. UX can be improved over time while getting feedback on software functionality.
* Went with simple design over complexity that could make future maintenance better

## Features or improvements you would prioritize with more time.
* Overhaul the UI for a better UX
* Create translation of field names to pretty names for UX
* Use an architecture that is scalable.

## A brief note describing how you used and validated AI-assisted tools, if applicable.
* AI (codex) wrote most of the code. 
* I dictated the scenario through Gherkin Given, When, Then statements. 
* I configured it using the AGENTS.md file in the repo. 
* I also had it correct vertical line spacing 
* It also made the links appear nicer so the app was usable.

## Any guidance you would give another engineer who needed to maintain or extend the application. 
* Use Clean Code and SOLID design principles when writing/maintaining code
* Maintain unit tests and Integration tests appropriately