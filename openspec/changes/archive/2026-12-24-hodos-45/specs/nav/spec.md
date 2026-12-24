## MODIFIED Requirements

### Requirement: A model is called through a port
Every model call SHALL go through the port `Model`; a driver SHALL live in `adapter`, chosen by the key `model`
([0004](../../../../../../docs/decisions/0004-model-calls-go-through-a-port.md), `ModelDrivers`).
A local model SHALL answer through an OpenAI-compatible endpoint (`OpenAiCompatibleModel`), a hosted one through its
vendor's driver, never marked local (`MessagesModel`). A credential SHALL come from the environment variable the
configuration names, never written to a file or a log.
#### Scenario: A vendor not configured
- **WHEN** the configuration names no model
- **THEN** `hodos nav` exits 2 naming the missing key, and no model is called
#### Scenario: A local model
- **WHEN** the configuration names an endpoint `http://localhost:11434/v1` and a model
- **THEN** the run calls that endpoint and no other host
#### Scenario: A tool call answered
- **WHEN** the endpoint answers with a tool call
- **THEN** the port returns it as the run's next step
#### Scenario: An endpoint failing
- **WHEN** the endpoint answers 500 with a body echoing the key
- **THEN** the port fails naming the status, and the key appears in no message
#### Scenario: A key variable unset
- **WHEN** the configuration names the vendor's driver and its key variable is unset
- **THEN** `hodos nav` exits 2 naming the variable, and no model is called
#### Scenario: A hosted driver marked local
- **WHEN** the configuration names the driver `anthropic-messages` and `local: true`
- **THEN** `hodos nav` exits 2 naming the key `model.local`, and no model is called
#### Scenario: A hosted model over plain http
- **WHEN** the model is not marked local and the key `model.endpoint` holds an `http` address
- **THEN** `hodos nav` exits 2 naming the endpoint, and no key is sent

### Requirement: A private corpus stays on the machine
A corpus the configuration marks private with the key `corpus.private` SHALL be sent only to a model driver it marks local (`ModelDrivers`).
Its report SHALL hold totals only: no case, id, path or text.
#### Scenario: A hosted model and a private corpus
- **WHEN** the corpus is marked private and the configured model is a hosted vendor's
- **THEN** `hodos nav` exits 2 naming both keys, and no model is called
