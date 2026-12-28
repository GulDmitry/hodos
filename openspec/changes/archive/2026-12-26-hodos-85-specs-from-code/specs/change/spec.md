## ADDED Requirements

### Requirement: The paths touched since a revision
The paths touched since a revision SHALL be every path of the tree differing between that revision's commit and the
working tree, committed, staged, unstaged or untracked; an ignored file SHALL never be touched (`GitRevisions`).
#### Scenario: Touched in every way
- **WHEN** since a revision one file is committed anew, one staged, one changed unstaged, one added untracked and one
  ignored file written
- **THEN** the first four are touched, sorted, and the ignored file is not
