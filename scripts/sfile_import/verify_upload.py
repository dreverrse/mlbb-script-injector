#!/usr/bin/env python3
"""Verify the uploaded `library` release against the new catalog.

1. Every segment the catalog declares exists as a release asset with the declared size.
2. A few archives are fetched the way the app does it — HTTP Range over the segment URL,
   following GitHub's redirect to the CDN — and their SHA-256 must match the catalog.
"""
import hashlib
import json
import os
import random
import subprocess
import sys
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.environ.get("SHURA_REPO", "/root/shura-script")
CAT = os.path.join(REPO, "app/src/main/assets/library/index.json")
BASE = "https://github.com/dreverrse/mlbb-script-injector/releases/download/library/"


def release_assets() -> dict[str, int]:
    out = subprocess.run(
        ["gh", "release", "view", "library", "--repo", "dreverrse/mlbb-script-injector",
         "--json", "assets"],
        capture_output=True, text=True, check=True).stdout
    return {a["name"]: a["size"] for a in json.loads(out)["assets"]}


def fetch_range(segment: str, offset: int, length: int) -> bytes:
    req = urllib.request.Request(BASE + segment, headers={
        "Range": f"bytes={offset}-{offset + length - 1}",
        "User-Agent": "ShuraScript/3.0",
    })
    for attempt in range(4):
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                return r.read()
        except Exception as e:  # CDN drops are common on this uplink
            if attempt == 3:
                raise
            import time
            time.sleep(3 * (attempt + 1))


def main() -> int:
    idx = json.load(open(CAT))
    assets = release_assets()
    print(f"release has {len(assets)} assets")
    missing, wrong = [], []
    for s in idx["segments"]:
        if int(s["name"].split("_")[1]) < 72:
            continue
        have = assets.get(s["name"])
        if have is None:
            missing.append(s["name"])
        elif have != s["size"]:
            wrong.append((s["name"], have, s["size"]))
    print(f"new segments: {len(idx['segments']) - 72} declared, {len(missing)} missing, {len(wrong)} size mismatch")
    for w in wrong[:5]:
        print("  size", w)
    print("index.json size match:", assets.get("index.json"))

    new = [s for s in idx["scripts"] if int(s["segment"].split("_")[1]) >= 72]
    random.seed(4)
    picks = [max(new, key=lambda s: s["size"])] + random.sample(new, 3)
    for s in picks:
        blob = fetch_range(s["segment"], s["offset"], s["length"])
        ok = hashlib.sha256(blob).hexdigest() == s["sha256"]
        print(f"  range {s['segment']}+{s['offset']} {len(blob)}B -> {s['name'][:40]} {'OK' if ok else 'BAD'}")
        if not ok:
            return 1
    return 1 if (missing or wrong) else 0


if __name__ == "__main__":
    raise SystemExit(main())
