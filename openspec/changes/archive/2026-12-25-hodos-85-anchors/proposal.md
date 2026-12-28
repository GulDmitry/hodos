# hodos-85-anchors: every cited command exists and every id the code names is defined

## Why

A page citing a Gradle task or a make target that the build no longer declares sends its reader to a dead end; a
code comment naming a requirement id that no spec defines points at nothing. hodos read neither.

## What Changes

- `hodos check commands`: a command line is a code span or a line of a shell fenced block; each target a known runner
  (`make`, Gradle, `npm run`) names and no build file declares is one finding naming the file, the line and the
  target. Build files are read as text, no build tool is started; the key `commands.known` names a target a plugin
  brings, with its reason.
- `hodos check anchors`: the profile key `code-mentions` names the patterns of an id written in code; each match the
  source roots hold becomes a `realizes` edge from the type holding it to the one node declaring the id, and a match
  no node or two nodes declare is one finding naming the source file, the line and the id. The `openspec` profile
  declares none, so its trees get one notice.

## Impact

`consistency` spec: two requirements added; `profile`: one requirement added. `core`: `port/BuildTargets`,
`port/SourceMentions`, `config/Commands`, `code/CodeFacts`, `profile/Profile`; `adapter`: `build/TextTargets`,
`java/JavaMentions`; `check`: `CommandsGate`, `AnchorsGate`.
