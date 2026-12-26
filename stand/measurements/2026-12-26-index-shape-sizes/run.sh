#!/bin/sh
# Reruns the section "the size of each index shape". No model is called by hodos; the Haiku counts are one `claude -p` call each.
# Usage: TREE=<hodos checkout> JAGT=<git archive of the jagt commit in stand/corpora.yml, with hodos.yml holding the line in jagt-hodos.yml> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
HODOS=${HODOS:-$HERE/../../../cli/build/install/hodos/bin/hodos}
TREE=${TREE:?set TREE to the hodos checkout}
JAGT=${JAGT:?set JAGT to the jagt archive}
for s in full ids grouped terms capability-prefix; do
  for t in "$TREE" "$JAGT"; do
    printf '%s\t%s\t%s\n' "$(basename "$t")" "$s" "$("$HODOS" index --shape "$s" "$t" | wc -c)"
  done
done
for c in hodos:"$TREE" jagt:"$JAGT"; do
  "$HODOS" nav ceiling "$TREE/stand/cases/${c%%:*}" --tree "${c#*:}" --k 5,10,20,40
done
