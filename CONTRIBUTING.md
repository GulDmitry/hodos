# Contributing

[← AGENTS.md](AGENTS.md)

hodos is pre-alpha: open an issue before you write code, so the work is not done twice.

1. Install JDK 25, git, Node, `npm i -g @fission-ai/openspec@2.4.2` and `npm i -g @avifen/agnix@0.67.0`: `hodos.yml`
   pins that agnix release, so the gate fails without it.
2. Pick a task from `backlog/tasks/`, the lowest number first, or the issue you opened.
3. Read `AGENTS.md` and each file its "Read before you plan or change" table names for your change.
4. A behaviour change carries its `openspec/changes/<task>/` ([`spec-changes`](openspec/specs/spec-changes/spec.md)).
5. `./gradlew gate` exits 0.
6. A fix's commit carries `Case`, `Class`, `Uncaught` and `Prevents`
   ([`A fix carries its postmortem`](openspec/specs/spec-changes/spec.md)); `checkFixTrailers` refuses one without them.
7. Open a pull request against `release`: one feature, one commit.

hodos's own work loop runs agent sessions over the backlog on a weekly-limit budget: `harness/bin/hodos-loop help`.

A release is the owner's: a `v*` tag on `main` runs `release.yml`, which leaves a draft release the owner publishes
([0020](docs/decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)).

Any agent CLI and any model may do the work; `AGENTS.md` binds it in full.
