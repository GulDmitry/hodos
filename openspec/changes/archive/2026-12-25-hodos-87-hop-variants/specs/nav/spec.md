## MODIFIED Requirements

### Requirement: A bench's configuration is checked before it runs
The key `nav.arms` SHALL default to the oracle arm alone. An empty or repeated arm list, or a price or ceiling under `nav`
not above 0, SHALL fail naming its key (`NavKeys`). An arm MAY take one `Variant`, written `<arm>+<variant>`; `plain`
serves no hop saver, `route-ids`, `open-many`, `with-index` one each, `instructed`, `entry-line` a hint first. An unknown
variant SHALL fail naming the key; one on an arm serving no verb SHALL stop the bench naming the arm (`ArmTools`).
#### Scenario: An arm named twice
- **WHEN** the key `nav.arms` names `flat` twice
- **THEN** reading the configuration fails naming the key `nav.arms`
#### Scenario: An arm and its variant
- **WHEN** the key `nav.arms` names `tools` and `tools+prefixed`
- **THEN** they are read as two arms, the second with the variant `prefixed`
#### Scenario: An unknown variant
- **WHEN** the key `nav.arms` names `tools+shiny`
- **THEN** reading the configuration fails naming the key `nav.arms`, `shiny` and every variant
#### Scenario: A variant on an arm serving no verb
- **WHEN** the key `nav.arms` names `raw+prefixed`
- **THEN** the bench stops naming the arm `raw`, and no model is called
#### Scenario: Three ids in one hop
- **WHEN** the arm `tools+open-many` opens three ids in one call
- **THEN** the answer holds the three nodes and the three count as opened
#### Scenario: The instructions before the task
- **WHEN** the arm `tools+instructed` starts a run
- **THEN** its context starts with the server's instructions
