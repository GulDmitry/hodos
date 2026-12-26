# hodos-88-specs-from-code: hodos's public pages and their deployment, read off their tests

## Why

HODOS-88's code and tests pin behaviours no requirement states: the public pages never send a reader to the local
`backlog/`, the README's documentation table names every top-level `docs/` page, the `site/` page stays self-contained,
and `main` deploys it to GitHub Pages after the gate. A spec an agent works from says what the code does.

## What Changes

- `release`: the public pages (`README.md`, `CONTRIBUTING.md`, `ARCHITECTURE.md`, `docs/`, `site/`) lead only to what is
  tracked; `site/` holds its page, style and icon and loads nothing from another host.
- `release`: a push to `main` deploys `site/` to GitHub Pages after the gate; only the two Pages jobs may write Pages.
- `release`: its Purpose names the public page.

## Impact

`release` spec: two requirements added. No code changes.
