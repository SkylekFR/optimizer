# optimizer

Mobile app that helps people see where their time and mental load go, and win time back.
Kotlin Multiplatform shared logic, Jetpack Compose on Android, SwiftUI on iOS.

The product name is deliberately kept out of code, package names and this repo.

## Layout
- `shared/` — domain (Result, models, repositories, use cases) and unit tests with fakes.

## Run the tests
`./gradlew :shared:allTests` (the Gradle wrapper and versions still have to be added).
