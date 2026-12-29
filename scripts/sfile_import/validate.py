#!/usr/bin/env python3
"""Check the merged catalog the way the CI check + CatalogAssetTest do, plus the bytes.

Verifies: unique ids, declared segments, range inside segment, sha256 matches the bytes
actually written into out/seg_NN, all replaces == basic, catalog size bound.
"""
import hashlib
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.environ.get("SHURA_REPO", os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
OUT = os.path.join(HERE, "out")


def main() -> int:
    text = open(os.path.join(OUT, "index.json")).read()
    idx = json.loads(text)
    scripts, segs = idx["scripts"], idx["segments"]
    sizes = {s["name"]: s["size"] for s in segs}
    errs = []
    ids = set()
    for e in scripts:
        if e["id"] in ids:
            errs.append(f"duplicate id {e['id']}")
        ids.add(e["id"])
        if e["segment"] not in sizes:
            errs.append(f"{e['id']}: undeclared segment {e['segment']}")
            continue
        if e["offset"] + e["length"] > sizes[e["segment"]]:
            errs.append(f"{e['id']}: range past segment end")
        if e["length"] != e["size"]:
            errs.append(f"{e['id']}: size != length")
        if len(e["sha256"]) != 64:
            errs.append(f"{e['id']}: bad sha")
        if e.get("replaces") != "basic":
            errs.append(f"{e['id']}: replaces={e.get('replaces')}")
        if not e.get("hero") or not e.get("name"):
            errs.append(f"{e['id']}: blank hero/name")
    for s in segs:
        if s["size"] > 96 * 1024 * 1024:
            errs.append(f"{s['name']}: {s['size']} bytes over the release asset limit")
        p = os.path.join(OUT, s["name"])
        if os.path.exists(p):
            if os.path.getsize(p) != s["size"]:
                errs.append(f"{s['name']}: file size != catalog size")
        elif int(s["name"].split("_")[1]) >= 72:
            errs.append(f"{s['name']}: missing on disk (new segment)")
    if len(text) >= 400_000:
        errs.append(f"catalog text {len(text)} chars over the 400k bound")

    print(f"{len(scripts)} scripts, {len({e['hero'] for e in scripts})} heroes, "
          f"{len(segs)} segments, index {len(text)} chars")

    if "--bytes" in sys.argv:
        bad = 0
        for e in scripts:
            p = os.path.join(OUT, e["segment"])
            if not os.path.exists(p):
                continue
            with open(p, "rb") as f:
                f.seek(e["offset"])
                data = f.read(e["length"])
            if hashlib.sha256(data).hexdigest() != e["sha256"]:
                errs.append(f"{e['id']}: bytes do not hash to the catalog sha")
                bad += 1
                if bad > 5:
                    break
        print("byte check done" if not bad else f"{bad} byte mismatches")

    for e in errs[:40]:
        print("  ERR", e)
    print("FAIL" if errs else "OK")
    return 1 if errs else 0


if __name__ == "__main__":
    raise SystemExit(main())
