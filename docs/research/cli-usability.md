# CLI usability: help, colour, completion, the README and a web interface

[← research](README.md)

Research checked 2026-12-25, every row on that day. Four questions:

- What does current practice ask of a command-line tool, and what do `hodos` and `hodos-loop` lack against it?
- How does a picocli tool ship shell completion: in the distribution, through Homebrew, in the native binary?
- How does a README guide a newcomer without restating [`docs/usage.md`](../usage.md)?
- Is a web interface worth building for people who avoid the command line?

- V = read on the linked primary page on the check date.
- M = measured on hodos on the check date: picocli 4.7.7, JDK 25, macOS arm64, `0.1.0-SNAPSHOT`.
- U = unverified, with what is missing.

This note proposes; it changes no decision.

## What practice asks

| claim | source | state |
|-------|--------|-------|
| Help on `-h` and `--help`; run with no arguments, a command shows concise help: what it does, one or two examples, the flags | [clig.dev](https://clig.dev/) | V |
| Lead with examples; the most common commands first; bold headings; suggest a correction for a typo | clig.dev | V |
| Primary and machine-readable output on standard output; messages, errors and progress on standard error | clig.dev, [Heroku CLI style guide](https://devcenter.heroku.com/articles/cli-style-guide) | V |
| Errors are rewritten for humans, the noise kept low, "the most important information at the end of the output" | clig.dev | V |
| An error for an agent names a specific, actionable improvement, never an opaque code or a trace; a cut answer says how to go on | [Anthropic, Writing tools for agents](https://www.anthropic.com/engineering/writing-tools-for-agents), 2025-09-11 | V: written about MCP tools, not CLIs |
| Print something within 100 ms; show progress on a long run; no animation when the stream is no terminal | clig.dev | V |
| Colour is off when the stream is no terminal, `NO_COLOR` is set and not empty, `TERM` is `dumb`, or `--no-color` is passed; each stream is checked on its own | clig.dev | V |
| `NO_COLOR`: "when present and not an empty string (regardless of its value)" no colour is added; a flag or a user configuration overrides it | [no-color.org](https://no-color.org/) | V |
| `FORCE_COLOR`: present and not empty forces colour | [force-color.org](https://force-color.org/) | V |
| `CLICOLOR` and `CLICOLOR_FORCE` are deprecated for the two above; `FORCE_COLOR` is an alias of `CLICOLOR_FORCE`, and `NO_COLOR` wins over both | [bixense.com/clicolors](https://bixense.com/clicolors/) | V |
| Which wins when `NO_COLOR` and `FORCE_COLOR` are both set is not agreed: bixense and uv put `NO_COLOR` first, the sample code of force-color.org the other | bixense, [uv environment](https://docs.astral.sh/uv/reference/environment/), force-color.org | V |
| `--json` prints JSON; `--plain` prints text a line tool reads | clig.dev | V |
| Zero on success; the non-zero codes map the most important failures | clig.dev | V |
| The shell keeps 126, 127 and the codes above 128 | [POSIX.1-2024, Shell Command Language](https://pubs.opengroup.org/onlinepubs/9799919799/utilities/V3_chap02.html) | V |
| `sysexits.h` is deprecated on FreeBSD and "do not use them" on OpenBSD | [FreeBSD sysexits(3)](https://man.freebsd.org/cgi/man.cgi?query=sysexits&sektion=3&manpath=FreeBSD+14.3-RELEASE), [OpenBSD sysexits(3)](https://man.openbsd.org/sysexits.3) | V |
| picocli exits 0 on success, 1 on an exception, 2 on invalid input | [picocli manual](https://picocli.info/) | V |
| `--` ends the options; `-` is standard input | [POSIX.1-2024, Utility Conventions](https://pubs.opengroup.org/onlinepubs/9799919799/basedefs/V1_chap12.html) | V |
| Every program has `--help` and `--version`, both on standard output with a zero exit; help ends with where to report a bug | [GNU Coding Standards](https://www.gnu.org/prep/standards/html_node/_002d_002dhelp.html) | V; the `--version` page timed out, read in the standards' Texinfo source |
| A long page goes through a pager only on a terminal | clig.dev | V |

No convention names an agent as the caller: Claude Code sets `CLAUDECODE=1` in what it spawns
([its variables](https://code.claude.com/docs/en/env-vars), V), and one vendor proposes `AI_AGENT`
([detect-agent](https://github.com/vercel/vercel/blob/main/packages/detect-agent/README.md), V). hodos should not branch
on either: a stream that is no terminal already gets the plain output an agent needs.

## How peers present help

| tool | top-level help | typo | source | state |
|------|----------------|------|--------|-------|
| gh | groups with bold titles: core, Actions, additional commands; then flags, three examples, learn more | "Did you mean this?" | [manual](https://cli.github.com/manual/gh), `help.go` and `root.go` of [cli/cli](https://github.com/cli/cli) | V |
| cargo | sixteen curated commands, then "See all commands with --list"; coloured headings and names; no examples | "a command with a similar name exists" | `cli.rs` and `main.rs` of [rust-lang/cargo](https://github.com/rust-lang/cargo) | V |
| git | common commands under five tasks, such as "start a working area"; `git help -a` lists all | "The most similar command is" | `help.c` of [git/git](https://github.com/git/git), [git-help](https://git-scm.com/docs/git-help) | V |
| uv | `--help` condensed, `uv help` long and paged; one flat list | not read | [uv help](https://docs.astral.sh/uv/getting-started/help/) | V; its terminal grouping U |
| ripgrep | `-h` condensed, `--help` long; options under seven headings | not read | [GUIDE](https://github.com/BurntSushi/ripgrep/blob/master/GUIDE.md) | V |

Three of five group or curate the list, one prints examples at the root, and two split short help from long. gh's exit
codes tell failure kinds apart: 1 failed, 2 cancelled, 4 needs authentication
([exit codes](https://cli.github.com/manual/gh_help_exit-codes), V).

## What picocli gives

| claim | source | state |
|-------|--------|-------|
| 4.7.7 is the latest release, 2025-04-19 | [releases](https://github.com/remkop/picocli/releases) | V |
| `Ansi.AUTO` reads, in order: the property `picocli.ansi`, `NO_COLOR` defined "regardless of its value", `CLICOLOR_FORCE`, `CLICOLOR`, `ConEmuANSI`, whether a terminal is attached | [heuristics](https://picocli.info/#_heuristics_for_enabling_ansi) | V |
| It reads neither `FORCE_COLOR` nor `TERM=dumb`, and an empty `NO_COLOR` still turns colour off | the manual and `CommandLine.java`: no occurrence of `FORCE_COLOR` | V by absence; `FORCE_COLOR=1` piped printed no escape, M |
| From JDK 22 `System.console()` is non-null on a redirected stream; picocli 4.7.5 and later call `Console.isTerminal()` | [JDK 22 notes](https://www.oracle.com/java/technologies/javase/22-relnote-issues.html), [4.7.5 notes](https://github.com/remkop/picocli/releases/tag/v4.7.5) | V |
| A `ColorScheme` styles commands, options, parameters and errors; it is set in code alone | [colour scheme](https://picocli.info/#_color_scheme) | V |
| `IHelpSectionRenderer` replaces a help section; the example `GroupingDemo` groups subcommands under headings | [sections](https://picocli.info/#_reordering_sections), [GroupingDemo](https://github.com/remkop/picocli/blob/main/picocli-examples/src/main/java/picocli/examples/customhelp/GroupingDemo.java) | V; no annotation for groups was found, U as an absence |
| `usageHelpAutoWidth`, `sortOptions = false`, `exitCodeList`, `footer` and the built-in `HelpCommand` exist | the manual | V |
| Invalid input prints the message, then a suggestion or the full usage; `IParameterExceptionHandler` replaces that | [handling errors](https://picocli.info/#_handling_errors) | V |

## What hodos lacks today

Both built with `./gradlew :cli:installDist :harness:installDist` and run; every row M.

### `hodos`

| finding | practice it misses |
|---------|--------------------|
| The root help is one flat list of 18 commands over 50 lines: no group, no example, no link to the docs | common first, lead with examples |
| `route`, `search`, `open` and `neighbours` print their agent tool descriptions in that list, five lines each, with "Call it first" and "Next:" | help for the reader in front of it |
| `hodos` alone prints "Missing required subcommand" and the full help on standard error, exit 2 | concise help with no arguments |
| An error is followed by the whole usage: `hodos check /nonexistent` writes 68 lines, the error first | the important line last, low noise |
| `hodos help` is no command: "Did you mean: hodos check?" | the built-in help command |
| `--fromat json` answers "Possible solutions: --freeze" and counts `.` as an unknown option | a suggestion that helps |
| A wrong `--format` lists `[HUMAN, JSON, SARIF]`; the docs write them in lower case | one spelling |
| `check --help` is 67 lines: 32 gates under "Commands", options sorted so `--help` sits among them, `-V` on every subcommand, `<directory>` shown as required | common first |
| No help page names the exit codes 0, 1 and 2 | codes mapped and said |
| A finding line carries no style on a terminal; help and errors carry picocli's default | colour with intention |
| `NO_COLOR` and `CLICOLOR_FORCE` work; `FORCE_COLOR`, `TERM=dumb` and a `--color` flag do not | the colour rules above |
| No completion command and no completion file in the distribution | completion, below |
| A run prints nothing until it ends: `hodos check .` over hodos's own tree took 42 s uncached and 11 s cached, `--version` 1.4 s on the JVM | 100 ms, progress |
| Help is 80 columns on any terminal | `usageHelpAutoWidth` |
| `docs/usage.md` claims every command and never names `app-index`; the README names 4 of 18 | one source that is complete |

What already holds:

- `-h`, `--help` and `--version` exit 0 on standard output, and errors go to standard error.
- The exit codes are 0, 1 and 2 throughout.
- `--format json` and `sarif` exist, and a piped run carries no escape.
- A mistyped command gets "Did you mean".

### `hodos-loop`

| finding | practice it misses |
|---------|--------------------|
| The help is a text resource coloured by two patterns in `HelpText`, not picocli's usage: lines reach 287 columns | help that fits the terminal |
| An unknown mode or option prints the whole help on standard error, exit 2, and never names what was wrong | name the error, suggest |
| No `--version`: it prints the help and exits 2 | `--version` |
| No completion, with two modes, two paces and 17 options to complete | completion |
| No help per option | `-h` after anything |

Its colour follows `Ansi.AUTO`: 34 escapes on a terminal, none piped, none under `NO_COLOR`.

## Shell completion

| claim | source | state |
|-------|--------|-------|
| `picocli.AutoComplete` writes one script for bash and zsh; zsh runs it through `bashcompinit` | [autocomplete](https://picocli.info/autocomplete.html) | V |
| It runs at build time over a command class, or at run time as the subcommand `generate-completion`, sourced as `source <(cmd generate-completion)` | the same page | V |
| It completes subcommands, options, enum values, files, hosts and static `completionCandidates` | the same page | V |
| A zsh menu without descriptions and no completion computed at run time are its limits | inferred from the bash-style script | U: no page states them |
| fish is in no release: the request is open since 2019, its pull request unmerged, last touched 2026-05-05 | [issue 725](https://github.com/remkop/picocli/issues/725), [pull 2463](https://github.com/remkop/picocli/pull/2463) | V |
| bash-completion loads `share/bash-completion/completions/<cmd>.bash` on demand, under the tool's own prefix from 2.12 | [bash-completion](https://github.com/scop/bash-completion/blob/main/README.md) | V |
| zsh autoloads `_<cmd>` from a directory on `fpath`; fish reads `vendor_completions.d/<cmd>.fish` | [zsh](https://zsh.sourceforge.io/Doc/Release/Completion-System.html), [fish](https://fishshell.com/docs/current/completions.html) | V |
| Peers print the script from the tool itself, the shell as an argument: `gh completion -s`, `uv generate-shell-completion`, `kubectl completion`, `rustup completions`, `rg --generate complete-bash`; ripgrep also ships the files in its archive | each tool's manual | V |
| Homebrew's `generate_completions_from_executable(bin/"x", "completion", shells: [...])` runs the tool with the shell as its last argument and installs each file | [Formula](https://docs.brew.sh/rubydoc/Formula.html) | V |
| A JVM formula installs under `libexec` and wraps the start script with `Language::Java.overridable_java_home_env` | [Language::Java](https://docs.brew.sh/rubydoc/Language/Java.html) | V |
| homebrew-core takes what builds from source or is "platform-independent output such as Java bytecode" | [Acceptable Formulae](https://docs.brew.sh/Acceptable-Formulae) | V |
| The annotation processor `picocli-codegen`, which hodos already runs, writes the native image's reflection metadata | [GraalVM native image](https://picocli.info/#_graalvm_native_image) | V |
| The run-time generator works inside a native binary | no page says | U: settled by a case of `nativeSmokeTest` |

What it means for hodos:

- `hodos completion <shell>` prints the script: the peers' shape, and the one Homebrew's helper calls. It is generated
  from the live command tree, since the gates become subcommands of `check` at start, which a build-time run over the
  class would miss.
- The distribution also holds the generated file, so a download completes with no run.
- fish waits for picocli: a generator of hodos's own would be own code where the library is about to ship one.
- A Homebrew formula waits for the first release; a tap is a new public repository, the owner's step.

## A README that guides

| claim | source | state |
|-------|--------|-------|
| A tutorial "takes a student by the hand", follows "a single line", gives results early and leaves out options | [Diátaxis, tutorials](https://diataxis.fr/tutorials/) | V |
| Reference is to "describe and only describe"; it links to tutorials instead of teaching | [Diátaxis, reference](https://diataxis.fr/reference/) | V |
| Blurring the four kinds "is at the heart of a vast number of problems in documentation" | [Diátaxis](https://diataxis.fr/start-here/) | V |
| A README says what the project does, why it is useful and how to start | [GitHub Docs](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes) | V |
| "Use examples liberally, and show the expected output if you can" | [Make a README](https://www.makeareadme.com/) | V |
| Six READMEs read: uv, ripgrep, gh, ruff, jj, OpenSpec. Each opens with one line of what it is; none lists every command; each links to its docs for reference | each repository's README | V |
| Only uv gives each feature a console session with its output; OpenSpec and ripgrep show a session before the install | the same | V |

What it means for hodos: the README is the tutorial and the map, `docs/usage.md` the reference.

- One session on a single line: install, `hodos check .`, read a finding, freeze, serve it to an agent, each with its
  output.
- One table of every command: its group, one example line and a link to its section of `docs/usage.md`. No argument, no
  option and no exit code is restated.
- Listing every command goes past the six peers: with 18 commands the table is also what finds one. A rule test holds
  the README table, `docs/usage.md` and `hodos --help` to the same set of commands.

## A web interface

| claim | source | state |
|-------|--------|-------|
| Local web UIs of command-line tools are one pattern: a subcommand starts a server on the loopback address under the user's rights | [Datasette](https://docs.datasette.io/en/stable/cli-reference.html), [Storybook](https://storybook.js.org/docs/api/cli-options), [Backlog.md](https://github.com/MrLesk/Backlog.md) | V |
| Jupyter adds a token, on by default, and refuses a foreign `Host` against DNS rebinding; Vitest's UI is token-protected too | [Jupyter Server](https://jupyter-server.readthedocs.io/en/latest/operators/security.html), [Vitest UI](https://vitest.dev/guide/ui) | V |
| A local server without those was exploitable: MCP Inspector, remote code execution; Vite and webpack-dev-server, source read by any site | [CVE-2025-49596](https://github.com/advisories/GHSA-7f8r-222p-6f5g), [CVE-2025-24010](https://github.com/vitejs/vite/security/advisories/GHSA-vg6x-rcgg-rjx6), [CVE-2025-30360](https://github.com/webpack/webpack-dev-server/security/advisories/GHSA-9jgg-88mc-972h) | V |
| MCP's HTTP transport: a server MUST validate `Origin` and answer 403, SHOULD bind the loopback address and authenticate | [Streamable HTTP, 2026-07-28](https://modelcontextprotocol.io/specification/2026-07-28/basic/transports/streamable-http) | V |
| `hodos serve` binds the loopback address, takes a bearer token and answers 403 to a foreign `Origin` | [`mcp`](../../openspec/specs/mcp/spec.md), [usage](../usage.md) | V |
| `showDirectoryPicker` is in Chrome and Edge alone; Mozilla's position is negative, WebKit's opposed | [MDN](https://developer.mozilla.org/en-US/docs/Web/API/Window/showDirectoryPicker), [Mozilla](https://github.com/mozilla/standards-positions/issues/154), [WebKit](https://github.com/WebKit/standards-positions/issues/28) | V |
| `<input webkitdirectory>` works in every current browser and hands over a list of files once | [MDN](https://developer.mozilla.org/en-US/docs/Web/API/HTMLInputElement/webkitdirectory) | V; that it cannot watch is inferred, U |
| OpenSpec's `openspec view` is a terminal dashboard; Spec Kit has no viewer; Kiro shows specs in its own IDE | [OpenSpec CLI](https://github.com/Fission-AI/OpenSpec/blob/main/docs/cli.md), [Spec Kit](https://github.com/github/spec-kit), [Kiro](https://kiro.dev/docs/specs/) | V |
| A third-party OpenSpec extension for VS Code has 4,760 installs | [Marketplace](https://marketplace.visualstudio.com/items?itemName=atman-dev.openspec-for-copilot) | V |
| Backstage is a portal framework needing Node, Yarn and PostgreSQL | [Backstage](https://backstage.io/docs/getting-started/) | V |
| A SARIF log opens in Microsoft's SARIF Viewer, 663,651 installs, and uploads to GitHub code scanning | [SARIF Viewer](https://marketplace.visualstudio.com/items?itemName=MS-SarifVSCode.sarif-viewer), [GitHub Docs](https://docs.github.com/en/code-security/code-scanning/integrating-with-code-scanning/uploading-a-sarif-file-to-github) | V |
| VS Code and Claude Code add an MCP server over stdio or HTTP | [VS Code](https://code.visualstudio.com/docs/copilot/customization/mcp-servers), [Claude Code](https://code.claude.com/docs/en/mcp) | V |
| Developers of cloud services prefer the CLI but the web console for monitoring, n = 60; 60 % of firewall administrators prefer a GUI, n = 300 | [arXiv 2209.07365](https://arxiv.org/abs/2209.07365), [arXiv 1905.13582](https://arxiv.org/abs/1905.13582) | V: abstracts; neither studies readers of a specification |
| People who own or review a specification avoid the command line | no primary study found | U |

How a web interface would read a folder, three ways:

| way | reads | verdict |
|-----|-------|---------|
| a local process, `hodos serve`, under the user's rights and the tree it was given | everything hodos reads today, live | the only fit: it exists, with its token and `Origin` check |
| the browser's File System Access API | a folder the user picks | Chrome and Edge alone, and hodos would have to run in the browser, which a JVM tool does not |
| a hosted service | what is uploaded | ruled out: a private corpus must not leave the machine |

**Recommendation: defer.** No evidence shows a reader hodos cannot reach: an editor already shows its findings through
SARIF and its verbs through MCP, CI through the Gradle task and code scanning, with nothing built. Monitoring is the one
task the cited survey gives to a web page, and hodos has no state to monitor.

It reopens on a measure: two requests from distinct users to read findings or the index with neither a terminal nor
an editor, or a `nav` or review task hodos cannot serve through SARIF or MCP. Built then, it is a read-only page
of `hodos serve` on the same port: the loopback address, the token, the `Origin` check and a `Host` check added, no
second server and no browser file access.
