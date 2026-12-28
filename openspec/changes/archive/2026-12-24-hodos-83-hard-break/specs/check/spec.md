## MODIFIED Requirements

### Requirement: A word holds a letter or a digit
A sentence's words SHALL be its tokens holding a letter or a digit (`Sentences`): an arrow or a breadcrumb mark is no word.
A middle dot between spaces SHALL end a sentence: it joins fields as a line break does.
A full stop inside a code span SHALL NOT end a sentence, and one before a closing bracket or quote SHALL.
An HTML `<br>` or a Markdown hard line break (two trailing spaces, a backslash) SHALL end its line, U+2028 in the
tree (`Inlines`), and so its sentence.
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
#### Scenario: Lines ended by a hard line break
- **WHEN** one line ends in two spaces and the next in a backslash, each under the word budget and together over it
- **THEN** nothing is reported
