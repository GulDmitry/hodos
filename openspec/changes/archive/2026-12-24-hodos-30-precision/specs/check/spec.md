## ADDED Requirements

### Requirement: A URL template is no relative link
A destination with a scheme or a host SHALL NOT be followed by `links` even when it is no URI (`Destinations`): a URL
template holds a placeholder no URI allows, and still names another host.
#### Scenario: A URL template
- **WHEN** a document links `https://example.com/blob/[version]/README.md`
- **THEN** nothing is reported for it

### Requirement: A node that is its page is measured as the page
A node that is its page's one typed node, only blank lines after it, SHALL be measured by the page budget alone
(`SizeGate`):
else a page of one node is held to a node's budget, far under the page's.
#### Scenario: A proposal that is one node
- **WHEN** a change node is its page's one typed node, only a blank line after it, and holds more characters than the
  node budget
- **THEN** nothing is reported

### Requirement: The tree leaves out what git attributes mark generated
Inside a repository, `hodos check` SHALL NOT read a file a `.gitattributes` of that repository marks `linguist-generated`,
set or with any value but `false` (`GitAttributes`): nobody edits a generated file, so no finding there can be acted on.
A nearer file SHALL override a farther one and a later line an earlier one; `-linguist-generated` reads the file.
#### Scenario: Generated fixtures
- **WHEN** the repository's `.gitattributes` holds `fixtures/** linguist-generated=true` and `fixtures/SKILL.md` links
  a missing file
- **THEN** nothing is reported for it
#### Scenario: A generated mark unset nearer
- **WHEN** the root `.gitattributes` marks `docs/**` generated and `docs/.gitattributes` holds `keep.md -linguist-generated`
- **THEN** `docs/keep.md` is read and no other page under `docs/` is

### Requirement: A word holds a letter or a digit
A sentence's words SHALL be its tokens holding a letter or a digit (`Sentences`): an arrow or a breadcrumb mark is no word.
A middle dot between spaces SHALL end a sentence: it joins fields as a line break does.
#### Scenario: Separators between words
- **WHEN** a sentence holds seven words and five `→` marks and the budget is eight words
- **THEN** nothing is reported
#### Scenario: Fields joined by a middle dot
- **WHEN** `Reads: … · Writes: … · Memory: …` holds three fields, each under the word budget and together over it
- **THEN** nothing is reported
