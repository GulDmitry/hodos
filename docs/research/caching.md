# Caching: what hodos may keep between runs

[← research](README.md)

Research checked 2026-12-24, every row on that day. Question: what can hodos keep, in every part of its tooling, so a
repeated run over a mostly unchanged tree is fast, while a gate stays deterministic: the same tree, the same findings?

- V = read on the linked primary page or source file on the check date.
- U = unverified, with what is missing.

What is decided today: the [index spec](../../openspec/specs/index/spec.md) stores the index with each source's hash, and
[0016](../decisions/0016-the-gradle-plugin-runs-the-distribution-in-its-own-jvm.md) gives the Gradle task its inputs.
This note proposes; it changes neither.

## How peers cache

| Tool | What it keeps and what keys it | Source | Status |
|---|---|---|---|
| ESLint | per-file results in `.eslintcache`; validity from the file, by `--cache-strategy` `metadata` (default) or `content`, and from the configuration | [CLI reference](https://eslint.org/docs/latest/use/command-line-interface) | V |
| ESLint | "It does not track dependencies between files. Rules whose results depend on other files can therefore report stale results." | the same page | V |
| Ruff | one file per package under `<cache dir>/<Ruff version>/<hash of package root and settings>` | [`crates/ruff/src/cache.rs`](https://github.com/astral-sh/ruff/blob/main/crates/ruff/src/cache.rs) | V |
| Ruff | the per-file key is the modification time and the permission bits; the content is not hashed | the same file | V |
| Ruff | an entry unseen for 30 days is dropped; the file is written to a temporary file and renamed, against a killed process and two racing ones | the same file | V |
| Ruff | the cache folder gets a `.gitignore` holding `*` and a `CACHEDIR.TAG`; `--no-cache` and `--cache-dir` exist | the same file; the flags from its CLI help, read through a secondary page | V; the flags U |
| Prettier | keys: its version, the options, the Node.js version, and the file's content (default) or metadata | [CLI](https://prettier.io/docs/cli) | V |
| Prettier | "Plugins version and implementation are not used as cache keys": delete the cache after a plugin update | the same page | V |
| TypeScript | `incremental` saves "information about the project graph from the last compilation" in `.tsbuildinfo`, which "can be safely deleted" | [TSConfig reference](https://www.typescriptlang.org/tsconfig/) | V |
| Salsa | one revision counter; a memoized query is checked against its recorded inputs; an unchanged result is backdated, so its readers are not run again | [the red-green algorithm](https://salsa-rs.github.io/salsa/reference/algorithm.html) | V |
| rust-analyzer | checking still walks the dependency graph; a durability level per input skips the subgraph that reads only durable inputs | [Durable Incrementality](https://rust-analyzer.github.io/blog/2023/07/24/durable-incrementality.html), 2023-07-24 | V |
| Gradle | an up-to-date check compares fingerprints: "the paths of input files and a hash of the contents of each file" | [Incremental build, 9.9.4](https://docs.gradle.org/current/userguide/incremental_build.html) | V |
| Gradle | a file whose `lastModified` and size did not change keeps its old fingerprint: "Gradle does not detect changes when the stats of a file did not change" | the same page | V |
| Gradle | the cache key: the task implementation, its actions, the names of its outputs, the names and values of its inputs; an input with an absolute path is not relocatable | [Build cache concepts, 9.9.4](https://docs.gradle.org/current/userguide/build_cache_concepts.html) | V |
| Gradle | `@LocalState` files "are removed when the task is loaded from cache" | Incremental build, 9.9.4 | V |
| Bazel | a map of action hashes to results and a content-addressed store of outputs; an action is its inputs, output names, command line and listed environment variables | [Remote caching](https://bazel.build/remote/caching) | V |
| Vale | `--cache` keeps each file's alerts in the user's cache folder or `VALE_CACHE_DIR`; "a change to the binary, the configuration, a style, or a `VALE_` variable starts them over"; results unread for a month go | [CLI](https://docs.vale.sh/topics/cli) | V |
| lychee | `--cache` keeps requests in `.lycheecache`; `--max-cache-age`, default one day, discards older ones; `--cache-exclude-status` keeps listed codes out | [CLI flags, v0.24.2](https://lychee.cli.rs/guides/cli/) | V; the key of an entry U |
| markdownlint-cli2 | no cache: its README names none | [README](https://github.com/DavidAnson/markdownlint-cli2) | V |
| Spectral | no cache: `spectral lint` lists no such option | [CLI guide](https://github.com/stoplightio/spectral/blob/develop/docs/guides/2-cli.md) | V |

## How a cache goes stale

| Failure | Where it is recorded | Status | What hodos takes |
|---|---|---|---|
| a rule reading other files keeps its old result | ESLint's CLI reference, above | V | a cross-file stage is keyed by all it read, never per file |
| the tool's own code changed, the key did not | ESLint pull request [21676](https://github.com/eslint/eslint/pull/21676): a local rule's code is not in the configuration hash; closed unmerged 2026-12-12. Prettier's plugins, above | V | the key holds a hash of hodos's own classes, not its version text |
| a file edited during the run is stored with its new hash and its old result | ESLint issue [21188](https://github.com/eslint/eslint/issues/21188), closed unplanned 2026-09-24 | V | the bytes parsed are the bytes hashed: one read per file per run |
| same size, same modification time, other content | Gradle's stats shortcut, above; Ruff's key | V | content hashes alone; no modification time in any key |
| a checkout or a clone changes every modification time | Prettier: `content` "is useful for updating the timestamp without changing the file content" | V | the same |
| the configuration changed, the result stayed | ESLint counts the configuration in validity; Vale starts over on a changed configuration, style or variable | V | the configuration's and the profile's hashes are in every key past the per-file ones |
| a file renamed or deleted keeps its result | no primary page read says what a peer does | U | the path is in a per-file key, and the list of paths in the run key |
| the cache moves with its tree, or between machines | Gradle: absolute paths are not relocatable; Ruff hashes the package's absolute root | V | relative paths alone in a key and in an entry |
| an entry outlives its use | Ruff and Vale drop by age, lychee by `--max-cache-age` | V | hodos reads no clock: entries are dropped by what the last runs used |
| two processes write one file, or one is killed writing | Ruff's atomic write, above | V | a temporary file renamed into place; an unreadable entry is a miss |
| a tool outside the workspace differs | Bazel: "does not track tools outside a workspace" | V | hodos runs no outer tool; the Java version is in the key |

## Where the time goes today

Measured on one machine (Apple M4, 10 cores, Temurin 25.0.4) with the distribution of `8834170`, the machine under
heavy load from other builds, so every number is processor time, never wall time, and a rough one.
Stage numbers come from one probe process timing each stage on its own thread; a later stage runs on warmer code than a
command would give it. Trees: hodos's own, 243 pages, 715 thousand characters, 569 Java files; jagt's `openspec/` at
`b593878fa`, 2284 pages, 3.1 million characters, no code.

Whole commands, every thread of the process, so the JIT compiler and the collector count too:

| command | hodos | jagt's `openspec/` |
|---|---|---|
| `hodos --version` | 0.5 s | the same |
| `hodos check .` | 26.1 s | 44.2 s |
| `hodos index .` | 16.7 s | 17.9 s |
| `hodos search gate`, the stored index fresh | 3.2 s | 4.2 s |
| `hodos advise .` | 35.5 s | not run |

Stages of one process, its main thread alone, in milliseconds:

| stage | hodos | jagt's `openspec/` |
|---|---|---|
| the configuration read | 145 | 73 |
| the profile loaded | 103 | 132 |
| the pages found and read | 173 | 385 |
| a SHA-256 of every page | 7 | 65 |
| every page read into its fragment | 233 | 403 |
| the profile's nodes, the resolution and the links, the pages read again | 378 | 1207 |
| the declared types of every source file, JavaParser | 976 | 52, no code |
| one more graph once the code is warm | 340 | 849 |
| every gate, as `check` runs them | 6632 | 23541 |
| of it, `graph()` called | 18 times, 5537 | 15 times, 15473 |
| of it, a page's neutral tree read | 1225 times, 422 | 10528 times, 3500 |
| of it, the gates' own work | 673 | 4568 |
| every gate over one kept graph and one neutral tree per page, a process of its own | 2083 | 3661 |
| the index compiled | 1162 | 3326 |
| of it, the graph and the neutral trees | 900 | 1261 |

- **The biggest stage is the graph built again**: `DirectoryTree.graph()` walks, reads, parses and resolves the whole tree
  on every call, and each gate calls it one to three times. It is 83 % of the gates' time on hodos and 66 % on jagt.
- The neutral trees read again are 6 % and 15 %. A page is also read from disk again for each, so two gates of one run
  can see two states of a file edited meanwhile.
- A stored index was trusted only after every source was read and hashed, and `index.json` held 5.8 MB for hodos; since
  [0032](../decisions/0032-the-index-is-a-folder-of-sorted-tables-read-by-lookup.md) sizes and times are read first.
- A whole command costs two to five times its main thread: a cold JVM compiles what it runs once.
- Not measured: wall time on an idle machine; the split of the 2 s the index compiler spends past the graph on jagt.

## What is pure, and its key

Every key starts with the tool key: a SHA-256 of hodos's own classes, written into the manifest by the build, plus the
Java feature version and the cache's schema number. A path in a key is relative to the tree's root.

| Stage | Inputs it reads | Key after the tool key | Kept |
|---|---|---|---|
| a page read into its fragment and its neutral tree | the page's path and text | path, text hash | on disk, per page |
| a source file's declared types | the file's path and text, the language level | path, text hash | on disk, per file |
| a page's declared nodes under a profile | the page, the profile, its hooks (in the tool key), the manifests | path, text hash, profile hash, manifests hash | in the run; on disk once measured |
| the declaration table and the scope graph | every page's declarations | the hash of the declarations, sorted | in the run |
| a page's resolved edges | the page's mentions, the declaration table, the namespaces | page key, declaration table hash | in the run; on disk once measured |
| the graph of a tree | every stage above, the configuration's `code` keys, the files each `governs` glob matches | the run key, below | in the run, built once |
| a gate's findings | the graph, the gate's configuration, each text, neutral tree and path it asked the tree for | the run key, the gate's id | on disk, with what it asked |
| the compiled index | the graph, the summary cap | `IndexMeta`, as today, with the tool key | on disk, as today |
| advise's recommendations | the findings before the baseline, the graph, the configuration | the run key | on disk |

The run key is the hash of: the tool key, the configuration file's hash, the profile's hash, each page's path and text
hash, each source file's path and text hash, and the sorted list of files each `governs` glob matches.
`IndexMeta` holds all of these today but the tool key; the list of files stands in for `.gitignore` and `.gitattributes`.

- **A cross-file stage is never keyed per file.** Name resolution, reachability, duplicates, the index gate and terms read
  the whole graph; their entry is valid for one run key alone. A changed page changes the run key, so every gate runs again.
- **Early cutoff is the later step.** An edit to prose changes no declaration, so the declaration table's hash stands and
  no other page's edges are resolved again: Salsa's backdating, with hashes in place of revisions. Unmeasured: the
  resolve stage's share on a tree past jagt's size settles whether it is worth its code.
- **What a gate asks outside the graph is recorded.** `links` asks whether a path exists, one outside the tree included;
  no hash of the tree covers that. A gate's entry lists each such question with its answer, and is served only when
  asking again gives the same answers.
- `nav` and the MCP server read the index and the tree through the same stages, so they gain what `index` gains.
- `profile test` reads small fixtures and is left uncached; its time was not measured.
- **The baseline, the exemptions, the report and the exit code are computed on every run**: cheap, and `--freeze` writes one.

## What is never kept

| Never kept | Why |
|---|---|
| anything behind a clock | no code reads one; a key or an expiry by time would give two answers for one tree |
| a model's turn in `nav`, the advisory model check, `proof` | a sampled answer kept is one seed repeated; a stored transcript is the run's record, scored again as an input, never a cache |
| a generated summary past its source | the index spec already serves it only while its source's hash stands; it is a record with a key, not a cache of a call |
| the `leaks` gate's findings and the leak terms | the terms are git-ignored on purpose; a cache entry would copy them; the gate costs little |
| an answer about a path outside the tree | recorded and asked again, above |
| a modification time, a size, an absolute path, a host or user name | each differs between two checkouts of one tree |
| a result under `--no-cache`, and any result of a release run | [`AGENTS.md`](../../AGENTS.md#tests): a cached green is not a run |

## Where it lives

- **One folder, `.hodos/cache/`, beside the index**: read by the command line, the MCP server and the Gradle task alike,
  since each runs the same distribution over the same root.
- hodos writes a `.gitignore` holding `*` and a `CACHEDIR.TAG` into it, as Ruff does, so no tree tracks it by accident.
- An entry is one file named by its key, holding the key, a hash of its payload and the payload, sorted as the index is.
- **Dropped by use, not by age**: a run records the keys it read; an entry no run of the last few read is deleted.
  Unmeasured: how many runs to keep so that switching between two branches stays warm.
- The folder starts with a dot, so `DirectoryTree` and `TreeFiles` never read it; the Gradle task's file tree must
  leave `.hodos/` out too, and declares the folder as local state.
- Deleting the folder is always safe.

## Corruption and two processes

- A write goes to a temporary file in the same folder and is renamed over its name; `IndexFile` wrote in place until 0032.
- An entry whose key, payload hash or shape does not match is a miss and is written again; never an error, as an
  unreadable index is absent.
- Two processes computing one key write the same bytes; whichever renames last wins. No lock.
- The list of used keys is the one file two runs both change; a lost update there delays a deletion and nothing else.
- A long-lived MCP server holds the parsed index in memory under its meta hash and checks the hash on every call, as a
  verb does; it trusts no file watcher and no modification time.

## The proof that a cached run equals an uncached one

- `--no-cache` on `check`, `advise`, `index` and the verbs reads and writes nothing under `.hodos/cache/`.
- One test in `cli`, so in `gate`, runs over every tree of the stand, the profile fixtures and hodos's own tree:
  `check --format json`, `advise --format json` and `index`, each without a cache, with an empty one and with a warm one.
  The three outputs are equal byte for byte, standard error and exit code included.
- A jqwik property walks a small synthetic tree through random edits; after each, the cached run equals the uncached one.
- Its edits: a page's text, a rename, a deletion, a declaration that makes another page's reference ambiguous, a file
  created where a broken link pointed, the profile, `hodos.yml`, a type's name in a source file, the leak terms.
- Each entry of a warm cache cut short or with one byte changed still gives the uncached output.
- Two runs started together over an empty cache both give the uncached output.
- The release run and the nightly `gate --rerun-tasks` pass `--no-cache`, through `-PnoCache`.

## What to build, in order

| Step | What | Saving | Risk |
|---|---|---|---|
| 1 | one graph, one read of each file and one neutral tree per page for the whole run: a `SpecTree` that keeps them | measured: the gates' main thread from 6.6 s to 2.1 s on hodos, from 23.5 s to 3.7 s on jagt | none: one process, one snapshot; it removes today's many reads at different moments |
| 2 | the tool key in `IndexMeta`; `IndexFile` writes by rename | none in time | closes a stale index between two development builds of one version |
| 3 | the declared types of each source file on disk | measured: [the cache](../measurements/runtime.md#2026-12-24-the-cache-uncached-cold-and-warm-runs) | low: a pure function of one file |
| 4 | a whole run's findings and advice under the run key, with the gates' recorded questions | measured: [the cache](../measurements/runtime.md#2026-12-24-the-cache-uncached-cold-and-warm-runs) | medium: every input must be in the key; the equivalence test is its guard |
| 5 | each page's fragment on disk; early cutoff for resolved edges | unmeasured | high for its gain today; measure on a larger tree first |
| - | the class loading of the JVM itself: an ahead-of-time cache the distribution ships | unmeasured here | JEP 483, U: the page refused an automated read |

## Prompt caching of the model driver

Read 2026-12-27 on platform.claude.com/docs/en/build-with-claude/prompt-caching through a summariser, the first 100000 of
168082 characters; the quotes were not checked against the live page: U until re-read.

- U: the minimum cacheable prefix is 512 tokens on Sonnet 5.5, Opus 5.x, Haiku 5.5 and Fable, 1,024 on Sonnet 5 and Opus 4.8,
  2,048 on Opus 4.7, 4,096 on Haiku 4.5 and Opus 4.5 and 4.6. Below it nothing is cached and no error comes back, so the
  driver marks the block always and checks no length.
- U: a 5-minute write costs 1.25 times input, a 1-hour write 2 times, a read 0.1 times (0.05 on Sonnet and Opus 5.5 and later).
- U: usage names `cache_creation_input_tokens` and `cache_read_input_tokens`; `input_tokens` counts the tokens after the
  last breakpoint. The prefix order is tools, system, messages; one breakpoint on the system block covers tools and system.
- Unmeasured: one small `nav` run twice on the cheapest model with the prefix marked, the billed tokens of run 2 against
  run 1; it decides whether caching stays on.

## Unread

- Ruff's settings hash (`settings.cache_key`) and whether it holds the version too; lychee's entry key; Salsa's
  durability pages; Bazel's action digest in the remote execution API.
- ESLint pull request 21234, linked from issue 21188, and whether a release holds it.
