# A concern view of one spec: business rules apart from UI, data and implementation

Research checked 2026-12-26. Status of a row: "page" = confirmed on the primary page or the paper's own text; "abstract" = confirmed
on the paper's abstract page; "snippet" = seen only in search excerpts; "unverified" = not confirmed on a primary page.
A number without "page" or "abstract" was not read at its source.

The question: an OpenSpec tree may hold business rules, the user interface, the data model and the implementation in one
capability. Is a view of the business requirements alone, with a flat index built from it, worth building? And how would hodos
tell a requirement's concern with no model?

## Verdict

**No-go on a concern view that hodos infers. The only form worth a later task is a filter over a concern the author writes, and
only after one `nav` experiment shows it helps.**

- **No deterministic signal tells the concern.** Word lists agreed with a hand label on about half of 30 requirements and kept
  under half of the business ones; the capability's name found one UI requirement of seven
  ([measurement](../measurements/index-shapes.md#2026-12-26-a-requirements-concern-by-word-lists-against-30-hand-labels-and-the-flat-index-business-only)).
  The literature says the same of keyword rules: recall near 0.77 at precision near 0.25 (section 2).
- **The concern is a property of a sentence, not of a requirement.** 13 of the 30 labelled requirements hold a second concern,
  mostly a class or a mechanism named inside a business rule. Dalpiaz et al. found both aspects in 13% to 18% of requirements,
  and human taggers agree past 0.8 on one score of 16.
- **The public corpora are not mixed at requirement grain.** About three in four labelled requirements are business, none is
  data. A correct business index would save about a quarter of the tokens and would not bring the largest corpus under its cap.
- **A filter helps retrieval only while its metadata is right, and removes the gold when it is wrong.** No study measures a
  specification index filtered by concern (section 4).
- **Peers separate concerns by file, never by a view.** OpenSpec, Spec Kit and Kiro keep behaviour in one file and the
  technical side in another; none tags or filters a requirement.
- What hodos does instead, already in its rings: advise moving a sentence that names implementation out of a business
  requirement, the move-between-layers advice of [`organization-spec`](organization-spec.md#6-the-checks-a-generated-specification-meets).

Unmeasured: the private custom-format corpus, which may be mixed where the public ones are not. It was not read for this note.

## 1. Prior art: who separates concerns, and how

| Source | What it says | Status |
|---|---|---|
| ISO/IEC/IEEE 42010:2022, clause 3, the standard's sample PDF at <https://cdn.standards.iteh.ai/samples/74393/fc7b7f103d8446a4b87a3261e31370d3/ISO-IEC-IEEE-42010-2022.pdf> | A concern is a "matter of relevance or importance to a stakeholder". A viewpoint is the conventions for a view "to frame one or more concerns"; a view is a part of the description. Aspects and concerns are many-to-many. A correspondence is a named relation between elements | page; clause 5 unverified |
| arc42, <https://docs.arc42.org/section-1/>, <https://docs.arc42.org/section-8/> | Views are sections 5 to 7, crosscutting concepts section 8. Requirements stay outside: section 1 is an overview that refers to the requirements documents | page |
| Evans, DDD Reference 2015, <https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf> | Layered architecture: isolate the domain model and business logic "from the user interface, application, and infrastructure code". A separation of code, not of requirement text | page |
| Cockburn, <https://alistair.cockburn.us/hexagonal-architecture/> | An application is developed and tested "in isolation from its eventual run-time devices and databases" | page |
| EARS, <https://alistairmavin.com/ears/> | Six sentence patterns by trigger and state. Nothing on a requirement's type or concern, no measured effect on the page | page; the RE 2009 paper unverified |
| OpenSpec, <https://github.com/Fission-AI/OpenSpec/blob/main/docs/concepts.md> | "A spec is a behavior contract, not an implementation plan"; library choices and class names go to `design.md` or `tasks.md`. No tag, type or filter on a requirement; seven issue searches found no request for one | page |
| GitHub Spec Kit, <https://github.com/github/spec-kit>, its spec and plan templates | The spec says what and why, its entities "without implementation", success criteria technology-agnostic. The plan writes `data-model.md`, `contracts/`, `research.md`. No concern tag or filter | page |
| Kiro, <https://kiro.dev/docs/specs/> | Three files: `requirements.md` with user stories and EARS criteria, `design.md` with architecture and implementation considerations, `tasks.md` | page |
| BMAD, <https://docs.bmad-method.org/start/how-bmad-works/> | One document a role: brief, PRD, UX design, architecture, stories | page; PRD sections unverified |
| Sphinx-Needs, <https://sphinx-needs.readthedocs.io/en/latest/filter.html> | Each need carries written `tags`, `type`, `status`; lists and tables filter on them | page |
| Cucumber, <https://cucumber.io/docs/cucumber/api/> | Tags written above a feature, rule or scenario, inherited downwards; a boolean tag expression selects the subset, such as `@gui or @database` | page |
| StrictDoc, <https://strictdoc.readthedocs.io/en/stable/stable/docs/strictdoc_01_user_guide.sdoc.html> | A `TAGS` field and custom fields per requirement; search and filtering exist as an experimental feature | page; filter options unverified |
| Doorstop, <https://github.com/doorstop-dev/doorstop> | Custom key-value attributes on an item; no tag attribute and no filter seen | page |
| A tool or paper sorting requirements into business, UI, data and implementation | Not found. Nearest: NoRBERT's Function, Data, Behavior | gap |

What follows:

- 42010 names the thing asked for: a view governed by a viewpoint that frames the business concern. It also says a concern maps
  to many aspects and back, so a partition of requirements by concern is not what the standard describes.
- The spec-driven peers separate at authoring time, by file. A tree that follows OpenSpec's own rule has little UI, data or
  implementation left in `spec.md` to filter out.
- Every tool that offers a filtered view filters a tag its author wrote. None infers it.

## 2. Telling a requirement's concern

| Source | Finding | Status |
|---|---|---|
| Cleland-Huang et al., RE 2006, <https://homepages.uc.edu/~niunn/courses/RE-refs/Huang-RE06.pdf> | 15 student specifications, 684 requirements. Indicator terms, top 15: recall 0.7669, precision 0.2480. A fixed keyword list for security: recall 80%, precision 57% | page |
| Cleland-Huang et al., REJ 2007, <https://homepages.uc.edu/~niunn/courses/RE-refs/Huang-REJ07.pdf> | Catalogue keywords: security recall 70.2%, precision 31.5%; performance 43.8% and 21.4%. One label a requirement: average recall 52% against 76% with several labels | page |
| PROMISE NFR, as NoRBERT states it | 625 requirements of 15 projects, 255 functional and 370 non-functional, 11 classes. The RE 2006 paper counts 684 | page, secondary |
| Kurtanović and Maalej, RE 2017, doi 10.1109/RE.2017.82 | Supervised: functional against non-functional precision and recall up to about 92% | snippet |
| Hey et al., NoRBERT, RE 2020, corrected 2022, <https://publikationen.bibliothek.kit.edu/1000150464> | Functional against non-functional F1 up to 94%; 9 to 12 points lower on unseen projects. Functional requirements by concern: Function up to 91%, Behavior 80%, Data 62%. Two authors labelling 310 requirements: alpha 0.80, 0.81, 0.75 | page |
| Dalpiaz et al., RE 2019, <https://webspace.science.uu.nl/~dalpi001/papers/dalp-dell-ayde-cevi-19-re.pdf> | A requirement may hold both aspects: 80 of 625 in PROMISE, 264 of 1502 over eight datasets. A word-level classifier: AUC 0.89 to 0.94 on PROMISE, 0.47 to 0.78 on the others. Two taggers: one of 16 alpha scores above 0.8, six above 0.667 | page |
| Eckhardt et al., ICSE 2016, <https://arxiv.org/abs/1611.08868> | 530 non-functional requirements of 11 industrial specifications: 75% describe behaviour. Independent raters agreed too little to label apart | page |
| Alhoshan et al., <https://arxiv.org/abs/2302.04723> | Zero-shot language models: F1 0.66 for functional against non-functional | abstract |
| Alhoshan et al., <https://arxiv.org/abs/2504.16768> | Three generative models, three datasets: best weighted precision 0.77 on two classes, averages 0.42 to 0.50; 0.07 to 0.15 on the non-functional classes | page, first half |
| Zadenoori et al., <https://arxiv.org/abs/2510.21443> | Large against small models on three datasets: about 2% F1 apart, not significant | abstract |
| Banerjee et al., <https://arxiv.org/abs/2611.09162> | Requirement to code by information retrieval: precision 5.8% to 21.4% at recall 44.8% to 80.5%. Best single agent: precision 30.2% to 56.0% | page |
| Zou et al., <https://arxiv.org/abs/2509.05585> | A frontier model on iTrust: precision 0.87, recall 0.74. Not comparable with the row above | page |
| NFR to code, <https://arxiv.org/abs/2607.25325> | Tracing a non-functional requirement to code is harder: its evidence is "distributed and not clearly localized" | abstract |
| Winkler and Vogelsang, REW 2016, doi 10.1109/REW.2016.021 | A requirement against plain information by a network on one specification: precision 0.73, recall 0.89. By content, not by heading | abstract |
| A study of the section heading as the signal, with numbers | Not found | gap |

The signals hodos could use, each with what is expected of it:

| Signal | Deterministic | Expected | From |
|---|---|---|---|
| word lists | yes | high recall, precision 0.2 to 0.6; worse on a corpus the list was not written for | Cleland-Huang; Dalpiaz; measured: 16 of 30 |
| the capability's name or a heading | yes | says "business" nearly always; misses a UI requirement inside a business capability | measured: 1 UI of 7 found |
| code anchors: a requirement realised only by UI or SQL nodes | yes | unmeasured. Needs anchors, which one corpus of five has, and code in layers. Inferred links are precision 0.06 to 0.56 | measured; Banerjee |
| a written map: a `concern` on the requirement or the capability | yes | as right as its author; agreement between two authors 0.75 to 0.81 at best | NoRBERT; Sphinx-Needs, Cucumber |
| a model, as advice under [0010](../decisions/0010-a-model-check-advises-until-its-precision-is-measured.md) | no | F1 0.66 zero-shot on two classes; four classes unmeasured | Alhoshan |

What follows:

- Only the written map is exact, and it is not hodos's to invent: static id and tag syntax is OpenSpec's
  ([0005](../decisions/0005-static-id-checks-go-upstream-first.md)), and OpenSpec has none. A profile field can carry it for a
  custom format today.
- People do not agree on the label either, and a requirement often holds two. A single-concern partition loses a quarter of
  recall in the one study that compared it (REJ 2007).
- In hodos's own tree nine requirements of ten name a code symbol, as its rules demand. There the anchor marks every
  requirement as implementation, so the anchor shows where a rule is built, not what it is about.

## 3. Measured on five corpora

The numbers, the rule, the labels and the stand that recounts them:
[measurement](../measurements/index-shapes.md#2026-12-26-a-requirements-concern-by-word-lists-against-30-hand-labels-and-the-flat-index-business-only).

- The word rule marks under a third of 1613 requirements business; a reader marks about three in four of the sample.
- The rule is right whenever it says business and wrong on most of what it calls data or implementation: a `table` printed by
  a command, a `field` of a report, a class named as an anchor.
- A business index by the rule is small and drops over half of the business requirements. An exact one is about three
  quarters of the whole.
- Limits: 30 labels, one labeller who had seen the rule's output, no second rater; four of five corpora are command-line
  tools; no corpus has a database layer.

## 4. Does a concern-filtered index help an agent

| Source | Finding | Status |
|---|---|---|
| Multi-Meta-RAG, <https://arxiv.org/abs/2406.13213> | A metadata filter drawn from the question: Hits@4 0.663 to 0.792. The filter is specific to one domain and question format | page |
| AMAQA, <https://arxiv.org/abs/2505.13557> | A question turned into a metadata filter: accuracy 0.50 to 0.86. A value spelt differently excludes the document | page |
| LayerRAG-Bench, <https://arxiv.org/abs/2607.27353> | An explicit domain filter: top-1 recall 0.954 with clean metadata, 0.000 with corrupted. One author | page |
| Probe, Don't Prompt, <https://arxiv.org/abs/2607.03929> | Extracting the filter: a substring match 88.0%, a model 80.9% | abstract |
| Agent Retrieval Bench, arXiv 2607.24882 | Filtering candidates by kind: tests-only improves one task and drops another to zero, its gold files removed. No numbers in the text read | page, a mirror |
| RAG-MCP, <https://arxiv.org/abs/2505.03275> | Tools retrieved before the model sees them: selection accuracy 43.13% against 13.62%, prompt tokens cut by over half | abstract |
| Anthropic, advanced tool use, <https://www.anthropic.com/engineering/advanced-tool-use> | A tool search in place of every definition: 49% to 74% and 79.5% to 88.1% on internal tests | page, vendor |
| Anthropic, context engineering, <https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents> | "the smallest set of high-signal tokens"; no measurement | page, vendor |
| Liu et al., Lost in the Middle, <https://arxiv.org/abs/2307.03172> | 20 documents: the answer first 75.8%, in the middle 53.8% | page |
| Cuconasu et al., <https://arxiv.org/abs/2401.14887> | Near-miss documents hurt; random ones raise accuracy by up to 35% | abstract |
| Chroma context rot, Evaluating AGENTS.md | In [`retrieval`](retrieval.md#evidence): one distractor already hurts; context files do not raise success and cost over 20% more | as there |
| A specification index filtered by concern, measured on agents or people | Not found | gap |

What follows:

- A scope the reader chooses and the metadata gets right helps. The gain comes from large cuts: a tool list cut by 85%, a
  corpus cut to one domain. A quarter off a flat index is not that cut.
- A wrong label is worse than no filter: the gold line is gone and no hop brings it back. With a second concern in 13 of 30
  requirements, a one-concern filter is wrong often.
- hodos's own arms point the same way: the old, shorter flat index read fewer tokens at equal recall and f1
  ([nav measurement](../measurements/nav.md#2026-12-26-the-nav-arms-rerun-on-claude-haiku-m1)), so a few hundred tokens off an index
  under its cap buys no quality.

## The experiment that settles it

Not run. One `nav` bench, no code beyond an index built from a list of ids.

- **Corpora**: hodos and nita-webapp, the most mixed of the public five. Every requirement labelled by two people with the
  label set of this note, their agreement reported, conflicts resolved: 357 labels.
- **Cases**: the 20 of each corpus under `stand/cases/`, split by whether all gold is labelled business.
- **Arms**: `flat`; `flat` over the labelled business requirements; `flat` over the word rule's business requirements, to
  price a wrong filter.
- **Size**: 40 cases, three arms, three seeds, 360 runs on the model of the last bench; about 1.50 USD by its price (estimate).
- **Scores**: recall, f1, tokens read and hops, paired by seed, error over cases, each split apart.
- **Go**: on business-gold cases the labelled arm gains f1 past 2 SE, or saves tokens past 2 SE with recall within error.
  The recall lost on the other cases is the price printed beside it.

## What reopens it

- The experiment above passes its go line.
- OpenSpec adds a tag or a type to a requirement: then the filter reads upstream's syntax.
- A corpus is measured mixed at requirement grain: under half business by two labellers. The private custom-format corpus is
  the first to check, on its own machine.

If reopened, the build is small and written-map only: a `concern` field a profile reads into the node (`adapter`), a filter
on the flat index and the five verbs (`core`, `cli`), a gate for an unknown concern (`check`). No inference in any ring.
