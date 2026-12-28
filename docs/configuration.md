# Configuration

[← README.md](../README.md)

`hodos.yml` at the root of the tree a run reads holds the values you set; without it every key has its default.
The global option `--config <file>` reads another file in its place, and `--state <folder>` moves `.hodos/` out of the
tree; `check` and `index --write` read both, `nav bench` and `nav ablate` refuse `--state`
([usage](usage.md#a-read-only-tree)).

```yaml
profile: openspec          # the format the tree is written in; the default, or `organization` when `org` is set
roots: [README.md]         # path globs reachability starts from; the profile's default
site-root: .               # the folder a link starting `/` resolves from; such links are skipped without it
site-urls: ['https://example.com/acme/blob/main/']   # the site's own base URLs; none by default
exempt:                    # paths a gate leaves out, each with its reason; the profile's default
  - path: drafts/**
    gates: [reachable]     # every gate when left out
    reason: a draft is read through its own tool
page-lines: 500            # the size budgets; these are the defaults
node-chars: 1200
sentence-words: 40
leak-terms: leak-terms.local.txt   # one term per line; must be git-ignored
markers: [TBD, TBC, TODO]  # the words the `markers` gate reports in prose; replaces the profile's list, an empty list gives a notice
hidden:                    # the `hidden` gate
  cues: ['ignore|instructions']   # the patterns of a comment reading as an instruction; replaces the built-in cues
  files: ['.claude/**']    # the entry files and folders it reads; the defaults are built in, one per agent tool
agents:                    # the `agents` gate
  version: 0.67.0          # pins the agnix release: another version, or none on the PATH, is one gating finding; none by default
  report: agnix-report.json   # an agnix report read in place of a run; none by default
commands:
  known:                   # a target a plugin registers, which no build file declares; none by default
    - { runner: gradle, target: build, reason: the base plugin registers it }   # runner, target and reason are required
index: openspec/specs/README.md    # the page, glob or list of pages listing every capability, one a store in an organization tree; none by default
index-summaries: .hodos/summaries.json   # where `hodos index --write` keeps a model-written line and queries a requirement; point it at a tracked path to share them
caps:                      # the index's caps; these are the defaults
  summary-chars: 200
  flat-index-tokens: 8000  # past it each line of the flat index is its id alone, served in pages
  route-tokens: 2000
  search-tokens: 2000
  open-tokens: 2000
  neighbours-tokens: 2000
  route-capabilities: 5     # the most capabilities route lists; unmeasured
  dense-nodes: 10           # the nearest nodes an embedding ranks into search; unmeasured
  index-tokens: 2000        # the cap of the index verb's answer; unmeasured
  route-requirements: 3     # the most requirement ids a route line names; unmeasured
gating: [layers]           # the advisory gates whose findings fail the run: hidden, drift, navigability, meaning, architecture, layers, patterns; none by default
app-index:                 # `hodos app-index` and its gate
  path: app-index         # the folder the app index is written to; the default
  outward: ['POST /orders/*/send']   # operations and routes of the effect class outward; none by default
  irreversible: ['DELETE /orders/*'] # likewise irreversible, taken before outward; none by default
navigability:              # the navigability lint; these are the defaults
  fan-out: 50              # the most files and folders an index page links; unmeasured
code:
  sources: [src/main/java]         # where a named symbol is looked up; the default
  governs: { check: ['check/**'] } # globs per capability, each must match a file
  symbols:                         # backticked words the symbols gate leaves out
    - { word: Class, reason: a commit trailer }
layers:
  openapi: ['api/*.yaml']          # the OpenAPI descriptions `operations` and `enums` read; none by default
  migrations: ['db/*.sql']         # the SQL migrations `fields` and `enums` apply in version order; none by default
  entities: ['src/**/*.java']      # the Java sources whose `@Entity` classes `fields` and `enums` read; none by default
  asyncapi: ['events/*.yaml']      # the AsyncAPI contracts whose channels `removed` reads; none by default
  proto: ['api/*.binpb']           # the protobuf descriptor sets whose rpcs `operations` reads; none by default
  graphql: ['api/*.graphql']       # the GraphQL schemas whose query and mutation fields `operations` reads, enum values `enums` reads; none by default
  processes: ['flows/*.bpmn']      # the BPMN processes and DMN decisions `states` reads; none by default
  scip: ['*/index.scip']           # the SCIP indexes a pipeline wrote, whose cross-repository references join mounts; none by default, never run
  catalogs: ['i18n/*.json']        # the JSON or properties catalogs `copy` reads, locale from the file name; none by default
  routes: [ui/routes.yaml]         # the route inventory, route to state to copy key, `copy` reads; none by default
rules: ['rules/*.ttl']             # the SHACL shape files `rules` runs; none by default
locales: [en, de]                  # the locales every UI state needs its text in; none by default
enums:
  catalogs: { orders.status: order.status } # a concept's key prefix: `enums` reads the keys under it as values
meaning:                   # the model check; these are the defaults
  floor: 0.9               # the least stored precision `meaning` fails the run at, when `gating` names it; an estimate
proof:                     # what hodos proof runs
  command: [./gradlew, test]       # the tests, writing JUnit XML reports; none by default
  time-limit: 600          # seconds one test run may take; the default, unmeasured
nav:                       # the limits of one nav run; these are the defaults, unmeasured
  hop-limit: 12
  token-limit: 40000
  time-limit: 600          # seconds; a model call still open when it runs out is cut off
  arms: [oracle]           # what nav bench runs, the first the baseline; unique, at least one
  concern-ids: concerns.txt  # file of requirement ids, one a line, the arms flat+concern reads; relative to the tree
  seeds: 3                 # runs per case and arm; three at least
  price: { input: 3, output: 15 }  # per million tokens, positive; no default, the cost is then unknown
  # price.cache-write: 1.25       # billed tokens: a cache-written token counts this many input tokens; default 1
  # price.cache-read: 0.1          # likewise for a cache-read token; default 1; both positive
  ceiling: { call: 0.5, run: 20 }  # the spend that ends nav bench, positive; no default
model:                     # the model every arm but the oracle calls; none by default
  driver: openai-compatible        # or anthropic-messages or claude-cli, neither ever local
  endpoint: http://localhost:11434/v1  # needed by the http drivers alone
  name: qwen3:8b
  local: true                      # default false
  key-variable: ABC_API_KEY        # the environment variable holding the key; needed when not local, but by claude-cli
  # command: claude                # claude-cli alone: the CLI, default `claude`, logged in by its own login
  # keychain: abc-claude-token     # claude-cli alone: a keychain item whose value the CLI gets as its OAuth token
  # answers: answers              # a folder, relative to this file, keeping each answer by its question; a rerun asks the model only what it does not hold
embedding:                 # the model search ranks by vector too, its keys those of `model`; none by default
  # key-variable:, command: and keychain: read as under `model`; answers: is refused, only `model` keeps answers
  driver: openai-compatible        # the only driver with embeddings
  endpoint: http://localhost:11434/v1
  name: nomic-embed-text
  local: true
org:                       # an organization tree; its presence makes `organization` the default profile
  model: workspace.json            # the architecture model's export; none by default
  mounts:                          # the repositories mounted into the tree, by id; none by default
    web:
      path: ../web                 # the folder holding the mount; required
      module: ui                   # the module inside it; none by default
      reason: the customer front end   # why it is mounted; none by default
  contexts:                        # a business context to the globs of its facts; none by default
    billing: ['billing/**']
  out: organization                # the folder `org generate` writes the stores to; the default
  ignore: ['**/vendor/**']         # globs a mount's scan leaves out; none by default
corpus:
  private: false           # true: only a model marked local is called
```

The profile `openspec` roots `README.md`, every spec and every active change, and exempts archived changes; a key
written replaces that default.

The old keys `drift.gating`, `hidden.gating`, `navigability.gating`, `meaning.gating` and `org.gating` exit 2 naming `gating`.

A key hodos does not know, a repeated key, a value of the wrong shape, an exemption without a reason or a profile hodos
does not have exits 2 and says what is wrong. So does a cap or a nav limit of zero or less.
