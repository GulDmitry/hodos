# What a gate reads

[← research](README.md)

Research checked 2026-12-24. Question: which files of a repository a check gate should leave alone, and how it reads a link
destination that is no URI. Asked by the precision measurement of `links`, `size` and `duplicates`
([measurements](../measurements.md)).

- "confirmed" = read on the primary page named, on the check date.
- "unverified" = no primary page states it.

## Generated files

| Claim | Source | Status |
|---|---|---|
| `linguist-generated` in `.gitattributes` marks a file generated: excluded from language stats, hidden in diffs | [Linguist overrides](https://github.com/github-linguist/linguist/blob/main/docs/overrides.md) | confirmed |
| It is set by the bare name and unset by a leading `-` | [GitHub docs, changed files](https://docs.github.com/en/repositories/working-with-files/managing-files/customizing-how-changed-files-appear-on-github) | confirmed |
| Linguist reads any value but `false` as generated | Linguist source, `lib/linguist/lazy_blob.rb` | confirmed in code, not in docs |
| Patterns match as in `.gitignore`, never negated; a directory pattern does not recurse, `dir/**` does | [gitattributes](https://git-scm.com/docs/gitattributes) | confirmed |
| A later line overrides an earlier one per attribute; a nearer file overrides a farther one | [gitattributes](https://git-scm.com/docs/gitattributes) | confirmed |

Consequence: the tree leaves out a file marked generated (`GitAttributes`); nobody edits it, so no finding there is
actionable. A tree whose fixtures carry no mark still reports them: the mark is the repository's own statement.

## Changelogs

| Claim | Source | Status |
|---|---|---|
| A changelog is a list of notable changes for each version | [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/) | confirmed |
| `Unreleased` collects upcoming changes and moves into a version section at release | [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/) | confirmed |
| Released entries may still be improved later | [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/) | confirmed |
| `changeset version` writes changelog entries from changeset files | [Changesets CLI](https://github.com/changesets/changesets/blob/main/docs/guide/cli.md) | confirmed |
| The file is named `CHANGELOG.md` | none read | unverified |

Consequence: the profile `openspec` exempts `CHANGELOG.md` from `size` alone: a changelog grows by a section per release,
so no page budget fits it, and a tool often writes its entries. Its links are still checked. A long sentence in an
`Unreleased` section is no longer reported: a recall loss, unmeasured.

## Link destinations

| Claim | Source | Status |
|---|---|---|
| A bare destination excludes only controls, spaces and unbalanced parentheses; `[` and `]` are allowed | [CommonMark 0.31.2, link destination](https://spec.commonmark.org/0.31.2/#link-destination) | confirmed by the grammar |
| A scheme is a letter, then letters, digits, `+`, `.` or `-` | [RFC 3986, 3.1](https://www.rfc-editor.org/rfc/rfc3986.txt) | confirmed |
| Square brackets are allowed only in an IP-literal host, never in a path | [RFC 3986, 3.2.2 and 3.3](https://www.rfc-editor.org/rfc/rfc3986.txt) | confirmed |

Consequence: `https://host/blob/[version]/README.md` is a valid Markdown destination but no URI, so a URI parser rejects
it. A destination is outside the tree when its text opens with a scheme or `//` (`Destinations`), parsed or not.

## OpenSpec proposals

| Claim | Source | Status |
|---|---|---|
| A proposal's template holds Why, What Changes, Capabilities and Impact | [proposal template](https://github.com/Fission-AI/OpenSpec/blob/main/schemas/spec-driven/templates/proposal.md) | confirmed |
| A proposal is kept "concise (1-2 pages)" | [spec-driven schema](https://github.com/Fission-AI/OpenSpec/blob/main/schemas/spec-driven/schema.yaml) | confirmed |

Consequence: a proposal is a page, not a node: a node that is its page's one typed node is measured by the page budget
(`SizeGate`).
