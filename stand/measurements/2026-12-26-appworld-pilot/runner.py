import glob, json, os, subprocess, sys, time
from appworld import AppWorld
from appworld.task import Task

HERE = os.environ.get("APPWORLD_STAND", os.path.dirname(os.path.abspath(__file__)))
HEADER = "case\tarm\tseed\tpassed\ttokens\tsteps"
PREFIX_CHARS = 32000
MAX_STEPS = 10
CEILING = 250000
RESULT_CHARS = 2500
MODEL = "claude-haiku-5-5"
SCHEMA = json.dumps({"type": "object", "properties": {"code": {"type": "string", "description": "Python code run in the AppWorld session; the last step calls apis.supervisor.complete_task"}}, "required": ["code"]})
SYSTEM = (
    "You solve a task in AppWorld by writing Python that runs in a persistent session with an `apis` object. "
    "Reply with one code block a turn in the field `code`; you get its printed output as `result:`. "
    "Sign in to an app with the password from apis.supervisor.show_account_passwords() and the supervisor email as username; "
    "apis.<app>.<api>(...) calls an API; apis.api_docs.show_api_doc(app_name=..., api_name=...) shows one API in detail. "
    "Print what you need to see. When done, call apis.supervisor.complete_task(answer=<answer>) if the task asks a question: "
    "the answer is only the requested value (a bare number or string, no sentence, no status text). If the task asks you to do something "
    "(follow, add, send, delete, ...), do it, then call apis.supervisor.complete_task() with no answer at all; never pass a summary. "
    "Call complete_task in a step of its own after you checked the result. Reply with code only, no prose."
)

def docs_prefix(apps):
    out = []
    for app in apps:
        std = json.load(open(f"{HERE}/data/api_docs/standard/{app}.json"))
        out.append(f"## {app} APIs")
        out += [f"{app}.{k}: {v['description']}" for k, v in std.items()]
    text = "\n".join(out) + "\n\n## details\n"
    for app in apps:
        std = json.load(open(f"{HERE}/data/api_docs/standard/{app}.json"))
        for k, v in std.items():
            params = ", ".join(f"{p['name']}:{p['type']}{'*' if p['required'] else ''}" for p in v["parameters"] if p["name"] != "access_token")
            line = f"{v['method']} {app}.{k}({params})\n"
            if len(text) + len(line) > PREFIX_CHARS:
                return text
            text += line
    return text

def cards_prefix(apps):
    text = ""
    for app in apps:
        text += f"## {app} tasks\n"
        for f in sorted(glob.glob(f"{HERE}/trees/{app}/app-index/cards/*.md")):
            c = open(f).read() + "\n"
            if len(text) + len(c) > PREFIX_CHARS:
                return text
            text += c
    return text

def prefix(arm, apps):
    return docs_prefix(apps) if arm == "code" else cards_prefix(apps)

def ask(prompt):
    env = dict(os.environ, CLAUDE_CODE_MAX_OUTPUT_TOKENS="4096", CLAUDE_CODE_MAX_RETRIES="2", FORCE_PROMPT_CACHING_5M="1")
    cmd = ["claude", "-p", "--model", MODEL, "--output-format", "json", "--json-schema", SCHEMA, "--system-prompt", SYSTEM,
           "--tools", "", "--permission-mode", "dontAsk", "--setting-sources", "", "--strict-mcp-config", "--mcp-config",
           '{"mcpServers":{}}', "--no-session-persistence", "--exclude-dynamic-system-prompt-sections", "--effort", "low"]
    p = subprocess.run(cmd, input=prompt, capture_output=True, text=True, cwd="/tmp", env=env, timeout=300)
    d = json.loads(p.stdout)
    u = d["usage"]
    tokens = u["input_tokens"] + u["cache_creation_input_tokens"] + u["cache_read_input_tokens"] + u["output_tokens"]
    so = d.get("structured_output") or {}
    return so.get("code", ""), tokens

def run(task_id, arm, seed, log):
    task = Task.load(task_id=task_id, ground_truth_mode="full")
    apps = ["supervisor"] + [a for a in sorted(task.ground_truth.required_apps) if a != "supervisor"]
    ctx = prefix(arm, apps)
    tokens = steps = 0
    with AppWorld(task_id=task_id, experiment_name=f"{arm}-{seed}") as w:
        t = w.task
        head = f"context:\n{ctx}\n\ntask: {t.instruction}\nsupervisor: {t.supervisor.first_name} {t.supervisor.last_name}, email {t.supervisor.email}, phone {t.supervisor.phone_number}\n"
        turns = []
        while steps < MAX_STEPS and tokens < CEILING and not w.task_completed():
            code, used = ask(head + "".join(turns))
            tokens += used
            steps += 1
            out = w.execute(code) if code.strip() else "no code"
            log.write(json.dumps({"task": task_id, "arm": arm, "seed": seed, "step": steps, "tokens": used, "code_chars": len(code), "result_chars": len(out)}) + "\n"); log.flush()
            turns.append(f"you: code=\n{code}\nresult: {out[:RESULT_CHARS]}\n")
        passed = bool(w.evaluate().success) and tokens <= CEILING
    return passed, tokens, steps

def main(tasks_file, arms, seeds, results):
    if not os.path.exists(results):
        open(results, "w").write(HEADER + "\n")
    done = {tuple(l.split("\t")[:3]) for l in open(results).read().splitlines()[1:]}
    tasks = open(tasks_file).read().split()
    log = open(f"{HERE}/runs.log", "a")
    for seed in range(1, seeds + 1):
        for tid in tasks:
            for arm in arms:
                if (tid, arm, str(seed)) in done:
                    continue
                t0 = time.time()
                try:
                    passed, tokens, steps = run(tid, arm, seed, log)
                except Exception as e:
                    print("FAILED", tid, arm, seed, repr(e)[:300], flush=True)
                    continue
                with open(results, "a") as f:
                    f.write(f"{tid}\t{arm}\t{seed}\t{str(passed).lower()}\t{tokens}\t{steps}\n")
                print(tid, arm, seed, passed, tokens, steps, int(time.time() - t0), "s", flush=True)

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2].split(","), int(sys.argv[3]), sys.argv[4])
