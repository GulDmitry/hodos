# links Specification

## Purpose
Every link of a page reaches its target.

## Requirements

### Requirement: A link reaches a file
Every relative link SHALL reach a file; `make build` builds the checker, `make <target>` any other.

#### Scenario: A broken link
- **WHEN** a page links a missing file
- **THEN** one finding names the link
