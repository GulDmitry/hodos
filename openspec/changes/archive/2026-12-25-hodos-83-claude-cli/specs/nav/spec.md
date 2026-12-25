## ADDED Requirements

### Requirement: A model answers through the Claude Code CLI at least cost
The driver `claude-cli` SHALL make each turn one tool-less `claude -p` call whose answer is the object its JSON schema
asks for, the conversation sent as labelled lines and nav's loop kept in hodos (`ClaudeCliModel`,
[0026](../../../../../../docs/decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)). The value of the
keychain item the key `model.keychain` names SHALL reach only the CLI's environment, never a file, a log or a message.
#### Scenario: The CLI names a tool
- **WHEN** the CLI's answer object names `answer` with `ids`
- **THEN** the port returns that call as the run's next step, with the tokens the CLI reports
#### Scenario: The CLI answers prose
- **WHEN** the CLI answers without the object its schema asks for
- **THEN** the port fails naming the CLI
#### Scenario: A keychain item
- **WHEN** the key `model.keychain` names an item and the CLI fails echoing its value
- **THEN** the value reached the CLI's environment, and the failure message does not hold it

## MODIFIED Requirements

### Requirement: A model call asks for a bounded answer
Every model call SHALL ask for at most 4096 output tokens, one constant for every driver (`ModelEndpoint`), the CLI told
it through its environment, so one runaway answer cannot fill a local model's context.
#### Scenario: A local model called
- **WHEN** a local model is called
- **THEN** the request asks for at most 4096 output tokens

### Requirement: A private corpus stays on the machine
A corpus marked private by the key `corpus.private` SHALL be sent only to a model driver marked local, or to Claude
through the driver `claude-cli`, never to another hosted provider (`ModelDrivers`).
Its report SHALL hold totals only: no case, id, path or text.
#### Scenario: A hosted model and a private corpus
- **WHEN** the corpus is marked private and the configured model is a hosted vendor's other than `claude-cli`
- **THEN** `hodos nav` exits 2 naming both keys, and no model is called
#### Scenario: Claude and a private corpus
- **WHEN** the corpus is marked private and the configured driver is `claude-cli`
- **THEN** the model is built and called
