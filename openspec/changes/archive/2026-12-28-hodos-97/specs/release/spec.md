## ADDED Requirements

### Requirement: The CI installs its Node tools from a committed lockfile
Every workflow step running `npm` SHALL run `npm ci --prefix .github/npm`, over the committed `.github/npm/package.json`
and `package-lock.json`, never a global install by name (`WorkflowsTest`).
#### Scenario: A step installs a tool by name
- **WHEN** a workflow step runs `npm install --global` of a Node tool
- **THEN** a rule test fails naming the step's command
