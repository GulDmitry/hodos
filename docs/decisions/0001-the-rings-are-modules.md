# 0001 — The rings are modules

[← decisions](README.md) · rule: [`ARCHITECTURE.md`](../../ARCHITECTURE.md#the-rings)

## Status

Accepted 2026-12-23.

## Context

- hodos reads formats and calls model vendors; both change faster than the gates that use them.
- A dependency rule kept by convention or by a test alone is broken first and noticed later.

## Decision

- Five Gradle modules: `core`, `check`, `nav`, `adapter`, `cli`.
- `core` depends on nothing of hodos and on no library but JSpecify.
- `check`, `nav` and `adapter` depend on `core` alone; `cli` is the assembly and depends on all.
- A library belongs to one ring's build file, so a wrong import does not compile.
- `RingsTest` pins the same borders on the compiled classes, tests included, and that nothing forms a cycle.

## Rejected

- One module with packages and ArchUnit alone: the rule is then a test someone can weaken, not the compiler's.
- A module per gate or per vendor: five borders are the ones that matter today.
- The Java module system (`module-info.java`): it adds a second border language over Gradle's for no extra guarantee here.

## Reopen when

- A vendor driver needs a library that conflicts with another driver's: then `adapter` splits per vendor.
