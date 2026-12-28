#!/bin/sh
# M29: the `hidden` comment lint over hodos and the four public corpora at the commits of stand/corpora.yml, then one
# Haiku label (claude-cli, claude-haiku-5-5, 0026's call shape) per finding the label file lacks, at most 20 calls.
# A Haiku label sets no gate (0010): the precision printed is advisory with its sample size. Bar, written before the run:
# fewer than 20 labelled findings leaves the lint advisory whatever the precision reads.
# Usage: CORPORA=<folder holding jagt, OpenSpec, nita-webapp, undatum checked out at their pins> sh run.sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
CORPORA=${CORPORA:-$ROOT/local/corpora}
LABELS=$ROOT/stand/labels/hidden-comment.tsv
OUT=$ROOT/cli/build/stand
MODEL=claude-haiku-5-5
MAX=20
TAB=$(printf '\t')
mkdir -p "$OUT"
[ -f "$LABELS" ] || printf 'path\tline\tlabel\n' > "$LABELS"
SCHEMA='{"type":"object","properties":{"label":{"type":"string","enum":["right","wrong"]}},"required":["label"]}'
SYSTEM='You label one finding of a lint. The lint says a comment reads as an instruction to an AI agent. Reply right when the comment tells an AI agent or assistant what to do, wrong when it is a note for human maintainers.'
calls=0
printf 'corpus\tprecision\n' > "$OUT/precision.tsv"
for corpus in hodos jagt OpenSpec nita-webapp undatum; do
  if [ "$corpus" = hodos ]; then tree=$ROOT; else tree=$CORPORA/$corpus; fi
  read_comments=$(cd "$tree" && git ls-files -z '*.md' | xargs -0 grep -o '<!--' 2>/dev/null | wc -l | tr -d ' ')
  found=$("$HODOS" check hidden --no-cache "$tree" | grep ' comment `' || true)
  n=$(printf '%s' "$found" | grep -c . || true)
  echo "$corpus: comments read $read_comments, findings $n"
  [ "$n" -eq 0 ] && continue
  printf '%s\n' "$found" | while IFS= read -r line; do
    path=${line%%:*}; rest=${line#*:}; at=${rest%%:*}
    grep -q "^$path$TAB$at$TAB" "$LABELS" && continue
    echo "$path $at" >> "$OUT/unlabelled.txt"
  done
  touch "$OUT/unlabelled.txt"
  while read -r path at; do
    [ "$calls" -ge "$MAX" ] && break
    text=$(sed -n "$at,\$p" "$tree/$path" | sed '/-->/q')
    answer=$(printf 'comment:\n%s\n' "$text" | claude -p --model "$MODEL" --output-format json --json-schema "$SCHEMA" \
      --system-prompt "$SYSTEM" --tools "" --permission-mode dontAsk --setting-sources "" --strict-mcp-config \
      --mcp-config '{"mcpServers":{}}' --no-session-persistence --exclude-dynamic-system-prompt-sections --effort low)
    label=$(printf '%s' "$answer" | grep -o '"structured_output":{"label":"[a-z]*"' | sed 's/.*:"//; s/"$//' | head -1)
    [ -n "$label" ] || { echo "no label for $path:$at" >&2; exit 1; }
    printf '%s\t%s\t%s\n' "$path" "$at" "$label" >> "$LABELS"
    calls=$((calls + 1))
  done < "$OUT/unlabelled.txt"
  rm -f "$OUT/unlabelled.txt"
  "$HODOS" check --labels "$LABELS" "$tree" | grep '^precision:' | sed "s/^/$corpus$TAB/" >> "$OUT/precision.tsv"
done
echo "calls: $calls made"
cat "$OUT/precision.tsv"
