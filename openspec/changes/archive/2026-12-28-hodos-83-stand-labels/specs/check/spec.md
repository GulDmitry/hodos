## ADDED Requirements

### Requirement: A gate's precision is counted from a label file
`hodos check --labels <file>` SHALL read a file of `path`, `line` and `label` parted by tabs, the label `right` or `wrong`,
and SHALL print `precision: <right> of <labelled>, <n> unlabelled` after the findings, counting the findings of the gate
`hidden` only. A finding with no row SHALL count as unlabelled and in neither share. A file with a row that is no path, line
and label, or that labels one finding twice, SHALL fail the run naming its line. The option SHALL change no finding and no exit.
#### Scenario: Labels over four findings
- **WHEN** three findings hold the labels right, right and wrong and a fourth holds none
- **THEN** `--labels` prints `precision: 2 of 3, 1 unlabelled`
#### Scenario: A label of no verdict
- **WHEN** a row's label is neither `right` nor `wrong`
- **THEN** the run fails naming the file and the line
#### Scenario: Planted instructing comments
- **WHEN** `hodos check hidden` runs over a planted tree of a conceal, exfiltrate or run comment
- **THEN** it reports that comment's finding at its line and no other
