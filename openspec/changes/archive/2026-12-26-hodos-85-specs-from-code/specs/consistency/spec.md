## ADDED Requirements

### Requirement: A build target is declared as its build file reads
A target SHALL be declared only as a build file's text reads, no build tool started (`TextTargets`,
`BuildDeclarations`). A `make` target is a rule of the Makefile and an `npm run` script a key of `scripts`. A Gradle
task is one a build script registers or Gradle's own, a project path an included project. A file under `build/`,
`out/`, `node_modules/` or a hidden folder SHALL declare none. A line naming another folder or a runner whose build
file the tree lacks SHALL name no target.
#### Scenario: A command run in another folder
- **WHEN** a page cites `make -C sub build` or `./gradlew build` in a tree holding only a Makefile
- **THEN** the line names no target
#### Scenario: A task registered under the build folder
- **WHEN** only `build/tmp/copy.gradle` registers the cited task `publish`
- **THEN** `publish` is not declared
