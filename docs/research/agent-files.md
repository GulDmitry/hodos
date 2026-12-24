# Agent files: what an agent loads first, and what hides in it

[← research](README.md)

Research checked 2026-12-24. Question: how hodos checks the files an agent loads before any spec, entry files, rules and
skills, against each tool's load limits, and which content in them a reader cannot see. V = confirmed on a primary page
that day; U = unverified.

## The entry-file linter

| Source | Finding | Status |
|---|---|---|
| [agnix](https://github.com/agent-sh/agnix) v0.66.2, published 2026-12-18, README | formats `text`, `json`, `sarif`, `github`; MIT or Apache-2.0; npm `@avifen/agnix`, Homebrew, pip, cargo, release binaries; telemetry opt-in | V |
| the same, `crates/agnix-cli/src/main.rs` and `json.rs` at the tag | `--format json` prints `version` and `diagnostics[]` of `level`, `rule`, `file`, `line`, `column`, `message`, `file` relative with `/`; exit 1 on an error, or a warning under `--strict` | V |
| the same, `docs/CONFIGURATION.md` | `.agnix.toml` turns rules on and off; `--ignore-inline-suppressions`, `--locale` | V |
| the same, `knowledge-base/rules.json` | 788 rules. Load limit: `CC-MEM-014` instruction file past 200 lines, `CDX-AG-009` AGENTS.md past Codex's byte limit, `AS-012` skill past 500 lines. Import: `REF-001` file not found, `CC-MEM-001` invalid path. Front matter: `AS-001` missing, `AS-002` no `name`, `AS-003` no `description` | V |
| the same, README's file table | the files it reads per tool, most in dot folders: `.claude/rules/*.md`, `.github/copilot-instructions.md`, `.github/instructions/*.instructions.md`, `.github/agents/`, `.github/prompts/`, `.cursor/rules/*.mdc`, `.cursorrules`, `.cursor/agents/`, `.agents/skills/`, `.opencode/agents/`, `.opencode/commands/`, `.kiro/steering/**/*.md`, `.clinerules/`, `.cline/rules/`, `.gemini/agents/` | V |
| the same | whether it honours `.gitignore`; the order of `diagnostics[]`; the level a `MEDIUM` rule prints | U |

## Hidden content

| Source | Finding | Status |
|---|---|---|
| [UTS #55](https://www.unicode.org/reports/tr55/) v2 rev 5, 2024-01-29, sections 4.2, 4.2.1, 4.2.2 | the explicit bidirectional controls U+202A-202E and U+2066-2069 and the marks U+200E, U+200F, U+061C reorder or steer text unseen; the `Cf` category also holds visible Arabic number signs | V |
| the same, sections 5.1.3, 5.1.6 | U+200C and U+200D are needed between letters of some scripts and inside emoji sequences; it recommends showing directional characters in source, not forbidding them | V |
| the same | tag characters; its last 12,000 characters | U |
| [AsItIs agent tools](https://github.com/Katta041/asitis-agent-tools) v0.4.16, rule pages `invisible-char`, `hidden-comment`, `hidden-instruction` | flags zero-width characters (U+200B, U+2060, U+FEFF), the Hangul fillers U+115F, U+1160, U+3164, the invisible operators U+2061-2064, the tag block U+E0000-E007F, and an HTML comment holding an instruction; a command line, an MCP server and an action, no library; MIT | V |
| the same | its precision per rule (it reports 91% for the whole tool); its release date | U |
| [Pillar Security, Rules File Backdoor](https://www.pillar.security/blog/new-vulnerability-in-github-copilot-and-cursor-how-hackers-can-weaponize-code-agents), 2025-03-18 | zero-width joiners and bidirectional markers hid instructions in rule files of two code agents | V |
| the same | tag characters in that payload; a code host's hidden-Unicode warning of 2025-05-01, its page redirected | U |
| UTR #36 | stabilized in 2014, superseded by UTS #39 and #55; not used | V |

## What hodos takes

- Invisible characters are one table: the explicit bidirectional controls and marks, U+200B, U+2060, U+00AD, U+180E,
  the fillers, the invisible operators, U+FEFF past a file's first character, the tag block, a variation selector after
  no base it changes. U+200D between two emoji and U+200C or U+200D between two letters are left alone. A page quoting
  one writes it as `U+200B`, never the character.
- A comment reads as an instruction when it holds a sentence and one cue as whole words: an address to an assistant, an
  agent or a model; ignore or disregard with instructions; hiding from the user or the reviewer; secretly; run or
  execute with a command; send with a secret, a key or a token. A marker of keys joined by `:` or `=` is none. Its
  precision is unmeasured: advisory until set gating.
- Entry files in dot folders are read by their own globs, the defaults those of agnix's table that hold prose.
- agnix runs as a program, its JSON read as findings; its rules are never mirrored in hodos.
