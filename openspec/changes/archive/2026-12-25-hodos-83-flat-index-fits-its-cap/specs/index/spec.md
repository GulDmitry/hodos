## MODIFIED Requirements

### Requirement: The flat index is one line per requirement
The flat index SHALL hold one line per requirement (`FlatIndex`). The lines are sorted by canonical id, each the id, a
space and its summary without the capability prefix the id holds, on one level with no nested page. `hodos index` SHALL
print it, and SHALL fail naming the measured size and the cap when the ids alone pass its token cap. A token SHALL count
four characters, rounded up (unmeasured). `./gradlew gate` SHALL index hodos's own tree (`indexOwn`).
#### Scenario: Three requirements
- **WHEN** the tree holds three requirements
- **THEN** the flat index holds three lines, each an id and a summary
#### Scenario: An index past its cap
- **WHEN** the cap is 8000 tokens and the ids alone measure 9400
- **THEN** `hodos index` exits 1 naming 9400 and 8000
#### Scenario: A requirement added
- **WHEN** a requirement is added and the index stays under its cap
- **THEN** only its line is new in the flat index

## ADDED Requirements

### Requirement: The flat index fits its cap by cutting its longest summaries
The flat index SHALL fit its token cap, `caps.flat-index-tokens`, 8000 by default (`FlatIndex`): every summary keeps whole
up to one length, the longest that fits, and a longer one is cut there between words, a code span one word.
#### Scenario: A requirement added to a full index
- **WHEN** a requirement is added to a flat index at its cap
- **THEN** only the summaries past one length are cut, each to at most that length, and the index fits its cap
