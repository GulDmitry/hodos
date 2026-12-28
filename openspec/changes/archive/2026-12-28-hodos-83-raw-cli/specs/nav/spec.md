## MODIFIED Requirements

### Requirement: A model answers through the Claude Code CLI at least cost
The driver `claude-cli` SHALL make each turn one tool-less `claude -p` call whose answer is the object its JSON schema
asks for, the conversation sent as labelled lines and nav's loop kept in hodos (`ClaudeCliModel`,
[0026](../../../../../../docs/decisions/0026-a-model-answers-through-the-claude-code-cli-at-least-cost.md)). The value of the
keychain item the key `model.keychain` names SHALL reach only the CLI's environment, never a file, a log or a message.
#### Scenario: The CLI names a tool
- **WHEN** the CLI's answer object names `answer` with `ids`
- **THEN** the port returns that call as the run's next step, with the tokens the CLI reports
#### Scenario: Tools listed to the CLI
- **WHEN** a conversation lists tools
- **THEN** the system prompt says they are not session tools and are called through the `tool` field of the object
#### Scenario: The CLI answers prose
- **WHEN** the CLI answers without the object its schema asks for
- **THEN** the port fails naming the CLI
#### Scenario: A keychain item
- **WHEN** the key `model.keychain` names an item and the CLI fails echoing its value
- **THEN** the value reached the CLI's environment, and the failure message does not hold it
