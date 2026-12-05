# Contribution guidance

## Engineering practices

- Use Test-Driven Development: write a failing test, implement the smallest useful change, then refactor.
- Keep code Clean: use intention-revealing names, small focused methods, and avoid duplication.
- Apply SOLID design principles, especially dependency inversion for UI and data-access boundaries.
- Specify user-visible behavior in Gherkin and automate the acceptance criteria with Cucumber.

## Project conventions

- Use Java 17 and Gradle Groovy DSL.
- Use Spring Boot only in the outer application/composition layer. Keep domain and application behavior free of Spring annotations and framework dependencies.
- Keep Swing-specific code at the UI boundary so application behavior remains unit-testable.
- Run `./gradlew test` before submitting changes.
