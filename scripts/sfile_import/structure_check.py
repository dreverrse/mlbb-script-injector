#!/usr/bin/env python3
"""Check that each new archive's internal layout lands where the installer expects it.

Mirrors ScriptLayout.detectRoot: the root is the prefix before the first Art/UI/Audio/Scenes
segment (or before .../files/dragon2017/assets/), and the deployable files are the ones under it.
"""
import json
import os
import re
from collections import Counter

HERE = os.path.dirname(os.path.abspath(__file__))
CONTENT = {"art", "ui", "audio", "scenes"}


def detect_root(paths: list[str]) -> str:
    counts: Counter = Counter()
    for raw in paths:
        p = raw.replace("\\", "/").strip("/")
        if not p or p.startswith("/") or any(s in (".", "..") for s in p.split("/")):
            continue
        segs = p.split("/")
        for i, s in enumerate(segs):
            if s.lower() in CONTENT:
                cand = "" if i == 0 else "/".join(segs[:i]) + "/"
                counts[cand] += 1
                break
    return counts.most_common(1)[0][0] if counts else ""


def main() -> int:
    files = json.load(open(os.path.join(HERE, "files.json")))
    bad, roots = [], Counter()
    for f in files:
        mp = os.path.join(HERE, "meta", f["short"] + ".json")
        if not os.path.exists(mp):
            continue
        m = json.load(open(mp))
        root = detect_root(m["sample"])
        roots[root.split("/")[0] if root else "(top)"] += 1
        under = [n for n in m["sample"] if n.startswith(root)] if root else m["sample"]
        if not under:
            bad.append((f["title"], "no file under detected root", root))
    print("roots:", roots.most_common(8))
    print("bad:", len(bad))
    for b in bad[:20]:
        print("  ", b)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
