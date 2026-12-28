# An index's token cost: the smallest shape at equal recall

Research checked 2026-12-26. Status of a row: "page" = confirmed on the primary page or the paper's own text; "abstract" = confirmed
on the paper's abstract page; "snippet" = seen only in search excerpts; "unverified" = not confirmed on a primary page.
A number without "page" or "abstract" was not read at its source.

The question: every agent reads the index first, so its tokens are paid on every question. Which index shapes are deterministic
and smallest at equal recall? Where does text a model wrote once pay? Does the answer depend on the model or on the question?

## Verdict

**No shape passed the go rule on Claude Haiku: `flat` stays the default, and every shape stays a `nav` arm**
([decision](../decisions/0029-the-flat-index-stays-the-default-every-shape-a-nav-arm.md)). Stage C waits for its concern labels,
stage E for a local model server that is not shared, and stage D was not needed: it confirms only a shape that passed.

- **Only the ids shrink the listing.** Across the five corpora `ids` is 56 to 69 % smaller than `flat`; `grouped` and `terms`
  are within 15 %, and the old index's line is level on hodos and larger on the four others
  ([stage 0](../measurements/index-shapes.md#2026-12-26-the-size-of-each-index-shape-and-the-share-of-gold-in-the-top-k-lines)).
- **The open pair of the last bench was the tree, not the line.** On one tree the old line reads 13 tokens fewer than `flat`
  (SE 54), at recall +0.04 (SE 0.02)
  ([stage A](../measurements/index-shapes.md#2026-12-26-the-index-shapes-on-claude-haiku-stage-a-of-the-index-cost-note)).
- **Cutting the listing cuts the bill by under half as much.** The index is about 8 k of a run's 13 k billed tokens: `flat+ids`
  reads 4738 fewer and bills 2274 fewer (SE 2185), at recall -0.14 (SE 0.06) (stage A).
- **Only a ranking cuts the bill past its error, and it loses recall.** `flat+shortlist` bills 6017 fewer (SE 1361) at recall
  -0.18 (SE 0.06) (stage A). With kept generated queries in its postings it bills 6683 fewer (SE 1669) at recall -0.10 (SE 0.04),
  below the -0.05 margin
  ([stage B](../measurements/index-shapes.md#2026-12-26-generated-lines-and-generated-queries-on-claude-haiku-stage-b-of-the-index-cost-note)).
  At k 20 BM25 holds all gold for 6 of hodos's 18 cases (stage 0): the ranking over the task's words is the limit.
- **A generated line in the listing gains nothing.** `flat+generated` holds recall (-0.01, SE 0.05) and bills 1990 more
  (SE 2436) (stage B), so the default index stays extractive.
- **An index the model must ask for is read less.** `flat+two-level` loses 0.35 recall (SE 0.09) for 1.75 more hops (stage A),
  as the `tools` arm lost over half
  ([MCP measurement](../measurements/nav.md#2026-12-25-the-mcp-surfaces-experiments-1-4-and-6-on-claude-haiku)); Vercel saw the same of a
  skill (section 1).
- **The loss sits in questions needing several requirements.** That class carries the loss of every cut shape; why is
  unmeasured (stages A and B).
- **Unverified**: whether the same holds on a model with another tokenizer, and on the four other corpora; both are stages
  this verdict did not run.

## 1. What an always-loaded index costs

| Source | Finding | Status |
|---|---|---|
| Anthropic, prompt caching, <https://platform.claude.com/docs/en/build-with-claude/prompt-caching> | A cache read is billed at 0.1 of base input, a five-minute write at 1.25, a one-hour write at 2. A hit needs "100 percent identical prompt segments". Minimum length: 512 tokens on Haiku 5.5, 4096 on Haiku 4.5; a shorter prompt is not cached and gives no error | page, its first 100 000 characters; vendor |
| Anthropic, token counting, <https://platform.claude.com/docs/en/build-with-claude/token-counting> | Models from Opus 4.7 on share a newer tokenizer: the same text gives about 30 percent more tokens, "the exact increase depends on the content". Counts are per model and an estimate | page, vendor |
| Anthropic, Agent Skills overview, <https://platform.claude.com/docs/en/agents-and-tools/agent-skills/overview> | Level 1, always loaded: a name of at most 64 characters and a description of at most 1024, about 100 tokens a skill. The body loads when triggered | page, vendor |
| Vercel eval, 2026-01-27, in [`retrieval`](retrieval.md#evidence) | The docs index went from about 40 KB to 8 KB as pipe-delimited lines of a folder and its file names. The 100% pass rate is reported for the compressed index alone, with no figure for the long one. The skill was never invoked in 56% of cases | page, vendor |
| Anthropic, code execution with MCP, 2025-11-04, <https://www.anthropic.com/engineering/code-execution-with-mcp> | Tool definitions loaded on demand: 150 000 tokens to 2 000. A search tool takes a detail level: name only, name and description, or the full definition | page, vendor; no task success given |
| Aider, repository map, <https://aider.chat/docs/repomap.html> | A map of key symbols, ranked on the file graph, cut to a budget of 1k tokens by default, resized with the chat's state. No measurement on the page | page |
| Zhang et al., <https://arxiv.org/abs/2505.00019> | Six prompt compressors on 13 datasets: compression costs more in long contexts than in short ones; on LongBench moderate compression "even enhances" the result | abstract |
| LLMLingua-2, <https://arxiv.org/abs/2403.12968> | Compression as a keep-or-drop label a token, by a trained encoder: ratios of 2x to 5x. It needs a model at build time | abstract |
| A study of what one line of a requirement index holds (id, title, sentence, keywords) against recall and tokens | Not found in two searches | gap |

What follows:

- The cost of an index is three numbers: tokens in context, tokens billed with the cache, and tokens under the reader's own
  tokenizer. hodos counts four characters a token ([`index`](../../openspec/specs/index/spec.md), unmeasured) and `nav` reports
  billed tokens at configured cache weights; the reader's own count is taken by hand, as in stage 0.
- Peers shrink a listing by dropping what repeats (Vercel's folder written once before its files) and by ranking to a budget
  (Aider). Neither reports recall before and after.
- A trained compressor is a model in the build. A rule that drops words is not, and no source measures one on identifiers.

## 2. A hierarchy or a search in place of the listing

| Source | Finding | Status |
|---|---|---|
| arXiv 2607.17598, <https://arxiv.org/html/2607.17598> | Beside the flat-over-hierarchy result in [`retrieval`](retrieval.md#evidence): the gain depends on the question and the harness. It is "sharpest on English open QA and absent on Chinese"; one harness ties within error on a single book. Index size and line content were not varied | page, v1 |
| Bhola et al., <https://arxiv.org/abs/2606.22417> | A structural code index inside one harness, one model, three seeds: a localization and a resolve gain "with no cost penalty per cell", cost per solve under agentic grep. How the index is built is not in the abstract | abstract |
| The same, turns 36.2 to 28.3 and tokens 11.1k to 10.1k | | snippet |
| RAG-MCP and Anthropic's tool search | In [`concern-view`](concern-view.md#4-does-a-concern-filtered-index-help-an-agent): retrieving the candidates before the model sees them cuts prompt tokens by over half and raises selection accuracy | as there |

What follows:

- The one controlled study prefers flat, and its authors left the index's size untested. A two-level shape stays one arm, to
  price it on a specification, not a book.
- Search in place of the listing has two forms. The model calls `search`: hodos measured that as `tools`. Or the harness ranks
  the listing by the task's words and gives the top lines unasked: unmeasured, and its ceiling is a number with no model in it,
  the share of gold among the top `k` lines.

## 3. Text a model wrote once

| Source | Finding | Status |
|---|---|---|
| Nogueira et al., doc2query, <https://arxiv.org/abs/1904.08375>, read at <https://ar5iv.labs.arxiv.org/html/1904.08375> | Predicted queries appended to a document before BM25: MRR@10 18.4 to 21.5 on MS MARCO dev, MAP 15.3 to 18.3 on TREC-CAR. New words alone give 18.8, copied words alone 19.7 | page |
| Caumartin et al., <https://arxiv.org/abs/2607.11046> | Bug localization over five representations: role-aware generated summaries beat file paths by up to 40% Hit@5 at a footprint 10.4 to 20.9 times under raw source, "the best cost-effectiveness trade-off" | abstract |
| The same, 1.47 to 1.82 USD a repository to generate | | snippet |
| arXiv 2607.17598, section 3.1 and appendix A.2 | The flat index that won holds descriptions a model wrote: a summary of one or two sentences and a list of key elements. The writing model is not named, its token count not given | page, v1 |
| RAPTOR, <https://arxiv.org/abs/2401.18059> | A tree of generated summaries: 20 points of absolute accuracy on QuALITY with GPT-4 | abstract |
| SkillsBench, <https://arxiv.org/abs/2602.12670> v4 | Curated skills raise the pass rate from 33.9% to 50.5% over 87 tasks; "Focused Skills with at most three modules outperform larger or exhaustive bundles" | abstract |
| The same, skills the model wrote itself give no benefit on average | | snippet, of v1 |
| Gloaguen et al., arXiv 2602.11988 v3 | Context files do not raise success and cost over 20% more, "for both LLM-generated and developer-committed context files" | abstract |
| RPG-Encoder, arXiv 2602.02084 | Without its summaries the agent fetches raw code again to judge relevance | snippet |
| A generated line against an extracted one on the same index | Not found | gap |

What follows:

- **In the postings, not in the listing.** Words a reader would ask with, added to a requirement's search fields, cost no index
  token and are the one use with a controlled gain. They pay only for a shape that ranks: the shortlist and `search`.
- **In the listing, where the extracted sentence repeats the id.** A requirement's id is its title as a slug, and its first
  normative sentence often says the title again. A generated line of when to open the requirement may say more in fewer
  tokens, or may read well and mislead: the evidence splits two against two.
- **Kept, so the build stays deterministic.** [`index`](../../openspec/specs/index/spec.md) already serves a generated summary
  only while its source's hash holds, and extraction otherwise. Its file sits in a git-ignored folder today, so "written once"
  needs a tracked home: an owner question.

## 4. The model and the question

- **Tokenizer.** Haiku 5.5 is past the tokenizer change of section 1; a local model has another. Hyphenated slugs, `#` and
  backticks may count differently under each (unmeasured). Every shape is counted under each reader's tokenizer before a run.
- **A weak reader.** hodos's one flat-index comparison on a local model lies within its error at six cases
  ([measurement](../measurements/index-shapes.md#2026-12-25-the-flat-index-fits-its-cap-by-cutting-its-longest-summaries)). No source read
  compares index shapes across model sizes; SkillsBench's abstract says only that a smaller model with skills can match a
  larger one without.
- **The question kind.** arXiv 2607.17598 finds the index's gain differs by question type. hodos's cases carry a class (control,
  distractor, single, several); every arm is reported per class, with no claim where a class holds few cases.

## 5. The shapes

Each is one `nav` arm over the same tree, cases and seeds as `flat`. A shape is built from the compiled index with no model.

| arm | a line holds | expected | from |
|---|---|---|---|
| `flat` | the id and the extracted summary, cut to fit the cap | the baseline | [`index`](../../openspec/specs/index/spec.md) |
| `flat+ids` | the id alone | the floor of a listing: recall falls where two slugs are close | Skills level 1; the tool search's "name only" |
| `flat+grouped` | the slug and the summary under one heading line a capability | the same words, the id's repeated capability and kind written once | Vercel's index |
| `flat+terms` | the id and only the summary's words the id lacks, code spans kept | shorter with every distinguishing word kept | unmeasured |
| `flat+index-4000` | today's line at half the cap | a dose point between `flat` and `flat+ids` | the fair cut |
| `flat+capability-prefix` | the line of the old index, on today's tree | separates shape from tree in the open pair | the last bench |
| `flat+shortlist` | the top 20 lines by BM25 over the task's words, with `search` and `open` | the largest cut; recall bounded by the ranking's own | RAG-MCP, tool search |
| `flat+two-level` | one line a capability; `index` takes a capability and answers its lines | fewer tokens, more hops, less recall | arXiv 2607.17598, against |
| `flat+generated` | the id and a kept generated line | pays where the extracted sentence repeats the id | section 3 |
| `flat+shortlist-expanded` | the shortlist, ranked over postings with kept generated queries | a higher ceiling at no listing token | doc2query |
| `flat+concern`, `flat+concern-rule` | `flat` over the requirements an author labelled business; over the word rule's | [`concern-view`](concern-view.md#the-experiment-that-settles-it) | as there |

## The experiments that settle it

Stages 0, A and B ran; their results are the Verdict. Sizes in runs; cost at the list price of the
[last bench](../measurements/nav.md#2026-12-26-the-nav-arms-rerun-on-claude-haiku-m1), every figure an estimate.

| stage | what | model | runs | cost |
|---|---|---|---|---|
| 0 | every shape's size over the five corpora, in characters, in Haiku's tokens and in the local model's; the share of gold in the top 5, 10, 20 and 40 BM25 lines for the 51 cases with gold | none but about 40 counting calls | 0 | under 0.05 USD |
| A | `flat` and the seven deterministic shapes, hodos's 20 cases, 3 seeds | Haiku | 480 | 1.0 to 2.0 USD |
| B | `flat+generated`, `flat+shortlist-expanded`; the second only if stage 0 shows its ceiling rises | Haiku | 120 | 0.3 to 0.5 USD, one writing pass about 0.05 |
| C | `flat+concern`, `flat+concern-rule` on hodos | Haiku | 120 | 0.3 to 0.5 USD |
| D | `flat` and at most two shapes that passed, the 40 cases of the four other corpora | Haiku | 360 | 1.0 to 1.6 USD |
| E | `flat` and the same shapes, hodos's 20 cases | the local model | 180 | no fee; about three hours |

- **Total on Haiku**: 1080 runs, about 3 to 4.5 USD. Stages B to E run only for what stage A leaves open.
- **Scores**: recall, f1, tokens read, tokens billed (fresh, cache-written and cache-read apart), hops; paired by seed, error
  over cases, each case class apart.
- **Go**: a shape becomes the default when it saves billed tokens past 2 SE in stage A and in stage D, and recall and f1 are
  not lower past 2 SE in either, recall's point estimate not below -0.05. Where two pass, the one with fewer tokens.
- **Unverified before stage D**: whether the largest corpus's ids alone fit the cap; if not, its baseline is the `tools` arm
  with the `index` verb.

## What reopens it

- A reader whose tokenizer or cache prices differ from the two measured.
- A primary source that varies an index line's content and reports recall with tokens.
- OpenSpec gains a summary or a tag on a requirement: then the line reads upstream's field.
