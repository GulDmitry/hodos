# hodos-86-agents: the files an agent loads first are linted by an external program

## Why

Entry files, rules and skills steer every agent session; a file past its tool's load limit, a dead import or a skill
without its front matter fails silently. agnix already checks these, so hodos runs it and reads its result, never
mirroring its rules.

## What Changes

- A gate `agents` runs the entry-file linter once over the tree's root and reports each of its diagnostics as a finding:
  an error gating, a warning advisory, info left out.
- No linter on the PATH gives one notice and no finding; the other gates run.
- A pinned linter version that differs from the one that ran, or a pin with no linter, is one gating finding.

## Impact

`check` spec: four requirements added. New: `core/port/AgentLint`, `check/AgentsGate`, `adapter/process/Program`,
`adapter/agnix/`. The gate is wired into `hodos check` and configured by a later change of the same task.
