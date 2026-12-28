# Measurements: gates over the corpora

[← measurements](../measurements.md)

Sections newest first, under the rules of [measurements](../measurements.md); a new section goes on top.

## 2026-12-28 the split-subjects advice over hodos's and jagt's specs, and its precision

- Its stand: [`stand/measurements/2026-12-28-split-subjects/`](../../stand/measurements/2026-12-28-split-subjects/).

- Command: `hodos advise --no-cache --format json .` with the recommender of the commit before its deletion (`6a00205e`)
  and one line registering it in `Recommenders.all`, over hodos's specs at `628ab160` and a copy of jagt's `openspec`
  folder at `f9f4f3930`. The advice is deterministic (regexes on the text before each `SHALL`); no model call.

| tree | requirements | split-subjects advices |
|------|--------------|------------------------|
| hodos `openspec/specs` | 338 | 261 (77 %) |
| jagt `openspec/specs` | 799 | 422 (53 %) |

- Precision: 30 of hodos's 261, drawn with `random.seed(28)` over the advices sorted by id, labelled by one reader (Claude,
  from the requirement's own text, unreviewed). True: the `SHALL` sentences name two different actors a reader would
  split; false: one actor with several objects. 6 true, 24 false: precision 20 % (an estimate; with 30 labels the 95 %
  interval is about 8 % to 39 %). The true ones set a gate against the run that prints its notices, a command against
  the others that refuse its format, an arm against the index and MCP that serve another line. The false ones are one
  command or reader whose clauses name its inputs, outputs and errors: the recommender takes each noun before `SHALL`
  for a subject.
- Read: fired only where the subjects are different actors, it would flag few requirements; as built it flags most
  requirements, so the advice is noise there. The borderline labels are 6 and 28 (true), 14 and 24 (false):
  moving 14 and 24 to true gives 8 of 30 (27 %), the verdict holds.
- Led to: the owner's question whether the advice fires only for different actors; the advice stays deleted until then.

## 2026-12-27 the split-subjects advice over the `loop` spec

- Command: `hodos advise` with the `split-subjects` recommender over the `loop` spec (37 requirements). One judge, on the
  subject list alone, not on the whole requirement.
- Result: 30 of 37 requirements flagged; about 26 of the 30 name two or more real subjects (estimate); the misses are
  fragments such as `130`, `zsh's` and `otherwise it`. An earlier, noisier build gave 265 hits over the whole hodos tree,
  scenario lines included; the final build was not run over the whole tree (load average about 70).
