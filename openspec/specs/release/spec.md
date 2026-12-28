# release Specification

## Purpose
Holds the native binary, experimental beside the JVM distribution, the release and the public pages; read it before changing one.

## Requirements

### Requirement: A native binary
The native binary SHALL check as the JVM distribution (`HodosTest`).
It SHALL run every gate fixture and load the `openspec` profile with no reflection or resource missing, run by
`nativeSmokeTest`; every record and enum it holds SHALL be open to reflection (`NativeMetadataTest`).
A `v*` tag SHALL leave a draft release of every asset, checksummed and attested, built only after the gate; a known
vulnerability in the SBOM SHALL stop it (`WorkflowsTest`).
#### Scenario: The binary over the fixtures
- **WHEN** the binary runs `check` over the fixtures
- **THEN** its output and exit code equal the JVM distribution's
#### Scenario: The binary loads the openspec profile
- **WHEN** the binary loads the `openspec` profile
- **THEN** no reflection or resource is missing
#### Scenario: A tag is pushed
- **WHEN** a tag is pushed and every job is green
- **THEN** the draft release holds the distribution, each binary, `SHA256SUMS`, both attestations and the SBOM
#### Scenario: The gate is red
- **WHEN** the gate is red on the tagged commit
- **THEN** nothing is built, attested or published
#### Scenario: A known vulnerability
- **WHEN** osv-scanner finds a known vulnerability in a component of the SBOM
- **THEN** the build fails naming the component, its version and the advisory

### Requirement: The native binary can ask for a terminal
The reachability metadata SHALL hold the `int(int)` downcall of the terminal probe, and the image build SHALL allow native
access, so progress can show in the binary (`NativeMetadataTest`, `StandardErrorProbe`).
#### Scenario: The terminal probe in the binary
- **WHEN** the reachability metadata is read
- **THEN** it holds the `int(int)` downcall

### Requirement: The public pages lead only to tracked pages
No public page SHALL name the local `backlog/` folder: `README.md`, `CONTRIBUTING.md`, `ARCHITECTURE.md` and every
Markdown or HTML file under `docs/` and `site/` (`PublicPagesTest`). The README SHALL link every top-level page of `docs/`.
`site/` SHALL hold `index.html`, `style.css` and `favicon.svg`; each local link of its page SHALL reach a file in `site/`,
each repository link a file of the tree, and the page SHALL load nothing from another host (`SiteTest`).
#### Scenario: A public page sends the reader to the backlog
- **WHEN** a page under `docs/` holds `backlog/`
- **THEN** a rule test fails naming the page
#### Scenario: A docs page the README does not link
- **WHEN** `docs/features.md` exists and the README holds no link `](docs/features.md)`
- **THEN** a rule test fails naming `docs/features.md`
#### Scenario: The site loads a script from another host
- **WHEN** `site/index.html` loads a file from another host
- **THEN** a rule test fails naming the address

### Requirement: The main branch publishes the public page after the gate
The job `site` SHALL run after `gate` only on a push to `main` and upload the folder `site` as the Pages artifact; the job
deploying it SHALL run after `gate` and `site`. Only `site` and `pages` SHALL hold the Pages write permission.
Before the upload, `site` SHALL delete every Pages deployment but the newest, so a superseded site leaves no deployment
behind; only `site` SHALL hold `deployments: write` for it (`WorkflowsTest`).
#### Scenario: A pull request
- **WHEN** the workflow runs for a pull request or a push to `release`
- **THEN** the job `site` does not run and nothing is deployed
#### Scenario: A third job asks to write Pages
- **WHEN** a job other than `site` and `pages` holds `pages: write`
- **THEN** a rule test fails
#### Scenario: The site job loses its pruning
- **WHEN** the deleting step or `deployments: write` leaves `site`, or another job holds the permission
- **THEN** a rule test fails

### Requirement: The CI installs its Node tools from a committed lockfile
Every workflow step running `npm` SHALL run `npm ci --prefix .github/npm`, over the committed `.github/npm/package.json`
and `package-lock.json`, never a global install by name (`WorkflowsTest`).
#### Scenario: A step installs a tool by name
- **WHEN** a workflow step runs `npm install --global` of a Node tool
- **THEN** a rule test fails naming the step's command
