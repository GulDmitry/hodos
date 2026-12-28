import json, os, re, subprocess, sys
APPS = ["supervisor", "spotify", "venmo", "file_system"]
HODOS = os.environ["HODOS"]
for app in APPS:
    root = f"trees/{app}"
    os.makedirs(f"{root}/api", exist_ok=True)
    os.makedirs(f"{root}/openspec/specs/tasks", exist_ok=True)
    spec = json.load(open(f"data/api_docs/openapi/{app}.json"))
    json.dump(spec, open(f"{root}/api/openapi.json", "w"))
    open(f"{root}/hodos.yml", "w").write("layers:\n  openapi: [api/openapi.json]\n")
    lines = ["# tasks Specification", "", "## Purpose", f"Holds what a user can do in the {app} app, each task naming its operation.", "", "## Requirements", ""]
    for path, ops in spec["paths"].items():
        for method, op in ops.items():
            title = re.sub(r"^[^:]*:\s*", "", op.get("summary", op["operationId"])).strip()
            desc = op.get("description", title).strip().rstrip(".")
            name = f"A user does: {title}"
            sig = f"{method.upper()} {path}"
            lines += [f"### Requirement: {name}", f"A user SHALL {title[0].lower()+title[1:]} in the {app} app.", f"#### Scenario: {title}", f"- **WHEN** the user calls `{sig}`", f"- **THEN** {desc[0].lower()+desc[1:]}", ""]
    open(f"{root}/openspec/specs/tasks/spec.md", "w").write("\n".join(lines))
    r = subprocess.run([HODOS, "app-index", root, "--out", f"{root}/app-index"], capture_output=True, text=True)
    print(app, r.returncode, r.stderr[-300:], len(os.listdir(f"{root}/app-index/cards")) if os.path.isdir(f"{root}/app-index/cards") else 0)
