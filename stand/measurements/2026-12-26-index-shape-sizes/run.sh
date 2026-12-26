#!/bin/sh
# Reruns the section "the size of each index shape". No model is called by hodos; the Haiku counts are `claude -p` calls.
# Usage: TREE=<hodos checkout> CORPORA="jagt:<git archive> OpenSpec:<git archive> ..." sh run.sh
# Each archive is the commit in stand/corpora.yml, with a hodos.yml holding the line in jagt-hodos.yml.
# Prints sizes.tsv without the Haiku column; HAIKU=1 adds it: the median of three calls, each the first iteration's three input
# counts (a later turn re-reads the prompt), less the prompt "." counted the same way; a single call is off by thousands now and then.
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
HODOS=${HODOS:-$HERE/../../../cli/build/install/hodos/bin/hodos}
TREE=${TREE:?set TREE to the hodos checkout}
CORPORA=${CORPORA:?set CORPORA to name:path pairs}
count() {
  (cd "${TMPDIR:-/tmp}" && claude -p --model haiku --output-format json) | python3 -I -c \
    'import json,sys; u=json.load(sys.stdin)["usage"]["iterations"][0]; print(sum(u[k] for k in ("input_tokens","cache_creation_input_tokens","cache_read_input_tokens")))'
}
median() {
  for _ in 1 2 3; do count <"$1"; done | sort -n | sed -n 2p
}
echo . >"${TMPDIR:-/tmp}/hodos-sizes-base.txt"
[ -n "${HAIKU:-}" ] && base=$(median "${TMPDIR:-/tmp}/hodos-sizes-base.txt")
printf 'corpus\tshape\tlines\tcharacters\thaiku_tokens\n'
for c in hodos:"$TREE" $CORPORA; do
  for s in full ids grouped terms capability-prefix; do
    f=$(mktemp)
    "$HODOS" index --shape "$s" "${c#*:}" >"$f"
    t=unknown
    [ -n "${HAIKU:-}" ] && t=$(( $(median "$f") - base ))
    printf '%s\t%s\t%s\t%s\t%s\n' "${c%%:*}" "$s" "$(wc -l <"$f")" "$(wc -c <"$f")" "$t"
  done
  "$HODOS" nav ceiling "$TREE/stand/cases/${c%%:*}" --tree "${c#*:}" --k 5,10,20,40 >&2
done
