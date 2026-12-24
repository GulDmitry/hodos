## MODIFIED Requirements

### Requirement: A line opening with a key starts a sentence
A line opening with a key, as `Kind: tests`, SHALL start a sentence when its paragraph opens so (`Sentences`).
A key is a word opening with a letter, then a colon. Elsewhere such a line SHALL continue its sentence, being prose
wrapped there.
A date and a colon opening a paragraph, as `2026-06-12:`, SHALL be no key: it labels one entry, not a list of fields.
#### Scenario: Lines of keys
- **WHEN** the lines `Kind: …`, `Holds: …` and `Written: …` follow one another, each under the word budget and together over it
- **THEN** nothing is reported
#### Scenario: A wrapped line opening with a word and a colon
- **WHEN** a paragraph opens with prose and its second line opens `note:`, the two lines together over the word budget
- **THEN** the finding names the paragraph's one sentence
#### Scenario: A paragraph opening with a date
- **WHEN** a paragraph opens `2026-06-12:`, its second line opens `agents:`, the two lines together over the word budget
- **THEN** the finding names the paragraph's first line and its one sentence

### Requirement: A word holds a letter or a digit
A sentence's words SHALL be its tokens holding a letter or a digit (`Sentences`): an arrow or a breadcrumb mark is no word.
A middle dot between spaces SHALL end a sentence: it joins fields as a line break does.
A full stop inside a code span SHALL NOT end a sentence, and one before a closing bracket or quote SHALL.
An HTML `<br>` SHALL end its line, U+2028 in the document tree (`Inlines`), and so its sentence: it closes an item of a
list written as lines.
#### Scenario: Separators between words
- **WHEN** a sentence holds seven words and five `→` marks and the budget is eight words
- **THEN** nothing is reported
#### Scenario: Fields joined by a middle dot
- **WHEN** `Reads: … · Writes: … · Memory: …` holds three fields, each under the word budget and together over it
- **THEN** nothing is reported
#### Scenario: A code span closing on a full stop
- **WHEN** a sentence names `x.` in a code span and runs on past the word budget
- **THEN** the finding names that one sentence
#### Scenario: A full stop before a closing bracket
- **WHEN** `(five six.)` ends a sentence under the word budget and the next sentence is under it too
- **THEN** nothing is reported
#### Scenario: Lines ended by a break
- **WHEN** two lines each end in `<br>`, each under the word budget and together over it
- **THEN** nothing is reported

## ADDED Requirements

### Requirement: Abbreviations end no sentence
`e.g.`, `i.e.`, `etc.`, `cf.` and `vs.` SHALL end no sentence. Any case SHALL match (`Sentences`): a reader reads on.
#### Scenario: Common abbreviations
- **WHEN** a sentence holds `E.g.`, `i.e.`, `etc.`, `cf.` and `vs.` and runs on past the word budget
- **THEN** the finding names that one sentence from its first word

### Requirement: A link reaches what its host serves
`hodos check reachable` SHALL follow a link to a folder with no `README.md` to every document below it (`ReachableGate`).
It SHALL follow a link starting with a URL the key `site-urls` names to the tree's path after that URL (`SiteRoutes`),
which `links` SHALL NOT check: a host serves both.
#### Scenario: A link to a folder without a README
- **WHEN** the root links `docs/`, the folder holds no `README.md` and nothing else links `docs/guide.md`
- **THEN** nothing is reported for it
#### Scenario: A page linked by the repository's own URL
- **WHEN** `site-urls` holds `https://example.com/acme/blob/main/`, the root links
  `https://example.com/acme/blob/main/install.md` and nothing else links `install.md`
- **THEN** nothing is reported for it
