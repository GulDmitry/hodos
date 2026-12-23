# Style

[← AGENTS.md](../../AGENTS.md)

Only what the linters do not already decide. The chain itself: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-build).

## The shape of a class

- A class is `final` or a record; nothing is designed for subclassing.
- A value is a record; it copies a collection it is given, so it cannot change after it is built.
- A collaborator arrives through the constructor; the one constructor production uses.
- A class is public only when another module needs it.
- A package is annotated `@NullMarked` in its `package-info.java`; absence is an `Optional` return, never `null`.
- A unit names no caller: not the command that runs it, not the gate that reads it.
- A method past PMD's cognitive-complexity default is split, never the number raised.

## Names

- A gate is `<What>Gate` and its id is the word typed after `hodos check`.
- A format reader is `<Format>Reader`; a model driver is named after its protocol, never its marketing name.
- A finding's message completes the sentence "link `x` ...": lower case, no trailing period, the offending text in backticks.

## Comments and prose

- The rules are in [`AGENTS.md`](../../AGENTS.md#writing).
- A Javadoc on a `core` port or kind states its contract: what a path means, what no finding means.
- A Gradle comment says why a line exists when the line cannot.

## Errors

- A wrong argument is picocli's `ParameterException`: exit 2, the reason on standard error.
- An I/O failure is an `UncheckedIOException` naming the path it could not read.
- A finding is never an exception: a gate returns it.
