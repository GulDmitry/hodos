# App index: a checked description of an application that an agent operates and tests from

Research checked 2026-12-25. Status of a row: "abstract" = confirmed on the paper's arXiv abstract page; "full text" = confirmed in
the paper body; "page" = confirmed on the primary page named; "snippet" = seen only in search excerpts; "unverified" = not confirmed
on a primary page. A number without "full text" was not read in its table.

The question: hodos reads an application's spec, or its code, OpenAPI, routes, schema and translation catalogs, and compiles an
app index.
**App index**: a compact, indexed, checked set of files plus an MCP surface.
Any model uses it to (a) operate the application for a user and (b) test it.
Is that worth building, and what settles it?

## Verdict

- The parts are commodity; the **checked and measured** whole is not. Nobody found publishes a pack with a gate that fails when the
  application drifts, nor a paired number for what the pack adds.
- The evidence for the effect is mixed and sign-sensitive: curated procedures add 16.6 points, model-written ones subtract 8 to 11.
  A pack built by a model from code without a check is on the losing side of that line.
- So the product is the gate and the measurement, not the generator. Build the experiment first; it is small.

## 1. Prior art

| Source | Finding | Status |
|---|---|---|
| llms.txt, <https://llmstxt.org/> | A Markdown index of links read at inference time; covers reading content, says nothing about actions, authentication or workflows | page |
| Agent Skills, <https://agentskills.io/specification> | A folder with `SKILL.md`: name up to 64 characters, description up to 1024; three load levels: metadata about 100 tokens, body under 5000 tokens and 500 lines, resources on demand; references one level deep; `allowed-tools` experimental | page |
| AGENTS.md, <https://agents.md/> | A README for coding agents, stewarded by the Agentic AI Foundation; the page claims over 60k projects; scope is building the code, not operating the product | page; the count is the page's own |
| Arazzo 1.1.0, <https://spec.openapis.org/arazzo/latest.html> | Dated 2026-05-17. A workflow has inputs, ordered steps, outputs, `dependsOn`; a step has `successCriteria`, `onSuccess`, `onFailure`. The first 100k characters name no agent or model | page, tail unread |
| Arazzo runner, `jentic/arazzo-engine` | A runner and a generator of workflows from OpenAPI; release `arazzo_runner/v0.9.2`. The vendor's own survey: 79% of teams give agents MCP, 3% Arazzo | release: page; survey: snippet, vendor |
| Speakeasy MCP, <https://www.speakeasy.com/docs/standalone-mcp/build-server> | Tools and descriptions inferred from the OpenAPI document; scopes filter the mounted tools (`read` gives a read-only server); a dynamic mode exposes `list_tools`, `describe_tool`, `execute_tool` in place of every tool | page |
| Stainless | Generated SDKs, CLIs and MCP servers for "hundreds of companies"; acquired by Anthropic 2026-05-18; its docs URL now redirects to that announcement; the product's future is not stated | page |
| Other generators: FastMCP `from_openapi`, Scalar, `openapi-mcp-generator`, a gateway from one cloud vendor | One tool per operation from an OpenAPI document | snippet |
| Anthropic, writing tools for agents, 2025-09-11 | Few tools, each one workflow (`schedule_event` over three chained calls); names over raw ids; concise responses a third of the tokens; an error names the fix; measure on realistic multi-call tasks with a checkable outcome and a held-out set | page, vendor |
| Anthropic, code execution with MCP, 2025-11-04 | Tool definitions loaded up front cost context; tools as files read on demand: 150,000 to 2,000 tokens in the authors' example | page, vendor, method not shown |
| MCP 2026-07-28, tools | Tool order deterministic; the tool set may vary by the caller's granted scopes; `outputSchema`; execution errors carry text the model can act on; state across calls is an explicit handle; annotations are untrusted unless the server is trusted | page |
| WebMCP, <https://webmachinelearning.github.io/webmcp/> | Draft Community Group Report dated 2026-12-24, editors from two browser vendors, not on the standards track. A page registers tools with name, description, input and output schema and an `effectHint` of `none`, `modifies`, `consequential` or `unknown`. The part read names `window.toolManager` as the entry point; secondary pages name `document.modelContext` | page, first 100k characters; entry point unverified |
| Playwright MCP, `microsoft/playwright-mcp` v0.0.88 | The page reaches the model as an accessibility snapshot, not pixels; screenshots are opt-in | page |
| Tool Documentation Enables Zero-Shot Tool-Usage, arXiv 2308.00675 | Documentation alone matches few-shot demonstrations on existing benchmarks and beats them on a set of hundreds of tools | abstract |
| EASYTOOL, arXiv 2401.06201 | Tool documentation is "diverse, redundant or incomplete"; one concise unified instruction per tool cuts tokens and raises performance | abstract, no numbers read |
| MCP tool descriptions are smelly, arXiv 2602.14878 | 856 tools on 103 servers: 97.1% of descriptions have a smell, 56% do not state the purpose. Augmented descriptions: median +5.85 points success, +67.46% steps, a regression in 16.67% of cases | abstract |
| Agent-Diff, arXiv 2602.11224 | 224 tasks, 4 services, 108 endpoints, 9 models, outcome judged by state diff. The service's own API documentation (3,200 to 10,000 tokens): +7.0 points pass rate over no documentation; all four services' documentation (22,300 tokens): +6.8 points, score gain not significant; the gain sits where the API is unfamiliar | full text |
| AppWorld, arXiv 2407.18901 | 9 apps, 457 APIs, 750 tasks, state-based checks; the best model solved about 49% of normal and 30% of challenge tasks at publication | abstract |
| tau-bench, arXiv 2406.12045 | Tools plus a policy document; the best function-calling agent under 50% of tasks; eight consistent trials under 25% in retail; judged by final database state | abstract |
| WebArena, arXiv 2307.13854; OSWorld, arXiv 2404.07972 | Best agent 14.41% against 78.24% human; 12.24% against 72.36%. OSWorld names the causes: GUI grounding and **operational knowledge** | abstract |
| Beyond Browsing, arXiv 2410.16464 | On the same sites an API-calling agent beats a browsing agent; API plus browsing reaches 38.9%, over 24 points above browsing alone | abstract |
| SteP, arXiv 2310.03720; Agent Workflow Memory, arXiv 2409.07429 | Hand-written per-site policies: 14.9% to 33.5% on WebArena. Workflows induced from past runs: +51.1% relative success on WebArena, fewer steps | abstract |
| SkillsBench, arXiv 2602.12670 | 87 tasks, 18 model and harness pairs. Curated skills: 33.9% to 50.5%. **Model-written skills: 8.1 to 11.5 points below no skills** on three pairs. One to three skills add 18 to 19 points, four or more 10.1; compact or standard length 19.0 to 21.5, comprehensive documentation 0.7; 13 of 87 tasks get worse | full text |
| Demystifying Agent Skills, arXiv 2608.14036 | Skills work mostly as procedural anchors (65.7% of cases) not as injected knowledge (4.5%); precision of the skill actually used falls from 29.6% to 3.3% as the pool grows from 5 to 100 | abstract |
| Are Online Skill and Memory Modules Worth Their Tokens, arXiv 2606.15017 | Under one token budget a plain agent given the extra steps matches or beats three workflow and skill methods on four WebArena domains; run-to-run variance is material | abstract |
| The Tool Illusion, arXiv 2604.03465 | A controlled study that revises earlier claims of tool gains for web agents | abstract, no numbers read |
| Evaluating AGENTS.md, arXiv 2602.11988 | Context files do not raise success and cost over 20% more; instructions are followed, overviews do not help | abstract |

