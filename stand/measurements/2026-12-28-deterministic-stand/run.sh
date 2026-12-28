#!/bin/sh
# M27 with no model: the stand's score over hodos and the four public corpora at the commits of stand/corpora.yml.
# Step 1, the tables (about four minutes, jagt's tree the slowest; run it in the background):
#   ./gradlew standScore -Ptrees=hodos=.,jagt=$CORPORA/jagt,OpenSpec=$CORPORA/OpenSpec,nita-webapp=$CORPORA/nita-webapp,undatum=$CORPORA/undatum
# Step 2, this script: copies the four tables here and prints the summary and the stage 0 reading.
# Usage: CORPORA=<folder holding the four corpora at their pins> sh run.sh
#
# Stage 0, no model call, the bar written before the stored Haiku tables were read: the ranked score orders the arms as
# Haiku does wherever Haiku's difference passes 2 SE. Haiku's side is read from two tables of at most 8 arms:
# docs/measurements/nav.md (the 2026-12-26 nav arms, differences against `flat` with their SE) and
# ../2026-12-26-index-shapes-haiku/scores.tsv (f1 and recall paired by case against `flat`). A pair the ranked score
# does not rank is not agreement. A pair on which the two orders differ past 2 SE leaves the arm `ranked` and is named.
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
ROOT=$(cd "$HERE/../../.." && pwd)
HODOS=${HODOS:-$ROOT/cli/build/install/hodos/bin/hodos}
CORPORA=${CORPORA:-$ROOT/local/corpora}
for t in gates retrieval ablations precision; do
  sed "s/$(basename "$ROOT")/hodos/g" "$ROOT/cli/build/stand/$t.tsv" > "$HERE/$t.tsv"
done
echo "gates: planted rows found as planted, extra findings, clean trees holding a finding"
awk -F'\t' 'NR > 1 && $2 != "clean" { p++; if ($4 == $3) f++; e += $5 } NR > 1 && $2 == "clean" && ($4 != 0 || $5 != 0) { c++ }
  END { printf "planted trees %d, found as planted %d, extra %d, unclean clean trees %d\n", p, f, e + 0, c + 0 }' "$HERE/gates.tsv"
echo "retrieval: per corpus and arm, cases, MRR, recall at 5 10 20 40 over the cases with gold, flat index characters"
for c in hodos jagt OpenSpec nita-webapp undatum; do
  gold=$(grep -L '^gold: \[\]' "$ROOT/stand/cases/$c"/*.yml | wc -l | tr -d ' ')
  chars=$(if [ "$c" = hodos ]; then "$HODOS" index "$ROOT"; else "$HODOS" index "$CORPORA/$c"; fi | wc -c | tr -d ' ')
  awk -F'\t' -v c="$c" -v gold="$gold" -v chars="$chars" '$1 == c { n[$2]++; m[$2] += $4; for (i = 5; i <= 8; i++) k[$2, i] += $i }
    END { for (a in n) printf "%s\t%s\tcases %d\tgold %d\tmrr %.3f\t@5 %.2f\t@10 %.2f\t@20 %.2f\t@40 %.2f\tcharacters %d\n",
      c, a, n[a], gold, m[a] / n[a], k[a, 5] / gold, k[a, 6] / gold, k[a, 7] / gold, k[a, 8] / gold, chars }' "$HERE/retrieval.tsv" | sort
done
echo "ablations: rows by verdict"
cut -f12 "$HERE/ablations.tsv" | sort | uniq -c
echo "precision"
cat "$HERE/precision.tsv"
echo "stage 0, read 2026-12-28 from the two stored Haiku tables, no call:"
echo 'ranked: flat and search tie on every corpus (one BM25 by design); neighbours, reaching requirements by two hops through a shared code symbol or change, ranks below them on MRR on all five corpora and on recall at k on jagt and nita-webapp, above them on recall at k on OpenSpec: the requirements it adds push hits down'
echo "Haiku (M1): no pair among the three differs past 2 SE; tools loses recall -0.48 (0.06) and f1 -0.29 (0.07) against flat, an arm the ranked score does not rank"
echo "Haiku (index shapes, 20 cases): past 2 SE against flat on recall: grouped, two-level, shortlist; on f1: grouped, two-level; the ranked score ranks no shape"
echo "bar: not met; every pair past 2 SE is one the ranked score does not rank; the arms stay ranked, not measured"
