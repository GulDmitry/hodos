# anchors Specification

## Purpose
Every anchor of a page reaches its heading.

## Requirements

### Requirement: An anchor reaches a heading
Every anchor SHALL reach a heading of the page it names.

#### Scenario: A broken anchor
- **WHEN** a page links a heading its target lacks
- **THEN** the link is reported

### Requirement: An anchor names one heading
Every anchor SHALL name one heading.

#### Scenario: Two headings of one text
- **WHEN** a page holds two headings of one text
- **THEN** an anchor names the first
