# pages Specification

## Purpose
Every page is reached from a root.

## Requirements

### Requirement: Every link resolves
every relative link, shall reach a FILE

#### Scenario: A link to nowhere
- **WHEN** a page links a missing file
- **THEN** one finding names the link