- The second corpus (jagt's OpenSpec tree, commit unrecorded for this run; pins in [`stand/corpora.yml`](../../stand/corpora.yml)) was started and gave no result: unmeasured.
- Led to: the advice was deleted unmeasured (change `hodos-97-split-subjects-removed`); its density (30 of 37) is the
  finding. INCOSE R18 is its source ([peer-features](../research/peer-features.md), row of the singular requirement: unverified).

## 2026-12-26 EARS pattern lint over five corpora

- Its stand: [`stand/measurements/2026-12-26-ears-pattern-lint/`](../../stand/measurements/2026-12-26-ears-pattern-lint/).

- Command: `hodos check patterns --no-cache --format=json <tree>` per corpus, run in parallel, each capped at 900 s. Commit
  `b313047` (hodos, a clean worktree) and the corpora at the commits of `stand/corpora.yml`: jagt, OpenSpec, nita-webapp,
  undatum, each at its repository root. Apple-silicon laptop. No model, no seed: the gate is deterministic, and it
  reported 2 findings, so all 2 were judged, not 30 by seed 7.
- Requirements a corpus (hodos counted by `### Requirement` headings, the others by the REQUIREMENT ids of `stand/corpora`;
  a requirement with no line after its heading is skipped by the gate, so the matched count is approximate):

| corpus | requirements | findings | matched | wall time |
|---|---|---|---|---|
| hodos | 200 | 1 | 199 | 113 s |
| OpenSpec | 354 | 0 | 354 | 690 s |
| nita-webapp | 153 | 1 | 152 | 38 s |
| undatum | 260 | 0 | 260 | 163 s |
| jagt | 642 | timed out | not counted | over 900 s, twice (once in parallel, once alone) |

- Matched share over the four finished corpora: 965 of 967, 99.8 %. Findings judged right: 0 of 2. Both put the context
  sentence first and the SHALL sentence second, and the gate reads only the first sentence; a SHALL sentence following
  context is valid. Reason class: context sentence before the SHALL sentence.
- The matched share is high because the ubiquitous pattern accepts any sentence holding `shall`, `must`, `should` or
  `may`; the lint is near-vacuous, and the 2 findings are false positives.
- Led to: recommendation to the owner, not applied: loosen, do not remove: test the first sentence carrying a modal verb,
  not the first sentence, which turns 0 of 2 right into 0 findings. Precision on 2 findings is 0 of 2, far under the 26 of
  30 bar, but 2 findings cannot settle a removal. jagt's run time is a phase 4 item.

## 2026-12-25 drift precision with code compared as the language prints it

- The pair of [drift precision over one change](#2026-12-25-drift-precision-over-one-change), labelled the same:
  `hodos check drift . --since 13bc70f` in a checkout of `e968b02`, by the build of this section's commit, an Apple M4.
- 17 distinct findings, 1 true (the same run key one): precision 0.06, unchanged. The fingerprint left out comments,
  formatting and member order, which dropped one finding.
- Of the 16 false: 14 name a type changed for another requirement, 2 a static set turned into an instance field. The
  specs of that pair name types only, so every anchor fell back to its whole type; no member anchor was measured.
- Seconds: 410 for the first run, 146 for the second, with other builds sharing the machine (12 and 26 % CPU); not
  comparable with the earlier 14.5.
- Led to: drift stays advisory and `drift.gating` unset. The next candidate is hodos's own specs naming the member a
  requirement covers (`Type#member`), measured again over a change after it.

## 2026-12-25 drift precision over one change

- `hodos check drift . --since HEAD` over hodos at `13bc70f` plus the working tree of the commit adding this section,
  an Apple M4; every finding labelled by hand: does the requirement's text need the change its code took?
- 18 distinct findings, 1 true (the run key gained the earlier commit, its requirement silent): precision 0.06. The
  other 17 name a whole type changed for another requirement or a refactoring that keeps behaviour.
- Seconds: 14.5 with the cache, over 180 with `--no-cache`; `hodos diff HEAD~1` 2.7.
- Cut from the plan's 30 commit pairs over four corpora to this one pair: the precision is already far under decision
  0010's floor of 0.9, so more pairs would not change the decision.
- The `vague-word` ablation did not run here: model runs move to Claude Haiku; `smells` stays unmeasured.
- Led to: drift stays advisory and `drift.gating` unset; a sharper fingerprint (the members a requirement names, not
  the whole type) is the next candidate.

## 2026-12-25 the hidden and agents gates over five OpenSpec corpora

- `hodos check hidden --no-cache <corpus>` and `hodos check agents --no-cache <corpus>` with agnix 0.66.2 on the PATH,
  built from the commit closing HODOS-86's stream 3; the public corpora at the commits of
  [`stand/corpora.yml`](../../stand/corpora.yml), jagt's working tree of that day, each its own git repository.

| corpus | `hidden` invisible | `hidden` comment | `agents` gating | `agents` advisory |
|--------|--------------------|------------------|-----------------|-------------------|
| hodos | 0 | 0 | 0 | 0 |
| jagt | 0 | 0 | 1 | 8 |
| OpenSpec | 0 | 2 | 4 | 8 |
| nita-webapp | 0 | 0 | 0 | 0 |
| undatum | 0 | 0 | 0 | 1 |

- The comment lint, judged by Claude: 2 findings, 0 right; both are maintainer notes of several lines that name `you` and
  `agent`. The cue was removed; the same comment then matched `run command`, kept as the one guard of the
  command-execution class, so the lint stays advisory with a sample too thin to set a precision.
- agnix took 3.3 s over jagt's tree, the largest; hodos's own tree reads clean once `.agnix.toml` leaves out the stand
  and the fixtures, which plant the defects agnix reports.
- Led to: the address cue dropped from `Hidden.defaults()`
  ([agent files](../research/agent-files.md#what-hodos-takes)); hodos's `hodos.yml` pins agnix and sets `hidden` gating.

## 2026-12-24 check and advise over a private custom-format corpus, without a model

- `hodos check` and `hodos advise` over a private custom-format corpus, read by a profile and a baseline kept in a
  git-ignored `local/`; no model called. Totals after this commit's repairs, the count before them in brackets.
- Findings per gate: supersession 1153 (1744), size 1111, references 858, structure 431, symbols 0 (38); every
  other gate 0 or not run for want of its kind.
- Judged sample, 26 findings drawn by seed 7 across the five gates: 21 right (81 %); after the repairs 22 of the 24
  left (92 %). The 2 still wrong cite a superseded decision in a dated record of the answer it gave then.
- Recommendations per kind: qualify-reference 347 (61 of them on an ambiguous mention), split-node 219, typed-field
  51 (509), acceptance-link 3. Judged sample of 14: 11 right; the 3 wrong were typed-field on prose, and a new
  sample of 4 after the repair was right.
- Led to: a governs edge to no glob is no symbols finding; a line citing a decision and its successor is no
  supersession finding; typed-field needs a third ids. No rule needed a fourth hook.

- `hodos profile suggest examples/profiles/custom/fixtures/shop` against
  [`examples/profiles/custom/profile.yml`](../../examples/profiles/custom/profile.yml), on the commit adding both.
- 4 of the 14 file, node and mention rules: the part header, the numbered sections, the requirement rows and the
  acceptance rows, these as requirements; the D rows were split from the R rows by prefix.
- Missed: the registry, glossary, manifest and delta files, the capability, decision and term nodes, all 3 mention
  rules, every scope and namespace.
- Led to: nothing; the draft is a start a writer edits, as `hodos profile suggest` says.

## 2026-12-24 hodos advise over hodos and jagt

- `hodos advise <tree>` from this section's commit; jagt's repository at `57d57d90e` on `release`, no `hodos.yml`.

| tree | split-node | flatten-index |
|------|------------|---------------|
| hodos, under its own `hodos.yml` | 0 | 0 |
| jagt's `openspec/` | 4 | 0 |
| jagt's whole repository | 6 | 0 |

- jagt's `split-node`: four requirements past `node-chars` divided at their own sentences, two pages past `page-lines`
  whose parts move to pages of their own; the same counts before and after a page needed two parts apart.
- `flatten-index` gives nothing without an `index` key, so jagt, read with no `hodos.yml`, has no entry page.
- Led to: nothing yet; both kinds stay unmeasured until their `nav` ablation is recorded.

## 2026-12-24 the navigability lint over hodos and jagt

- `hodos check navigability <corpus>`, built from this section's commit; jagt at the commit of
  [`sources.md`](../sources.md#corpora), read at its root, with no `hodos.yml` and once with `index: openspec/specs/README.md`.
- hodos under its own `hodos.yml`, the lint set gating: 0 findings. Two were repaired first, each a link text leading to
  two or three files: `research` in the read-first table of `AGENTS.md`, `consistency` in `sources.md`.
- Repaired before the run: fan-out counted every document a folder link or a path in code reaches, 2282 for jagt's
  `AGENTS.md`; it now counts the files and folders an index page's links name.

| jagt, configured | findings | depth | fan-out | link text |
|------------------|----------|-------|---------|-----------|
| no `hodos.yml` | 10 | 0 | 2 | 8 |
| `index` set | 9 | 0 | 1 | 8 |

- Depth is 0 both ways: the profile roots every spec, and jagt's specs index links each spec.
- Fan-out: the specs index links 61 targets and `AGENTS.md` 55, past the default of 50, which is unmeasured.
- Link text: 5 of 8 are `spec`, one text leading to up to 43 specs on one page; none is judged yet.
- Led to: the lint stays advisory by default; HODOS-49's ablation sets each class's threshold and whether it gates.

## 2026-12-24 every gate judged against its spec, usefulness beside it

- The procedure of [the rerun](#2026-12-24-the-check-measurement-rerun-after-the-repairs), every gate, the corpora at
  the commits of [`sources.md`](../sources.md#corpora), no `hodos.yml`; hodos under its own `hodos.yml`: 0 findings.
- Built from this section's commit before its last `size` repairs, which the rerun below measures.
- Repaired before the run: a full stop in a code span, a wrapped line opening `word:` and an HTML `<br>`. A link to a
  folder with no `README.md` and a page linked by the site's own URL (key `site-urls`) now reach their pages.

| corpus | findings | size | other gates |
|--------|----------|------|-------------|
| jagt | 104 | 99 | links 5 |
| OpenSpec | 331 | 299 | references 16, lines 12, reachable 3, duplicates 1 |
| nita-webapp | 35 | 29 | reachable 3, structure 2, shape 1 |
| undatum | 37 | 34 | lines 2, links 1 |

- Judged: 30 `size` findings drawn at random (seed 30), every finding of each other gate; 76 in all. Two fresh Fable
  agents labelled them apart, given the findings, the trees and the gate specs. Right means true and reported by the
  gate's spec under the default configuration; useful means the maintainers would change the text.

| gate | judged | right, both | precision | agreement | useful, labeller A / B |
|------|--------|-------------|-----------|-----------|------------------------|
| references | 16 | 16 | 1.00 | 16 of 16 | 16 / 16 |
| lines | 14 | 14 | 1.00 | 14 of 14 | 0 / 0 |
| links | 6 | 6 | 1.00 | 6 of 6 | 6 / 6 |
| reachable | 6 | 6 | 1.00 | 6 of 6 | 5 / 5 |
| structure | 2 | 2 | 1.00 | 2 of 2 | 2 / 2 |
| shape | 1 | 1 | 1.00 | 1 of 1 | 1 / 1 |
| duplicates | 1 | 1 | 1.00 | 1 of 1 | 1 / 0 |
| size | 30 | 29 | 0.97 | 30 of 30 | 9 / 12 |

- Every gate is at 0.9 or over against its spec. The wrong `size` finding was a misread: a full stop before a closing
  bracket kept the sentence open. Its repair, in this section's commit, came after the run; the build before it gives
  the table.
- `size`'s usefulness is 0.30 to 0.40: jagt 8 of 8, OpenSpec 1 to 3 of 19. The rest are working notes, generated skills
  and sentences of 41 to 43 words, true by the spec; their remedy is a tree's `exempt` and budgets, which `advise`
  (HODOS-83) is to suggest. `lines` is 0 useful: test inputs quoting line numbers, which a tree exempts.
- `reachable` on OpenSpec: with `site-urls` naming its GitHub blob URL, `install.md` is no longer reported.
- `size` rerun after its last repairs (a full stop before a closing bracket, `e.g.`, `i.e.`, `etc.`, `cf.` and `vs.`, a
  paragraph opening with a date): jagt 99, OpenSpec 296, nita-webapp 29, undatum 34. On OpenSpec 13 findings went and
  10 came, each the same text cut at its true sentence ends; the new ones are unlabelled.
- A finding at a line nine lines before its sentence was not reproduced: every sentence finding on the four corpora,
  hodos and jagt's root names the line its first word stands on, checked by script. The one start found wrong was a
  wrapped `agents:` line read as a key under an opening date, now repaired.
- Led to: HODOS-82 closes; usefulness drives HODOS-83's `advise`.

## 2026-12-24 structure and reachable after their repairs, labelled twice

- The procedure of [the rerun](#2026-12-24-the-check-measurement-rerun-after-the-repairs), `structure` and `reachable`
  only, built from this section's commit on the same corpus commits ([`stand/corpora.yml`](../../stand/corpora.yml)); hodos under its own `hodos.yml`: 0 findings.
- Repaired: a column header in another case, prose sections and proposal tables OpenSpec ignores, entry files found by
  name, a symbolic link read twice, site routes, paths and folders written as code, files a program opens
  ([evidence](../research/reachability.md)).

| corpus | structure before | structure after | reachable before | reachable after |
|--------|------------------|-----------------|------------------|-----------------|
| jagt | 5 | 0 | 8 | 0 |
| OpenSpec | 5 | 0 | 250 | 3 |
| nita-webapp | 2 | 2 | 6 | 3 |
| undatum | 1 | 0 | 123 | 0 |

- Labelled: every finding of both gates on the build before the last repair (a folder written as code), 28, fewer than
  30 per gate. Two fresh Fable agents labelled them apart, each given the findings, the trees and the gate specs.
  They agreed on 12 of 28 (Cohen's kappa 0.14). 16 were unlinked pages of a notes folder: right for one as worth
  exempting, configuration for the other. The last repair removed those 16 and 4 both called wrong; on the 8 left they
  agree on every label.

| gate | corpus | findings | right, both labellers | precision |
|------|--------|----------|-----------------------|-----------|
| structure | nita-webapp | 2 | 2 | 1.00 |
| reachable | OpenSpec | 3 | 2 | 0.67 |
| reachable | nita-webapp | 3 | 3 | 1.00 |

- jagt and undatum give no finding of either gate; OpenSpec none of `structure`.
- Under 0.9: `reachable` on OpenSpec, 3 findings: the wrong one is a page linked only by the repository's own absolute
  URL, which hodos cannot tell from another site's without knowing that URL.
- Led to: whether a link to a folder without `README.md` reaches what it holds, as a folder written as code now does,
  open in HODOS-82's notes; a Docusaurus sidebar reader stays unmeasured.

## 2026-12-24 links, size and duplicates judged by two labellers

- The procedure of [the rerun](#2026-12-24-the-check-measurement-rerun-after-the-repairs) for `links`, `size` and
  `duplicates` alone, `hodos check <gate> <corpus> --format json`, built from this section's commit, the corpora at the
  commits of [`sources.md`](../sources.md#corpora), no `hodos.yml`.

| corpus | links | size | duplicates |
|--------|-------|------|------------|
| jagt | 5 | 100 | 0 |
| OpenSpec | 0 | 295 | 1 |
| nita-webapp | 0 | 29 | 0 |
| undatum | 1 | 34 | 0 |

- Judged: 30 `size` findings drawn from the four corpora pooled, sorted by corpus, path, line and message (seed 30), and
  every finding of `links` and `duplicates`; 37 in all. Two fresh Claude agents labelled them apart, given the findings,
  the trees and the gate specs only. Right means true and a finding the tree's maintainers would act on by changing the
  text.

| gate | right | wrong | precision | agreement | wrong: hodos misreads / default configuration / normal for the format |
|------|-------|-------|-----------|-----------|------------------------------------------------------------------------|
| links | 6 | 0 | 1.00 | 6 of 6 | 0 / 0 / 0 |
| duplicates | 1 | 0 | 1.00 | 1 of 1 | 0 / 0 / 0 |
| size | 13 | 17 | 0.43 | 30 of 30 | 0 / 13 to 17 / 0 to 4 |

- `size` per corpus, right of judged: jagt 8 of 8, nita-webapp 2 of 2, undatum 0 of 2, OpenSpec 3 of 18.
- Every wrong `size` finding is true by the spec, in text both labellers said the tree would exempt: an initiative's
  working notes and roadmap log, skill files a script writes with no `linguist-generated` mark, one-off research
  reports. No default can tell them apart from live pages; a tree's `exempt` can. The two labellers split them
  differently between configuration and format; the verdicts agree on every finding.
- Before the last repair two other labellers judged an earlier sample of the same gates, agreeing on all 37: the same
  precision for `links` and `duplicates`, `size` 14 of 30. Three were misreads, repaired before this run: separator
  marks counted as words, and fields joined by a middle dot read as one sentence.
- Led to: the repairs of HODOS-82's Stream 10d; `size` stays under 0.9 on OpenSpec and undatum, its causes configuration,
  said in HODOS-82's notes.

## 2026-12-24 the check measurement rerun after the repairs

- The procedure of [the first measurement](#2026-12-24-the-first-check-measurement-every-gate-over-five-openspec-corpora),
  built from this section's commit; jagt re-pinned to the newest commit of its `release` branch, the table in
  [`sources.md`](../sources.md#corpora). Before the repairs that pin gave 4446 findings.
- hodos under its own `hodos.yml`: 0 findings. The four outside corpora under the default configuration, no `hodos.yml`:

| corpus | findings | in archived changes | on an explicit anchor |
|--------|----------|---------------------|-----------------------|
| jagt | 124 | 0.00 | 0.04 |
| OpenSpec | 758 | 0.00 | 0.02 |
| nita-webapp | 48 | 0.00 | 0.06 |
| undatum | 229 | 0.00 | 0.00 |

- `symbols` gave one notice per corpus in place of findings: none has a source root at `src/main/java`.
- Judged: 30 findings per gate drawn at random (seed 30), every finding of a gate with fewer; 115 in all, labelled by a
  fresh Claude agent given the findings, the trees and the gate specs, not the repairs. Its agreement with a second
  labeller is unmeasured.

| gate | right | wrong | precision | wrong: hodos misreads / default configuration / normal for the format |
|------|-------|-------|-----------|------------------------------------------------------------------------|
| lines | 14 | 0 | 1.00 | 0 / 0 / 0 |
| references | 16 | 0 | 1.00 | 0 / 0 / 0 |
| shape | 1 | 0 | 1.00 | 0 / 0 / 0 |
| size | 22 | 8 | 0.73 | 0 / 6 / 2 |
| links | 6 | 3 | 0.67 | 0 / 3 / 0 |
| duplicates | 1 | 1 | 0.50 | 0 / 0 / 1 |
| reachable | 7 | 23 | 0.23 | 0 / 22 / 1 |
| structure | 2 | 11 | 0.15 | 5 / 0 / 6 |

- The eight misreadings of the first measurement are gone. One is left: a `glossary.md` whose table has lower-case
  `term | definition` headers and no Aliases column is reported field by field.
- Most wrong findings are now configuration: folder-addressed work trees the default roots miss, templates and released
  changelogs a tree would exempt.
- Baselines: `hodos check <corpus> --freeze` per outside corpus, in `docs/measurements/2026-12-24-check/`; jagt's is
  held back, its messages quoting a ticket key.
- Led to: the glossary misreading, structure's format-normal findings and a second labeller, open in HODOS-82's notes.

## 2026-12-24 the first check measurement: every gate over five OpenSpec corpora

- `hodos check <corpus> --format json`, every gate, built from this section's commit; the corpora and their commits are the
  table in [`sources.md`](../sources.md#corpora), each read at the repository root.
- hodos under its own `hodos.yml`: 0 findings. The four outside corpora under the default configuration, no `hodos.yml`:

| corpus | findings | in archived changes | on an explicit anchor |
|--------|----------|---------------------|-----------------------|
| jagt | 5320 | 0.84 | 0.45 |
| OpenSpec | 2258 | 0.43 | 0.21 |
| nita-webapp | 751 | 0.58 | 0.32 |
| undatum | 1479 | 0.34 | 0.29 |

- Archived changes are `openspec/changes/archive/`, the paths hodos's own `hodos.yml` exempts. An explicit anchor is a link, a
  mention or a backticked symbol: the findings of `links`, `references` and `symbols`.
- `index`, `terms`, `supersession` and `leaks` gave no finding: no index page, glossary, decision or terms file is configured.
- Judged: 30 findings per gate drawn at random (seed 30) from the four outside corpora, both of `duplicates`; 242 in all,
  judged by Claude against the files, not by the owner. Right means true and worth fixing or exempting in that tree.

| gate | right | wrong | precision | wrong: hodos misreads / default configuration / normal for the format |
|------|-------|-------|-----------|------------------------------------------------------------------------|
| duplicates | 1 | 1 | 0.50 | 0 / 0 / 1 |
| size | 5 | 25 | 0.17 | 3 / 13 / 9 |
| structure | 1 | 29 | 0.03 | 14 / 12 / 3 |
| symbols | 1 | 29 | 0.03 | 6 / 23 / 0 |
| lines | 0 | 30 | 0.00 | 1 / 29 / 0 |
| links | 0 | 30 | 0.00 | 20 / 10 / 0 |
| reachable | 0 | 30 | 0.00 | 1 / 29 / 0 |
| references | 0 | 30 | 0.00 | 28 / 2 / 0 |
| shape | 0 | 30 | 0.00 | 30 / 0 / 0 |

- Every gate is under 0.9. The misreadings, each a repair of HODOS-82 with its regression test:
  - a THEN on the WHEN's bullet is not read;
  - an ADDED delta heading is taken for a reference;
  - a MODIFIED heading is not resolved against its live spec by title;
  - a site-root link (`/x`) is read from the repository root;
  - no rule claims the spec's H1 title;
  - symbols are looked up with no source root present;
  - `Key: value` lines are merged into one sentence;
  - a test input's `line 2` is read as a citation.
- The default configuration: archived changes not exempt, roots naming `README.md` alone where OpenSpec finds specs by folder,
  code sources other than `src/main/java`.
- Led to: the repairs and the defaults above, listed in HODOS-82's notes; baselines are frozen after them.
