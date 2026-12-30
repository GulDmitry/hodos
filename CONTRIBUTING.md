# Contributing

[← AGENTS.md](AGENTS.md)

hodos is pre-alpha: open an issue before you write code, so the work is not done twice.

1. Install JDK 25, git, Node, `npm i -g @fission-ai/openspec@2.4.2` and `npm i -g @avifen/agnix` at the release `hodos.yml` pins under `agents.version`: the gate fails without it.
2. Clone, check out `release`, and run `./gradlew gate`: green before you change anything.
3. Write the names that must never reach a tracked file, such as your employer, its projects and ticket keys, one per
   line into `leak-terms.local.txt`; it is git-ignored, and the `leaks` gate reads it.
4. Open an issue, or take one labelled ready: the open work lives there.
5. Read `AGENTS.md` and each file its "Read before you plan or change" table names for your change.
6. A behaviour change carries its `openspec/changes/<task>/` ([`spec-changes`](openspec/specs/spec-changes/spec.md)).
7. `./gradlew gate` exits 0.
8. A fix's commit carries `Case`, `Class`, `Uncaught` and `Prevents`
   ([`A fix carries its postmortem`](openspec/specs/spec-changes/spec.md)); `checkFixTrailers` refuses one without them.
9. Open a pull request against `release`: one feature, one commit.

hodos's own work loop runs agent sessions over its open work on a weekly-limit budget: `harness/bin/hodos-loop help`.

A release is the owner's: a `v*` tag on `main` runs `release.yml`, which leaves a draft release the owner publishes
([0020](docs/decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)).

Any agent CLI and any model may do the work; `AGENTS.md` binds it in full.
