---
id: HODOS-5
title: The tree leaves out what gitignore leaves out
status: Done
assignee: []
created_date: 2026-12-23 10:00
updated_date: '2026-12-23T12:57:00Z'
labels:
  - graph
dependencies: []
priority: medium
ordinal: 5000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: a run over a repository reads build output and vendored packages today, so their broken links drown the repository's own.
What: DirectoryTree skips every path the repository's ignore rules match, through the standard library for that job; a directory outside a repository is read whole.
Spec: openspec/specs/check/spec.md#The tree leaves out what the repository's gitignore leaves out
Evidence: unmeasured: the share of findings that sit in ignored paths; counted in the first check measurement (HODOS-30)
Touches: adapter/src/main/java/dev/hodos/adapter/filesystem/DirectoryTree.java, adapter/src/main/java/dev/hodos/adapter/filesystem/GitIgnore.java, gradle/libs.versions.toml, cli/build.gradle, openspec/specs/check/spec.md
Done: ./gradlew :adapter:test --tests '*DirectoryTree*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 WHEN `.gitignore` holds `build/` and `build/report.md` holds a broken link THEN nothing is reported for it
- [x] #2 WHEN a nested `.gitignore` re-includes a file with `!` THEN that file is read
- [x] #3 WHEN the directory is in no repository THEN every Markdown file under it is read
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 Behaviour change: openspec change validated --strict, archived in the task's commit; a built requirement names its code anchor
- [x] #2 ./gradlew gate exits 0, run for real: a cached green is not a run
- [x] #3 Every acceptance criterion is a test named as its case; ./gradlew pitest survivors on the changed lines killed or their reason said
- [ ] #4 Bug: regression test verified red, Case trailer
- [x] #5 Decision record for an architectural decision; README and ARCHITECTURE.md state updated for a new capability
- [x] #6 One review pass over what this task touched
- [x] #7 git diff --cached names no user, employer, ticket, machine or home path
- [x] #8 One commit; every branch, log and temporary file this task created removed
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Keep test directories out of the repository: dropped, not needed. The test JVM's `java.io.tmpdir` is the machine's temporary directory (probed under Gradle 9.9.0), outside any repository, so `aDirectoryInNoRepositoryIsReadWhole` holds with no build change.
2. Write the change. Files: openspec/changes/hodos-5/proposal.md, openspec/changes/hodos-5/specs/check/spec.md: ADDED `The tree leaves out what the repository's gitignore leaves out` (the rules, `GitIgnore`, the five scenarios `An ignored directory`, `A file a nested rule re-includes`, `A directory in no repository`, `A rule above the directory given`, `A directory given that a rule ignores`); MODIFIED `The tree is every Markdown file under one directory`, its hidden-file line naming the new one. Check: openspec validate hodos-5 --strict --no-interactive
3. Add the library. Files: gradle/libs.versions.toml (`jgit = "8.0.0.202612020050-r"`, `slf4j = "2.0.20"`; libraries `jgit`, `slf4j-nop`), adapter/build.gradle (`implementation libs.jgit`), cli/build.gradle (`runtimeOnly libs.slf4j.nop`: a run prints no SLF4J notice), every `*/gradle.lockfile`, gradle/verification-metadata.xml. Test first: none, a build change. Check: ./gradlew resolveAndLockAll --update-locks <the five new modules> --write-verification-metadata sha256, then ./gradlew --write-verification-metadata sha256 gate pitest; ./gradlew checkLicences
4. Read the rules. Files: adapter/src/main/java/dev/hodos/adapter/filesystem/GitIgnore.java (new: the repository's root is the nearest directory at or above the tree's root holding `.git`, file or directory; one JGit `IgnoreNode` per `.gitignore` from that root down; an entry is asked with `checkIgnored`, nearest file first, the first answer decides; no repository gives no rule), adapter/src/test/java/dev/hodos/adapter/filesystem/GitIgnoreTest.java. Tests first, each over `@TempDir` with a `.git` directory: `aPathRuleOfHigherFileMatchesIsIgnored`, `aNestedFileReIncludesWhatHigherFileIgnores` (root `*.md` beside `!README.md` in `docs/.gitignore`), `aRuleAboveTheDirectoryGivenStillApplies` (tree `docs`, root rule `/docs/_build/`), `aRuleOutsideTheRepositoryIsNotRead` (a `.gitignore` above the `.git` directory). Check: ./gradlew :adapter:test --tests '*GitIgnore*'
5. Skip what the rules match. Files: adapter/src/main/java/dev/hodos/adapter/filesystem/DirectoryTree.java (the walk asks `GitIgnore` for each entry below the root and does not enter a matched or hidden directory: `Files.walkFileTree`, `SKIP_SUBTREE`; pages still sorted; `holds` unchanged; the two-argument constructor stays the one production uses and builds its `GitIgnore`), DirectoryTreeTest.java. Tests first: `aPageUnderIgnoredDirectoryIsNotRead` (AC 1: `.gitignore` `build/`, `build/report.md` with a broken link gives no node and no edge), `aFileNestedRuleReIncludesIsRead` (AC 2), `theDirectoryGivenIsReadThoughRuleIgnoresIt` (tree `build/site` under the rule `build/`). Check: ./gradlew :adapter:test --tests '*DirectoryTree*'
6. Pin the case through the command: dropped. The command only builds `DirectoryTree`, whose test pins AC 1; the SLF4J notice goes to `System.err`, which a picocli writer cannot see, so the test would not pin it. The notice was checked by hand instead: the installed distribution without `slf4j-nop` prints `SLF4J(W): No SLF4J providers were found.`, with it nothing. `CheckLinksCommandTest` also sits at PMD's method limit.
7. Hold hodos's own tree to it. Files: cli/build.gradle (`checkOwnLinks` declares no input and no marker output, so it runs on every `gate`: Gradle's default excludes drop every `.gitignore` from a file tree, observed, and any file a link names decides too). Run ./gradlew :cli:checkOwnLinks --rerun-tasks; fix every finding it now gives; none is expected. Check: ./gradlew :cli:checkOwnLinks --rerun-tasks
8. Archive and update the map. Files: openspec/changes/archive/<date>-hodos-5/ and openspec/specs/check/spec.md (by `openspec archive hodos-5 --yes`), ARCHITECTURE.md (the tree row names `GitIgnore`; the library line names JGit for `adapter` and the SLF4J no-op binding for `cli`), README.md (the sentence on what is read gains the ignore rules). Check: ./gradlew openspecValidate :cli:checkOwnLinks
9. Close. ./gradlew :adapter:pitest, survivors on `GitIgnore` and `DirectoryTree` killed or their reason said; ./gradlew gate --rerun-tasks; one review pass; the leak grep of the local notes over git diff --cached; one commit on the task's branch with explicit paths. Check: ./gradlew gate --rerun-tasks
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided: the library is Eclipse JGit, its `org.eclipse.jgit.ignore` package only (`IgnoreNode`, `FastIgnoreRule`); it reads rules from a stream and touches no repository, configuration or filesystem class (IgnoreNode.java imports, JGit master).
Decided: version 8.0.0.202612020050-r, the latest release; it needs Java 25, which hodos already requires (Maven Central metadata and parent pom).
Decided: only `.gitignore` files decide, from the repository's root down; `.git/info/exclude` and `core.excludesFile` are not read: they differ per clone and machine, and a gate gives the same findings for the same tree (gitignore manual, precedence list; check spec, `A gate is deterministic`).
Decided: a repository is the nearest directory at or above the tree's root holding `.git`, file or directory, found with `Files.exists`; JGit's repository builder is not used: it reads the environment and the user's configuration.
Decided: an entry is tested as itself with `IgnoreNode.checkIgnored` and a matched directory is not entered, as git's own walk does; so a nested `!` cannot re-include under an ignored directory (gitignore manual), and the directory given is read even under an ignored one: a silent empty run would be a false green (ripgrep reads an explicitly given path the same way, unverified today).
Decided: `SpecTree.holds` stays a filesystem lookup: a link to an ignored file that exists is not broken.
Decided: `slf4j-nop` is a runtime dependency of `cli`: JGit logs through SLF4J 2, which prints a notice on standard error when no provider is on the class path (checked by hand, see the Evidence below).
Decided: an invalid pattern matches nothing and is not reported, as in JGit and git.
Evidence: git-scm.com/docs/gitignore, read 2026-12-23: precedence of sources, lower files override higher, `It is not possible to re-include a file if a parent directory of that file is excluded`, trailing slash matches directories only.
Evidence: JGit master, org.eclipse.jgit.ignore.IgnoreNode, FastIgnoreRule and internal.NameMatcher, read 2026-12-23: `checkIgnored` gives true, false or null; `isIgnored` also matches a path through a parent segment, `checkIgnored`'s full-path match does not (the last point unverified in IgnoreNode itself, confirmed for NameMatcher).
Evidence: JGit master, treewalk.WorkingTreeIterator, read 2026-12-23: nearest `.gitignore` first, then the parents, then `info/exclude`, then `core.excludesFile` through `SystemReader`.
Evidence: repo1.maven.org, org.eclipse.jgit maven-metadata.xml and org.eclipse.jgit-parent 8.0.0 pom, read 2026-12-23: release 8.0.0.202612020050-r, licence name BSD-3-Clause, Java 25, dependencies slf4j-api 2.0.20, commons-codec 1.23.0, JavaEWAH 1.2.3.
Evidence: docs.gradle.org Test DSL page, read 2026-12-23: says nothing on the test JVM's temporary directory; its default is unverified on a primary page.
Evidence: the share of findings in ignored paths stays unmeasured until the first check measurement.
Decided: the rules are a new requirement beside `The tree is every Markdown file under one directory`, not a restatement of it: the restated requirement is past the length `openspec validate --strict` accepts (it warns, and strict fails on a warning).
Decided: `RingsTest` lets `adapter` see `org.eclipse.jgit.ignore..` only, so the ring pins the decision to use that one package.
Decided: a `.gitignore` that exists and cannot be read fails the run with an `UncheckedIOException` naming it, as an unreadable page does.
Evidence: the test JVM's `java.io.tmpdir` under Gradle 9.9.0 is the machine's temporary directory, probed 2026-12-23; the plan's step 1 rested on a wrong observation.
Evidence: Gradle's default excludes drop `**/.gitignore` from a file tree even when an include names it: `checkOwnLinks` stayed UP-TO-DATE after a `.gitignore` edit, 2026-12-23.
Evidence: without `slf4j-nop` the installed `hodos check links` prints three `SLF4J(W)` lines on standard error, run 2026-12-23; with it, none.
Review: a rule `build/**` matched every entry under a given `build/site` through the rules above it, a silent empty run; fixed: a rule above the directory given that matches it or a directory between is set aside (`GitIgnore.rulesFor`), pinned by `theDirectoryGivenIsReadThoughRuleIgnoresIt` over `build/`, `build/**`, `/build/site/` and `aRuleInsideTheDirectoryGivenUnderIgnoredOneStillApplies`, both verified red without the fix.
Review, not fixed: a nested repository under the tree still hears the outer repository's rules, where git stops at the nested `.git`; no scenario names it, left as an open question.
Review, not fixed: a tracked file a rule matches is skipped, where git never ignores a tracked file; reading the index would need JGit's repository classes, which the decision above keeps out; the spec says `a path a .gitignore matches`, which the code does.
Review, rejected: renaming `aFileNestedRuleReIncludesIsRead` to `aFileANestedRuleReIncludesIsRead` fails Checkstyle's AbbreviationAsWordInName.
Review, accepted risk: `aDirectoryInNoRepositoryIsReadWhole` needs `java.io.tmpdir` outside every repository; true on the machines and CI runners in use, a temporary directory inside a checkout would turn it red, not green.
Risks: `checkLicences`: JGit's pom names BSD-3-Clause with the EDL URL; commons-codec and JavaEWAH are Apache-2.0, SLF4J MIT; a licence the SBOM reads otherwise fails the gate.
Risks: verification metadata and five lockfiles change; the task planned beside this one may touch `gradle/libs.versions.toml`, `cli/build.gradle` and the same lockfiles: rebase, then rerun the lock and verification commands.
Risks: `RingsTest`: JGit and SLF4J classes stay in `adapter`; `CollaboratorsTest`: `DirectoryTree` holds root, reader and `GitIgnore`, the limit of three.
Risks: JaCoCo 0.80 and pitest on `GitIgnore`: the `.git` file case and an unreadable `.gitignore` need their own cases or a said reason.
Risks: JGit adds about 3 MB to the distribution and loads its messages from a resource bundle: the native image task must register it.
Risks: 8.0.0 is three weeks old; if it fails verification or the gate, 7.8.1.202611041320-r is the fallback.
Review, second pass: setting aside every file above an ignored directory given also dropped its other rules (`drafts/` beside `build/`); fixed: only the matching rule is set aside, pinned by the scenario `A rule beside the one the directory given sets aside` and `aRuleBesideTheOneIgnoringTheDirectoryGivenStillApplies`, verified red without the fix.
Review, second pass, fixed: `resolveAndLockAll` resolves a `toList()` copy, so resolving cannot change the collection it walks.
Review, second pass, rejected: `aPathRuleOfHigherFileMatchesIsIgnored` asserts one case from both sides, a match and its near misses; the `.git` file and unreadable `.gitignore` tests pin the Decided lines above, as `aRootThatCannotBeReadFailsTheRun` pins an unreadable root; AC 1 is pinned at the tree, whose graph the links gate reads, plan step 6 says why not through the command.
Rebased: landed on `release` after the profile and configuration work; `checkOwnLinks` keeps no declared input, which also covers `hodos.yml`; `slf4j-nop` now also silences json-schema-validator, already on SLF4J; lockfiles and verification metadata regenerated by `resolveAndLockAll --write-locks` and `--write-verification-metadata sha256 gate pitest`, which also wrote three conflict-candidate entries `build-logic` lacked on a fresh runner; `resolveAndLockAll` uses `configurations.matching`, as `findAll(Closure)` is deprecated for Gradle 10 and failed the run under `warning.mode=fail`.
OPEN QUESTIONS: should `.git/info/exclude` count once a configuration key can opt in; should a run say on standard error how many paths the rules left out; should a nested repository stop the outer rules; should a tracked file a rule matches be read, as git does.
<!-- SECTION:NOTES:END -->
