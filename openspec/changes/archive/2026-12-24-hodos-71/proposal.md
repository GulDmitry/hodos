# hodos-71: a Gradle build runs hodos check as a task of its check

## Why

A JVM project gates in Gradle; a plugin makes hodos one line of its build, up to date like any other task.

## What Changes

- A module `gradle-plugin` with the plugin `dev.hodos`: a task `hodosCheck`, wired into `check`.
- The task runs the distribution the configuration `hodos` resolves to, in its own JVM, over the project's tree.
- Its inputs are that distribution and every file of the tree but build output; its output the report. Not published.

## Impact

`check` spec: the requirement on reporting findings gains the plugin and two scenarios; the flat index gains no line.