## 2. Spec recovery from code

| Source | Finding | Status |
|---|---|---|
| Respector, ICSE 2024, `nntzuekai/Respector` | Static analysis of compiled Java services to OpenAPI; 15 APIs; found endpoint methods, parameters and constraints missing from developers' own specs | page; precision and recall not read |
| OOPS, arXiv 2601.12735 | A model reads server code, no per-framework rules: F1 over 98% for endpoint methods, 97% for parameters and responses, 92% for parameter constraints; 12 APIs, 5 languages, 8 frameworks | abstract |
| OASIS, arXiv 2611.36386 | A draft from source, then repaired against the running service: 99% of routes found, 97% of testable claims confirmed, 30 services, about one cent a route; static plus dynamic beats static alone | abstract |
| LLMVue, arXiv 2606.27665 | A page transition graph from front-end source drives model-based GUI testing on ten projects; "high precision and recall" | abstract, no numbers read |
| ProtocolGPT, arXiv 2405.00393 | State machines inferred from protocol implementations by a model with retrieval | snippet |
| State machines of a business application recovered from code, scored against ground truth | Not found | gap |

Routes, parameters and schemas come out of code at over 90% F1. A **task** ("issue a quote", "refund an order") and its state
machine do not: no source measured that.

## 3. Agents as testers

