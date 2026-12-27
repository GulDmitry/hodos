## MODIFIED Requirements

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
