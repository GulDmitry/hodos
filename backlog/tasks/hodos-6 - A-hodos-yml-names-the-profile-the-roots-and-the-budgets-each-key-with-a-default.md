---
id: HODOS-6
title: >-
  A hodos.yml at the root of the tree names the profile, every key with a
  default
status: Done
assignee: []
created_date: 2026-12-23 10:00
updated_date: '2026-12-23T12:55:00Z'
labels:
  - profile
dependencies: []
priority: high
ordinal: 6000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Why: the profile, the reachability roots, the budgets and the model are values the user sets, and a flag per value does not survive ten gates.
What: one configuration file read by an adapter into a record of core; a missing file means every default, the profile `openspec`; an unknown key is exit 2 naming it. The file's name is an owner question before the first code.
Spec: openspec/specs/profile/spec.md#A format is a profile chosen by configuration
Evidence: docs/decisions/0008-one-typed-graph-built-by-format-profiles.md (the format is chosen, never guessed)
Touches: core/src/main/java/dev/hodos/core/config/, adapter/src/main/java/dev/hodos/adapter/config/, cli/, README.md
Done: ./gradlew :cli:test --tests '*Configuration*'
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 WHEN the directory holds no configuration file THEN every gate runs on its defaults and the profile is `openspec`
- [x] #2 WHEN the file holds a key hodos does not know THEN the run exits 2 naming the key and the file
- [x] #3 WHEN the file names a profile hodos does not have THEN the run exits 2 naming it and the profiles it has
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
1. Open the change before the code. Files: `openspec/changes/hodos-6/proposal.md` (Why, What Changes, Impact); `openspec/changes/hodos-6/specs/profile/spec.md`: `## ADDED Requirements`, `The configuration is one file at the root of the tree` (`hodos.yml` at the root of the tree a run reads SHALL be its one configuration, read by `ConfigurationReader`; no parent directory SHALL be searched; a missing or empty file SHALL mean every default; a key hodos does not know, a repeated key and a value of the wrong shape SHALL exit 2 naming the key and the file), scenarios `No configuration file` (AC 1), `An unknown key` (AC 2: WHEN `hodos.yml` holds the key `rots` THEN the run exits 2 naming `rots` and `hodos.yml`), `A file that is no mapping`; `## MODIFIED Requirements`, the whole requirement `A format is a profile chosen by configuration`, text unchanged but the key `profile` and the anchor `Profiles` named. Each requirement stays under OpenSpec's 500 characters. No test: a spec. Check: `OPENSPEC_TELEMETRY=0 openspec validate hodos-6 --strict --no-interactive`.
2. Add the YAML library. Files: `gradle/libs.versions.toml` (`jackson = "3.3.1"`, library `tools.jackson.dataformat:jackson-dataformat-yaml`), `adapter/build.gradle` (`implementation libs.jackson.dataformat.yaml`), `adapter/gradle.lockfile`, `cli/gradle.lockfile`, `gradle/verification-metadata.xml`; `cli/src/test/java/dev/hodos/rules/RingsTest.java` (`tools.jackson..` beside `org.jsoup..` in `onlyTheAdapterRingNamesFormatLibrary`); `ARCHITECTURE.md` (a library belongs to one ring: Jackson to `adapter`); `docs/sources.md` (Technologies row Jackson 3, version, check date). No test: a build change. Check: `./gradlew resolveAndLockAll --update-locks 'tools.jackson.dataformat:jackson-dataformat-yaml,tools.jackson.core:*,com.fasterxml.jackson.core:jackson-annotations,org.snakeyaml:snakeyaml-engine' --write-verification-metadata sha256`, then `./gradlew :adapter:build checkLicences`; `git diff` of the lockfiles shows only those modules.
3. The record and its failure in `core`. Files: `core/src/main/java/dev/hodos/core/config/Configuration.java` (record, one component `profile`; it names no format and holds no default), `ConfigurationException.java` (final, extends `IllegalArgumentException`, its message written by whoever throws), `package-info.java` (`@NullMarked`). No test of its own: both only hold; the cases of steps 4 to 6 run through them. Check: `./gradlew :core:build` (JaCoCo 0.80 still holds; if it falls, the case is pinned in `core`, never the floor lowered).
4. The profiles hodos has. Test first, red, in the new `adapter/src/test/java/dev/hodos/adapter/profile/ProfilesTest.java`: `theProfileOpenspecGivesTheReaderOfItsFormat` (WHEN the name is `openspec` THEN a `MarkdownReader` is returned); `aProfileHodosDoesNotHaveFailsNamingItAndTheProfilesItHas` (AC 3: WHEN the name is `acme` THEN a `ConfigurationException` whose message holds `acme` and `openspec`). Files: `adapter/src/main/java/dev/hodos/adapter/profile/Profiles.java` (`defaultName()`, `names()` sorted, `reader(String name)`), `package-info.java` in main and test. Check: `./gradlew :adapter:test --tests '*ProfilesTest*'`.
5. The file read into the record. Tests first, red, in the new `adapter/src/test/java/dev/hodos/adapter/config/ConfigurationReaderTest.java`, each over `@TempDir`: `aDirectoryWithoutConfigurationFileGivesTheProfileOpenspec` (AC 1); `anEmptyConfigurationFileGivesEveryDefault` (WHEN `hodos.yml` holds nothing, or only a comment THEN the profile is `openspec`; parameterized); `aFileNamingProfileGivesThatProfile` (WHEN `profile: acme` THEN the record holds `acme`: the reader does not judge the name); `aKeyHodosDoesNotKnowFailsNamingTheKeyAndTheFile` (AC 2: WHEN `rots: [AGENTS.md]` THEN the message holds `rots` and the path of `hodos.yml`); `aKeyWrittenTwiceFailsNamingTheKeyAndTheFile`; parameterized `aFileOfTheWrongShapeFailsNamingTheFile` (WHEN the file is `- profile`, `profile: [a, b]`, `profile: {a: b}` or `profile: "a` THEN a `ConfigurationException` naming the file); `aConfigurationFileInParentDirectoryIsNotRead`. Files: `adapter/src/main/java/dev/hodos/adapter/config/ConfigurationReader.java` (`read(Path root)`: a `YAMLMapper` built with `FAIL_ON_UNKNOWN_PROPERTIES` and strict duplicate detection on, binding a private record of the file's keys, then the `core` record with `Profiles.defaultName()` for a missing key; a `JacksonException` becomes a `ConfigurationException`, an I/O failure an `UncheckedIOException` naming the path), `package-info.java` in main and test. Check: `./gradlew :adapter:test --tests '*ConfigurationReader*'`.
6. The command runs on the configuration. Tests first, red, in the new `cli/src/test/java/dev/hodos/cli/ConfigurationAssemblyTest.java`, each through `Hodos.commandLine()` over `@TempDir`: `aDirectoryWithoutConfigurationFileRunsTheGateOnItsDefaults` (AC 1: WHEN the tree holds a broken link and no `hodos.yml` THEN the finding is printed as today and the exit code is 1); `aConfigurationNamingTheProfileOpenspecRunsAsNoFileDoes`; `aKeyHodosDoesNotKnowExitsTwoNamingTheKeyAndTheFile` (AC 2: standard error holds `rots` and `hodos.yml`, standard output nothing); `aProfileHodosDoesNotHaveExitsTwoNamingItAndTheProfilesItHas` (AC 3: `profile: acme`; standard error holds `acme` and `openspec`). Files: `cli/src/main/java/dev/hodos/cli/ConfigurationAssembly.java` (`tree(Path root)`: `ConfigurationReader`, then `Profiles.reader`, then `DirectoryTree`; the one place a later command gets its tree), `cli/src/main/java/dev/hodos/cli/CheckLinksCommand.java` (asks the assembly; a `ConfigurationException` becomes picocli's `ParameterException`, exit 2). Check: `./gradlew :cli:test --tests '*Configuration*'`, then `./gradlew :cli:test --tests '*CheckLinksCommand*'` unchanged and green.
7. hodos over its own tree. No new gate: the configuration is read inside `checkOwnLinks`, which already runs in `gate` over specs, docs and backlog; hodos's own tree gets no `hodos.yml`, every key being its default. Files: `cli/build.gradle` (`checkOwnLinks` inputs gain `hodos.yml`, so a later file is never a cached green). Check: `./gradlew :cli:installDist`, then `cli/build/install/hodos/bin/hodos check links .` before and after this task: both empty; the same over the second public OpenSpec tree: both outputs identical; a `hodos.yml` holding `rots:` written into a scratch copy of hodos's tree exits 2, and the copy is removed.
8. Records. Files: `docs/decisions/0012-the-configuration-is-one-file-at-the-root-of-the-tree.md` (Context, Decision: the name `hodos.yml`, the root of the tree, no search upward, no flag, strict keys, a key lands with the unit that reads it; Rejected: `.hodos/config.yml`, a section of `openspec/config.yaml`, TOML; Reopen when), `docs/decisions/README.md` (its row), `ARCHITECTURE.md` (kinds: a row `configuration`, `core/config/Configuration`, `adapter/config/`, built; rings: `core` holds `config/`; where a new thing goes: a configuration key), `README.md` (a section Configuration: the file, the key `profile`, exit 2 on an unknown key; the state line), `docs/research/format-profiles.md` (Libraries: Jackson 3 YAML 3.3.1, V, with what the tests of step 5 pinned), `openspec/specs/profile/spec.md` and `openspec/changes/archive/<date>-hodos-6/` by `openspec archive hodos-6 -y`. Check: `OPENSPEC_TELEMETRY=0 openspec validate --all --strict --no-interactive`; `cli/build/install/hodos/bin/hodos check links .` empty.
9. Rules, coverage, mutants. Check: `./gradlew :cli:test --tests 'dev.hodos.rules.*'`, `./gradlew :core:build :adapter:build :cli:build` (JaCoCo 0.80 each), `./gradlew pitest`; a survivor in `ConfigurationReader`, `Profiles` or `ConfigurationAssembly` gets an assertion in a test above, or its reason in the commit message.
10. Gate and review. One review pass over the touched files; the leak grep over `git diff --cached`; explicit paths staged. Check: `./gradlew gate --rerun-tasks`. No commit without the owner.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decided:
- The file is `hodos.yml` at the root of the tree a run reads, the `<directory>` argument; no parent is searched and no flag names another file. Source: the owner question, answered by its recommended option: this task's title and the Gradle plugin task both say `hodos.yml`; buf places `buf.yaml` at the workspace root; `.hodos/` is the folder of the generated index, not of a hand-written file.
- This task ships one key, `profile`; `roots`, the budgets, the caps and the model each land with the unit that reads them, their default in that unit's requirement. The title is narrowed so. Source: AGENTS.md, one source of truth and a unit knows what it needs; the size task says its default numbers are unmeasured; no acceptance criterion here reads another key.
- YAML is read by Jackson 3.3.1 (`tools.jackson.dataformat:jackson-dataformat-yaml`, Apache-2.0, over SnakeYAML Engine), never by a parser or a key check of our own. Source: `docs/research/format-profiles.md`, Libraries (Jackson 3 YAML; the schema validator of the profile task rides on Jackson 3); Maven Central metadata.
- An unknown key is the library's own failure: `FAIL_ON_UNKNOWN_PROPERTIES` is switched on, because Jackson 3 ships it off. Source: Jackson 3 migration guide.
- The `core` record carries no annotation and no default profile: the file's keys bind to a private record in `adapter`, and `openspec` as the default is named by `Profiles` in `adapter`. Source: AGENTS.md, `core` imports the JDK and JSpecify alone, only `adapter` names a format.
- A broken configuration is a `ConfigurationException` of `core`, turned into picocli's `ParameterException` in `cli`. Source: `docs/rules/style.md`, Errors; `adapter` cannot see picocli; `UnknownKindException` is the same shape.
- The profiles hodos has are its built-ins, `openspec` alone today, and the profile chooses the reader; a profile file is found once the profile loader exists. Source: profile spec, the profile is never guessed; the loader is the next task.
- An empty file means every default; a repeated key and a wrong shape exit 2 as an unknown key does. Source: the task's Why for the loader, a typo must not become a silent gap.
- hodos's own tree gets no `hodos.yml`. Source: AGENTS.md, one source of truth: a file restating the defaults is a second copy.
- The spec gains one requirement for the file; the profile requirement keeps its title and gains its key and anchor. Source: HODOS-4 notes, OpenSpec refuses a requirement past 500 characters.
- Decision record 0012 is written. Source: AGENTS.md, an owner decision's record lands in the commit taking it.
Evidence (all read 2026-12-23):
- Maven Central `maven-metadata.xml`: `tools.jackson.dataformat:jackson-dataformat-yaml` release 3.3.1, updated 2026-12-13; `tools.jackson.core:jackson-databind` 3.3.1; `org.snakeyaml:snakeyaml-engine` 3.2; `com.networknt:json-schema-validator` 3.0.9. V.
- `jackson-dataformat-yaml-3.3.1.pom`: depends on `jackson-core`, `jackson-databind`, `org.snakeyaml:snakeyaml-engine` 3.0.1; Apache License 2.0. V.
- Jackson 3 migration guide (`FasterXML/jackson`, main): group and package `tools.jackson`; `FAIL_ON_UNKNOWN_PROPERTIES` disabled in 3.0; `FAIL_ON_TRAILING_TOKENS` enabled; `JacksonException` extends `RuntimeException`; mappers are immutable and built by a builder; baseline Java 17. V.
- `jackson-dataformats-text`, branch 3.x, YAML README: SnakeYAML Engine since 3.0; `YAMLMapper.builder()`; a record is bound in its example; the YAML 1.2 core schema is opt-in since 3.2. V. Duplicate-key detection, the name of the unknown key on the exception and the result of an empty file: U, each pinned by a test of step 5.
- buf, `buf.yaml` v2 reference: the file "should be placed at the root directory of the workspace". V. What buf does without a file or with an unknown key: U, the page does not say.
- OpenSpec, `docs/customization.md`, main: its own configuration is `openspec/config.yaml` with the keys `schema`, `context`, `rules`, `operations`. V. Its handling of an unknown key: U.
- In the repository: AGENTS.md, ARCHITECTURE.md, the profile, check, nav, index and spec-changes specs, decision 0008, `docs/research/format-profiles.md`, `docs/rules/style.md` and `testing.md`, `docs/sources.md`, every source of `cli`, `DirectoryTree`, `UnknownKindException`, `RingsTest`, `CollaboratorsTest`, the build files, HODOS-4's plan, notes and corrections, the tasks that read the configuration later.
- Unmeasured: none of the design rests on a number; the defaults of later keys stay with their tasks.
Risks:
- The tree task built in parallel also changes `gradle/libs.versions.toml`, the lockfiles and `gradle/verification-metadata.xml`, and `DirectoryTree`: the second to land re-runs step 2's command on top of the first; a `--write-locks` run unlocks `build-logic` and must not be used (HODOS-4 correction). `build-logic` already resolves Jackson 2.22.3: the verification file must gain the 3.x rows and lose none.
- `RingsTest`: `tools.jackson..` is allowed in `adapter` only; a Jackson type in a signature of `ConfigurationReader` would leak it to `cli`.
- `core` names no format: a default `openspec` in `Configuration` would break the rule though no test catches it.
- Jackson binds records by reflection: reachability metadata for the native image task; unmeasured.
- Jackson 3 pulls `jackson-annotations` 2.x: one more locked module; `checkLicences` reads Apache-2.0 from the SBOM.
- JaCoCo 0.80 in `core`: `Configuration` and `ConfigurationException` have no test in `core`; the module's margin must absorb them.
- PMD and `LintersTest`: catching `JacksonException` is a catch of a runtime exception (`AvoidCatchingGenericException` does not name it, to be watched); no suppression, no new row in `gradle/linters.tsv`.
- `CollaboratorsTest`: `ConfigurationAssembly` and `ConfigurationReader` take no constructor parameter; `StaticStateTest`: the mapper is an instance field, the built-in names an immutable list.
- picocli prints the usage after a `ParameterException`: the tests assert `contains`, as `aDirectoryThatDoesNotExistExitsTwoAndIsNamed` does.
- The scenario `A profile hodos does not have` says "no built-in or file": the file half stays planned until the loader; the requirement names `Profiles` for the built half only.
- A `hodos.yaml` or a file in a parent directory is silently not read.
- The decision number 0012 collides if another task lands a record first.
OPEN QUESTIONS: should a `hodos.yaml` beside no `hodos.yml` exit 2 naming the expected name; where a profile file lives so that a name finds it (beside `hodos.yml`, or a `profiles/` folder), settled by the loader task; should `hodos.yml` carry a `version` key before a second key exists; should a flag ever name another file, for the Gradle plugin task.

Corrections while building:
- Step 2: resolveAndLockAll --update-locks with --write-verification-metadata failed on a Gradle deprecation and missed the POMs the SBOM reads; the locks it wrote held, the checksums were completed by --write-verification-metadata sha256 :adapter:build :cli:build checkLicences. The run rewrote the header comment of build-logic/gradle.lockfile; put back, build-logic unchanged.
- Step 5: Jackson fails an empty file with No content to map; the file is read as a tree first and a missing or null node is every default.
- Step 8: the 0008 link of the profile requirement is root-relative (/docs/...): the archived delta holds the same requirement at another depth, and a relative link there broke checkOwnLinks. The added requirement is placed after its sibling, and the profile Purpose names the configuration, in the spec and its index row.
- Step 7: jagt's OpenSpec tree gives byte-identical output built from HEAD and from this change; hodos's own tree is empty; a copy holding rots: exits 2.
- Title narrowed to the one key this task ships, per Decided.

Review (one fresh agent over the staged diff):
- Fixed: a wrong-shape message named no key and showed an internal class; it now names the key, or says the file holds no mapping, each pinned by its own test.
- Fixed: profile: with no value fell back to the default silently; it exits 2 naming the key, in spec, decision and test. profile: ~ reads as the string ~ (Jackson YAML defaults to the 1.1 schema), refused by Profiles as a profile hodos does not have.
- Fixed: parse returns Optional, never null; ConfigurationReader takes Profiles through its constructor; Profiles.names() is private.
- Rejected: the mapper as a constructor argument: it is the reader's own setting, no collaborator. ConfigurationAssembly builds its collaborators: it is the assembly in cli.
- Rejected: a hodos.yml that is a directory or not UTF-8 exits as an UncheckedIOException naming the path, as style.md Errors says for every I/O failure; a dangling symlink reads as no file. Neither is a broken configuration the README's exit 2 names.
- Rejected: moving ConfigurationAssemblyTest into CheckLinksCommandTest: testing.md tests a cli unit through Hodos.commandLine(), and the task's Done command selects *Configuration*.
- Kept: the root-relative 0008 link, see Corrections.
<!-- SECTION:NOTES:END -->
