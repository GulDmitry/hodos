HAND-OFF RULE (both modes). A piece is finished when its work is committed or its answer given, and no agent runs. Run
`harness/bin/hodos-loop --tick` once (the budget line and `budget_exit=<n>`, `context=<tokens> grown=<tokens> idle_min=<minutes> ...`,
the agents, the first 5 open tasks; it exits with the budget's exit) when a piece finishes, and as the first act on every new owner
message. Hand off when: (1) a piece is finished and the tick says `handoff=now` (grown past `handoff_at`, no agent, clean tree; `handoff=stay reason=<r>`
otherwise). A fresh session rewrites its whole first turn into the cache, so below that growth staying is cheaper. Hand off too when (2) on a new owner message, idle_min > 60, the previous
piece is finished and the message does not build on it; or (3) the owner says `next`, once what is green is committed. Otherwise
stay. A piece the owner already answered a question on is not finished. Before a hand-off: progress, decisions and the next action
in the task's notes or the commit. Then one reply naming every open piece and where it continues, and ScheduleWakeup stop if a loop
runs. Then the hand-off as the very last act: `harness/bin/hodos-loop --handoff`, or in case (2) `harness/bin/hodos-loop --handoff "<the
owner's message, verbatim>"` and nothing else. Never hand off while an agent runs (it dies with the session). A long coding step
runs instead as a spawned agent: `harness/bin/hodos-loop --spawn <task> <brief-file> [--model <m>] [--effort <e>]` starts it headless in
the task's worktree (branch `<task>-<slug>`, cut first). It ends with one `OPEN QUESTIONS:` line, exits and outlives the session; the harness writes its report (branch, commits, done command exit)
into the task's notes when `--spawn` got `--done <command>`. The next session starts with `harness/bin/hodos-loop --reports`. `--may-launch` decides each launch.
The owner may change the budget in chat: "budget N" or "N %" runs `harness/bin/hodos-loop --limits --start N`, "+N" or "N
more" `--add N`, "up to P" `--until P`. Also "until the limit" or "until the reset" runs `--until-reset`, "until refused" or "on
extra usage" runs `--until-refused`. Say the new budget, continue (both modes).
