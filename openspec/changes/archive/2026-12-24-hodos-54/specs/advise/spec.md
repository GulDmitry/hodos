## MODIFIED Requirements

### Requirement: An oversized or unaddressable node is advised to split
An oversized node, and requirements `open` cannot return alone, SHALL get a `split-node` naming where to divide
(`SplitNodeRecommender`). Requirements on the same lines are the ones `open` cannot return alone. A page divides
at its parts, two or more on lines of their own; a page with fewer gets no `split-node`, its size finding standing alone. Parts with
headings of their own are advised to move to pages of their own; parts without are advised a heading each.
#### Scenario: A page holding forty decisions under one heading
- **WHEN** a page past its budget holds forty decision tables and no heading per decision
- **THEN** the recommendation names the page and one anchor per decision
#### Scenario: A page without two parts apart
- **WHEN** a page past its budget holds no part, one part, or parts sharing lines
- **THEN** no `split-node` names the page

### Requirement: A deep path to content is advised to be flattened
A requirement more than one link from the entry page SHALL count towards one `flatten-index` naming the entry page, the
depth and requirements behind it (`FlattenIndexRecommender`). The entry page is the configured `index`; the
depth is the shortest chain of links to the requirement's page.
#### Scenario: Three hops to a requirement
- **WHEN** a requirement is reached only through three pages from the entry page
- **THEN** the recommendation names the chain and a one-level index as the change

## ADDED Requirements

### Requirement: A node divides at its own sentences
A node but a page SHALL divide at its own sentences (`OwnSentences`). Its headings and the lines of nodes nested in it are left
out; in a table row only the statement, its cell of the most words, is read.
#### Scenario: A requirement with scenarios past the node budget
- **WHEN** a requirement holding two scenarios passes the node budget
- **THEN** the recommendation names the sentences of its own text it divides at, none of its scenarios'
#### Scenario: A requirement of a heading and one sentence
- **WHEN** a requirement holding its heading and a one-sentence statement passes the node budget
- **THEN** no `split-node` names it
#### Scenario: A requirement row past the node budget
- **WHEN** a requirement row of an id cell, a statement and a status cell passes the node budget
- **THEN** the recommendation names the row and the sentences of its statement it divides at
