"""Scores stored transcripts per arm and prints the section's tables: paired by seed, averaged per case, standard error over cases.
Billed tokens come from `hodos nav score --model <this folder>`, whose hodos.yml holds the cache weights.
Usage: python3 -I report.py <hodos binary> <cases dir> <transcripts dir holding hodos/*.json> <runs.tsv> <tree> [scores.tsv to write]"""
import math, os, re, subprocess, sys, tempfile, collections

hodos, cases, transcripts, runs, tree = sys.argv[1:6]
out = sys.argv[6] if len(sys.argv) > 6 else None
import json
BASE = "flat"
HERE = os.path.dirname(os.path.abspath(__file__))
info = {}
for f in sorted(os.listdir(cases)):
    t = open(os.path.join(cases, f)).read()
    info[f[:-4]] = (re.search(r"^class: (\w+)", t, re.M).group(1), not re.search(r"^gold: \[\]", t, re.M))
files = sorted(os.listdir(os.path.join(transcripts, "hodos")))
arms = collections.OrderedDict()
for f in files:
    m = re.match(r"(.+?)\.(flat.*)\.(\d+)\.json$", f)
    arms.setdefault(m.group(2), []).append((m.group(1), int(m.group(3)), f))
rows = {}
for arm, items in arms.items():
    d = tempfile.mkdtemp()
    os.mkdir(os.path.join(d, "hodos"))
    for _, _, f in items:
        os.symlink(os.path.join(transcripts, "hodos", f), os.path.join(d, "hodos", f))
    res = subprocess.run([hodos, "nav", "score", cases, d], capture_output=True, text=True, check=True).stdout.splitlines()
    lines = [l.split() for l in res[1:] if l.startswith("hodos-") and len(l.split()) >= 9]
    assert len(lines) == len(items), (arm, len(lines), len(items))
    for (case, seed, _), l in zip(items, lines):
        rows[(arm, case, seed)] = dict(recall=float(l[1]), precision=float(l[2]), f1=float(l[3]), tokens=float(l[4]), hops=float(l[6]),
                                       limit=l[-2] == "hop" )
cost = collections.defaultdict(float)
for l in open(runs):
    p = l.rstrip("\n").split("\t")
    cost[p[2]] += float(p[8])
for arm, items in arms.items():
    for case, seed, f in items:
        d = tempfile.mkdtemp()
        os.mkdir(os.path.join(d, "hodos"))
        os.symlink(os.path.join(transcripts, "hodos", f), os.path.join(d, "hodos", f))
        res = subprocess.run([hodos, "nav", "score", cases, d, "--model", HERE], capture_output=True, text=True, check=True).stdout
        rows[(arm, case, seed)]["billed"] = float(re.search(r"^" + re.escape(arm) + r": (\d+) billed$", res, re.M).group(1))
if out:
    with open(out, "w") as w:
        w.write("arm\tcase\tseed\trecall\tprecision\tf1\ttokens\thops\tbilled\n")
        for (arm, case, seed), r in sorted(rows.items()):
            w.write("\t".join(map(str, [arm, case, seed, r["recall"], r["precision"], r["f1"], r["tokens"], r["hops"], round(r["billed"])])) + "\n")

def per_case(arm, metric, keep):
    out = {}
    for case, (cls, gold) in info.items():
        if keep(cls, gold):
            v = [rows[(arm, case, s)][metric] for s in (1, 2, 3)]
            out[case] = sum(v) / 3
    return out

def stat(xs):
    n = len(xs); m = sum(xs) / n
    sd = math.sqrt(sum((x - m) ** 2 for x in xs) / (n - 1)) if n > 1 else float("nan")
    return m, sd / math.sqrt(n)

def diff(arm, metric, keep):
    a = per_case(arm, metric, keep); b = per_case(BASE, metric, keep)
    return stat([a[c] - b[c] for c in a])

gold = lambda cls, g: g
every = lambda cls, g: True
print("| arm | runs | recall | f1 | tokens read | billed | hops | hop-limit endings | cost USD |")
print("|---|---|---|---|---|---|---|---|---|")
for arm in arms:
    n = len(arms[arm])
    print("| `%s` | %d | %.2f | %.2f | %.0f | %.0f | %.2f | %d | %.2f |" % (
        arm, n, stat(list(per_case(arm, "recall", gold).values()))[0], stat(list(per_case(arm, "f1", gold).values()))[0],
        stat(list(per_case(arm, "tokens", every).values()))[0], stat(list(per_case(arm, "billed", every).values()))[0],
        stat(list(per_case(arm, "hops", every).values()))[0], sum(1 for (a, _, _), r in rows.items() if a == arm and r["limit"]), cost[arm]))
print()
print("| arm, against `flat` | recall (SE) | f1 (SE) | tokens read (SE) | billed (SE) | hops (SE) |")
print("|---|---|---|---|---|---|")
for arm in arms:
    if arm == BASE: continue
    d = [diff(arm, "recall", gold), diff(arm, "f1", gold), diff(arm, "tokens", every), diff(arm, "billed", every), diff(arm, "hops", every)]
    print("| `%s` | %+.2f (%.2f) | %+.2f (%.2f) | %+.0f (%.0f) | %+.0f (%.0f) | %+.2f (%.2f) |" % (arm, *[x for p in d for x in p]))
print()
print("per class, recall (cases with gold) and tokens read, mean over the class's cases")
for cls in ("single", "several", "distractor", "control"):
    ids = [c for c, (k, g) in info.items() if k == cls]
    cells = []
    for arm in arms:
        rec = [sum(rows[(arm, c, s)]["recall"] for s in (1, 2, 3)) / 3 for c in ids if info[c][1]]
        tok = [sum(rows[(arm, c, s)]["tokens"] for s in (1, 2, 3)) / 3 for c in ids]
        cells.append("%s %s/%.0f" % (arm, ("%.2f" % (sum(rec) / len(rec))) if rec else "-", sum(tok) / len(tok)))
    print("%s (%d cases): %s" % (cls, len(ids), "; ".join(cells)))

ids = subprocess.run([hodos, "index", "--shape", "ids", tree], capture_output=True, text=True, check=True).stdout.split()
slug = collections.defaultdict(set)
for i in ids:
    slug[i.split(":", 1)[1]].add(i)
print()
print("recall when a named bare slug counts as the one id that ends in it, per arm (cases with gold)")
for arm in arms:
    per = collections.defaultdict(list)
    for case, seed, f in arms[arm]:
        if not info[case][1]: continue
        named = json.load(open(os.path.join(transcripts, "hodos", f)))["outcome"]["named"]
        full = {next(iter(slug[n])) if len(slug.get(n, ())) == 1 else n for n in named}
        gold = set(re.findall(r"'([^']+)'", re.search(r"^gold: (\[.*?\])", open(os.path.join(cases, case + ".yml")).read(), re.M | re.S).group(1)))
        per[case].append(len(gold & full) / len(gold))
    print("%s %.2f" % (arm, sum(sum(v) / len(v) for v in per.values()) / len(per)))
