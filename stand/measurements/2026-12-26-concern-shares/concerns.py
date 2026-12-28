#!/usr/bin/env python3
"""Marks every requirement of a corpus with one concern by word lists, and sizes the flat index whole against business-only.

    python3 concerns.py --hodos <hodos binary> hodos=<tree> jagt=<tree> ... [--labels labels.tsv]

Each tree is a checkout at the commit stand/corpora.yml names. Writes rows.tsv (one row a requirement) and sample.tsv
(30 rows by seed 7) beside this file and prints the summary. No model is called; the standard library alone.
"""
import argparse
import collections
import json
import math
import pathlib
import random
import re
import subprocess

HERE = pathlib.Path(__file__).resolve().parent
ORDER = ["ui", "data", "implementation"]
WORDS = {
    "ui": r"screens?|pages?|buttons?|forms?|dialogs?|modals?|click(?:s|ed)?|display(?:s|ed)?|render(?:s|ed)?|layout|"
          r"colou?rs?|themes?|tabs?|menus?|tooltips?|icons?|toasts?|dropdowns?|checkbox(?:es)?|sidebar|navbar|ui|tui|gui|"
          r"front ?end|widgets?|banners?|spinners?|hover|scroll(?:s|ing)?|responsive|viewport|css",
    "data": r"databases?|db|tables?|columns?|schemas?|migrations?|sql|sqlite|postgres(?:ql)?|mysql|mongodb|duckdb|"
            r"primary key|foreign key|persist(?:s|ed|ence)?|entity|entities|fields?|records?|rows?|serializ\w+|data model",
    "implementation": r"class(?:es)?|methods?|functions?|modules?|packages?|library|libraries|dependency|dependencies|"
                      r"refactor\w*|compil\w+|lint\w*|unit tests?|ci|docker|dockerfile|nginx|gradle|npm|pnpm|pip|webpack|"
                      r"vite|eslint|pytest|junit|django|react|typescript|python|java",
}
PATTERNS = {concern: re.compile(r"(?<![\w-])(?:" + words + r")(?![\w-])", re.IGNORECASE) for concern, words in WORDS.items()}
CODE_NAME = re.compile(r"`[A-Z][a-z0-9]+(?:[A-Z][a-z0-9]+)+`")
SOURCE_PATH = re.compile(r"`[^`\s]+\.(?:java|ts|tsx|js|py|go|rs|kt|groovy|gradle|sh)`")


def hits(text):
    found = {concern: len(pattern.findall(text)) for concern, pattern in PATTERNS.items()}
    found["implementation"] += len(CODE_NAME.findall(text)) + len(SOURCE_PATH.findall(text))
    return found


def concern(found):
    best = max(found.values())
    return "business" if best == 0 else next(c for c in ORDER if found[c] == best)


def tokens(lines):
    return math.ceil(len("\n".join(lines)) / 4) if lines else 0


def rows_of(name, tree, hodos):
    subprocess.run([hodos, "index", "--no-cache", "--color=never", str(tree)], capture_output=True, check=False)
    index = json.loads((tree / ".hodos" / "index.json").read_text(encoding="utf-8"))
    kinds = {node["id"]: node["kind"] for node in index["nodes"]}
    anchored = {edge["from"] for edge in index["edges"] if kinds.get(edge["to"]) == "CODE_SYMBOL"}
    files = {}
    for node in sorted(index["nodes"], key=lambda n: n["id"]):
        if node["kind"] != "REQUIREMENT":
            continue
        span = node["span"]
        lines = files.setdefault(span["file"], (tree / span["file"]).read_text(encoding="utf-8").splitlines())
        found = hits("\n".join(lines[span["firstLine"] - 1:span["lastLine"]]))
        capability = node["id"].split("#")[0]
        summary = node["summary"].removeprefix(capability + ": ")
        yield {
            "corpus": name, "id": node["id"], "rule": concern(found), "heading": concern(hits(capability.replace("-", " "))),
            "ui": found["ui"], "data": found["data"], "implementation": found["implementation"],
            "anchored": int(node["id"] in anchored), "line": node["id"] + " " + summary,
        }


def share(part, whole):
    return f"{part} ({100 * part / whole:.0f}%)" if whole else "0"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--hodos", required=True)
    parser.add_argument("--labels")
    parser.add_argument("corpora", nargs="+")
    args = parser.parse_args()
    rows = []
    for pair in args.corpora:
        name, tree = pair.split("=", 1)
        rows += rows_of(name, pathlib.Path(tree).resolve(), args.hodos)
    columns = ["corpus", "id", "rule", "heading", "ui", "data", "implementation", "anchored"]
    (HERE / "rows.tsv").write_text(
        "\n".join(["\t".join(columns)] + ["\t".join(str(row[c]) for c in columns) for row in rows]) + "\n", encoding="utf-8")
    sample = random.Random(7).sample(sorted((row["corpus"], row["id"]) for row in rows), 30)
    (HERE / "sample.tsv").write_text("\n".join("\t".join(pair) for pair in sample) + "\n", encoding="utf-8")

    concerns = ["business"] + ORDER
    print("corpus\trequirements\t" + "\t".join(concerns) + "\ttwo or more marked\tcode anchor\theading: " + ", ".join(concerns))
    names = list(dict.fromkeys(row["corpus"] for row in rows)) + ["all"]
    for name in names:
        own = [row for row in rows if name in ("all", row["corpus"])]
        by_rule = collections.Counter(row["rule"] for row in own)
        by_heading = collections.Counter(row["heading"] for row in own)
        mixed = sum(1 for row in own if sum(1 for c in ORDER if row[c]) >= 2)
        print("\t".join([name, str(len(own))] + [share(by_rule[c], len(own)) for c in concerns]
                        + [share(mixed, len(own)), share(sum(row["anchored"] for row in own), len(own)),
                           ", ".join(share(by_heading[c], len(own)) for c in concerns)]))
    print()
    print("corpus\tflat index tokens, uncut: whole\tbusiness only\tids alone: whole\tbusiness only")
    for name in names[:-1]:
        own = [row for row in rows if row["corpus"] == name]
        business = [row for row in own if row["rule"] == "business"]
        print("\t".join([name, str(tokens([r["line"] for r in own])), str(tokens([r["line"] for r in business])),
                         str(tokens([r["id"] for r in own])), str(tokens([r["id"] for r in business]))]))
    if args.labels:
        by_key = {(row["corpus"], row["id"]): row for row in rows}
        labelled = [line.split("\t") for line in pathlib.Path(args.labels).read_text(encoding="utf-8").splitlines()[1:]]
        print()
        for signal in ("rule", "heading"):
            agree = sum(1 for corpus, key, label, _ in labelled if by_key[(corpus, key)][signal] == label)
            print(f"{signal} against the hand label: {agree} of {len(labelled)} agree")
            for c in concerns:
                said = [(corpus, key, label) for corpus, key, label, _ in labelled if by_key[(corpus, key)][signal] == c]
                gold = [1 for _, _, label, _ in labelled if label == c]
                right = sum(1 for _, _, label in said if label == c)
                print(f"  {c}: marked {len(said)}, right {right}, labelled {len(gold)}")
        print("labelled with a second concern: " + str(sum(1 for *_, second in labelled if second != "-")) + f" of {len(labelled)}")


if __name__ == "__main__":
    main()
