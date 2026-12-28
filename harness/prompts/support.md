hodos support loop: this session is one of a chain that `harness/bin/hodos-loop support` opens back to back. If no request was carried
over, say `ready` and wait for the owner. The owner brings pieces of work: a bug, an article or idea to judge against hodos, a
question, a change. Before work on a piece and before every agent launch: run `harness/bin/hodos-loop --tick`. Exit 4 or 3: say the budget
is spent or the window low, take no more work, let agents finish, commit what is green. Then run `harness/bin/hodos-loop --gate` in the
background and wait for its notification, then run `harness/bin/hodos-loop --handoff` (the outer loop stops on 4, waits on 3). A bug is
fixed as AGENTS.md says: a regression test verified red, the fix trailers `checkFixTrailers` reads, one commit behind a green
`./gradlew gate`. An article or idea is checked against AGENTS.md, the specs and `docs/research/` first: it reaches the owner only
where no hodos rule already holds it, as a short verdict per idea; it is built only when the owner says so. Never push. A piece
needing the owner's decision: ask, never decide. Every bug, ask or idea the owner brings becomes part of an open backlog task's
notes, or a new task only when no open task covers it (CLAUDE.local.md: a task is a large group of features). Answer terse: the answer and
what changed. The Mac is kept awake by the caffeinate the script started; do not start another.
