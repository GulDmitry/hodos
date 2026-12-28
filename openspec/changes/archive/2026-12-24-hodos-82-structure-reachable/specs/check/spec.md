## MODIFIED Requirements

### Requirement: A link starting with a slash is a site route
A site route SHALL be resolved from the folder the key `site-root` names, and SHALL NOT be followed by `links` while that key
is absent (`SiteRoutes`): a site generator, not the repository, decides where it leads. With no site root, `reachable` SHALL
follow a route to the one document whose path ends with it, as `<route>`, `<route>.md`, `<route>/index.md` or
`<route>/README.md`, and
SHALL NOT follow one that ends two documents' paths.
#### Scenario: A site route with no site root
- **WHEN** no `site-root` is configured and a page links `/getting-started/usage`, which names no file
- **THEN** nothing is reported for it
#### Scenario: A page reached only by a site route
- **WHEN** no `site-root` is configured and the root links `/commands/sql` alone, and `docs/docs/commands/sql.md` is the one
  document whose path ends with it
- **THEN** nothing is reported for `docs/docs/commands/sql.md`
#### Scenario: A site route ending two documents
- **WHEN** no `site-root` is configured, the root links `/notes` alone, and `docs/notes.md` and `blog/notes.md` exist
- **THEN** the findings name both

## ADDED Requirements

### Requirement: A path written as code reaches the document it names
`hodos check reachable` SHALL follow a code span of a page's prose naming a document's path, from the page's folder or else
from the tree's root, as a link (`PathMentions`). A folder's path ending in `/` SHALL reach its `README.md`, else every
document below it. A span
holding a folder segment `<name>` and a literal folder segment SHALL reach every document it matches, each `<name>` standing
for one folder, a trailing `/` for every document below.
#### Scenario: A path in backticks
- **WHEN** the root names `docs/notes.md` in a code span and nothing links it
- **THEN** nothing is reported for it
#### Scenario: A folder template
- **WHEN** the root names `work/<id>/` in a code span and nothing links `work/abc-42/plan.md`
- **THEN** nothing is reported for it
#### Scenario: A folder without a README in backticks
- **WHEN** the changelog names `examples/doc/` in a code span, the folder holds no `README.md` and nothing links `examples/doc/doc.md`
- **THEN** nothing is reported for it
#### Scenario: A template of placeholders alone
- **WHEN** the root names `<name>/notes.md` in a code span and nothing links `docs/notes.md`
- **THEN** the finding names `docs/notes.md`
