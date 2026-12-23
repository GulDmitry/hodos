# links Specification

## Purpose
Every link of a page reaches its target.

## Requirements

### Requirement: A link reaches a file
Every relative link SHALL reach a file.

#### Scenario: A broken link
- **WHEN** a page links a missing file
- **THEN** one finding names the link

#### Scenario: A link to a folder
- **WHEN** a page links a folder
- **AND** the folder holds a README
- **THEN** nothing is reported

### Requirement: An anchor reaches a heading
Every anchor SHALL reach a heading.

#### Scenario: A missing heading
- **WHEN** a page links an anchor no heading has
- **THEN** one finding names the anchor
