import json, os, re, subprocess, sys, time

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
ORG = os.path.join(ROOT, "examples", "org")
HODOS = os.environ.get("HODOS", os.path.join(ROOT, "cli", "build", "install", "hodos", "bin", "hodos"))
HEADER = "case\tarm\tseed\tpassed\ttokens\tsteps"
MAX_STEPS = 10
CEILING = 60000
RESULT_CHARS = 2500
MODEL = "claude-haiku-5-5"
CODE_TOOLS = "ls arg=<folder under code/>: lists files; read arg=<file under code/>: its text; grep arg=<regex>: matching lines of code/"
STORE_TOOLS = ("route arg=<task in words>: ranks the capabilities it touches; search arg=<words>: ranks nodes; index arg=: lists every requirement; "
               "open arg=<id>[,<id>]: reads nodes verbatim; neighbours arg=<id>: follows an id's edges")
SCHEMA = json.dumps({"type": "object", "properties": {"tool": {"type": "string", "description": "a tool name, or answer"}, "arg": {"type": "string", "description": "the tool's argument, or the final answer"}}, "required": ["tool", "arg"]})

def system(arm):
    tools = CODE_TOOLS + ("; " + STORE_TOOLS if arm == "stores" else "")
    return ("You answer a question about a software organization by calling one tool a turn. Tools, one `tool arg=` line each: "
            + tools + "; answer arg=<the answer, short>. Reply with the object {tool, arg} only.")

def ask(arm, prompt):
    env = dict(os.environ, CLAUDE_CODE_MAX_OUTPUT_TOKENS="4096", CLAUDE_CODE_MAX_RETRIES="2", FORCE_PROMPT_CACHING_5M="1")
    cmd = ["claude", "-p", "--model", MODEL, "--output-format", "json", "--json-schema", SCHEMA, "--system-prompt", system(arm),
           "--tools", "", "--permission-mode", "dontAsk", "--setting-sources", "", "--strict-mcp-config", "--mcp-config",
           '{"mcpServers":{}}', "--no-session-persistence", "--exclude-dynamic-system-prompt-sections", "--effort", "low"]
    p = subprocess.run(cmd, input=prompt, capture_output=True, text=True, cwd="/tmp", env=env, timeout=300)
    d = json.loads(p.stdout)
    u = d["usage"]
    tokens = u["input_tokens"] + u["cache_creation_input_tokens"] + u["cache_read_input_tokens"] + u["output_tokens"]
    so = d.get("structured_output") or {}
    return so.get("tool", ""), so.get("arg", ""), tokens

def safe(path):
    full = os.path.normpath(os.path.join(ORG, "code", path.strip().lstrip("/").removeprefix("code/")))
    return full if full.startswith(os.path.join(ORG, "code")) else None

def mcp(tool, arg):
    args = {"route": {"task": arg}, "search": {"query": arg}, "index": {}, "open": {"id": [a.strip() for a in arg.split(",")][:5]}, "neighbours": {"id": arg.strip()}}[tool]
    msgs = [{"jsonrpc": "2.0", "id": 1, "method": "initialize", "params": {"protocolVersion": "2025-11-25", "capabilities": {}, "clientInfo": {"name": "pilot", "version": "1"}}},
            {"jsonrpc": "2.0", "method": "notifications/initialized"},
            {"jsonrpc": "2.0", "id": 2, "method": "tools/call", "params": {"name": tool, "arguments": args}}]
    p = subprocess.run([HODOS, "mcp", "--tree", ORG], input="\n".join(json.dumps(m) for m in msgs) + "\n", capture_output=True, text=True, timeout=120)
    for line in p.stdout.splitlines():
        d = json.loads(line)
        if d.get("id") == 2:
            return "".join(c.get("text", "") for c in d["result"]["content"])
    return "no answer from the server"

def call(tool, arg, arm):
    try:
        if tool == "ls":
            f = safe(arg or "."); return "\n".join(sorted(os.listdir(f))) if f and os.path.isdir(f) else "no such folder"
        if tool == "read":
            f = safe(arg); return open(f).read() if f and os.path.isfile(f) else "no such file"
        if tool == "grep":
            r = subprocess.run(["grep", "-rnE", arg, os.path.join(ORG, "code")], capture_output=True, text=True)
            return r.stdout.replace(ORG + "/", "") or "no match"
        if tool in ("route", "search", "index", "open", "neighbours") and arm == "stores":
            return mcp(tool, arg)
    except Exception as e:
        return "error: " + str(e)[:200]
    return "no such tool"

def passed(expect, answer):
    pos = 0
    low = answer.lower()
    for token in expect.lower().split("|"):
        i = low.find(token, pos)
        if i < 0:
            return False
        pos = i + len(token)
    return True

def run(row, arm, seed):
    qid, question, expect = row
    tokens = steps = 0
    turns = []
    answer = ""
    while steps < MAX_STEPS and tokens < CEILING:
        tool, arg, used = ask(arm, f"task: {question}\n" + "".join(turns))
        tokens += used
        steps += 1
        if tool == "answer":
            answer = arg
            break
        turns.append(f"you: tool={tool} arg={arg}\nresult: {call(tool, arg, arm)[:RESULT_CHARS]}\n")
    return bool(answer) and passed(expect, answer) and tokens <= CEILING, tokens, steps

def main(arms, seeds, results):
    if not os.path.exists(results):
        open(results, "w").write(HEADER + "\n")
    done = {tuple(l.split("\t")[:3]) for l in open(results).read().splitlines()[1:]}
    rows = [l.split("\t") for l in open(f"{HERE}/tasks.tsv").read().splitlines()[1:]]
    for seed in range(1, seeds + 1):
        for row in rows:
            for arm in arms:
                if (row[0], arm, str(seed)) in done:
                    continue
                t0 = time.time()
                try:
                    ok, tokens, steps = run(row, arm, seed)
                except Exception as e:
                    print("FAILED", row[0], arm, seed, repr(e)[:300], flush=True); continue
                with open(results, "a") as f:
                    f.write(f"{row[0]}\t{arm}\t{seed}\t{str(ok).lower()}\t{tokens}\t{steps}\n")
                print(row[0], arm, seed, ok, tokens, steps, int(time.time() - t0), "s", flush=True)

if __name__ == "__main__":
    main(sys.argv[1].split(","), int(sys.argv[2]), sys.argv[3])