| Source | Finding | Status |
|---|---|---|
| Schemathesis, arXiv 2112.10328, v4.36.5 | Property-based tests from OpenAPI: 1.4 to 4.5 times the unique defects of the next fuzzer on 16 services, 8 fuzzers compared | abstract |
| No Time to Rest Yet, arXiv 2204.08348, ISSTA 2022 | 10 REST test tools on 20 services by coverage and failures | abstract; obstacles not read |
| EvoMaster v6.3.0, RESTler | Search-based and stateful REST fuzzers | release: page; results unread |
| AutoRestTest, arXiv 2411.07098 | A dependency graph between operations plus model-written values beats four black-box tools on 12 services | abstract |
| LlamaRestTest, arXiv 2501.08598 | Two fine-tuned 8B models, quantized, write inputs and find parameter dependencies; beat larger models and prior tools on 12 services | abstract |
| WebTestPilot, arXiv 2602.11724 | Each step of a natural-language spec gets inferred pre- and postconditions as the oracle: 99% completion, 96% precision and recall on four bug-injected apps, +70 precision points over the best baseline | abstract |
| WebTestBench, arXiv 2603.25226 | Checklist generation then defect detection; failures: incomplete checklists, detection, long interactions | abstract |

What a tester needs from the description, by these sources: operation dependencies (which call makes the id the next one needs),
valid example values, and **an oracle per step**. The oracle is where a baseline loses 70 precision points; a schema gives none
beyond status codes and shapes.

## 4. What a pack must contain

| Part | Evidence | Budget |
|---|---|---|
| Task index: one line per task, flat | [`retrieval`](retrieval.md); skill precision falls with pool size (2608.14036) | about 100 tokens an entry (Agent Skills) |
| Task card: role, preconditions, steps bound to operations, expected result | SkillsBench, SteP, Agent Workflow Memory; WebTestPilot for the conditions | compact; under 5000 tokens; never the comprehensive form (+0.7 points) |
| Operation reference for the task at hand only | Agent-Diff: all-services documentation loses the score gain | 3,000 to 10,000 tokens a service |
| Dependencies between operations | AutoRestTest, LlamaRestTest | edges, not prose |
| State machine per entity, with the guard on each transition | Oracle for the tester, precondition for the operator; tau-bench judges by state | unmeasured |
| Effect class per operation: none, modifies, consequential, outward | WebMCP `effectHint`, MCP annotations, ST-WebAgentBench | one field |
| Glossary: the user's word, the interface label, the field name | OSWorld's "operational knowledge"; translation catalogs hold it | unmeasured |
| Errors: each code with what fixes it | MCP tools page; Anthropic tools guide | one line each |

Format: structured fields for what a gate reads (operation id, state, effect), short imperative prose for the steps. No source read
here compares prose with structured cards for one model: unmeasured.

## 5. Safety

| Source | Finding | Status |
|---|---|---|
| MCP 2026-07-28, tools | A human SHOULD be able to deny a call; clients SHOULD confirm sensitive operations and show inputs before the call | page |
| MCP 2026-07-28, security best practices | Least-privilege scopes raised step by step; no omnibus scope; no token passthrough; a state handle is not authentication | page |
| MCP `ToolAnnotations` defaults (`readOnlyHint`, `destructiveHint`, `idempotentHint`, `openWorldHint`) | The schema page's section was not reached | unverified for 2026-07-28 |
| ST-WebAgentBench, arXiv 2410.06703 | 222 tasks with policies such as user consent: completion under policy is below two thirds of plain completion | abstract |
| AgentDojo, arXiv 2406.13352 | 97 tasks, 629 injection cases: data returned by a tool can redirect the agent | abstract |
| Design Patterns for Securing LLM Agents, arXiv 2506.08837 | Patterns that bound what untrusted content can cause | abstract, patterns not read |

Consequences: the effect class is derived (HTTP method, the state transition it causes, whether a message leaves the system) and
checked, never model-guessed.
A `consequential` or `outward` operation is absent from the default tool set and needs a scope.
Text that came from the application's data is returned as data with its origin, never merged into a card.

## 6. Commodity and gap

| Commodity | The gap |
|---|---|
| OpenAPI to one tool per operation; scopes; dynamic tool discovery | Tasks above operations, each step bound to an operation that exists |
| Skill, workflow, index and context-file formats | A gate that fails when the application changes under the pack |
| Routes and schemas recovered from code at over 90% F1 | State machines, guards and effect classes derived across layers and checked |
| Accessibility snapshots for a browser agent | A published paired number: this pack, this model, this many points, at equal tokens |

