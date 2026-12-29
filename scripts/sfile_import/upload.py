#!/usr/bin/env python3
"""Upload the new library segments to the `library` release, resumably.

Each asset is uploaded with `gh release upload --clobber`; a successful upload is
recorded in uploaded.json so a restart skips it. Verification is a separate pass:
start.sh compares the release asset sizes with the catalog.
"""
import json
import os
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.environ.get("SHURA_REPO", os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
OUT = os.path.join(HERE, "out")
STATE = os.path.join(HERE, "uploaded.json")


def upload_one(name: str) -> tuple[str, bool, str]:
    path = os.path.join(OUT, name)
    for attempt in range(4):
        p = subprocess.run(
            ["gh", "release", "upload", "library", path, "--clobber"],
            cwd=REPO, capture_output=True, text=True,
        )
        if p.returncode == 0:
            return name, True, ""
        time.sleep(5 * (attempt + 1))
    return name, False, (p.stderr or p.stdout).strip()[-200:]


def main() -> int:
    idx = json.load(open(os.path.join(OUT, "index.json")))
    new = [s["name"] for s in idx["segments"] if int(s["name"].split("_")[1]) >= 72]
    state = json.load(open(STATE)) if os.path.exists(STATE) else {}
    todo = [n for n in new if not state.get(n)]
    workers = int(sys.argv[1]) if len(sys.argv) > 1 else 3
    print(f"{len(new)} new segments, {len(todo)} to upload, {workers} workers", flush=True)
    import concurrent.futures as fut
    t0 = time.time()
    done = 0
    with fut.ThreadPoolExecutor(workers) as ex:
        futs = {ex.submit(upload_one, n): n for n in todo}
        for f in fut.as_completed(futs):
            n, ok, err = f.result()
            state[n] = "ok" if ok else f"fail:{err}"
            done += 1
            if done % 5 == 0 or done == len(todo):
                print(f"{done}/{len(todo)} {time.time() - t0:.0f}s last={n} {state[n][:60]}", flush=True)
                json.dump(state, open(STATE, "w"))
    json.dump(state, open(STATE, "w"))
    bad = [k for k, v in state.items() if v != "ok"]
    print(f"uploaded={sum(1 for v in state.values() if v == 'ok')} failed={len(bad)}")
    for b in bad[:10]:
        print("  ", b, state[b])
    return 1 if bad else 0


if __name__ == "__main__":
    raise SystemExit(main())
