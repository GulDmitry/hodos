## ADDED Requirements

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
deploying it SHALL run after `gate` and `site`. Only `site` and `pages` SHALL hold the Pages write permission
(`WorkflowsTest`).
#### Scenario: A pull request
- **WHEN** the workflow runs for a pull request or a push to `release`
- **THEN** the job `site` does not run and nothing is deployed
#### Scenario: A third job asks to write Pages
- **WHEN** a job other than `site` and `pages` holds `pages: write`
- **THEN** a rule test fails