## What hodos can do

A pack is a **compiled view of the graph** ([0008](../decisions/0008-one-typed-graph-built-by-format-profiles.md)), like the index:
generated, byte-identical on rebuild, never hand-written.

| Pack part | hodos has | To add |
|---|---|---|
| Task index and `route`, `open`, `neighbours` | the flat index and its tools ([0009](../decisions/0009-retrieval-is-a-flat-index-lexical-search-and-graph-hops.md)) | a `task` node kind |
| Task cards | spec scenarios: WHEN is the precondition, THEN the oracle | a step-to-operation edge; export as a skill folder and as an Arazzo workflow |
| Operation reference, dependencies | the OpenAPI, AsyncAPI and route profiles | a produces-consumes edge between operations |
| State machines, guards | the state checks of [`consistency`](consistency.md) | the transition-to-operation edge |
| Effect class | methods, routes, schema | the derivation and its gate |
| Glossary | translation catalogs, the term map | label-to-field edges |
| Gates | `hodos check` | card step without an operation; transition without a card; mutating operation without an effect class; label not in a catalog; card over its cap; near-duplicate card titles |
| Measurement | `nav`, `proof` | task success by state diff; seeded faults in the application |

- No spec: routes and schema come from the profiles deterministically. A model may propose cards behind the port; each is advisory
  until the gates pass and its precision is measured ([0010](../decisions/0010-a-model-check-advises-until-its-precision-is-measured.md)).
- hodos compiles and checks the pack; it does not run the application's calls. Execution stays with a generated server or a runner.

## The smallest experiment

One public application with an OpenAPI document, a database that resets, and state-based checks. AppWorld (v0.1.3.post1) has all
three and runs locally; a small open-source service with entities and migrations is the second, for the code path. Both unchecked as
fits.

| | User agent | Tester agent |
|---|---|---|
| Cases | 30 tasks, each with a goal state | 20 seeded faults in transitions, guards and validations, plus the clean build |
| Arms | none; raw OpenAPI; one tool per operation; pack; **no pack with the pack's tokens as extra steps** | Schemathesis alone; agent with OpenAPI; agent with pack |
| Metric | pass by state diff; completion under policy; tokens; steps | faults found; false alarms on the clean build |
| Model | one small local model, one frontier model | the same |
| Runs | 3 seeds, paired differences ([`nav`](retrieval.md#hodos-nav-evaluation)) | 3 seeds |

Preregistered: the pack arm beats raw OpenAPI and the budget-matched arm by 10 points on the local model, and completion under
policy does not fall. Cards are written by hand for this run: it tests whether a correct pack helps before anyone builds the
generator. A second run swaps in generated cards and reports the difference.

## What the AppWorld pilot leaves unmeasured

Pilot of 2026-12-26 ([measurement](../measurements/organization.md#2026-12-26-appworld-pilot-the-apps-api-docs-against-hodoss-task-cards-on-claude-haiku-m8)):
5 dev tasks of difficulty 1, one small model, 3 unseeded samples, cards one a route. No verdict under the error.

- Unmeasured: the preregistered 10-point gain of the app index, on 30 tasks, with a frontier model.
- Unmeasured: the budget-matched arm with extra steps; hand-curated cards (the cards here are mechanical, one operation each, so they carry the effect class and
  no workflow); the tester half; the policy-completion metric.
- Unmeasured: tasks of difficulty 2 and 3, where 4 of 5 tasks here were already a floor.
- The comparison held the prefix length equal; it did not hold the answer of the model to a seed.

## What makes it not worth building

- No gain over the budget-matched arm (2606.15017), or a gain on the frontier model only where the model needs no help.
- Generated cards land with model-written skills: below no pack (SkillsBench).
- Tasks and state machines cannot be recovered without a spec, so the pack is only as good as a spec most applications lack.
- The tester arm finds no fault that Schemathesis misses.
- A generator vendor or the browser draft ships task cards with a drift check.

OPEN QUESTIONS:
- Does a task card bound to operations beat the same text unbound?
- Prose or structured steps for a small model?
- Card grain: one per scenario or one per user goal?
- How is an effect class derived when a call's outward effect is asynchronous?
- Who executes: a generated server or a runner?
- Does an application with no spec yield enough tasks to matter?
- What is in the unread parts above (Arazzo's tail, MCP annotation defaults, WebMCP's entry point and confirmation flow,
  the REST study's obstacles)?
