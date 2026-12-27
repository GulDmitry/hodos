## ADDED Requirements

### Requirement: A redraft keeps the accepted requirements
A second `hodos org draft` SHALL keep every block of `draft.md` without the marker and replace only the marked drafts
(`Drafts.Result`).
#### Scenario: A redraft after an accept
- **WHEN** a capability is drafted, one requirement accepted, and the capability drafted again
- **THEN** the accepted requirement's `Specifies:` line stays and only the marked drafts are replaced

## MODIFIED Requirements

### Requirement: A drafted requirement names only what it cites
A body naming an identifier that no fact it cites equals or ends with after a colon, a dot or a slash SHALL be refused.
#### Scenario: An entity named by its last segment
- **WHEN** a body names `Order` and cites `#entity:jpa:com.acme.Order`
- **THEN** it is not refused, and a body naming `Refund` with that cite alone is

### Requirement: The model's relationships match the code's calls
A relationship between containers a mount does not hold on either end SHALL not be judged.
#### Scenario: A container no mount holds
- **WHEN** a relationship's target container has no `owns` edge
- **THEN** it is not judged
