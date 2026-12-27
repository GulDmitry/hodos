# Peer features: what tools in this space offer that hodos does not

[← research](README.md)

Research checked 2026-12-24, every row on that day. Question: which features do requirement, docs-as-code, schema,
spec-driven and fitness-function tools offer that hodos neither has nor plans.
V = confirmed on the linked primary page; U = unverified, with what is missing. Fit is for hodos: high, medium or low.
Kind: D = deterministic, M = needs a model, N = needs the network or a clock.

What hodos has or plans is its [specs](../../openspec/specs/README.md); a feature found there is left out below.

## Requirement quality

| Feature | Who has it | Status | Fit | Kind |
|---|---|---|---|---|
| Requirement smells: vague words, passive voice, universal quantifiers, escape clauses, open-ended clauses, pronouns across requirements, several or negative imperatives | [QVscribe](https://qracorp.com/qvscribe/); [Smella](https://arxiv.org/abs/1611.08847), precision 59%, recall 82%; [Paska](https://arxiv.org/abs/2305.07097), 89% and 89% on 2,725 requirements of a controlled language; [write-good](https://github.com/btford/write-good) passive and weasel checks | V; QVscribe publishes no accuracy | high as a lint judged by ablation: Smella's precision is too low for a gate | D |
| Sentence patterns: a requirement matches one of a few templates ([EARS](https://alistairmavin.com/ears/): While, When, Where, If-Then) | QVscribe EARS templates; [Jama Connect Advisor](https://www.jamasoftware.com/platform/jama-connect/features/), "per INCOSE and EARS"; [Kiro](https://kiro.dev/docs/specs/correctness/) reads EARS requirements | V; the INCOSE rule list itself U, not read | medium: a pattern is profile data, but OpenSpec fixes only SHALL and the scenario clauses | D |
| Singular requirement: one SHALL subject, one thought (INCOSE Guide to Writing Requirements V4, rule R18 "Single Thought Sentence"; the word "and" prompts a check) | a web search names the rule on incose.org; third-party copies of the guide; the page itself was not opened | U; ISO/IEC/IEEE 29148 "singular" not bought | low: a clause split at stops, commas, `and` and `but` flags 30 of 37 requirements of one spec, [about 26 judged right](../measurements/check.md#2026-12-27-the-split-subjects-advice-over-the-loop-spec) | D |
| Unresolved markers: `TBD`, `TBC`, a question mark placeholder, a clarification tag | [planlint](https://github.com/ianshank/planlint) S001; [StrictDoc](https://github.com/strictdoc-project/strictdoc/blob/main/docs/strictdoc_01_user_guide.sdoc) statistics count `TBD` and `TBC`; [Spec Kit analyze](https://github.com/github/spec-kit/blob/main/templates/commands/analyze.md) pass B | V | high: a marker list in the profile, one finding each, no false positive by construction | D |
| A requirement has a scenario for a failure, not only for success | planlint G002 | V | medium: needs a rule for what a failure outcome looks like | D |
| Scenario shape: duplicate scenario names, one When, clauses in order, a step limit, unused outline variables | [gherkin-lint](https://github.com/gherkin-lint/gherkin-lint); last push 2024-08 | V | medium: the clauses are already read; each rule is unmeasured | D |
| Prose rules as data: preferred term for a banned one, a pattern required beside another, two spellings of one thing | [Vale](https://docs.vale.sh/topics/styles): substitution, conditional, consistency, eleven declarative check kinds in YAML | V | medium: complements one term one meaning; hodos would call Vale, not rebuild it | D |
| Unit consistency and glossary conformance | QVscribe | V, a vendor claim | medium: glossary use is near the terms gate; units are unmeasured | D |
| Gaps across the whole set: missing edge cases, unstated assumptions, constraints that cannot all hold | [Kiro Analyze Requirements](https://kiro.dev/docs/specs/analyze-requirements/); [Spec Kit clarify](https://github.com/github/spec-kit/blob/main/templates/commands/clarify.md), ten categories, five questions at most | V; Kiro's method U, the page names none | low: a model's judgement, so it sits behind the advisory check of decision 0010 | M |
| Readability grade | [Vale readability](https://docs.vale.sh/checks/readability): Gunning Fog, Coleman-Liau, Flesch-Kincaid, SMOG, Automated Readability | V | low: built for human readers; the sentence budget covers length | D |
| Spelling; insensitive wording | [cspell](https://github.com/streetsidesoftware/cspell), Vale spelling; [alex](https://github.com/get-alex/alex) | V | low: a dedicated tool beside hodos does it | D |
| One quality score per requirement or file, with a pass threshold | QVscribe, 1 to 5; [Tessl review](https://docs.tessl.io/improving-your-skills/reviewing-skills.md), a weighted average of one deterministic and two model parts; [SpecSync](https://github.com/CorvidLabs/spec-sync) score | V | low: a score hides which finding to fix | D and M |
| Property-based tests derived from requirements, with shrinking | [Kiro Correctness](https://kiro.dev/docs/specs/correctness/), IDE only | V; the test framework U | low: generates code, outside a gate | M |

## Integrity and traceability

| Feature | Who has it | Status | Fit | Kind |
|---|---|---|---|---|
| Review stamp: a content fingerprint stored at review; a changed item is unreviewed; a link keeps its parent's fingerprint and turns suspect when the parent changes | [Doorstop](https://github.com/doorstop-dev/doorstop/blob/develop/docs/reference/item.md), SHA-256 over text, references and link ids; [its validation list](https://github.com/doorstop-dev/doorstop/blob/develop/docs/cli/validation.md); [OpenFastTrace](https://github.com/itsallcode/openfasttrace/blob/main/doc/user_guide/reference/reference.md): a raised revision voids every link to the item | V; suspect links in Jama, Polarion and ReqView U, their pages gave 404 or were not read | high: a requirement reworded after its test was linked is what proof cannot see | D |
| Code names a requirement: an id in a comment or test name, scoped to a file, class, function or range; an id no spec defines is a finding | StrictDoc relation markers, function-aware for Python, C, C++, Rust, Ada; OpenFastTrace coded tags; [spec-drift](https://github.com/SaintsLuis/spec-drift) orphan | V; StrictDoc calls it experimental | high: hodos checks spec to code only; the source roots are already read | D |
| Every cited command or build target exists | planlint G004 and G011 | V | high: an agent runs the commands a spec names; same shape as the symbols gate | D |
| Agent entry files against each tool's rules: line and byte limits, files a tool never loads, broken imports, skill front matter | [agnix](https://github.com/agent-sh/agnix), 789 rules, v0.67.0; [AsItIs agent tools](https://github.com/Katta041/asitis-agent-tools), v0.4.16; [agents-md](https://github.com/rumpl/agents-md) | V | high: these files are roots hodos reads; limits are profile data; agnix may be called instead | D |
| Hidden content: an HTML comment that reads as an instruction, invisible and bidirectional characters, hidden text | AsItIs agent tools | V | high: the agent reads what the reviewer does not see | D |
| Cycles over every link kind | Doorstop "cycle of item links"; StrictDoc circular parent references; [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) slices free of cycles | V | high: one pass over the graph; hodos reports cycles of supersession only | D |
| Coverage chain by artefact kind: an item declares which kinds must cover it; covered, uncovered, duplicate, per kind | OpenFastTrace, covered shallow and Needs; [Reqflow](https://goeb.github.io/reqflow/) stat with a non-zero exit below 100%; Doorstop child-document checks | V; OpenFastTrace deep coverage U, not seen in the pages read | medium: a user shape can say it; no built-in report | D |
| A declared thing nothing cites: an invariant, a decision, a reference definition | planlint G006 and G009; [markdownlint](https://github.com/DavidAnson/markdownlint) MD053 | V | medium: reachable covers documents, not terms or decisions | D |
| Task coverage: every requirement has a task and every task a requirement | planlint H002 and H003; Spec Kit analyze pass E, by a model | V | medium: an OpenSpec change holds a task list; ids are needed first | D or M |
| Test results on a requirement: read a JUnit report; a cited stage has a fresh passing witness | StrictDoc test report integration; planlint W001 and W002; [speccov](https://github.com/hajymuhammetatayew/speccov), 2026-12-25: Go tests marked with a Spec Kit or OpenSpec requirement id, run, one status per requirement | V; StrictDoc calls it experimental | medium: the next step after proof links a scenario to a test | D |
| A waiver states its reason | planlint G007 | V | medium: hodos asks this of its own suppressions, not of a baseline entry | D |
| A run that checked nothing says so | planlint G010 and the action status "indeterminate" | V | medium: hodos gives the notice for a missing source root only | D |
| External URLs answer, with a cache and archive suggestions | [lychee](https://github.com/lycheeverse/lychee), v0.24.2 | V | low: the network makes a gate differ between runs; lychee runs beside hodos | N |
| Interchange: ReqIF in and out, a JSON of all items, items of another project | StrictDoc ReqIF; [Sphinx-Needs](https://sphinx-needs.readthedocs.io/en/latest/configuration.html) JSON build and external needs; Jama Interchange | V | low until a user holds such a tree; a profile is the place | D |
| A query language over the items | StrictDoc query engine; [jQAssistant](https://jqassistant.github.io/jqassistant/current/) Cypher concepts and constraints | V; StrictDoc calls it not extensively tested | low: shapes cover constraints, search covers lookup | D |

## Change and diff

| Feature | Who has it | Status | Fit | Kind |
|---|---|---|---|---|
| Drift on a change: a requirement reworded while its code and tests stand still, or code under a requirement changed while the text stands still | spec-drift; SpecSync check; [SpecGov](https://github.com/paladini/specgov), v0.1.0; [Swimm](https://docs.swimm.io/features/keep-docs-updated-with-auto-sync/) for snippets | V; all but Swimm are small and young | high: both trees give both graphs, and the anchors are resolved already | D |
| Semantic diff of two revisions: items added, changed, removed, moved, matched by a stable id across renames | StrictDoc diff and changelog, experimental; [oasdiff](https://github.com/oasdiff/oasdiff) diff and changelog; [buf breaking](https://buf.build/docs/breaking/) against any input; planlint detect with a previous card | V | high: canonical ids exist; an agent asks what changed since a revision | D |
| Impact of a change: the pages and requirements naming a file or class the change touches | [a merged pull request of Artemis](https://github.com/ls1intum/Artemis/pull/14477), its impact mode; Jama impact analysis; Swimm | V; Swimm's method U | high: neighbours read backwards from the code anchors | D |
| Breaking classes and levels for a change | oasdiff breaking with stability levels; buf: four categories; [Atlas](https://atlasgo.io/lint/analyzers) destructive and backward-incompatible analyzers; Specmatic backward compatibility check | V; Specmatic U, its docs page came back empty | medium: for a spec, a removed or weakened requirement without its delta | D |
| A breaking change demands a version bump; a changelog written from the diff | oasdiff | V | low: an OpenSpec archive already holds the delta | D |

## Freshness and ownership

| Feature | Who has it | Status | Fit | Kind |
|---|---|---|---|---|
| A review date in front matter: stale after a period, or edited while the date stayed | the Artemis pull request: stale and unreviewed modes, a weekly job; SpecGov stale after days | V | medium: the date must be an argument, since hodos reads no clock | N |
| Evidence goes stale: an accepted proof is reopened when what it rests on changes | planlint witness freshness; SpecSync reopen | V | medium: belongs to proof | D |
| Ownership: each area has an owner; a change by another author is reported | Atlas ownership analyzers, paid; SpecGov domains mapping code to its artefacts | V | medium: a code-owners file covering every spec path is one deterministic check | D |
| Churn or hotspot figures for pages | none found | U: no primary page found | low | D |
| Snippets in a page updated by the tool when the code moves | Swimm | V | low: hodos edits no file | M |

## Retrieval for agents

| Feature | Who has it | Status | Fit | Kind |
|---|---|---|---|---|
| Tokens each agent tool loads at session start, per file, and what a tool cuts | AsItIs agent tools budget | V; it estimates four characters a token | high: the size budget measured where it costs, on the entry files | D |
| The index at a named version | [Context7](https://github.com/upstash/context7): version-specific documentation | V | medium: an agent on an old branch reads the specs of that revision | D |
| A shipped skill that teaches the command-line verbs, in place of the MCP server | Context7 command line with skills | V | medium: one generated file; unmeasured against MCP | D |
| References to requirements of another repository | Sphinx-Needs external needs; [OpenSpec stores](https://github.com/Fission-AI/OpenSpec/blob/main/docs/cli.md); SpecSync cross-project references | V | medium: upstream ships stores, so the profile must follow | D |
| A free-form question answered by a model over the corpus | [DeepWiki](https://docs.devin.ai/work-with-devin/deepwiki-mcp) ask tool | V | low: decision 0009 serves text verbatim | M |

## Reporting and integration

| Feature | Who has it | Status | Fit | Kind |
|---|---|---|---|---|
| SARIF, pull-request annotations, JUnit, GitLab formats | [Spectral](https://github.com/stoplightio/spectral/blob/develop/docs/guides/2-cli.md): eleven formats, several per run; AsItIs agent tools; planlint; lychee JUnit | V; agnix SARIF U, its README names annotations only | high: one renderer more over the JSON findings | D |
| A graph figure of the tree: Mermaid, flow diagrams | planlint graph; Sphinx-Needs needflow; SpecGov graph | V | medium: one export of the graph hodos holds | D |
| Counts as figures: items, coverage, open markers, dependency metrics | StrictDoc statistics; Spec Kit analyze metrics; SpecSync coverage; ArchUnit Lakos, Martin and visibility metrics | V | medium: advise computes graph metrics; a JSON of them feeds the measurements | D |
| Fixes applied by the tool, in safe and unsafe classes | agnix; [textlint](https://github.com/textlint/textlint); markdownlint fix information; Tessl review fix | V | medium: a moved link target is mechanical, but advise edits nothing: the owner decides | D |
| Editor diagnostics over a language server | agnix; SpecSync editor integration | V; Vale's server U, not read | medium: findings hold spans; demand unmeasured | D |
| A packaged CI action and a pre-commit entry | lychee; planlint; oasdiff; AsItIs agent tools | V | medium: a wrapper around the native image | D |
| Severity levels with a fail threshold | Vale: three; Spectral: four; jQAssistant: five, warn and fail thresholds; planlint | V | low: hodos splits gate from lint by measured precision, not by a label | D |
| Suppression by a comment in the page | markdownlint | V | low: a comment is text the agent reads | D |
| An HTML report, a matrix screen | OpenFastTrace; StrictDoc; Reqflow; jQAssistant | V | low: an agent reads JSON | D |
| Rule packages fetched by name or URL | Vale packages; Spectral rulesets; buf check plugins | V | low until two users share a profile | D |

## Capability by peer

Refresh gate 5, 2026-12-25. Each cell is what the peer's own page claims; hodos measured none of them.

| hodos capability | peers that have it, and how | the difference |
|---|---|---|
| `links`, `anchors` | markdownlint MD051 and MD053; lychee, remote; [md-kb-guard](https://github.com/Elaistra/md-kb-guard), 2026-12-25: offline links and anchors, a dead-link baseline | one graph for every gate |
| `references`, `symbols`, `fields`, `operations` | StrictDoc and OpenFastTrace markers; spec-drift; Specmatic, oasdiff against a contract | spec to code over a resolved graph |
| `reachable` | none found | |
| `index`, `shape`, `structure` | OpenSpec `validate --strict`; planlint's OpenSpec rules | any format through a profile |
| `duplicates`, `outcomes`, `states`, `enums`, `copy` | Spec Kit analyze and Kiro, by a model; VeriSpec, by a model | deterministic |
| `terms`, `meaning`, `markers` | Vale vocabularies and rules | over typed nodes, not prose alone |
| `supersession`, `cycles` | Doorstop and StrictDoc cycles | |
| `size`, `lines`, `agents`, `hidden` | agnix load limits; AsItIs agent tools budget and hidden content | agnix is called, not rebuilt ([0022](../decisions/0022-an-external-linter-is-a-program-behind-a-port.md)) |
| `commands` | planlint G004 and G011 | |
| `removed` | oasdiff and buf breaking, per contract | across the requirement and its layers |
| `leaks`, `rules`, `navigability` | jQAssistant and ArchUnit constraints, for code | |
| frozen findings | ArchUnit `FreezingArchRule`; md-kb-guard baseline | a stale entry is a finding |
| `search`, `open`, `neighbours`, `route`, `hodos mcp` | Context7, DeepWiki, GitMCP, Mintlify, ReadMe: pages or chunks over MCP | requirement nodes, typed hops, a token cap |
| `hodos export llms-txt` | the llms.txt convention; [llms-txt-lint](https://github.com/mghdotco/llms-txt-lint), 2026-12-25, lints one | |
| `nav` | Tessl: a task with and without a skill | arms paired over seeds |
| `advise` | agnix and textlint fixes; Tessl review | edits nothing |
| `proof` | speccov, StrictDoc and OpenFastTrace coverage by tagged tests | mutation: a tag alone proves nothing |

Upstream, OpenSpec would let each workflow define what can be referenced and ship scenario coverage as the default
workflow's commands (issues 900 and 2458, read 2026-12-25); [0024](../decisions/0024-test-tags-still-wait-for-openspec.md)
watches it. [belaypin](https://github.com/OleksiyAntonov/belaypin), 2026-12-24, generates a traceability matrix and checks
version and changelog: low fit, a generated matrix is a second copy.

## What hodos has that the peers read here lack

No page read on the check date shows these; each absence is unverified beyond those pages.

- One typed graph for any format through a profile that is data: planlint knows three dialects, SpecGov four.
- A model's walk scored on cases, arms paired, and a lint kept or dropped by its ablation: Tessl compares a task with and
  without a skill, the nearest peer.
- Deterministic cross-layer checks: one outcome per situation, states, value sets across spec, schema, API and copy;
  Kiro and Spec Kit leave these to a model.
- Reachability from roots through entry files, site routes and paths in code.
- A byte-identical index with lexical search, typed hops and a token cap on every answer.
- Advice that names its evidence or says unmeasured.
- A stale baseline entry is a finding; ArchUnit and jQAssistant shrink the store without one.

Shared with one peer: agents-md also bans line citations and checks that an index lists every skill.

## What hodos takes

- Taken, in the [`change`](../../openspec/specs/change/spec.md) and [`consistency`](../../openspec/specs/consistency/spec.md)
  specs ([0025](../decisions/0025-a-change-is-two-graphs-compared-by-canonical-id.md)): drift, the semantic diff, impact,
  review stamps, unresolved markers, cycles, cited commands, ids named in code and SARIF; smells dropped, as their
  ablation showed no cost.
- Every other row is a candidate for the owner, ranked by fit.
- The tools called beside hodos, never rebuilt, stay Vale, lychee, cspell and the schema linters.
- Unmeasured: every fit above; no candidate has a fixture or a `nav` experiment yet.
- Unread: Polarion, ReqView, the INCOSE rule list, the fitness-function book; only a search summary was seen for each.
