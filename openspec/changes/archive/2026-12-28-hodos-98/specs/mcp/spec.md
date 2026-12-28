## ADDED Requirements

### Requirement: A tool takes the size of its page
Each verb's tool SHALL take `page_tokens`, an integer of 1 or more, the size of its answer's page in tokens, as
`--page-tokens` on the command line (`Definition`, `Catalog`). Left out, the page SHALL be the verb's cap.
#### Scenario: A page of 100000 tokens
- **WHEN** `search` is called with `page_tokens` 100000 and `open` with none
- **THEN** search is answered in a page of 100000 tokens and open in its cap's
